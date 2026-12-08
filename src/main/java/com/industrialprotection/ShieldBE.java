package com.industrialprotection;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.*;
import org.jetbrains.annotations.NotNull;
import java.util.UUID;

public final class ShieldBE extends BlockEntity {
    final int tier;
    final Battery energy;
    private LazyOptional<IEnergyStorage> cap;
    boolean enabled=true, powered=false;
    UUID owner;
    long hits, recoveryUntil;
    int selectedRadius, radarPlayers, radarMobs, radarAttacks;
    boolean radarEnabled=true, alarmEnabled=false;
    long lastAlarm=Long.MIN_VALUE;
    long lastTick=Long.MIN_VALUE, centerTick=Long.MIN_VALUE, inputTick=Long.MIN_VALUE;
    int receivedThisTick;
    net.minecraft.world.phys.Vec3 worldCenter, previousCenter;
    long blockTick=-1; final java.util.Set<UUID> blockedSources=new java.util.HashSet<>();
    static final int[] RAD={32,64,128}, UP={10,40,160}, CAP={1000000,8000000,64000000}, IN={4000,16000,64000};
    ShieldBE(BlockPos p, BlockState s){super(IndustrialProtection.BE.get(),p,s);tier=((ShieldBlock)s.getBlock()).tier;energy=new Battery(CAP[tier],IN[tier]);cap=LazyOptional.of(()->energy);selectedRadius=RAD[tier];}
    final class Battery extends EnergyStorage {
        Battery(int c,int i){super(c,i,0);}
        @Override public int receiveEnergy(int n,boolean sim){if(!(level instanceof ServerLevel l))return 0;
            long tick=l.getGameTime(); int used=inputTick==tick?receivedThisTick:0;
            int got=super.receiveEnergy(Math.max(0,Math.min(n,IN[tier]-used)),sim);
            if(got>0&&!sim){inputTick=tick;receivedThisTick=used+got;setChanged();}return got;}
        boolean pay(int n){if(energy<n)return false;energy-=n;setChanged();return true;}
        void restore(int n){energy=Math.max(0,Math.min(capacity,n));}
    }
    int radius(){return selectedRadius;} int upkeep(){return UP[tier];}
    void updateCenter(ServerLevel l){
        long now=l.getGameTime(); if(centerTick==now)return;
        var next=ShipCoordinates.world(l,net.minecraft.world.phys.Vec3.atCenterOf(worldPosition));
        previousCenter=centerTick==now-1&&worldCenter!=null?worldCenter:next;
        worldCenter=next; centerTick=now;
    }
    boolean active(){return powered&&enabled&&!isRemoved()&&level instanceof ServerLevel l&&worldCenter!=null&&lastTick>=l.getGameTime()-1&&l.hasChunkAt(worldPosition);}
    boolean canManage(Player p){return owner==null||owner.equals(p.getUUID())||p.hasPermissions(2);}
    void toggle(Player p){if(owner==null)owner=p.getUUID(); if(!owner.equals(p.getUUID())&&!p.hasPermissions(2)){p.displayClientMessage(Component.translatable("industrialprotection.owner"),true);return;}boolean was=active();enabled=!enabled;if(!enabled){if(was&&level instanceof ServerLevel sl)Effects.stop(sl,this);powered=false;clearRadar();Shields.remove(this);}setChanged();p.displayClientMessage(Component.literal(enabled?"ON":"OFF"),true);}
    static void tick(Level l,BlockPos p,BlockState s,ShieldBE b){if(!(l instanceof ServerLevel sl))return; boolean was=b.powered;b.lastTick=l.getGameTime();b.updateCenter(sl);b.powered=b.worldCenter!=null&&b.enabled&&!l.hasNeighborSignal(p)&&l.getGameTime()>=b.recoveryUntil&&b.energy.pay(b.upkeep()); if(b.powered){Shields.add(b);if(!was) Effects.start(sl,b);
        if(b.radarEnabled&&Math.floorMod(l.getGameTime()+p.asLong(),40)==0)b.scan(sl);
    }else{b.clearRadar();Shields.remove(b);if(was&&b.worldCenter!=null)Effects.stop(sl,b);} }
    void clearRadar(){radarPlayers=radarMobs=radarAttacks=0;}
    void scan(ServerLevel l){
        if(worldCenter==null){clearRadar();return;}
        int players=0,mobs=0,attacks=0; double r=radius()+16.0;
        var c=worldCenter;
        var box=new net.minecraft.world.phys.AABB(c.x-r,c.y-r,c.z-r,c.x+r,c.y+r,c.z+r);
        for(var e:l.getEntities((net.minecraft.world.entity.Entity)null,box,a->a instanceof Player||Shields.jc(a))){
            var v=ShipCoordinates.world(l,e.position());if(v==null||v.distanceToSqr(c)>r*r)continue;
            if(e instanceof Player)players++;
            else if(Events.ammo(e))attacks++;
            else if(e instanceof net.minecraft.world.entity.LivingEntity)mobs++;
        }
        radarPlayers=players;radarMobs=mobs;radarAttacks=attacks;
        if(alarmEnabled&&(mobs>0||attacks>0)&&(lastAlarm==Long.MIN_VALUE||l.getGameTime()-lastAlarm>=200)){
            lastAlarm=l.getGameTime();l.playSound(null,c.x,c.y,c.z,net.minecraft.sounds.SoundEvents.NOTE_BLOCK_PLING.value(),net.minecraft.sounds.SoundSource.BLOCKS,1.5f,.5f);
        }
    }
    boolean absorb(int cost){if(!active())return false;if(!energy.pay(cost)){powered=false;Shields.remove(this);if(level instanceof ServerLevel sl){recoveryUntil=sl.getGameTime()+40;Effects.stop(sl,this);}return false;}hits++;setChanged();return true;}
    boolean absorbBlock(net.minecraft.world.entity.Entity source,net.minecraft.world.phys.Vec3 p){
        if(!(level instanceof ServerLevel l))return false;
        if(blockTick!=l.getGameTime()){blockTick=l.getGameTime();blockedSources.clear();}
        if(blockedSources.contains(source.getUUID()))return true;
        int cost=Shields.cost(source);if(!absorb(cost))return false;
        blockedSources.add(source.getUUID());Effects.hit(l,this,Shields.surface(this,p),cost);return true;
    }
    @Override public void setRemoved(){Shields.remove(this);super.setRemoved();}
    @Override public void onChunkUnloaded(){Shields.remove(this);super.onChunkUnloaded();}
    @Override public void invalidateCaps(){super.invalidateCaps();cap.invalidate();}
    @Override public void reviveCaps(){super.reviveCaps();cap=LazyOptional.of(()->energy);}
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> c,Direction side){return c==ForgeCapabilities.ENERGY?cap.cast():super.getCapability(c,side);}
    @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);t.putInt("Energy",energy.getEnergyStored());t.putBoolean("Enabled",enabled);t.putLong("Hits",hits);t.putInt("Radius",selectedRadius);t.putBoolean("Radar",radarEnabled);t.putBoolean("Alarm",alarmEnabled);if(owner!=null)t.putUUID("Owner",owner);}
    @Override public void load(CompoundTag t){super.load(t);energy.restore(t.getInt("Energy"));enabled=!t.contains("Enabled")||t.getBoolean("Enabled");hits=t.getLong("Hits");selectedRadius=t.contains("Radius")?PanelMath.radius(t.getInt("Radius"),RAD[tier]):RAD[tier];radarEnabled=!t.contains("Radar")||t.getBoolean("Radar");alarmEnabled=t.getBoolean("Alarm");owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;}
}
