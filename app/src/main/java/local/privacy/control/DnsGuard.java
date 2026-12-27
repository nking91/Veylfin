// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.*;
import android.os.*;
import org.json.JSONObject;
import static android.net.NetworkCapabilities.*;
import static local.privacy.control.UiLanguage.tr;

/** Wi-Fi and VPN never run together. Private DNS only on mobile. Shizuku stays connected. */
public final class DnsGuard extends Service {
    private ConnectivityManager cm;
    private volatile boolean registered;
    private boolean binding;
    private long bindStarted;
    private volatile boolean closed;
    private final NetworkPolicy policy=new NetworkPolicy();
    private final HandlerThread thread=new HandlerThread("dns-guard");
    private Handler worker;
    private IBinder bridge;
    private rikka.shizuku.Shizuku.UserServiceArgs args;
    private final ServiceConnection link=new ServiceConnection(){
        @Override public void onServiceConnected(ComponentName n,IBinder b){
            worker.post(()->{binding=false;bridge=b;changed();});
        }
        @Override public void onServiceDisconnected(ComponentName n){
            worker.post(()->{binding=false;bridge=null;changed();});
        }
    };
    private final ConnectivityManager.NetworkCallback callback=new ConnectivityManager.NetworkCallback(){
        @Override public void onAvailable(Network n){changed();}
        @Override public void onLost(Network n){changed();}
        @Override public void onCapabilitiesChanged(Network n,NetworkCapabilities c){changed();}
        @Override public void onLinkPropertiesChanged(Network n,LinkProperties p){changed();}
    };
    private final Runnable check=this::decide;
    private void changed(){
        if(closed)return;
        worker.removeCallbacks(check);
        // Read a fresh default network after the callback returns, then check convergence.
        worker.post(check);
        worker.postDelayed(check,1200);
        worker.postDelayed(check,4500);
    }
    @Override public IBinder onBind(Intent intent){return null;}
    @Override public void onCreate(){
        super.onCreate();
        thread.start();worker=new Handler(thread.getLooper());
        args=new rikka.shizuku.Shizuku.UserServiceArgs(new ComponentName(this,SystemBridge.class))
            .daemon(true).processNameSuffix("guard").debuggable(false).version(SystemBridge.VERSION);
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        try{
            Notification n=notice();
            if(Build.VERSION.SDK_INT>=34)
                startForeground(41,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else startForeground(41,n);
        }catch(Exception e){
            EventLog.error("NET",e);
            stopSelf();
            return START_NOT_STICKY;
        }
        try{
            cm=getSystemService(ConnectivityManager.class);
            if(!registered){
                try{cm.registerDefaultNetworkCallback(callback,worker);registered=true;}
                catch(RuntimeException e){EventLog.error("NET",e);}
            }
            worker.post(this::changed);
        }catch(Exception e){EventLog.error("NET",e);}
        return START_STICKY;
    }
    @Override public void onDestroy(){
        closed=true;worker.removeCallbacksAndMessages(null);thread.quitSafely();
        if(registered){try{cm.unregisterNetworkCallback(callback);}catch(Exception ignored){}registered=false;}
        try{rikka.shizuku.Shizuku.unbindUserService(args,link,true);}catch(Exception ignored){}

        super.onDestroy();
    }
    private final Runnable retry=this::decide;
    private void decide(){
        if(closed)return;
        try{
            if(bridge==null||!bridge.isBinderAlive()){
                if((!binding||SystemClock.elapsedRealtime()-bindStarted>=15000)&&SystemBridge.authorized()){
                    bindStarted=SystemClock.elapsedRealtime();
                    rikka.shizuku.Shizuku.bindUserService(args,link);
                    binding=true;
                }
                worker.removeCallbacks(retry);
                worker.postDelayed(retry,15000);
                return;
            }
            worker.removeCallbacks(retry);
            if(!registered)worker.postDelayed(retry,15000);
            synchronized(DnsJournal.class){
                if(closed)return;
                JSONObject data=Vault.load(this);
                String key=data.optString("dnsSelected","");
                if(!DnsProfile.validServer(key) ||
                    (!data.optBoolean("personalSelected",false)&&DnsProfile.tier(key)<0)){
                    EventLog.add("DNS","no selection, stopping guard");
                    stopSelf();
                    return;
                }
                Network n=cm.getActiveNetwork();
                NetworkCapabilities caps=n==null?null:cm.getNetworkCapabilities(n);
                if(caps==null)return;
                boolean wifi=caps.hasTransport(TRANSPORT_WIFI);
                boolean vpn=caps.hasTransport(TRANSPORT_VPN);
                boolean mobile=caps.hasTransport(TRANSPORT_CELLULAR);
                String target=NetworkPolicy.target(key,mobile,wifi,vpn);
                String now=SystemBridge.snapshot(bridge);
                String next=DnsState.parse(now).target(target).encode();
                if(closed||!n.equals(cm.getActiveNetwork()))return;
                if(!now.equals(next)){
                    EventLog.add("DNS","auto "+LogText.server(target));
                    DnsJournal.choose(this,bridge,target);
                    if(!next.equals(SystemBridge.snapshot(bridge)))
                        throw new LogText.Fault("DNS verification failed");
                    EventLog.add("DNS","verified setting "+LogText.server(target));
                }
                // A failed VPN command must not prevent the DNS change.
                if(closed||!n.equals(cm.getActiveNetwork()))return;
                switch(policy.transition(wifi,vpn)){
                    case WIFI_OFF -> {
                        EventLog.add("NET","vpn on → wifi off");
                        SystemBridge.wifi(bridge,false);
                    }
                    case VPN_OFF -> {
                        EventLog.add("NET","wifi on → vpn off");
                        SystemBridge.dropVpn(bridge);
                    }
                    default -> {}
                }
            }
        }catch(Exception e){
            EventLog.error("NET",e);
            if(e instanceof DeadObjectException||e instanceof SecurityException){
                bridge=null;binding=false;
            }
            worker.removeCallbacks(retry);
            if(!closed)worker.postDelayed(retry,15000);
        }
    }
    private Notification notice(){
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("dns_guard",tr("Сеть","Network"),NotificationManager.IMPORTANCE_MIN));
        return new Notification.Builder(this,"dns_guard").setSmallIcon(R.drawable.angler_mark)
            .setContentTitle(tr("Сеть","Network"))
            .setContentText(tr("Wi-Fi и VPN не вместе. DNS только на мобильной.","Wi-Fi and VPN never together. DNS on mobile only."))
            .setOngoing(true).setVisibility(Notification.VISIBILITY_SECRET).build();
    }
}
