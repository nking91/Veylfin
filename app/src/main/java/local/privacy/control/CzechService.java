// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.location.*;
import android.os.*;
import java.util.*;

public final class CzechService extends Service {
    @Override protected void attachBaseContext(android.content.Context base){
        super.attachBaseContext(Appearance.localized(base));
    }

    static final String CHANNEL="location_v5", STOP="stop";
    static boolean running;

    static int message=R.string.cz_idle;
    private static final String[] NAMES={"gps","network","fused"};
    private final Set<String> installed=new LinkedHashSet<>();
    private final Handler timer=new Handler(Looper.getMainLooper());
    private LocationManager manager;

    
    
    private Place target;
    private boolean startOn;
    private Set<String> exclusions;
    private PauseRule rule;
    private long cursor;
    
    static final String ALERT="location_fault_v5";
    static boolean usage(Context c){
        return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;
    }
    private void alert(int result){
        try{
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel(ALERT,getString(R.string.fault),NotificationManager.IMPORTANCE_HIGH));
            nm.notify(30,new Notification.Builder(this,ALERT).setSmallIcon(R.drawable.angler_mark)
                .setContentTitle(getString(R.string.fault)).setContentText(getString(result))
                .setStyle(new Notification.BigTextStyle().bigText(getString(result)))
                .setContentIntent(PendingIntent.getActivity(this,5,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE))
                .setVisibility(Notification.VISIBILITY_SECRET).setAutoCancel(true).build());
        }catch(RuntimeException ignored){}
    }
    
    private boolean skipWork,skipPrivate;
    static boolean paused;
    private int profile=ProfilePolicy.UNKNOWN;
    private long resumeAt;
    private HandlerThread observer;
    private Handler reader;
    private rikka.shizuku.Shizuku.UserServiceArgs spec;
    private IBinder focusBinder;
    private int session;
    private boolean profiles(){return skipWork||skipPrivate;}
    private boolean unlocked(){
        return getSystemService(PowerManager.class).isInteractive()&&!getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    private final Runnable timedOut=()->{if(running&&profiles())finishSession(R.string.profile_error);};
    private final ServiceConnection link=new ServiceConnection(){
        @Override public void onServiceDisconnected(ComponentName name){timedOut.run();}
        @Override public void onServiceConnected(ComponentName name,IBinder b){
            if(!running||reader==null)return;
            focusBinder=b;timer.removeCallbacks(timedOut);timer.post(poll);
        }
    };
    private final Runnable poll=new Runnable(){
        public void run(){
            if(!running||reader==null)return;
            if(!unlocked()){timer.postDelayed(this,1400);return;}
            if(!SystemBridge.authorized()){timedOut.run();return;}
            final IBinder b=focusBinder;
            final int token=session;
            timer.postDelayed(timedOut,4500);
            reader.post(()->{
                try{
                    int kind=ProfileBridge.read(b);
                    timer.post(()->{
                        if(!running||token!=session)return;
                        timer.removeCallbacks(timedOut);
                        if(unlocked()){
                            if(ProfilePolicy.pause(profile,skipWork,skipPrivate)&&!ProfilePolicy.pause(kind,skipWork,skipPrivate))
                                resumeAt=profile==ProfilePolicy.UNKNOWN?0:SystemClock.elapsedRealtime()+3000;
                            profile=kind;
                            timer.removeCallbacks(watch);watch.run();
                        }
                        if(running)timer.postDelayed(this,1050);
                    });
                }catch(Exception e){EventLog.error("GPS",e);timer.post(()->{if(token==session)timedOut.run();});}
            });
        }
    };
    private void connectProfiles(){
        if(!SystemBridge.authorized()){finishSession(R.string.profile_error);return;}
        observer=new HandlerThread("ProfileWatcher");observer.start();reader=new Handler(observer.getLooper());
        spec=new rikka.shizuku.Shizuku.UserServiceArgs(new ComponentName(this,ProfileBridge.class))
            .daemon(false).processNameSuffix("focus").debuggable(false).version(27);
        timer.postDelayed(timedOut,12000);
        rikka.shizuku.Shizuku.bindUserService(spec,link);
    }
    private void disconnectProfiles(){
        session++;
        if(reader!=null){reader.removeCallbacksAndMessages(null);observer.quitSafely();reader=null;}
        if(spec!=null)try{rikka.shizuku.Shizuku.unbindUserService(spec,link,true);}catch(Exception ignored){}
        spec=null;focusBinder=null;
    }
    private void reconcile(){
        long now=SystemClock.elapsedRealtime();
        boolean blocked=ProfilePolicy.pause(profile,skipWork,skipPrivate);
        boolean app=rule.check(now);
        boolean wait=profiles()&&now<resumeAt;
        boolean next=blocked||wait||app;
        int reason=blocked?(profile==ProfilePolicy.UNKNOWN?R.string.profile_unknown:
                profile==ProfilePolicy.PRIVATE?R.string.profile_private:R.string.profile_work):
                wait?R.string.profile_return:startOn?R.string.app_wait:R.string.gps_paused;
        if(next==paused&&(!next||message==reason))return;
        if(next){
            if(!paused){
                timer.removeCallbacks(tick);
                if(!release(this)){finishSession(R.string.cz_dirty);return;}
                installed.clear();
            }
            message=reason;paused=true;EventLog.add("GPS","paused: "+getResources().getResourceEntryName(reason));
        }else{
            paused=false;EventLog.add("GPS","resumed");install();tick.run();if(!running)return;
        }
        getSystemService(NotificationManager.class).notify(29,notice());
    }
    private final Runnable watch=new Runnable(){
        public void run(){
            if(!running)return;
            try{
                if(!exclusions.isEmpty()&&!usage(CzechService.this)){finishSession(R.string.lost_usage);return;}
                if(paused&&(!selected(CzechService.this)||!notices(CzechService.this)||!manager.isLocationEnabled())){
                    finishSession(R.string.cz_fail);return;
                }
                boolean screen=getSystemService(PowerManager.class).isInteractive()
                    && !getSystemService(KeyguardManager.class).isKeyguardLocked();
                if(screen&&!exclusions.isEmpty()){
                    long now=System.currentTimeMillis();
                    if(now<cursor-1000){finishSession(R.string.lost_usage);return;}
                    UsageEvents events=getSystemService(UsageStatsManager.class).queryEvents(cursor,now+1);
                    if(events==null){finishSession(R.string.lost_usage);return;}
                    UsageEvents.Event e=new UsageEvents.Event();

                    while(events.hasNextEvent()){
                        events.getNextEvent(e);
                        if(e.getEventType()==UsageEvents.Event.ACTIVITY_RESUMED)
                            rule.resumed(e.getPackageName(),exclusions.contains(e.getPackageName()),startOn,SystemClock.elapsedRealtime());
                        else if(startOn&&e.getEventType()==UsageEvents.Event.ACTIVITY_PAUSED)
                            rule.left(e.getPackageName());
                    }
                    cursor=now+1;
                }else if(startOn){
                    rule.left(null);cursor=System.currentTimeMillis();
                }
                reconcile();
                if(running&&!exclusions.isEmpty())timer.postDelayed(this,screen?900:2500);
            }catch(RuntimeException e){EventLog.error("GPS",e);finishSession(R.string.cz_fail);}
        }
    };
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("simulation",MODE_PRIVATE);}
    static boolean pending(Context c){return prefs(c).getInt("owned",0)!=0;}
    static boolean selected(Context c){
        try{
            return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(
                "android:mock_location",android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;
        }catch(RuntimeException e){return false;}
    }
    static boolean notices(Context c){
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        NotificationChannel ch=nm.getNotificationChannel(CHANNEL);
        return nm.areNotificationsEnabled() && (ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);
    }
    static boolean release(Context c){
        int mask=prefs(c).getInt("owned",0);
        if(mask==0)return true;
        if(!selected(c))return false;
        LocationManager m=c.getSystemService(LocationManager.class);
        for(int i=0;i<NAMES.length;i++){
            if((mask&(1<<i))==0)continue;
            try{m.removeTestProvider(NAMES[i]);mask&=~(1<<i);}
            catch(RuntimeException ignored){}
        }
        return prefs(c).edit().putInt("owned",mask).commit() && mask==0;
    }
    private Notification notice(){
        int flags=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,CzechService.class).setAction(STOP),flags);
        PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),flags);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.angler_mark)
            .setContentTitle(getString(R.string.cz_title)).setContentText(getString(paused?R.string.pause_risk:R.string.cz_notice))
            .setStyle(new Notification.BigTextStyle().bigText(paused?getString(message)+"\n"+getString(R.string.pause_risk):getString(R.string.cz_notice)))
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_SECRET)
            .addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,getString(R.string.cz_stop),stop).build())
            .build();
    }
    @Override public IBinder onBind(Intent intent){return null;}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null||STOP.equals(intent.getAction())){finishSession(R.string.cz_idle);return START_NOT_STICKY;}
        if(running)return START_NOT_STICKY;
        try{
            getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL,getString(R.string.cz_title),NotificationManager.IMPORTANCE_LOW));
            startForeground(29,notice());
            manager=getSystemService(LocationManager.class);
            if(!selected(this)||!notices(this)||!manager.isLocationEnabled()||!release(this))
                throw new IllegalStateException();
            org.json.JSONObject state=Vault.load(this);
            target=Vault.selected(state);exclusions=state.optBoolean("allApps",false)?java.util.Collections.emptySet():Vault.apps(state);
            if(!exclusions.isEmpty()&&!usage(this)){finishSession(R.string.lost_usage);return START_NOT_STICKY;}
            getSystemService(NotificationManager.class).cancel(30);
            rule=new PauseRule();cursor=System.currentTimeMillis();
            startOn=!exclusions.isEmpty()&&state.optBoolean("startOn",false);
            skipWork=state.optBoolean("skipWork",false);skipPrivate=state.optBoolean("skipPrivate",false);
            profile=ProfilePolicy.UNKNOWN;resumeAt=0;rule.paused=startOn;
            paused=startOn||profiles();
            if(!paused)install();
            EventLog.add("GPS","started, app rules "+!exclusions.isEmpty()+", profile rules "+profiles());
            running=true;message=profiles()?R.string.profile_check:startOn?R.string.app_wait:R.string.cz_wait;
            if(!paused)tick.run();
            else getSystemService(NotificationManager.class).notify(29,notice());
            if(running&&profiles())connectProfiles();
            if(running&&!exclusions.isEmpty())timer.post(watch);
        }catch(Exception ex){EventLog.error("GPS",ex);finishSession(R.string.cz_fail);}
        return START_NOT_STICKY;
    }
    private void install(){
            message=R.string.cz_wait;
            
            List<String> providers=manager.getAllProviders();
            for(int i=0;i<NAMES.length;i++){
                String p=NAMES[i];
                if(!providers.contains(p)&&!p.equals("gps"))continue;
                int mask=prefs(this).getInt("owned",0);
                if(!prefs(this).edit().putInt("owned",mask|(1<<i)).commit())throw new IllegalStateException();
                manager.addTestProvider(p,false,p.equals("gps"),false,false,false,false,false,
                    Criteria.POWER_LOW,Criteria.ACCURACY_FINE);
                manager.setTestProviderEnabled(p,true);
                installed.add(p);
            }
    }
    private final Runnable tick=new Runnable(){
        public void run(){
            if(!running)return;
            try{
                if(!selected(CzechService.this)||!notices(CzechService.this)||!manager.isLocationEnabled())
                    throw new IllegalStateException();
                long now=SystemClock.elapsedRealtimeNanos();
                
                for(String p:installed){
                    Location v=new Location(p);
                    v.setLatitude(target.lat);v.setLongitude(target.lon);
                    v.setAccuracy(5f);v.setTime(System.currentTimeMillis());v.setElapsedRealtimeNanos(now);
                    manager.setTestProviderLocation(p,v);
                }
                message=R.string.cz_ok;
                timer.postDelayed(this,getSystemService(PowerManager.class).isInteractive()?3000:10000);
            }catch(RuntimeException ex){EventLog.error("GPS",ex);finishSession(R.string.cz_fail);}
        }
    };
    private void finishSession(int result){
        timer.removeCallbacksAndMessages(null);running=false;disconnectProfiles();
        installed.clear();message=release(this)?result:R.string.cz_dirty;
        EventLog.add("GPS","stopped: "+getResources().getResourceEntryName(message));
        if(message!=R.string.cz_idle)alert(message);
        else getSystemService(NotificationManager.class).cancel(30);
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    @Override public void onDestroy(){
        if(running)finishSession(R.string.cz_idle);
        super.onDestroy();
    }
}
