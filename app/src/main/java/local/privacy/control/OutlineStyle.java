// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

import android.graphics.*;
import android.content.res.ColorStateList;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

/** Black canvas, silver folds and two-tone outlined lettering. */
final class OutlineStyle {
    static final int RED=0xffff515c;
    static final ColorStateList CONTROLS=new ColorStateList(
        new int[][]{{android.R.attr.state_checked},{}},new int[]{RED,0xffbbbbbb});
    static void title(TextView title,boolean home,float density){
        Paint pen=title.getPaint();
        pen.setStyle(home?Paint.Style.STROKE:Paint.Style.FILL);
        pen.setStrokeJoin(Paint.Join.ROUND);
        pen.setStrokeWidth(density*1.05f);
        title.setTextSize(home?34:21);
        title.setTypeface(Typeface.create(home?"sans-serif-black":"sans-serif",Typeface.NORMAL));
        if(home){
            SpannableString word=new SpannableString("Veylfin");
            word.setSpan(new ForegroundColorSpan(RED),4,word.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.setText(word);
        }
    }

    /** Each panel follows a different curve, tapering into the same waist. */
    private final Path[] edges=new Path[5];
    private final Path[] folds=new Path[5];
    private final Shader[] satin=new Shader[5];
    private final Shader silver;
    OutlineStyle(RectF b){
        float w=b.width(),h=b.height();
        Matrix frame=new Matrix();
        frame.setRectToRect(new RectF(0,0,1,1),b,Matrix.ScaleToFit.FILL);
        silver=new LinearGradient(0,b.top,0,b.bottom,
            new int[]{0x00ffffff,0x88ffffff,0x28ffffff,0x99ffffff,0x10ffffff},
            new float[]{0,.25f,.46f,.72f,1}, Shader.TileMode.CLAMP);
        for(int i=0;i<edges.length;i++){
            float t=i/4f;
            Path p=new Path();
            p.moveTo(1.05f,.04f+.29f*t);
            p.cubicTo(.99f,.18f+.15f*t,.68f+.06f*t,.31f+.07f*t,.68f,.44f);
            p.cubicTo(.68f,.56f,1.14f-.36f*t,.58f+.14f*t,1.05f-.40f*t,1.03f);
            p.transform(frame);
            edges[i]=p;
            folds[i]=new Path(p);
            folds[i].lineTo(b.right+w*.08f,b.bottom+h*.04f);
            folds[i].lineTo(b.right+w*.08f,b.top);
            folds[i].close();
            satin[i]=new LinearGradient(b.left+w*.67f,b.top,b.right,b.top+h*.04f,
                new int[]{0xff060606,0xff101010,0xff393939,0xff090909,0xff030303},
                new float[]{0,.19f,.43f+.09f*t,.81f,.99f},Shader.TileMode.CLAMP);
        }
    }
    void draw(Canvas c,Paint p,RectF b,float density){
        p.setShader(null);p.setColor(Color.BLACK);p.setStyle(Paint.Style.FILL);
        c.drawRect(b,p);
        for(int i=0;i<edges.length;i++){
            p.setShader(satin[i]);p.setStyle(Paint.Style.FILL);c.drawPath(folds[i],p);
            p.setShader(silver);p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f,.65f*density));c.drawPath(edges[i],p);
        }
        p.setShader(null);
    }
    static void surface(Canvas c,Paint p,RectF b,int kind,float density){
        boolean panel=kind==Glass.PANEL,modal=kind==Glass.MODAL;
        boolean accent=kind==Glass.PRIMARY||kind==Glass.SELECTED;
        float r=Math.min(b.height()/2,(panel||modal?19:25)*density);
        p.setStyle(Paint.Style.FILL);
        p.setColor(panel?0x59000000:modal?0xff080808:accent?0xff20070b:0xc9000000);
        c.drawRoundRect(b,r,r,p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f,(accent?1.25f:.7f)*density));
        p.setColor(accent?RED:panel?0x39ffffff:0x84ffffff);
        c.drawRoundRect(b,r,r,p);
    }
}
