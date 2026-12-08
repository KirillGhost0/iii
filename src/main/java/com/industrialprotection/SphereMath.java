package com.industrialprotection;

/** Intersection in relative coordinates; both projectile and shield may move. */
final class SphereMath {
    static double entry(double ax,double ay,double az,double zx,double zy,double zz,double r) {
        double dx=zx-ax,dy=zy-ay,dz=zz-az;
        double c=ax*ax+ay*ay+az*az-r*r;
        if(c<=0)return 0;
        double aa=dx*dx+dy*dy+dz*dz;
        if(aa<1e-10)return Double.NaN;
        double bb=ax*dx+ay*dy+az*dz, disc=bb*bb-aa*c;
        if(disc<0)return Double.NaN;
        double t=(-bb-Math.sqrt(disc))/aa;
        return t>=0&&t<=1?t:Double.NaN;
    }
}
