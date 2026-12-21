// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import static local.privacy.control.UiLanguage.tr;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import static android.net.NetworkCapabilities.*;
import rikka.shizuku.Shizuku;

public final class NetworkService extends Service {
    @Override protected void attachBaseContext(android.content.Context base){
        super.attachBaseContext(Appearance.localized(base));
    }

    static final String TS="com.tailscale.ipn", CHANNEL="network_quiet_v2", ERRORS="network_errors_v2";
    static final String RELOAD="local.privacy.control.DNS_CHANGED";
    static volatile boolean dnsEnabled,unfamiliar;
    static volatile String currentWifi="",wifiExplanation="";
    private NetPlan plan;
    private Network lastVpn;
    private boolean expectVpn;
    private long nextAutoStart;
    private final Runnable retryStart=()->{if(!this.closed){this.transitions.retryStart();evaluate();}};
    private boolean retryPending;
    private final Runnable retryWifi=()->{evaluate();};
    static volatile boolean running,problem,restoring;
    private boolean guard;
    private final java.util.Set<String> trustedNames=new java.util.LinkedHashSet<>();
    private boolean guarded(NetworkRules.State state,String name){
        return guard&&state.wifi()&&(!NetworkRules.validName(name)||!trustedNames.contains(name));
    }
    private String dnsTarget(NetworkRules.State state,String name,boolean matched){
        if(guarded(state,name)&&!state.vpn())return host;
        return plan.dns(state,name,matched,host);
    }
    private boolean applyDns(String target)throws Exception{
        if(closed||!authorized())return false;
        return DnsJournal.apply(this,bridge,target);
    }
    private boolean recoveryAttempted;
    private void recoverDns(){
        if(recoveryAttempted)return;
        recoveryAttempted=true;
        try{
            if(!DnsJournal.pending(this))return;
            if(bridge!=null&&authorized()&&"restored".equals(DnsJournal.restore(this,bridge)))return;
        }catch(Exception ignored){}
        problem=true;
        status=tr("Проверь DNS в разделе «Безопасность»","Check DNS under Security");
        try{getSystemService(NotificationManager.class).notify(NOTICE+1,notice(status,false));}
        catch(RuntimeException ignored){}
    }
    static volatile String dnsWarning="";
    static volatile String status=tr("Автоматизация выключена","Automation off");
    static final int NOTICE=418;

