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
    private boolean registered, seen, ready;
    private boolean lastWifi, lastVpn;
    private IBinder bridge;
    private rikka.shizuku.Shizuku.UserServiceArgs args;
    private final ServiceConnection link=new ServiceConnection(){
        @Override public void onServiceConnected(ComponentName n,IBinder b){bridge=b;ready=true;decide();}
        @Override public void onServiceDisconnected(ComponentName n){bridge=null;ready=false;connect();}
    };
    private final ConnectivityManager.NetworkCallback callback=new ConnectivityManager.NetworkCallback(){
        @Override public void onAvailable(Network n){decide();}
        @Override public void onLost(Network n){decide();}
        @Override public void onCapabilitiesChanged(Network n,NetworkCapabilities c){decide();}
        @Override public void onLinkPropertiesChanged(Network n,LinkProperties p){decide();}
    };
    @Override public IBinder onBind(Intent intent){return null;}
    @Override public void onCreate(){
        super.onCreate();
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
                try{cm.registerDefaultNetworkCallback(callback);registered=true;}
                catch(RuntimeException e){EventLog.error("NET",e);}
            }
            connect();
            decide();
        }catch(Exception e){EventLog.error("NET",e);}
        return START_STICKY;
    }
    @Override public void onDestroy(){
        if(registered){try{cm.unregisterNetworkCallback(callback);}catch(Exception ignored){}registered=false;}
        try{rikka.shizuku.Shizuku.unbindUserService(args,link,true);}catch(Exception ignored){}
        bridge=null;ready=false;
        super.onDestroy();
    }
    private void connect(){
        if(ready||!SystemBridge.authorized())return;
        try{rikka.shizuku.Shizuku.bindUserService(args,link);}
        catch(Exception e){EventLog.error("SHIZUKU",e);}
    }
    private void decide(){
        try{decideInner();}catch(Exception e){EventLog.error("NET",e);ready=false;bridge=null;}
    }
    private void decideInner(){
        if(!ready||bridge==null){connect();return;}
        boolean wifi=false,vpn=false,mobile=false;
        try{
            Network n=cm.getActiveNetwork();
            NetworkCapabilities caps=n==null?null:cm.getNetworkCapabilities(n);
            wifi=caps!=null&&caps.hasTransport(TRANSPORT_WIFI);
            vpn=caps!=null&&caps.hasTransport(TRANSPORT_VPN);
            mobile=caps!=null&&caps.hasTransport(TRANSPORT_CELLULAR);
        }catch(Exception e){EventLog.error("NET",e);return;}
        String action="dns";
        if(wifi&&vpn){
            boolean wifiCame=!lastWifi&&lastVpn, vpnCame=lastWifi&&!lastVpn;
            action=(!seen||vpnCame)?"wifi-off":"vpn-off";
        }
        seen=true;lastWifi=wifi;lastVpn=vpn;
        String key=selected();
        String dns=key.isEmpty()?"":(mobile&&!wifi&&!vpn?key:DnsProfile.OFF);
        try{
            if("wifi-off".equals(action)){EventLog.add("NET","vpn on → wifi off");SystemBridge.wifi(bridge,false);}
            else if("vpn-off".equals(action)){EventLog.add("NET","wifi on → vpn off");SystemBridge.dropVpn(bridge);}
            if(!dns.isEmpty()){
                String now=SystemBridge.snapshot(bridge);
                String next=local.privacy.control.DnsState.parse(now).target(dns).encode();
                if(!now.equals(next)){
                    EventLog.add("DNS","auto "+LogText.server(dns));
                    DnsJournal.choose(this,bridge,dns);
                }
            }
        }catch(Exception e){EventLog.error("NET",e);ready=false;bridge=null;connect();}
    }
    private String selected(){
        try{
            JSONObject data=Vault.load(this);
            String key=data.optString("dnsSelected","");
            if(key.isEmpty())return "";
            if(data.optBoolean("personalSelected",false)||DnsProfile.tier(key)>=0)return key;
        }catch(Exception e){EventLog.error("DNS",e);}
        return "";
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
