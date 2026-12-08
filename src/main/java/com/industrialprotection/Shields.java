package com.industrialprotection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

public final class Shields {
    // Server thread only; no chunk tickets or global entity scans.
    static final Map<ServerLevel,Set<ShieldBE>> ACTIVE=new WeakHashMap<>();
    static void add(ShieldBE b){if(b.getLevel() instanceof ServerLevel l)ACTIVE.computeIfAbsent(l,k->new HashSet<>()).add(b);}
    static void remove(ShieldBE b){if(b.getLevel() instanceof ServerLevel l){var s=ACTIVE.get(l);if(s!=null){s.remove(b);if(s.isEmpty())ACTIVE.remove(l);}}}
    static List<ShieldBE> list(ServerLevel l){return new ArrayList<>(ACTIVE.getOrDefault(l,Collections.emptySet()));}
    static Vec3 center(ShieldBE b){return b.worldCenter;}
    static boolean inside(ShieldBE b,Vec3 p){return p!=null&&center(b)!=null&&p.distanceToSqr(center(b))<=b.radius()*b.radius();}
    static ShieldBE at(ServerLevel l,Vec3 p){for(var b:list(l))if(b.active()&&inside(b,p))return b;return null;}
    static String id(Entity e){ResourceLocation r=ForgeRegistries.ENTITY_TYPES.getKey(e.getType());return r==null?"":r.toString();}
    static boolean jc(Entity e){return id(e).startsWith("jujutsucraft:");}
    public static boolean suppressed(Entity e){return e!=null&&e.level() instanceof ServerLevel l&&(e instanceof Player||jc(e))&&!Events.ammo(e)&&at(l,ShipCoordinates.world(l,e.position()))!=null;}
    // First crossing of finite segment through sphere; catches a fast projectile skipping across it.
    static double entry(ShieldBE b,Vec3 a,Vec3 z,boolean moving){
        Vec3 end=center(b), start=moving&&b.previousCenter!=null?b.previousCenter:end;
        Vec3 aa=a.subtract(start), zz=z.subtract(end);
        return SphereMath.entry(aa.x,aa.y,aa.z,zz.x,zz.y,zz.z,b.radius());
    }
    static Vec3 surface(ShieldBE b,Vec3 p){Vec3 d=p.subtract(center(b));if(d.lengthSqr()<1e-9)d=new Vec3(0,1,0);return center(b).add(d.normalize().scale(b.radius()));}
    static boolean intercept(ServerLevel l,Vec3 a,Vec3 z,int cost){return intercept(l,a,z,cost,false);}
    static boolean intercept(ServerLevel l,Vec3 a,Vec3 z,int cost,boolean moving){if(a==null||z==null)return false;record Hit(ShieldBE b,double t){} List<Hit> hs=new ArrayList<>();for(var b:list(l)){if(!b.active())continue;double t=entry(b,a,z,moving);if(!Double.isNaN(t))hs.add(new Hit(b,t));}hs.sort(Comparator.comparingDouble(Hit::t));for(var h:hs)if(h.b.absorb(cost)){Vec3 point=a.lerp(z,h.t); if(moving&&h.b.previousCenter!=null)point=point.add(center(h.b).subtract(h.b.previousCenter.lerp(center(h.b),h.t)));Effects.hit(l,h.b,surface(h.b,point),cost);return true;}return false;}
    static int cost(Entity e){if(e==null)return 2500;String s=id(e);if(s.endsWith(":purple")||s.endsWith(":black_hole")||s.endsWith(":true_sphere"))return 1000000;if(s.endsWith(":meteor")||s.endsWith(":pure_love_cannon")||s.endsWith(":flame_arrow"))return 250000;double dmg=e.getPersistentData().getDouble("Damage");return dmg>=100?50000:dmg>=30?10000:dmg>=10?2500:500;}
    static boolean magicSkill(Entity e){double skill=e.getPersistentData().getDouble("skill");return skill>=100 && !(skill>=4200&&skill<4300);}
    public static boolean protectBlock(LevelAccessor world, net.minecraft.core.BlockPos pos, Entity source){
        if(!(world instanceof ServerLevel l)||source==null||(!Events.ammo(source)&&!magicSkill(source)))return false;
        if(world.isEmptyBlock(pos))return false;
        Vec3 point=ShipCoordinates.world(l,Vec3.atCenterOf(pos)); if(point==null)return false;
        for(var b:list(l))if(b.active()&&inside(b,point)&&b.absorbBlock(source,point))return true;
        return false;
    }
    public static boolean attackAt(LevelAccessor level,double x,double y,double z,Entity e){if(!(level instanceof ServerLevel l)||e==null)return false;if(suppressed(e)&&magicSkill(e))return true;Vec3 p=ShipCoordinates.world(l,new Vec3(x,y,z)), origin=ShipCoordinates.world(l,e.position());if(p==null||origin==null)return false;if(Events.ammo(e)){if(intercept(l,origin,p,cost(e))){e.discard();return true;}}else if(magicSkill(e)&&at(l,p)!=null&&!origin.equals(p)){if(intercept(l,origin,p,cost(e)))return true;}return false;}
}
