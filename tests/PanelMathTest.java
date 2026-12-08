package com.industrialprotection;
public final class PanelMathTest {
    public static void main(String[] args){
        int n=0;
        for(int x:new int[]{0,32767,32768,65535,65536,1000000,8000000,64000000,Integer.MAX_VALUE}){
            int a=(short)PanelMath.low(x),b=(short)PanelMath.high(x);
            if(PanelMath.join(a,b)!=x)throw new AssertionError("FE sync: "+x);n++;
        }
        for(int max:new int[]{32,64,128}){
            if(PanelMath.radius(-8,max)!=8||PanelMath.radius(max+8,max)!=max||PanelMath.radius(16,max)!=16)throw new AssertionError("radius: "+max);n+=3;
        }
        System.out.println("PanelMathTest: "+n+" passed");
    }
}
