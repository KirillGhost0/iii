package com.industrialprotection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

@Mod.EventBusSubscriber(modid=IndustrialProtection.ID)
public final class Events {
    static final TagKey<EntityType<?>> AMMO=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation(IndustrialProtection.ID,"magic_attacks"));
    static final TagKey<EntityType<?>> COMMON=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation(IndustrialProtection.ID,"common_curses"));
    static final TagKey<EntityType<?>> SPECIAL=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation(IndustrialProtection.ID,"special_curses"));
    static final TagKey<EntityType<?>> BOSS=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation(IndustrialProtection.ID,"rare_bosses"));
    static final ResourceKey<DamageType> CURSE=ResourceKey.create(Registries.DAMAGE_TYPE,new ResourceLocation("jujutsucraft","damage_curse"));
    static final Set<String> EFFECTS=Set.of("cursed_technique","infinity_effect","reverse_cursed_technique","domain_amplification","simple_domain","convergence","star_rage","projection_sorcery","fly_effect","high_speed","domain_expansion","mythical_beast_amber_effect","comedian");
    static boolean ammo(Entity e){return Shields.jc(e)&&e.getType().is(AMMO);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void spawn(MobSpawnEvent.PositionCheck e){if(e.getSpawnType()!=MobSpawnType.NATURAL||e.getResult()==Event.Result.DENY||!(e.getEntity().level() instanceof ServerLevel l))return;Mob m=e.getEntity();if(!Shields.jc(m))return;boolean boss=m.getType().is(BOSS), special=m.getType().is(SPECIAL), common=m.getType().is(COMMON);if(!boss&&!special&&!common)return;boolean start=l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)&&Math.pow(m.getX()-l.getSharedSpawnPos().getX(),2)+Math.pow(m.getZ()-l.getSharedSpawnPos().getZ(),2)<=90000;if(start||Shields.at(l,ShipCoordinates.world(l,m.position()))!=null||l.random.nextDouble()> (boss?.05:special?.20:.50))e.setResult(Event.Result.DENY);}
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){if(e.getLevel() instanceof ServerLevel l&&ammo(e.getEntity())&&!e.loadedFromDisk()){Entity a=e.getEntity();Vec3 p=ShipCoordinates.world(l,a.position());if(Shields.at(l,p)!=null&&Shields.intercept(l,p,p,Shields.cost(a)))e.setCanceled(true);}}
    @SubscribeEvent public static void applicable(MobEffectEvent.Applicable e){if(!Shields.suppressed(e.getEntity()))return;var r=ForgeRegistries.MOB_EFFECTS.getKey(e.getEffectInstance().getEffect());if(r!=null&&r.getNamespace().equals("jujutsucraft")&&EFFECTS.contains(r.getPath()))e.setResult(Event.Result.DENY);}
    @SubscribeEvent public static void living(LivingEvent.LivingTickEvent e){LivingEntity a=e.getEntity();if(!Shields.suppressed(a))return;for(var r:List.copyOf(a.getActiveEffects())){var id=ForgeRegistries.MOB_EFFECTS.getKey(r.getEffect());if(id!=null&&id.getNamespace().equals("jujutsucraft")&&EFFECTS.contains(id.getPath()))a.removeEffect(r.getEffect());}}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void attack(LivingAttackEvent e){if(!(e.getEntity().level() instanceof ServerLevel l))return;Entity direct=e.getSource().getDirectEntity(),owner=e.getSource().getEntity();if(!e.getSource().is(CURSE)&&(direct==null||!ammo(direct)))return;if(owner!=null&&Shields.suppressed(owner)){e.setCanceled(true);return;}Vec3 z=ShipCoordinates.world(l,e.getEntity().position());if(Shields.at(l,z)==null)return;Vec3 a=direct==null?z:ShipCoordinates.world(l,direct.position());if(Shields.intercept(l,a,z,Shields.cost(direct)))e.setCanceled(true);}
    @SubscribeEvent public static void tick(TickEvent.LevelTickEvent e){
        if(!(e.level instanceof ServerLevel l))return;
        if(e.phase==TickEvent.Phase.END){Effects.tick(l);return;}
        var fields=Shields.list(l);
        for(var b:fields){b.updateCenter(l);if(!b.active())Shields.remove(b);}
        Set<Entity> seen=new HashSet<>();
        for(var b:fields){if(!b.active())continue;
            Vec3 c=Shields.center(b), old=b.previousCenter==null?c:b.previousCenter;
            var box=new net.minecraft.world.phys.AABB(old,c).inflate(b.radius()+32);
            // Use world-space broad phase; VS may also return entities from nearby ship chunks.
            for(Entity a:l.getEntities((Entity)null,box,Events::ammo)){
                if(!seen.add(a)||a.isRemoved())continue;
                Vec3 p=ShipCoordinates.world(l,a.position()), z=ShipCoordinates.world(l,a.position().add(a.getDeltaMovement()));
                if(Shields.intercept(l,p,z,Shields.cost(a),true))a.discard();
            }
        }
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel l){Shields.ACTIVE.remove(l);Effects.WAVES.remove(l);}}
}
