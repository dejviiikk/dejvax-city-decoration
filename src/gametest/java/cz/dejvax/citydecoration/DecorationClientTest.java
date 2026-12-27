package cz.dejvax.citydecoration;

import cz.dejvax.citydecoration.client.*;
import cz.dejvax.citydecoration.test.ChatMessagesAccessor;
import cz.dejvax.citydecoration.update.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.GameType;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.*;

public final class DecorationClientTest implements FabricClientGameTest {
    private static final BlockPos BASE=new BlockPos(0,-59,0), HEAD=BASE.above();
    @Override public void runTest(ClientGameTestContext context){
        try{scenario(context);}catch(Exception e){throw new RuntimeException(e);}
    }
    private void scenario(ClientGameTestContext context)throws Exception{
        context.getInput().resizeWindow(1280,800);
        context.runOnClient(mc->{
            mc.options.guiScale().set(2);
            // Fixtures must not depend on a public catalog changing after this release.
            if(ClientUpdateChecker.INSTANCE.notificationsEnabled())ClientUpdateChecker.INSTANCE.toggleNotifications();
        });
        var fixture=HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(),0),0);
        var requests=new AtomicInteger();var body=new AtomicReference<>(catalog("0.3.1-beta","26.3"));
        fixture.createContext("/updates",e->{requests.incrementAndGet();var bytes=body.get().getBytes(java.nio.charset.StandardCharsets.UTF_8);e.sendResponseHeaders(200,bytes.length);e.getResponseBody().write(bytes);e.close();});fixture.start();
        Path config=Files.createTempDirectory("citydecoration-update-test").resolve("client.json");
        var checker=new AtomicReference<ClientUpdateChecker>();
        net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save;
        try(var world=context.worldBuilder().create()){
            save=world.getWorldSave();world.getConnection().waitForChunksRender();
            world.getServer().runOnServer(server->{
                var player=world.getConnection().getServerPlayer();player.setGameMode(GameType.CREATIVE);
                var level=player.level();level.setBlock(BASE.below(),Blocks.STONE.defaultBlockState(),3);
                var block=CityDecoration.BLOCKS.get("czech_bus_stop");
                level.setBlock(BASE,block.defaultBlockState(),3);block.setPlacedBy(level,BASE,block.defaultBlockState(),player,new ItemStack(block));
                player.teleportTo(.5,-59,-3);player.getInventory().setItem(0,new ItemStack(CityDecoration.EDITOR));
            });
            context.waitFor(mc->mc.player!=null&&mc.player.isCreative(),200);
            context.runOnClient(mc->{
                var screen=new CreativeModeInventoryScreen(mc.player,mc.level.enabledFeatures(),false);mc.gui.setScreen(screen);
                if(!screen.setSelectedTab(CityDecoration.TAB))throw new AssertionError("Custom creative tab unavailable");
                var actual=CityDecoration.TAB.getDisplayItems().stream().map(ItemStack::getItem).toList();
                if(!actual.equals(DecorationInventory.items())||actual.size()!=43||new HashSet<>(actual).size()!=43)throw new AssertionError("Missing/duplicate/unordered decorations");
                var items=new HashSet<>(actual);
                for(var tab:CreativeModeTabs.allTabs()){
                    var id=BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
                    if(id.getNamespace().equals("minecraft")&&tab.getType()==CreativeModeTab.Type.CATEGORY&&tab.getDisplayItems().stream().anyMatch(s->items.contains(s.getItem())))
                        throw new AssertionError("Mod item leaked into vanilla tab "+id);
                }
                if(!CreativeModeTabs.searchTab().getDisplayItems().stream().map(ItemStack::getItem).collect(java.util.stream.Collectors.toSet()).containsAll(items))throw new AssertionError("Global search lost decorations");
            });
            context.waitTicks(4);context.takeScreenshot("030-creative-category");
            context.runOnClient(mc->((CreativeModeInventoryScreen)mc.gui.screen()).setSelectedTab(CreativeModeTabs.searchTab()));
            context.getInput().typeChars("dejvax_city_decoration:");
            context.waitFor(mc->((CreativeModeInventoryScreen)mc.gui.screen()).getMenu().items.size()==43,200);
            context.takeScreenshot("030-global-search");context.runOnClient(mc->mc.gui.setScreen(null));
            // Actual editor item use -> server validation -> open packet -> graphical screen.
            context.getInput().lookAt(HEAD);context.getInput().pressKey(o->o.keyUse);
            context.waitForScreen(DecorationEditorScreen.class);
            context.runOnClient(mc->{
                var screen=(DecorationEditorScreen)mc.gui.screen();
                var fields=screen.children().stream().filter(c->c instanceof EditBox).map(c->(EditBox)c).toList();
                if(fields.size()!=4)throw new AssertionError("Missing text fields");
                fields.getFirst().setValue("Náměstí Míru");fields.get(1).setValue("135 | Centrum");
            });
            clickPrefix(context,"citydecoration.editor.color");clickPrefix(context,"citydecoration.editor.rotation");
            context.clickScreenButton("citydecoration.editor.copy");
            context.waitFor(mc->((DecorationEditorScreen)mc.gui.screen()).children().stream().filter(c->c instanceof Button).map(c->(Button)c).anyMatch(b->b.getMessage().getString().equals(Component.translatable("citydecoration.editor.save").getString())&&b.active),100);
            context.takeScreenshot("030-editor-configured");
            context.getInput().resizeWindow(854,480);context.waitTick();
            context.runOnClient(mc->{var screen=(DecorationEditorScreen)mc.gui.screen();
                if(!screen.draft().lines().getFirst().equals("Náměstí Míru"))throw new AssertionError("Resize lost text");
                for(var child:screen.children())if(child instanceof AbstractWidget w&&(w.getX()<0||w.getY()<0||w.getX()+w.getWidth()>screen.width||w.getY()+w.getHeight()>screen.height))throw new AssertionError("GUI outside small window");
            });context.takeScreenshot("030-editor-small-window");
            context.clickScreenButton("citydecoration.editor.save");context.waitForScreen(null);
            context.waitFor(mc->mc.level.getBlockEntity(HEAD) instanceof TransportBoardEntity board&&board.lines().getFirst().equals("Náměstí Míru"),200);
            world.getServer().runOnServer(server->{
                var player=world.getConnection().getServerPlayer();var block=CityDecoration.BLOCKS.get("czech_bus_stop");
                var cfg=block.configuration(player.level(),BASE);
                if(cfg.variant()!=1||cfg.rotation()!=1)throw new AssertionError("GUI did not save appearance");
                // Open a second compatible marker then paste actual server clipboard through GUI.
                var second=new BlockPos(2,-59,0);player.level().setBlock(second.below(),Blocks.STONE.defaultBlockState(),3);
                var other=CityDecoration.BLOCKS.get("modern_bus_stop");player.level().setBlock(second,other.defaultBlockState(),3);other.setPlacedBy(player.level(),second,other.defaultBlockState(),player,new ItemStack(other));
                DecorationNetworking.open(player,second);
            });
            context.waitForScreen(DecorationEditorScreen.class);context.clickScreenButton("citydecoration.editor.paste");
            context.waitFor(mc->((DecorationEditorScreen)mc.gui.screen()).draft().lines().getFirst().equals("Náměstí Míru"),100);
            context.clickScreenButton("citydecoration.editor.save");context.waitForScreen(null);
            context.waitFor(mc->mc.level.getBlockEntity(new BlockPos(2,-58,0)) instanceof TransportBoardEntity b&&b.lines().getFirst().equals("Náměstí Míru"),200);
            context.getInput().resizeWindow(1280,800);
            world.getServer().runOnServer(server->world.getConnection().getServerPlayer().teleportTo(5,-59,.5));
            context.waitFor(mc->Math.abs(mc.player.getX()-5)<.1&&Math.abs(mc.player.getZ()-.5)<.1,100);
            context.getInput().lookAt(new BlockPos(2,-58,0));context.waitTicks(10);context.takeScreenshot("030-configured-stop-world");
            world.getServer().runOnServer(server->world.getConnection().getServerPlayer().teleportTo(-3,-59,.5));
            context.waitFor(mc->Math.abs(mc.player.getX()+3)<.1,100);
            context.getInput().lookAt(HEAD);context.waitTicks(10);context.takeScreenshot("030-configured-stop-reverse");
            context.getInput().lookAt(new BlockPos(-3,100,0));context.getInput().pressKey(o->o.keyUse);
            context.waitForScreen(UpdateScreen.class);context.clickScreenButton("gui.back");
            context.runOnClient(mc->{
                var c=new ClientUpdateChecker(config,"0.3.0-beta","26.3","0.20.1",()->{
                    if(net.minecraft.client.Minecraft.getInstance().isSameThread())throw new AssertionError("HTTP on render thread");
                    return UpdateHttpClient.fetch(URI.create("http://localhost:"+fixture.getAddress().getPort()+"/updates"),Duration.ofSeconds(3));
                });checker.set(c);c.joinedWorld();
            });
            context.waitFor(mc->checker.get().session().status()==UpdateCheckSession.Status.AVAILABLE,200);
            context.runOnClient(mc->{
                var c=checker.get();c.tick(mc);c.tick(mc);c.joinedWorld();c.tick(mc);
                var messages=((ChatMessagesAccessor)mc.gui.hud.getChat()).citydecoration$messages().stream().filter(m->m.content().getString().startsWith("[Dejvax City Decoration]")).toList();
                if(messages.size()!=1||requests.get()!=1)throw new AssertionError("Update notification repeated");
                var links=new ArrayList<ClickEvent>();messages.getFirst().content().visit((style,text)->{if(style.getClickEvent()!=null)links.add(style.getClickEvent());return Optional.empty();},Style.EMPTY);
                if(links.size()!=2||links.stream().anyMatch(e->!(e instanceof ClickEvent.OpenUrl)))throw new AssertionError("Missing clickable update links");
                mc.gui.setScreen(new UpdateScreen(null,c));
                mc.options.chatLinks().set(true);mc.options.chatLinksPrompt().set(true);
            });context.takeScreenshot("030-update-available");
            context.clickScreenButton("citydecoration.update.download");context.waitFor(mc->mc.gui.screen().getClass().getSimpleName().equals("ConfirmLinkScreen"),100);
            context.takeScreenshot("030-update-link-confirmation");context.clickScreenButton("gui.no");
            context.clickScreenButton("citydecoration.update.notifications.on");
            if(new UpdatePreferences(config).enabled())throw new AssertionError("Disabled preference not persisted");
            body.set(catalog("99.0.0-beta","26.4"));context.clickScreenButton("citydecoration.update.check");
            context.waitFor(mc->checker.get().session().status()==UpdateCheckSession.Status.CURRENT,200);
            context.runOnClient(mc->mc.gui.setScreen(null));
        }finally{fixture.stop(0);Files.deleteIfExists(config);Files.deleteIfExists(config.getParent());}
        try(var reopened=save.open()){
            context.waitFor(mc->mc.level.getBlockEntity(HEAD) instanceof TransportBoardEntity board&&board.lines().getFirst().equals("Náměstí Míru"),200);
            reopened.getServer().runOnServer(server->{
                var level=reopened.getConnection().getServerLevel();var cfg=CityDecoration.BLOCKS.get("czech_bus_stop").configuration(level,BASE);
                if(cfg.variant()!=1||cfg.rotation()!=1)throw new AssertionError("Reload lost appearance");
            });
        }
    }
    private static void clickPrefix(ClientGameTestContext context,String key){
        String label=context.computeOnClient(mc->((DecorationEditorScreen)mc.gui.screen()).children().stream()
            .filter(c->c instanceof Button b&&b.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tr&&tr.getKey().equals(key))
            .map(c->((Button)c).getMessage().getString()).findFirst().orElseThrow());context.clickScreenButton(label);
    }
    private static String catalog(String version,String minecraft){
        return "{\"schemaVersion\":1,\"mods\":[{\"modId\":\"dejvax_city_decoration\",\"repository\":\"dejviiikk/dejvax-city-decoration\",\"releases\":[{\"version\":\""+version+"\",\"minecraftVersions\":[\""+minecraft+"\"],\"loader\":\"fabric\",\"loaderVersions\":[\">=0.20.1\"],\"environment\":\"*\",\"downloadUrl\":\"https://github.com/dejviiikk/dejvax-city-decoration/releases/download/v"+version+"/mod.jar\",\"changelogUrl\":\"https://github.com/dejviiikk/dejvax-city-decoration/releases/tag/v"+version+"\"}]}]}";
    }
}
