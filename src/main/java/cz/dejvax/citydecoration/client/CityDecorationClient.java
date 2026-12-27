package cz.dejvax.citydecoration.client;

import cz.dejvax.citydecoration.CityDecoration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import cz.dejvax.citydecoration.DecorationPackets;

public final class CityDecorationClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        BlockEntityRendererRegistry.register(CityDecoration.BOARD_ENTITY, TransportBoardRenderer::new);
        ClientUpdateChecker.initialize();
        ClientPlayNetworking.registerGlobalReceiver(DecorationPackets.Open.TYPE,(packet,context)->{
            context.client().gui.setScreen(new DecorationEditorScreen(packet));
        });
        ClientPlayNetworking.registerGlobalReceiver(DecorationPackets.Result.TYPE,(packet,context)->{
            if(context.client().gui.screen() instanceof DecorationEditorScreen screen && screen.position().equals(packet.pos())) screen.accept(packet);
        });
        UseItemCallback.EVENT.register((player,level,hand)->{
            if(level.isClientSide() && player.getItemInHand(hand).is(CityDecoration.EDITOR)){
                var client=net.minecraft.client.Minecraft.getInstance();
                if(client.hitResult==null || client.hitResult.getType()==net.minecraft.world.phys.HitResult.Type.MISS){
                    client.gui.setScreen(new UpdateScreen(null,ClientUpdateChecker.INSTANCE));return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });
    }
}