    private final HandlerThread thread=new HandlerThread("network-rules");
    private Handler worker;
    private ConnectivityManager cm;
    private IBinder bridge;
    private Shizuku.UserServiceArgs args;
    static volatile String reserve="";
    private String backup="";
    private int missed;
    private Network failedNetwork;
    private boolean fromAndroid;
    static volatile String primaryLabel="";
    private void loadServers(boolean saved)throws Exception{
        org.json.JSONObject data=Vault.load(this);
        org.json.JSONObject own=data.optJSONObject("dnsProfiles");
        if(own==null)own=new org.json.JSONObject();
        String selected=data.optString("dnsSelected","");
        boolean personal=own.has(selected)&&data.optBoolean("personalSelected",false)&&DnsProfile.validServer(selected);
        fromAndroid=!plan.manual||saved||(!personal&&DnsProfile.tier(selected)<0);
        host=DnsProfile.source(true,fromAndroid,selected);
        String b=plan.manual?data.optString("reserve",""):"";
        backup=DnsProfile.pair(host,b,personal,own.has(b))?b:"";
        reserve="";missed=0;primaryLabel="";
        if(bridge!=null)resolvePrimary();
    }
    private void rememberSystem(String target)throws Exception{
        if(!plan.manual||fromAndroid||!DnsProfile.validServer(target))return;
        String old=SystemBridge.currentServer(bridge);
        org.json.JSONObject baseline=Vault.readSlot(this,"dnsBaseline");
        String mode=SystemBridge.currentMode(bridge);
        if(!old.equals(baseline.optString("written",""))||!baseline.has("system")){
            org.json.JSONObject recovery=Vault.readSlot(this,"dnsRecovery");
            String original=DnsProfile.original(old,recovery.optString("main",""),recovery.optString("other",""));
            if("opportunistic".equals(mode))original="";
            baseline.put("system",original);
        }
        Vault.writeSlot(this,"dnsBaseline",baseline.put("written",target));
    }
    private void resolvePrimary(){
        if(!fromAndroid||!dnsEnabled)return;
        try{
            org.json.JSONObject saved=Vault.readSlot(this,"dnsRecovery");
            org.json.JSONObject baseline=Vault.readSlot(this,"dnsBaseline");
            String name=SystemBridge.currentServer(bridge);
            String mode=SystemBridge.currentMode(bridge);
            if("opportunistic".equals(mode)){
                Vault.writeSlot(this,"dnsBaseline",new org.json.JSONObject().put("system","").put("written",name));
                host=DnsProfile.AUTO;backup="";return;
            }
            if(baseline.has("written")&&name.equals(baseline.optString("written"))){
                name=baseline.optString("system","");
                if(name.isEmpty()){host=DnsProfile.AUTO;backup="";return;}
                host=name;
            }
            if(backup.isEmpty()&&saved.length()==0)return;
            String original=DnsProfile.original(name,saved.optString("main",""),saved.optString("other",""));
            if(!name.isEmpty()&&saved.length()>0&&!name.equals(saved.optString("other","")))
                Vault.prefs(this).edit().remove("dnsRecovery").apply();
            if(original.isEmpty()||original.equals(backup)){
                if(!backup.isEmpty())dnsWarning=original.isEmpty()?tr("В Android нет имени DNS. Резерв недоступен.","No Android DNS hostname. Backup unavailable."):tr("Серверы совпадают. Выбери другой резерв.","Same server. Select another backup.");
                backup="";return;
            }
            host=original;
            primaryLabel=original.endsWith(".dns.nextdns.io")?"NextDNS":original.endsWith(".adguard-dns.com")?"AdGuard":"Android";
        }catch(Exception e){backup="";dnsWarning=tr("Не удалось прочитать DNS Android. Резерв недоступен.","Cannot read Android DNS. Backup unavailable.");}
    }
    private String host="",applied="";
    private boolean switching,checkingDrop,checkingCell;
    private volatile boolean ready;
    private volatile boolean closed;
    private Network vpn;
    private boolean cellular;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Runnable timeout=()->{if(!ready)fail(tr("Нет ответа от Shizuku. Проверь запуск и разрешение.","Shizuku did not respond. Check service and permission."));};
    private final Runnable update=this::evaluate;
    private final class Changes extends ConnectivityManager.NetworkCallback {
        @Override public void onAvailable(Network n){schedule();}
        @Override public void onLost(Network n){schedule();}
        @Override public void onCapabilitiesChanged(Network n,NetworkCapabilities c){schedule();}
        @Override public void onLinkPropertiesChanged(Network n,LinkProperties p){schedule();}
    }
    private final Changes defaults=new Changes(),physical=new Changes();
    private void schedule(){
        if(closed)return;
        if(!worker.hasCallbacks(update))worker.postDelayed(update,450);
    }
    static boolean authorized(){
        try{return Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==0&&Shizuku.getUid()==2000;}
        catch(Exception e){return false;}
    }
    private Notification notice(String msg,boolean active){
        int f=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
        Notification.Builder b=new Notification.Builder(this,active?CHANNEL:ERRORS).setSmallIcon(R.drawable.angler_mark)
            .setContentTitle(active?tr("Veylfin · Сеть","Veylfin · Network"):closed?tr("Сеть · остановлено","Network · stopped"):tr("Сеть · внимание","Network · attention"))
            .setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg))
            .setVisibility(Notification.VISIBILITY_SECRET).setOngoing(active).setOnlyAlertOnce(active)
            .setContentIntent(PendingIntent.getActivity(this,NOTICE,new Intent(this,MainActivity.class),f));
        if(active)b.addAction(new Notification.Action.Builder(null,tr("Остановить","Stop"),
                PendingIntent.getService(this,NOTICE,new Intent(this,NetworkService.class).setAction("stop"),f)).build());
        return b.build();
    }
    private void report(String msg,boolean error){
        main.post(()->{
            if(closed)return;
            status=msg;problem=error;
            if(error)getSystemService(NotificationManager.class).notify(NOTICE+1,notice(msg,false));
        });
    }
    private void fail(String msg){
        main.post(()->{
            if(closed)return;
            closed=true;status=msg;problem=true;
            stopForeground(STOP_FOREGROUND_REMOVE);
            getSystemService(NotificationManager.class).notify(NOTICE+1,notice(msg,false));stopSelf();
        });
    }
    private final ServiceConnection connection=new ServiceConnection(){
        @Override public void onServiceDisconnected(ComponentName n){fail(tr("Связь с Shizuku потеряна. Проверь DNS и Wi-Fi.","Lost Shizuku connection. Check DNS and Wi-Fi."));}
        @Override public void onServiceConnected(ComponentName n,IBinder b){
            if(closed||b==null)return;
            worker.post(()->{
                try{
                    bridge=b;
                    b.linkToDeath(()->fail(tr("Shizuku остановлен. Проверь DNS и Wi-Fi.","Shizuku stopped. Check DNS and Wi-Fi.")),0);
                    if(!call(SystemBridge.READY,"")||closed)throw new IllegalStateException();
                    if("changed".equals(DnsJournal.restore(NetworkService.this,bridge))){
                        fail(tr("DNS менялся вручную. Проверь раздел «Безопасность».","DNS changed outside Veylfin. Check Security."));return;
                    }
                    resolvePrimary();
                    cm.registerDefaultNetworkCallback(defaults,worker);
                    cm.registerNetworkCallback(new NetworkRequest.Builder().addCapability(NET_CAPABILITY_INTERNET)
                            .addCapability(NET_CAPABILITY_NOT_VPN).build(),physical,worker);
                    main.removeCallbacks(timeout);ready=true;
                    report(tr("Правила включены","Rules on"),false);evaluate();
                }catch(Exception e){fail(tr("Системный доступ недоступен. Проверь Shizuku.","System access unavailable. Check Shizuku."));}
            });
        }
    };
    @Override public IBinder onBind(Intent i){return null;}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i==null||"stop".equals(i.getAction())){
            if(closed)return START_NOT_STICKY;
            closed=true;problem=false;status=tr("Автоматизация остановлена","Automation stopped");
            if(worker==null){stopSelf();return START_NOT_STICKY;}
            restoring=true;
            worker.removeCallbacksAndMessages(null);
            worker.post(()->{
                try{recoverDns();}finally{main.post(()->stopSelf());}
            });
            return START_NOT_STICKY;
        }
        if(closed)return START_NOT_STICKY;
        if(RELOAD.equals(i.getAction())){
            if(!running||closed||worker==null){stopSelf();return START_NOT_STICKY;}

            boolean saved=i.getBooleanExtra("saved",true);
            worker.post(()->{
                if(closed)return;
                try{
                    configure(saved);
                    if(!plan.active()){stopSelf();return;}
                    report(tr("Настройки применены","Settings applied"),false);
                    applied="";
                    worker.removeCallbacks(checkDNS);
                    if(ready)evaluate();
                }catch(Exception e){fail(tr("Настройки не применены. Проверь доступ и перезапусти автоматизацию.","Settings not applied. Check permissions and restart automation."));}
            });
            return START_NOT_STICKY;
        }
        if(restoring){stopSelf();return START_NOT_STICKY;}
        if(running)return START_NOT_STICKY;
        running=true;dnsWarning="";problem=false;status=tr("Подключение к Shizuku…","Connecting to Shizuku…");
        NotificationManager nm=getSystemService(NotificationManager.class);
        NotificationChannel quiet=new NotificationChannel(CHANNEL,tr("Автоматизация","Automation"),NotificationManager.IMPORTANCE_LOW);
        quiet.setSound(null,null);quiet.enableVibration(false);quiet.setShowBadge(false);
        nm.createNotificationChannel(quiet);
        nm.createNotificationChannel(new NotificationChannel(ERRORS,tr("Сеть · ошибки","Network · errors"),NotificationManager.IMPORTANCE_DEFAULT));
        nm.cancel(NOTICE+1);
        startForeground(NOTICE,notice(tr("Автоматизация активна","Automation active"),true));
        try{
            if(!authorized()){fail(tr("Нет доступа к Shizuku в режиме ADB.","No Shizuku access in ADB mode."));return START_NOT_STICKY;}
            NotificationChannel visibleChannel=nm.getNotificationChannel(CHANNEL);
            if(!nm.areNotificationsEnabled()||visibleChannel==null||visibleChannel.getImportance()==NotificationManager.IMPORTANCE_NONE){
                fail(tr("Разреши уведомления Veylfin.","Allow Veylfin notifications."));return START_NOT_STICKY;
            }
            cm=getSystemService(ConnectivityManager.class);
            configure(i.getBooleanExtra("saved",true));
            if(!plan.active())throw new IllegalArgumentException();
            thread.start();worker=new Handler(thread.getLooper());
            IntentFilter filter=new IntentFilter(android.net.wifi.WifiManager.WIFI_STATE_CHANGED_ACTION);
            if(Build.VERSION.SDK_INT>=33)registerReceiver(radio,filter,Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(radio,filter);
            watchingRadio=true;
            args=new Shizuku.UserServiceArgs(new ComponentName(this,SystemBridge.class)).daemon(false)
                    .processNameSuffix("network").debuggable(false).version(27);
            main.postDelayed(timeout,12000);Shizuku.bindUserService(args,connection);
        }catch(Exception e){fail(tr("Не удалось начать работу. Проверь уведомления и доступ Shizuku.","Cannot start. Check notifications and Shizuku permission."));}
        return START_NOT_STICKY;
    }
    @Override public void onDestroy(){
        closed=true;main.removeCallbacksAndMessages(null);
        if(watchingRadio)unregisterReceiver(radio);
        if(worker!=null){
            restoring=true;
            worker.removeCallbacksAndMessages(null);
            worker.post(()->{
                try{cm.unregisterNetworkCallback(defaults);}catch(Exception ignored){}
                try{cm.unregisterNetworkCallback(physical);}catch(Exception ignored){}
                recoverDns();
                try{if(args!=null)Shizuku.unbindUserService(args,connection,true);}catch(Exception ignored){}
                restoring=false;thread.quitSafely();
            });
        }
        if(!problem)status=tr("Автоматизация остановлена","Automation stopped");
        primaryLabel="";reserve="";currentWifi="";wifiExplanation="";unfamiliar=false;dnsEnabled=false;running=false;super.onDestroy();
    }
    private boolean call(int code,String value)throws Exception{
        if(closed||!authorized())throw new SecurityException();
        return SystemBridge.call(bridge,code,value,0,0);
    }
    private NetworkRules.State read(){
        Network active=cm.getActiveNetwork();
        NetworkCapabilities c=cm.getNetworkCapabilities(active);
        vpn=c!=null&&c.hasTransport(TRANSPORT_VPN)?active:null;
        boolean wifi=false,valid=false;cellular=false;
        for(Network n:cm.getAllNetworks()){
            NetworkCapabilities a=cm.getNetworkCapabilities(n);
            if(a==null||!a.hasCapability(NET_CAPABILITY_INTERNET)||!a.hasCapability(NET_CAPABILITY_NOT_VPN))continue;
            if(a.hasTransport(TRANSPORT_WIFI)){wifi=true;valid|=a.hasCapability(NET_CAPABILITY_VALIDATED);}
            if(a.hasTransport(TRANSPORT_CELLULAR)&&a.hasCapability(NET_CAPABILITY_VALIDATED))cellular=true;
        }
        boolean mobile=c!=null&&c.hasTransport(TRANSPORT_CELLULAR);
        cellular|=mobile&&c.hasCapability(NET_CAPABILITY_VALIDATED);
        return new NetworkRules.State(wifi,valid,vpn!=null,mobile);
    }
    private void configure(boolean saved)throws Exception{
        org.json.JSONObject security=Vault.readSlot(this,"security");
        guard=security.optBoolean("guard",false);
        trustedNames.clear();trustedNames.addAll(Vault.knownWifi(security));
        plan=PlanStore.read(this).effective();
        tileFailed=false;
        transitions=new NetworkRules.Transitions();
        checkingCell=false;checkingDrop=false;
        if(worker!=null){
            worker.removeCallbacks(verifyCell);worker.removeCallbacks(verifyDrop);worker.removeCallbacks(retryStart);
        }
        switching=plan.switching();dnsEnabled=plan.mode[0]!=0;
        dnsWarning="";reserve="";backup="";host="";applied="";primaryLabel="";
        if(dnsEnabled)loadServers(saved);
    }
    private boolean owns(String pkg){
        if(vpn==null)return false;
        try{
            int uid=getPackageManager().getApplicationInfo(pkg,0).uid;
            NetworkCapabilities cap=cm.getNetworkCapabilities(vpn);
            if(Build.VERSION.SDK_INT>=30&&cap!=null&&cap.getOwnerUid()>=0)return cap.getOwnerUid()==uid;
            return SystemBridge.call(bridge,SystemBridge.OWNER,"",Integer.parseInt(vpn.toString()),uid);
        }catch(Exception ignored){return false;}
    }
    private boolean matches(java.util.Set<String> packages){
        if(packages.isEmpty())return true;
        for(String pkg:packages)if(owns(pkg))return true;
        return false;
    }
    private String previousClient="",expectedClient="";
    private boolean tileFailed;
    private String activeClient(){
        if(vpn==null)return "";
        java.util.Set<String> candidates=plan.wifiClients.isEmpty()?VpnClient.installed(this):plan.wifiClients;
        if(!previousClient.isEmpty()&&candidates.contains(previousClient)&&owns(previousClient))return previousClient;
        for(String pkg:candidates)if(owns(pkg))return pkg;
        return "";
    }
    private void tunnel(boolean enable)throws Exception{
        if(closed||!authorized()||tileFailed)return;
        long remaining=nextAutoStart-SystemClock.elapsedRealtime();
        if(enable&&remaining>0){
            worker.removeCallbacks(retryStart);worker.postDelayed(retryStart,remaining+50);return;
        }
        Network before=vpn;
        String pkg=enable?plan.launchClient(previousClient,VpnClient.installed(this)):activeClient();
        if(pkg.isEmpty()){
            tileFailed=true;
            report(enable?tr("Открой нужный VPN один раз или выбери конкретное приложение.","Open your VPN once or select an app."):tr("Не удалось определить приложение VPN. Соединение сохранено.","VPN app unknown. Connection kept."),true);
            return;
        }
        if(!VpnClient.installed(this).contains(pkg)){tileFailed=true;report(tr("Выбранный VPN недоступен. Проверь приложение.","Selected VPN unavailable. Check the app."),true);return;}
        java.util.List<ComponentName> tiles=VpnClient.tiles(this,pkg);
        if(!TS.equals(pkg)&&tiles.size()!=1){
            tileFailed=true;report(VpnClient.label(this,pkg)+" · "+(tiles.isEmpty()?tr("нет доступной плитки VPN","no VPN tile available"):tr("несколько плиток, выбери VPN вручную","multiple tiles, select a VPN manually")),true);return;
        }
        if(enable){if(read().vpn())return;}
        else if(!owns(pkg)||!java.util.Objects.equals(before,cm.getActiveNetwork()))return;
        if(closed||!authorized())return;
        expectedClient=pkg;expectVpn=enable;
        if(!enable&&guard){
            NetworkRules.State latest=read();
            if(latest.wifi()&&(guarded(latest,currentWifi)||!call(SystemBridge.MATCH,currentWifi)))return;
        }
        if(TS.equals(pkg))sendBroadcast(new Intent(pkg+(enable?".CONNECT_VPN":".DISCONNECT_VPN")).setComponent(new ComponentName(pkg,pkg+".IPNReceiver")));
        else if(!call(SystemBridge.TILE,tiles.get(0).flattenToString())){
            tileFailed=true;report(tr("Не удалось нажать плитку ","Cannot tap tile ")+VpnClient.label(this,pkg)+tr(". Проверь шторку.",". Check Quick Settings."),true);return;
        }

        if(enable)nextAutoStart=SystemClock.elapsedRealtime()+30000;
        previousClient=pkg;
        checkingDrop=true;
        worker.postDelayed(verifyDrop,enable?12000:6000);
    }
    private NetworkRules.Transitions transitions=new NetworkRules.Transitions();
    private void reconcile(NetworkRules.State s,String name,boolean matched,boolean dns)throws Exception{
        if(closed||airplane()||guarded(s,name)&&s.vpn())return;
        if(checkingCell&&!s.wifi())checkingCell=false;
        if(checkingDrop&&s.vpn()==expectVpn&&(!expectVpn||owns(expectedClient))){
            checkingDrop=false;worker.removeCallbacks(verifyDrop);
        }
        if(checkingCell||checkingDrop)return;
        boolean wifiMatch=plan.dnsWifi.isEmpty()||plan.dnsWifi.contains(name);
        if(!s.vpn()&&lastVpn!=null)tileFailed=false;
        if(matched&&plan.manual&&plan.wifiClients.isEmpty()&&!java.util.Objects.equals(lastVpn,vpn)){
            String client=activeClient();
            if(!client.isEmpty())previousClient=client;
        }
        lastVpn=vpn;
        if(!s.equals(read())||!java.util.Objects.equals(lastVpn,vpn)){schedule();return;}
        NetworkRules.Transitions.Step step=transitions.next(plan,s,wifiMatch,matched,dns);
        switch(step){
            case WIFI_OFF:
                if(!call(SystemBridge.DISABLE,"")){report(tr("Не удалось выключить Wi-Fi. Проверь Shizuku.","Cannot turn Wi-Fi off. Check Shizuku."),true);return;}
                checkingCell=true;
                worker.removeCallbacks(verifyCell);worker.postDelayed(verifyCell,12000);
                break;
            case VPN_OFF:
                if(guarded(s,name))return;
                if(guard&&s.wifi()&&!call(SystemBridge.MATCH,name))return;
                if(!plan.dnsWifi.isEmpty()&&s.wifi()&&!call(SystemBridge.MATCH,name))return;
                tunnel(false);break;
            case WIFI_ON:
                if(!call(SystemBridge.RESTORE,""))report(tr("Проверь включение Wi-Fi","Check Wi-Fi"),true);
                else schedule();
                break;
            case VPN_ON:tunnel(true);break;
            default:break;
        }
    }
    private boolean watchingRadio;
    private final BroadcastReceiver radio=new BroadcastReceiver(){
        @Override public void onReceive(Context ctx,Intent i){
            if(closed||!ready||!android.net.wifi.WifiManager.WIFI_STATE_CHANGED_ACTION.equals(i.getAction()))return;
            if(i.getIntExtra(android.net.wifi.WifiManager.EXTRA_WIFI_STATE,-1)==android.net.wifi.WifiManager.WIFI_STATE_DISABLED)
                worker.post(()->{if(!closed&&(plan.manual||plan.mode[2]==1)){transitions.radioDisabled();schedule();}});
        }
    };
    private boolean airplane(){
        return android.provider.Settings.Global.getInt(getContentResolver(),android.provider.Settings.Global.AIRPLANE_MODE_ON,0)==1;
    }
    private void evaluate(){
        if(closed)return;
        try{
            if(!authorized())throw new SecurityException();
            NetworkRules.State s=read();

            String name="";
            if(s.wifi()&&(guard||(plan.mode[0]>=2&&!plan.dnsWifi.isEmpty())||(plan.mode[1]>=2&&!plan.vpnWifi.isEmpty()))){
                try{name=SystemBridge.currentWifi(bridge);}catch(Exception ignored){}
                if(closed)return;
                if(!s.equals(read())){schedule();return;}
            }
            if(closed)return;
            currentWifi=name;
            boolean needsName=s.wifi()&&name.isEmpty()&&(guard||(plan.mode[0]>=2&&!plan.dnsWifi.isEmpty())||(plan.mode[1]>=2&&!plan.vpnWifi.isEmpty()));
            if(needsName&&!retryPending){retryPending=true;worker.postDelayed(retryWifi,3000);}
            if(!needsName){worker.removeCallbacks(retryWifi);retryPending=false;}
            Network identity=vpn;
            boolean selected=s.vpn()&&plan.mode[0]>=2&&matches(plan.dnsClients);
            if(!s.equals(read())||!java.util.Objects.equals(identity,vpn)){schedule();return;}
            unfamiliar=guarded(s,name);
            String target=dnsTarget(s,name,selected);
            if(needsName&&(plan.manual||target.isEmpty()))dnsWarning=tr("Имя Wi-Fi недоступно. Проверь настройки DNS.","Wi-Fi name unavailable. Check DNS settings.");
            else if(dnsWarning.startsWith(tr("Имя Wi-Fi","Wi-Fi name")))dnsWarning="";
            if(!target.equals(host)){reserve="";missed=0;}
            if(!reserve.isEmpty())target=reserve;
            if(target.isEmpty())applied="";
            else if(!target.equals(applied)){
                rememberSystem(target);
                if(!applyDns(target)){
                    if(guarded(s,name)){fail(tr("Проверь DNS на незнакомой сети","Check DNS on unknown Wi-Fi"));return;}
                    if(!switching){fail(tr("Не удалось изменить DNS. Проверь системные настройки DNS.","Could not change DNS. Check system DNS settings."));return;}
                    host="";applied="";
                    dnsWarning=tr("DNS не переключился. Остальные правила продолжают работать.","DNS unchanged. Other rules remain active.");
                    report(dnsWarning,true);
                }else{
                applied=target;
                report(DnsProfile.OFF.equals(target)?tr("Частный DNS выключен","Private DNS off"):DnsProfile.SAVED.equals(target)?tr("Восстановлен режим DNS Android","Android DNS restored"):tr("Имя сервера DNS установлено","DNS hostname set"),false);
                worker.removeCallbacks(checkDNS);worker.postDelayed(checkDNS,12000);
                }
            }
            if(!target.isEmpty()&&!DnsProfile.OFF.equals(target)&&!worker.hasCallbacks(checkDNS))
                worker.postDelayed(checkDNS,12000);
            if(!needsName&&switching)
                reconcile(s,name,selected,!target.isEmpty()&&!DnsProfile.OFF.equals(target)&&target.equals(applied));
        }catch(Exception e){fail(tr("Сбой управления сетью. Проверь подключение и Shizuku.","Network control failed. Check connection and Shizuku."));}
    }
    private final Runnable checkDNS=new Runnable(){
        public void run(){
            try{
                if(closed||applied.isEmpty())return;
                NetworkRules.State state=read();
                String expected=dnsTarget(state,currentWifi,state.vpn()&&matches(plan.dnsClients));
                if(!applied.equals(expected)&&!(expected.equals(host)&&applied.equals(reserve))){schedule();return;}
                Network active=cm.getActiveNetwork();
                LinkProperties l=cm.getLinkProperties(active);
                if(l==null)return;
                String name=l.getPrivateDnsServerName();
                if(DnsProfile.OFF.equals(applied)){
                    if(l.isPrivateDnsActive())report(tr("DNS остался включён","DNS still on"),true);
                    return;
                }
                if(DnsProfile.AUTO.equals(applied))return;
                if(DnsProfile.SAVED.equals(applied)){
                    if(name!=null&&!l.isPrivateDnsActive())report(tr("DNS Android недоступен","Android DNS unavailable"),true);
                    return;
                }
                NetworkCapabilities cap=cm.getNetworkCapabilities(active);
                if(active==null||cap==null||cap.hasCapability(NET_CAPABILITY_CAPTIVE_PORTAL)
                   ||!cap.hasCapability(NET_CAPABILITY_INTERNET)){missed=0;return;}
                if(!active.equals(failedNetwork)){missed=0;failedNetwork=active;}
                boolean failed=!l.isPrivateDnsActive()||!cap.hasCapability(NET_CAPABILITY_VALIDATED);
                if(!failed&&applied.equalsIgnoreCase(name)){
                    missed=0;
                    if(!backup.isEmpty()&&reserve.isEmpty())worker.postDelayed(this,60000);
                    return;
                }
                if(failed&&(name==null||name.isEmpty())&&!backup.isEmpty())
                    name=SystemBridge.currentServer(bridge);
                if(!applied.equalsIgnoreCase(name)){
                    missed=0;report(tr("DNS не совпадает с выбранным","DNS differs from selection"),true);return;
                }
                if(++missed<2){worker.postDelayed(this,12000);return;}
                if(!backup.isEmpty()&&reserve.isEmpty()&&host.equalsIgnoreCase(name)&&failed
                   &&active!=null&&active.equals(cm.getActiveNetwork())&&state.equals(read())){
                    if(!host.equals(SystemBridge.currentServer(bridge)))return;
                    if(fromAndroid)Vault.writeSlot(NetworkService.this,"dnsRecovery",
                        new org.json.JSONObject().put("main",host).put("other",backup));
                    if(closed||!active.equals(cm.getActiveNetwork())||!state.equals(read()))return;
                    rememberSystem(backup);
                    if(applyDns(backup)){
                        reserve=backup;applied=backup;missed=0;
                        report(tr("Сбой связи · включён резерв","Connection failed · backup on"),true);worker.postDelayed(this,12000);return;
                    }
                }
                if(missed==2)report(tr("Проверь сеть и DNS","Check network and DNS"),true);
            }catch(Exception e){report(tr("Ошибка проверки DNS","DNS check failed"),true);}
        }
    };
    private final Runnable verifyDrop=()->{
        try{
            checkingDrop=false;
            if(closed)return;
            boolean on=read().vpn();
            if(on!=expectVpn||(on&&!owns(expectedClient))){
                tileFailed=true;
                String label=VpnClient.label(this,expectedClient);
                report(label+tr(" · переключение не подтверждено. "," · switch unconfirmed. ")+(TS.equals(expectedClient)?tr("Проверь вход и доступ VPN.","Check VPN login and access."):tr("Добавь плитку VPN в шторку и проверь подключение вручную.","Add a VPN tile to Quick Settings and check the connection manually.")),true);
                evaluate();return;
            }
            else report(on?tr("VPN подключён","VPN connected"):tr("VPN отключён","VPN disconnected"),false);
            evaluate();
        }catch(Exception e){fail(tr("Состояние VPN неизвестно.","VPN status unknown."));}
    };
    private final Runnable verifyCell=()->{
        if(closed)return;
        try{
            NetworkRules.State now=read();
            boolean stillWaiting=checkingCell;
            checkingCell=false;
            if(stillWaiting&&now.wifi()){
                report(tr("Wi-Fi остался включён. Проверь доступ Shizuku.","Wi-Fi still on. Check Shizuku access."),true);
            }else if(!now.wifi()&&!cellular&&!now.mobile()){
                report(tr("Мобильная сеть недоступна. Проверь мобильные данные. Wi-Fi остаётся выключенным.","Mobile network unavailable. Check mobile data. Wi-Fi stays off."),true);
            }
            evaluate();
        }catch(Exception e){report(tr("Проверь мобильную связь","Check mobile service"),true);}
    };

}
