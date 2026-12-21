// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.graphics.*;
import android.graphics.drawable.Drawable;

// Static lighting, rendered directly in the app. No screen sampling or bitmap capture.
final class Glass extends Drawable {
    static final int SKY=0,PANEL=1,MODAL=2,PRIMARY=3,SECONDARY=4,SELECTED=5;
    final int kind;
    final float scale;
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF rect=new RectF();
    private OutlineStyle outline;
    private Shader fill,rim,sheen,glow;
    private float radius;
    final SeaTheme theme;
    Glass(int style,float density,SeaTheme theme){this.theme=theme;kind=style;scale=density;}
    @Override protected void onBoundsChange(Rect b){
        rect.set(b);
        float w=rect.width(),h=rect.height(),x=rect.left,y=rect.top;
        if(w<=0||h<=0)return;
        if(theme==SeaTheme.OUTLINE){
            if(kind==SKY)outline=new OutlineStyle(rect);
            else rect.inset(scale,scale);
            return;
        }
        if(theme==SeaTheme.COMIC){
            if(kind==SKY && fill==null){
                int tile=Math.max(8,Math.round(10*scale));
                Bitmap dots=Bitmap.createBitmap(tile,tile,Bitmap.Config.ARGB_8888);
                dots.eraseColor(theme.top);
                Canvas stamp=new Canvas(dots);
                paint.setColor(0xff284063);
                for(float k:new float[]{.25f,.75f})stamp.drawCircle(tile*k,tile*k,tile*.105f,paint);
                fill=new BitmapShader(dots,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
            }
            return;
        }
        Shader.TileMode clamp=Shader.TileMode.CLAMP;
        if(kind==SKY){
            fill=new LinearGradient(x,y,x+w*.4f,y+h,new int[]{theme.top,theme==SeaTheme.OCEAN?0xff081023:theme.bottom,theme.bottom},null,clamp);
            sheen=new RadialGradient(x+w*.92f,y+h*.09f,w*.9f,theme.alpha(theme.light,136),theme.alpha(theme.light,0),clamp);
            glow=new RadialGradient(x+w*.03f,y+h*.55f,w*.8f,theme.alpha(theme.side,102),theme.alpha(theme.side,0),clamp);
            rim=new RadialGradient(x+w*.94f,y+h*.93f,w*.7f,theme.alpha(theme.light,85),theme.alpha(theme.light,0),clamp);
            return;
        }
        float edge=Math.max(1f,scale*.78f);
        rect.inset(edge,edge);radius=Math.min(h*.49f,scale*(kind==PANEL||kind==MODAL?29:24));
        int[] colors=switch(kind){
            case PRIMARY -> new int[]{0xffdcf6ff,0xffa4d5ff,0xffb4bcff};
            case MODAL -> new int[]{0xfc25354e,0xfa18243d,0xfc12182e};
            case SECONDARY -> new int[]{0x39499be0,0x1d95beff,0x295a89de};
            case SELECTED -> new int[]{0x99538fcb,0x885577be,0x884251a0};
            default -> new int[]{0xb9445474,0xa8223148,0xc41c213d};
        };
        if(theme!=SeaTheme.OCEAN)colors=theme.colors(kind);
        fill=new LinearGradient(x,y,x+w*.5f,y+h,colors,null,clamp);
        rim=new LinearGradient(x,y,x+w,y+h,new int[]{0xa6ffffff,theme.alpha(theme.start,41),0x0fffffff,theme.alpha(theme.accent,86)},new float[]{0,.25f,.66f,1},clamp);
        sheen=new LinearGradient(x,y,x,y+Math.min(h*.48f,78*scale),kind==PRIMARY?0x50ffffff:0x19ffffff,0x00ffffff,clamp);
    }
    private void layer(Canvas c,Shader shader){
        paint.setShader(shader);c.drawRoundRect(rect,radius,radius,paint);
    }
    private void comic(Canvas c){
        paint.setStyle(Paint.Style.FILL);
        if(kind==SKY){
            paint.setShader(fill);
            c.drawRect(rect,paint);
            return;
        }
        float d=scale;
        boolean card=kind==PANEL||kind==MODAL;
        float r=Math.min(rect.height()*.22f,d*(card?11:7));
        int face=switch(kind){
            case PRIMARY -> theme.accent;
            case SECONDARY -> 0xff334568;
            case SELECTED -> 0xff285583;
            case MODAL -> 0xff202c42;
            default -> theme.panel;
        };
        float x=rect.left+1.6f*d,y=rect.top+1.6f*d;
        float right=rect.right-4.4f*d,bottom=rect.bottom-4.4f*d;
        paint.setColor(theme.base);
        c.drawRoundRect(x+2*d,y+3*d,right+4*d,bottom+4*d,r,r,paint);
        paint.setColor(face);
        c.drawRoundRect(x,y,right,bottom,r,r,paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(d*(card?2.5f:2));
        paint.setColor(kind==SELECTED?theme.accent:theme.base);
        c.drawRoundRect(x,y,right,bottom,r,r,paint);
        if(card && right-x>98*d){
            // Short printed registration marks along the frame, clear of the content.
            paint.setStrokeWidth(3*d);
            paint.setColor(theme.light);
            c.drawLine(x+15*d,y,x+46*d,y,paint);
            paint.setColor(theme.accent);
            c.drawLine(x+49*d,y,x+64*d,y,paint);
            paint.setColor(theme.side);
            c.drawLine(x+67*d,y,x+76*d,y,paint);
        }
        if(kind==PRIMARY && right-x>180*d){
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xffdb8d26);
            for(int i=0;i<4;i++)for(int j=0;j<4-i;j++){
                float cy=(y+bottom)/2+(j-(3-i)*.5f)*5*d;
                c.drawCircle(x+(8+i*5)*d,cy,d*(1.55f-i*.25f),paint);
                c.drawCircle(right-(8+i*5)*d,cy,d*(1.55f-i*.25f),paint);
            }
        }
    }
    @Override public void draw(Canvas c){
        if(theme==SeaTheme.OUTLINE){
            if(rect.isEmpty())return;
            if(kind==SKY)outline.draw(c,paint,rect,scale);
            else OutlineStyle.surface(c,paint,rect,kind,scale);
            return;
        }
        if(theme==SeaTheme.COMIC){if(!rect.isEmpty())comic(c);return;}
        if(rect.isEmpty()||fill==null)return;
        if(theme==SeaTheme.OBTAINIUM){
            paint.setShader(null);paint.setStyle(Paint.Style.FILL);
            paint.setColor(switch(kind){
                case SKY -> theme.top;
                case PRIMARY -> 0xff294e82;
                case SECONDARY -> 0xff242e41;
                case SELECTED -> 0xff273f61;
                case MODAL -> 0xff202530;
                default -> theme.panel;
            });
            float r=kind==SKY?0:scale*(kind==PANEL||kind==MODAL?20:14);
            c.drawRoundRect(rect,r,r,paint);return;
        }
        paint.setStyle(Paint.Style.FILL);layer(c,fill);layer(c,sheen);
        if(kind==SKY)layer(c,glow);
        else{paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,scale*.78f));}
        layer(c,rim);
    }
    @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
