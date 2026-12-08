package com.industrialprotection;
public class SphereMathTest {
 static void eq(double a,double b){if(Math.abs(a-b)>1e-9||Double.isNaN(a))throw new AssertionError(a+" != "+b);}
 static void miss(double a){if(!Double.isNaN(a))throw new AssertionError(a);}
 public static void main(String[] args){
  eq(SphereMath.entry(-10,0,0,10,0,0,2),.4);
  eq(SphereMath.entry(0,0,0,10,0,0,2),0);
  eq(SphereMath.entry(-5,2,0,5,2,0,2),.5);
  miss(SphereMath.entry(-5,3,0,5,3,0,2));
  miss(SphereMath.entry(5,0,0,6,0,0,2));
  miss(SphereMath.entry(5,0,0,5,0,0,2));
  // Stationary projectile swept by moving shield: relative start 10, end -10.
  eq(SphereMath.entry(10,0,0,-10,0,0,2),.4);
  // Projectile and shield moving together, never entering.
  miss(SphereMath.entry(10,0,0,10,0,0,2));
  System.out.println("8 geometry checks passed");
 }
}
