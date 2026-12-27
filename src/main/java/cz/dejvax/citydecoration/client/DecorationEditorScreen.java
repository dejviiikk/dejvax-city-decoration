package cz.dejvax.citydecoration.client;

import cz.dejvax.citydecoration.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

public final class DecorationEditorScreen extends Screen {
    private final DecorationPackets.Open open;
    private DecorationConfig draft;
    private final List<EditBox> fields=new ArrayList<>();
    private String status=""; private boolean pending,locked; private int ticks;
    public DecorationEditorScreen(DecorationPackets.Open packet){super(tr("title"));open=packet;draft=packet.config();}
    static Component tr(String id,Object...args){return Component.translatable("citydecoration.editor."+id,args);}
    public net.minecraft.core.BlockPos position(){return open.pos();}
    public DecorationConfig draft(){return read();}
    private DecorationConfig read(){return fields.size()==4?new DecorationConfig(fields.stream().map(EditBox::getValue).toList(),draft.variant(),draft.rotation()):draft;}
    private Button button(Component text,int x,int y,int w,Runnable action){return addRenderableWidget(Button.builder(text,b->action.run()).bounds(x,y,w,20).build());}
    @Override protected void init(){
        fields.clear();int w=Math.min(360,width-24),x=(width-w)/2,y=30;
        if(open.board())for(int i=0;i<4;i++){
            var field=new EditBox(font,x,y+i*24,w,20,tr("line",i+1));field.setMaxLength(96);field.setValue(draft.lines().get(i));field.setHint(tr("line",i+1));
            field.setResponder(value->{try{BoardText.validate(value);}catch(IllegalArgumentException invalid){
                StringBuilder clean=new StringBuilder();value.codePoints().filter(c->!Character.isISOControl(c)&&Character.getType(c)!=Character.FORMAT&&c!=0xa7)
                    .limit(48).forEach(clean::appendCodePoint);field.setValue(clean.toString());}});
            fields.add(addRenderableWidget(field));
        }
        int controls=open.board()?128:58;
        button(tr("color",tr("variant."+draft.variant())),x,controls,w/2-2,()->{draft=read();draft=new DecorationConfig(draft.lines(),(draft.variant()+1)%4,draft.rotation());rebuildWidgets();});
        button(tr("rotation",draft.rotation()*90+"°"),x+w/2+2,controls,w/2-2,()->{draft=read();draft=new DecorationConfig(draft.lines(),draft.variant(),(draft.rotation()+1)%4);rebuildWidgets();});
        button(tr("copy"),x,controls+24,w/2-2,()->send(1));button(tr("paste"),x+w/2+2,controls+24,w/2-2,()->send(2));
        button(Component.translatable("citydecoration.update.title"),x,controls+48,w,()->{draft=read();minecraft.gui.setScreen(new UpdateScreen(this,ClientUpdateChecker.INSTANCE));});
        int footer=height-26;
        button(tr("save"),x,footer,w/2-2,()->send(0));button(tr("cancel"),x+w/2+2,footer,w/2-2,this::onClose);
        if(pending||locked)for(var child:children())if(child instanceof AbstractWidget widget && !widget.getMessage().equals(tr("cancel")))widget.active=false;
    }
    private void send(int action){
        if(pending||locked)return;
        try{draft=read();pending=true;ticks=0;status="wait";ClientPlayNetworking.send(new DecorationPackets.Edit(open.pos(),open.token(),action,draft));rebuildWidgets();}
        catch(IllegalArgumentException ex){status="invalid";}
    }
    public void accept(DecorationPackets.Result result){
        pending=false;
        if(result.status()==0){onClose();return;}
        if(result.status()==3){draft=result.config();status="";}
        else status=switch(result.status()){case 1->"conflict";case 4->"copied";case 5->"incompatible";default->"denied";};
        locked=result.status()==1||result.status()==2;rebuildWidgets();
    }
    @Override public void tick(){if(pending&&++ticks>200){pending=false;locked=true;status="timeout";rebuildWidgets();}}
    @Override public void resize(int w,int h){draft=read();super.resize(w,h);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void extractRenderState(GuiGraphicsExtractor graphics,int mouseX,int mouseY,float partial){
        graphics.fill(0,0,width,height,0xf0182730);graphics.centeredText(font,title,width/2,10,0xffffffff);
        if(!open.board())graphics.centeredText(font,tr("no_text"),width/2,34,0xffd0dce1);
        if(!status.isEmpty())graphics.centeredText(font,tr(status),width/2,height-40,0xffffd36d);
        super.extractRenderState(graphics,mouseX,mouseY,partial);
    }
}
