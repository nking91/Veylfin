// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.io.*;
import java.util.*;
final class Atlas extends View{
    interface Pick{void choose(Place p);}
    final Pick pick;
    final float density=getResources().getDisplayMetrics().density;
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    final ArrayList<Path> land=new ArrayList<>();
    final ArrayList<RectF> bounds=new ArrayList<>();
    final ArrayList<Place> cities=new ArrayList<>();
    final ArrayList<String> keys=new ArrayList<>();
    final ArrayList<Integer> ranks=new ArrayList<>();
    double x,y,span=18;
    Place marker;
    float prevX,prevY,originX,originY;
    boolean drag;
    final ScaleGestureDetector pinch;
    Atlas(Context c,Place start,Pick pick)throws IOException{
        super(c);this.pick=pick;focus(start);
        boolean ru=Locale.getDefault().getLanguage().equals("ru");
        try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getAssets().open("cities.tsv"),"UTF-8"))){
            String line;
            while((line=r.readLine())!=null){
                String[] a=line.split("\t");
                cities.add(new Place(Double.parseDouble(a[1]),Double.parseDouble(a[2]),a[ru?3:4]));
                ranks.add(Integer.parseInt(a[0]));keys.add((a[3]+" "+a[4]).toLowerCase(Locale.ROOT));
            }
        }
        try(DataInputStream d=new DataInputStream(new BufferedInputStream(c.getAssets().open("atlas.bin")))){
            for(int n;(n=d.readInt())>0;){
                Path path=new Path();path.moveTo(d.readFloat(),-d.readFloat());
                for(int i=1;i<n;i++)path.lineTo(d.readFloat(),-d.readFloat());
                path.close();RectF box=new RectF();path.computeBounds(box,true);land.add(path);bounds.add(box);
            }
        }
        pinch=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
            public boolean onScale(ScaleGestureDetector det){zoom(det.getScaleFactor());return true;}
        });
    }
    void focus(Place p){marker=p;x=p.lon;y=-p.lat;invalidate();}
    void zoom(double amount){span=Math.max(0.25,Math.min(360,span/amount));invalidate();}
    float sx(){return (float)(getWidth()/span);}
    float sy(){return sx()/(float)Math.max(.28,Math.cos(Math.toRadians(y)));}
    @Override public boolean onTouchEvent(MotionEvent e){
        pinch.onTouchEvent(e);
        float px=e.getX(),py=e.getY();
        switch(e.getActionMasked()){
          case MotionEvent.ACTION_DOWN:
            getParent().requestDisallowInterceptTouchEvent(true);
            originX=prevX=px;originY=prevY=py;drag=false;break;
          case MotionEvent.ACTION_POINTER_DOWN:drag=true;break;
          case MotionEvent.ACTION_MOVE:
            if(Math.hypot(px-originX,py-originY)>6*density)drag=true;
            if(drag&&e.getPointerCount()==1){
                x=Math.max(-180,Math.min(180,x-(px-prevX)/sx()));
                y=Math.max(-90,Math.min(90,y-(py-prevY)/sy()));invalidate();
            }
            prevX=px;prevY=py;break;
          case MotionEvent.ACTION_UP:
            if(!drag){
                double lon=x+(px-getWidth()/2f)/sx(), lat=-y-(py-getHeight()/2f)/sy();
                if(Math.abs(lon)<=180&&Math.abs(lat)<=90){
                    marker=new Place(lat,lon,"");pick.choose(marker);invalidate();performClick();
                }
            }
            getParent().requestDisallowInterceptTouchEvent(false);break;
          case MotionEvent.ACTION_CANCEL:getParent().requestDisallowInterceptTouchEvent(false);break;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);return true;}
    @Override protected void onDraw(Canvas c){
        float w=getWidth(),h=getHeight(),a=sx(),b=sy(),dx=w/2-(float)x*a,dy=h/2-(float)y*b;
        c.drawColor(0xff10263b);
        RectF frame=new RectF(-dx/a,-dy/b,(w-dx)/a,(h-dy)/b);
        c.save();c.translate(dx,dy);c.scale(a,b);
        for(int i=0;i<land.size();i++)if(RectF.intersects(frame,bounds.get(i))){
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xff23483f);c.drawPath(land.get(i),paint);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.8f*density/b);paint.setColor(0xff689887);c.drawPath(land.get(i),paint);
        }
        c.restore();paint.setStyle(Paint.Style.FILL);
        ArrayList<RectF> used=new ArrayList<>();
        for(int i=0;i<cities.size();i++){
            int rank=ranks.get(i);
            if(span>80&&Math.abs(rank)>2||span>30&&Math.abs(rank)>5)continue;
            Place p=cities.get(i);float u=dx+(float)p.lon*a,v=dy-(float)p.lat*b;
            if(u<0||u>w||v<0||v>h)continue;
            paint.setTextSize((rank<0?13:11)*density);
            float left=u-paint.measureText(p.name)/2;
            RectF box=new RectF(left-3*density,v-22*density,u*2-left+3*density,v+4*density);
            boolean busy=false;for(RectF r:used)if(RectF.intersects(box,r)){busy=true;break;}
            if(busy)continue;used.add(box);
            paint.setColor(rank<0?0xff94d6c3:0xfff0f7ff);
            if(rank>=0)c.drawCircle(u,v,2*density,paint);
            c.drawText(p.name,left,v-6*density,paint);
        }
        float u=dx+(float)marker.lon*a,v=dy-(float)marker.lat*b;
        paint.setColor(0x55ffb597);c.drawCircle(u,v,16*density,paint);
        paint.setColor(0xffffffff);c.drawCircle(u,v,8*density,paint);
        paint.setColor(0xffec6949);c.drawCircle(u,v,6*density,paint);
    }
}
