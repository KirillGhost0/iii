package com.industrialprotection;
/** Independent helpers for 16-bit vanilla menu synchronization and bounded radius control. */
final class PanelMath {
    static int low(int v){return v&65535;}
    static int high(int v){return (v>>>16)&65535;}
    static int join(int lo,int hi){return (lo&65535)|((hi&65535)<<16);}
    static int radius(int requested,int max){return Math.max(8,Math.min(max,requested));}
}
