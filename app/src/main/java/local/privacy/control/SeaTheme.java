// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
enum SeaTheme {
    OUTLINE(0xff000000,0xff000000,0xffff515c,0xff222222,0xffff6771,0xffffffff,0xffff515c,0xff292929,0xff070707),
    COMIC(0xff172844,0xff172844,0xffff6258,0xff62cfff,0xffffd044,0xffffd044,0xffffd044,0xff27334b,0xff111320),
    OBTAINIUM(0xff101218,0xff101218,0xff355580,0xff355580,0xffb7d1ff,0xffb7d1ff,0xff98aecc,0xff1c202a,0xff141922),
    AMBER(0xff191512,0xff080709,0xffb56524,0xff915333,0xffffcf86,0xffffe8be,0xffffaf57,0xff403631,0xff211c1a),
    STEEL(0xff10151c,0xff050609,0xff536c88,0xff778997,0xffd5e0ef,0xfff0f5ff,0xffa3b6d2,0xff353d49,0xff15191f),
    CRIMSON(0xff1d0d15,0xff090507,0xffa9193e,0xff882139,0xffffb3bd,0xffffdae0,0xffff8597,0xff502733,0xff25131b),
    OCEAN(0xff0b152d,0xff060b17,0xff564ad1,0xff3198ca,0xffb7cbfa,0xffdcf6ff,0xffb4bcff,0xff445474,0xff1c213d),
    COPPER(0xff12100e,0xff080706,0xffc4845a,0xff8a5a3c,0xffd4926a,0xfff2dcc8,0xffc4845a,0xff2a2420,0xff141210);
    final int top,bottom,light,side,accent,start,end,panel,base;
    SeaTheme(int t,int b,int l,int s,int a,int hi,int lo,int p,int d){
        top=t;bottom=b;light=l;side=s;accent=a;start=hi;end=lo;panel=p;base=d;
    }
    int alpha(int c,int a){return (c&0xffffff)|(a<<24);}
    int[] colors(int kind){
        return switch(kind){
            case Glass.PRIMARY -> new int[]{start,accent,end};
            case Glass.MODAL -> new int[]{panel,base,top};
            case Glass.SECONDARY -> new int[]{alpha(light,58),alpha(accent,34),alpha(side,48)};
            case Glass.SELECTED -> new int[]{alpha(light,155),alpha(side,135),alpha(light,105)};
            default -> new int[]{alpha(panel,190),alpha(base,182),alpha(base,207)};
        };
    }
}
