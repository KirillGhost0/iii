package com.industrialprotection.client;
import com.industrialprotection.ShieldMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ShieldScreen extends AbstractContainerScreen<ShieldMenu> {
    private final Button[] buttons=new Button[6];
    public ShieldScreen(ShieldMenu m,Inventory inv,Component title){super(m,inv,title);imageWidth=244;imageHeight=200;}
    private Component t(String key,Object... args){return Component.translatable("industrialprotection.gui."+key,args);}
    private void button(int id,int x,int y,int w,String key){buttons[id]=addRenderableWidget(Button.builder(t(key),b->{if(minecraft!=null&&minecraft.gameMode!=null){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);if(id==5&&minecraft.player!=null)minecraft.player.closeContainer();}}).bounds(leftPos+x,topPos+y,w,20).build());}
    @Override protected void init(){super.init();button(0,10,75,108,"toggle");button(1,124,75,52,"minus");button(2,182,75,52,"plus");button(3,10,101,108,"radar");button(4,124,101,110,"alarm");button(5,10,164,224,"preview");}
    @Override protected void containerTick(){super.containerTick();boolean owner=menu.value(14)==1;for(Button b:buttons)if(b!=null)b.active=owner;buttons[1].active=owner&&menu.value(4)>8;buttons[2].active=owner&&menu.value(4)<menu.value(5);buttons[0].setMessage(t(menu.value(8)==1?"disable":"enable"));buttons[3].setMessage(t(menu.value(9)==1?"radar_on":"radar_off"));buttons[4].setMessage(t(menu.value(10)==1?"alarm_on":"alarm_off"));}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xff121b24);g.renderOutline(x,y,imageWidth,imageHeight,0xff637c8e);g.fill(x+1,y+1,x+imageWidth-1,y+21,0xff263c4b);
        g.fill(x+10,y+44,x+234,y+55,0xff081016);g.renderOutline(x+10,y+44,224,11,0xff637c8e);int cap=menu.capacity();int bar=cap<=0?0:(int)Math.max(0,Math.min(222,222.0*menu.charge()/cap));g.fill(x+11,y+45,x+11+bar,y+54,0xff36b9df);
        g.fill(x+10,y+126,x+234,y+159,0xff1d2c37);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,10,7,0xffe6f4fa,false);
        g.drawString(font,t(menu.value(7)==1?"active":"inactive"),10,25,menu.value(7)==1?0xff80e4aa:0xffff947d,false);
        g.drawString(font,t("energy",menu.charge(),menu.capacity()),10,35,0xffc7dce5,false);
        g.drawString(font,t("radius",menu.value(4),menu.value(6)),10,61,0xffc7dce5,false);
        g.drawString(font,t("counts",menu.value(11),menu.value(12)),15,130,0xffc7dce5,false);
        g.drawString(font,t("attacks",menu.value(13),menu.value(15)),15,142,0xffc7dce5,false);
        if(menu.value(14)==0)g.drawString(font,t("readonly"),10,188,0xffffbd74,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);super.render(g,mx,my,partial);renderTooltip(g,mx,my);}
}
