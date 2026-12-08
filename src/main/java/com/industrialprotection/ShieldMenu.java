package com.industrialprotection;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** No client-side authority. Vanilla container button packets carry only a whitelisted action. */
public final class ShieldMenu extends AbstractContainerMenu {
    private final ShieldBE shield;
    private final Player viewer;
    private final int[] cache=new int[16];
    public ShieldMenu(int id,Inventory inv){this(id,inv,null);}
    ShieldMenu(int id,Inventory inv,ShieldBE shield){
        super(IndustrialProtection.SHIELD_MENU.get(),id);this.shield=shield;viewer=inv.player;
        for(int i=0;i<cache.length;i++){final int index=i;addDataSlot(new DataSlot(){
            @Override public int get(){return shield==null?cache[index]:read(index);}
            @Override public void set(int v){cache[index]=v&0xffff;}
        });}
    }
    private int read(int i){return switch(i){
        case 0->PanelMath.low(shield.energy.getEnergyStored());
        case 1->PanelMath.high(shield.energy.getEnergyStored());
        case 2->PanelMath.low(shield.energy.getMaxEnergyStored());
        case 3->PanelMath.high(shield.energy.getMaxEnergyStored());
        case 4->shield.radius();case 5->ShieldBE.RAD[shield.tier];case 6->shield.upkeep();
        case 7->shield.active()?1:0;case 8->shield.enabled?1:0;
        case 9->shield.radarEnabled?1:0;case 10->shield.alarmEnabled?1:0;
        case 11->Math.min(32767,shield.radarPlayers);case 12->Math.min(32767,shield.radarMobs);case 13->Math.min(32767,shield.radarAttacks);
        case 14->shield.canManage(viewer)?1:0;case 15->(int)Math.min(65535,Math.max(0,shield.hits));default->0;
    };}
    public int value(int i){return cache[i];}
    public int charge(){return PanelMath.join(cache[0],cache[1]);}
    public int capacity(){return PanelMath.join(cache[2],cache[3]);}
    @Override public boolean stillValid(Player p){
        if(shield==null)return true;
        if(!(shield.getLevel() instanceof ServerLevel l)||p.level()!=l||shield.isRemoved()||!l.hasChunkAt(shield.getBlockPos())||l.getBlockEntity(shield.getBlockPos())!=shield)return false;
        Vec3 a=ShipCoordinates.world(l,p.position()),b=ShipCoordinates.world(l,Vec3.atCenterOf(shield.getBlockPos()));
        return a!=null&&b!=null&&a.distanceToSqr(b)<=64;
    }
    @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
    @Override public boolean clickMenuButton(Player p,int id){
        if(shield==null||!stillValid(p)||!shield.canManage(p))return false;
        switch(id){
            case 0->shield.toggle(p);
            case 1->shield.selectedRadius=PanelMath.radius(shield.radius()-8,ShieldBE.RAD[shield.tier]);
            case 2->shield.selectedRadius=PanelMath.radius(shield.radius()+8,ShieldBE.RAD[shield.tier]);
            case 3->{shield.radarEnabled=!shield.radarEnabled;if(!shield.radarEnabled)shield.clearRadar();}
            case 4->shield.alarmEnabled=!shield.alarmEnabled;
            case 5->{if(p instanceof ServerPlayer sp&&shield.getLevel() instanceof ServerLevel l)Effects.preview(l,shield,sp);}
            default->{return false;}
        }
        shield.setChanged();broadcastChanges();return true;
    }
}
