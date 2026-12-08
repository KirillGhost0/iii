package com.industrialprotection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class Effects {
    static final DustParticleOptions BLUE=new DustParticleOptions(new Vector3f(0.10f,0.65f,1f),1.25f), WHITE=new DustParticleOptions(new Vector3f(0.65f,0.95f,1f),1.5f), RED=new DustParticleOptions(new Vector3f(1f,0.18f,0.08f),1.2f);
    static void dot(ServerLevel l,DustParticleOptions c,Vec3 p){l.sendParticles(c,p.x,p.y,p.z,1,0,0,0,0);}
    static void start(ServerLevel l,ShieldBE b){pulse(l,b,BLUE);l.playSound(null,Shields.center(b).x,Shields.center(b).y,Shields.center(b).z,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,1f,1.3f);}
    static void stop(ServerLevel l,ShieldBE b){pulse(l,b,RED);l.playSound(null,Shields.center(b).x,Shields.center(b).y,Shields.center(b).z,SoundEvents.BEACON_DEACTIVATE,SoundSource.BLOCKS,1f,.7f);}
    static void pulse(ServerLevel l,ShieldBE b,DustParticleOptions c){Vec3 o=Shields.center(b);for(int i=0;i<48;i++){double y=1-2*(i+.5)/48, r=Math.sqrt(1-y*y), a=i*2.399963;dot(l,c,o.add(new Vec3(r*Math.cos(a),y,r*Math.sin(a)).scale(b.radius())));}}
    static final java.util.Map<net.minecraft.server.level.ServerPlayer,Long> PREVIEW=new java.util.WeakHashMap<>();
    static void preview(ServerLevel l,ShieldBE b,net.minecraft.server.level.ServerPlayer player){
        long now=l.getGameTime();Long old=PREVIEW.get(player);if(old!=null&&now>=old&&now-old<40)return;
        Vec3 c=ShipCoordinates.world(l,Vec3.atCenterOf(b.getBlockPos()));if(c==null)return;PREVIEW.put(player,now);
        for(int axis=0;axis<3;axis++)for(int i=0;i<48;i++){
            double a=2*Math.PI*i/48, x=b.radius()*Math.cos(a),y=b.radius()*Math.sin(a);
            Vec3 p=c.add(axis==0?new Vec3(x,y,0):axis==1?new Vec3(x,0,y):new Vec3(0,x,y));
            l.sendParticles(player,BLUE,true,p.x,p.y,p.z,1,0,0,0,0);
        }
    }
    record Wave(ShieldBE b,Vec3 p,Vec3 u,Vec3 v,double scale,int ring,long due){}
    static final java.util.Map<ServerLevel,java.util.List<Wave>> WAVES=new java.util.WeakHashMap<>();
    static void tick(ServerLevel l){var q=WAVES.get(l);if(q==null)return;var it=q.iterator();while(it.hasNext()){var w=it.next();if(w.due()>l.getGameTime())continue;it.remove();if(!w.b().active())continue;double r=w.scale()*w.ring();for(int i=0;i<18;i++){double a=i*Math.PI/9;dot(l,w.ring()==1?WHITE:BLUE,Shields.surface(w.b(),Shields.center(w.b()).add(w.p()).add(w.u().scale(r*Math.cos(a))).add(w.v().scale(r*Math.sin(a)))));}}if(q.isEmpty())WAVES.remove(l);}
    static void hit(ServerLevel l,ShieldBE b,Vec3 p,int cost){Vec3 n=p.subtract(Shields.center(b)).normalize(), u=n.cross(Math.abs(n.y)>.9?new Vec3(1,0,0):new Vec3(0,1,0)).normalize(),v=n.cross(u);double scale=cost>=250000?4:cost>=10000?2:1;var q=WAVES.computeIfAbsent(l,k->new java.util.ArrayList<>());if(q.size()>=60)return;for(int ring=1;ring<=3;ring++)q.add(new Wave(b,p.subtract(Shields.center(b)),u,v,scale,ring,l.getGameTime()+(ring-1)*3));for(int k=0;k<6;k++){double a=k*Math.PI/3, a2=(k+1)*Math.PI/3;Vec3 from=p.add(u.scale(scale*Math.cos(a))).add(v.scale(scale*Math.sin(a))),to=p.add(u.scale(scale*Math.cos(a2))).add(v.scale(scale*Math.sin(a2)));for(int j=0;j<4;j++)dot(l,WHITE,Shields.surface(b,from.lerp(to,j/4.0)));}l.sendParticles(ParticleTypes.ELECTRIC_SPARK,p.x,p.y,p.z,12,.3,.3,.3,.2);l.playSound(null,p.x,p.y,p.z,SoundEvents.AMETHYST_BLOCK_HIT,SoundSource.BLOCKS,1.5f,cost>=10000?.6f:1.2f);}
}
