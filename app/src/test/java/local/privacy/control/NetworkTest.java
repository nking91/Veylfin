// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import static local.privacy.control.NetworkRules.Action.*;
import local.privacy.control.NetworkRules.State;
import static local.privacy.control.NetworkRules.Transitions.Step.*;
public class NetworkTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError(n);n++;}
    static boolean except(int choice,boolean a,boolean b){
        return switch(choice){case 0->true;case 1->!a;case 2->!b;default->!a&&!b;};
    }
    static void simple(){
        NetPlan p=new NetPlan();p.manual=true;p.sync();
        for(int d=0;d<4;d++)for(int w=0;w<4;w++)for(int v=0;v<4;v++){
            p.except[0]=d;p.except[1]=v;p.except[2]=w;
            boolean ok=false;
            for(int i=0;i<8;i++){
                boolean wifi=(i&1)!=0,vpn=(i&2)!=0,dns=(i&4)!=0;
                State state=new State(wifi,wifi,vpn,!wifi);
                boolean enable=except(d,wifi,vpn);
                check(p.dns(state,"Home",vpn,"dns.google").equals(enable?"dns.google":DnsProfile.OFF));
                check(p.radio(vpn,dns)==except(w,vpn,dns));
                check(p.tunnel(wifi,dns)==except(v,wifi,dns));
                if(enable==dns&&wifi==except(w,vpn,dns)&&vpn==except(v,wifi,dns))ok=true;
            }
            check(p.stable()==ok);
        }
        p.dnsWifi.add("Home");p.wifiClients.add("example.client");p.sync();
        check(p.vpnWifi.contains("Home")&&p.dnsClients.contains("example.client"));
        State both=new State(true,true,true,false);
        check(p.dns(both,"Home",false,"dns.google").equals(DnsProfile.OFF));
        check(p.dns(both,"Cafe",true,"dns.google").equals(DnsProfile.OFF));
        check(p.dns(both,"Cafe",false,"dns.google").equals("dns.google"));
        p.manual=false;p.sync();
        check(p.mode[0]==NetPlan.DEFAULT&&p.mode[1]==NetPlan.DEFAULT&&p.mode[2]==NetPlan.DEFAULT);
        check(p.dns(both,"Cafe",true,"dns.google").equals(DnsProfile.OFF));
    }
    static void scenarios(){
        NetPlan p=new NetPlan();
        State w=new State(true,true,false,false),v=new State(false,false,true,true),
              both=new State(true,true,true,false),cell=new State(false,false,false,true);
        String h="dns.google",off=DnsProfile.OFF;
        check(p.dns(w,"Home",false,h).equals(off));
        check(p.dns(cell,"",false,h).equals(h));
        check(p.dns(v,"",true,h).equals(off));
        check(p.dns(both,"Cafe",true,h).equals(off));
        check(p.wifi(true,true,true,false,false,false)==0);
        check(p.wifi(false,true,true,false,false,false)==-1);
        check(p.wifi(false,true,false,false,false,false)==0);
        check(p.transport(1,w,"Home")==-1);
        check(p.transport(1,cell,"")==0);
        check(!p.conflict());
        p.dnsWifi.add("Home");p.vpnWifi.add("Home");
        check(p.transport(1,w,"Cafe")==0);
        check(p.dns(w,"Home",false,h).equals(off));
        check(p.dns(w,"Cafe",false,h).equals(h));
        check(p.dns(w,"",false,h).isEmpty());
        check(p.dns(both,"Cafe",false,h).equals(h));
        check(p.dns(both,"Cafe",true,h).equals(off));
        p.mode[0]=1;
        for(State s:new State[]{w,v,both,cell})check(p.dns(s,"Home",true,h).equals(h));
        p.mode[0]=0;
        for(State s:new State[]{w,v,both,cell})check(p.dns(s,"Home",true,h).isEmpty());
        p.mode[0]=2;
        for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)for(int c=-1;c<=1;c++)for(int d=-1;d<=1;d++){
            p.action[0]=new int[]{a,b,c,d,0};
            check(p.dns(cell,"",false,h).equals(expect(a)));
            check(p.dns(v,"",true,h).equals(expect(d==0?a:d)));
            check(p.dns(v,"",false,h).equals(expect(a)));
            check(p.dns(w,"Home",false,h).equals(expect(b)));
            check(p.dns(w,"Cafe",false,h).equals(expect(c)));
            check(p.dns(both,"Home",true,h).equals(expect(d==0?b:d)));
            check(p.dns(both,"Cafe",false,h).equals(expect(c)));
        }
        p.mode[2]=2;p.action[2][4]=1;
        check(p.wifi(false,false,false,true,true,false)==1);
        check(p.wifi(false,false,false,true,false,false)==0);
        p.action[2][0]=1;check(p.conflict());
        p.action[2][0]=0;p.action[1][1]=1;check(p.conflict());
        p.mode[2]=1;check(!p.conflict());
        p.mode[0]=p.mode[1]=p.mode[2]=0;check(!p.active());
    }
    static String expect(int a){return a<0?DnsProfile.OFF:a>0?"dns.google":"";}
    private static void transitionChecks(){
        State wifi=new State(true,true,false,false),both=new State(true,true,true,false),
            vpn=new State(false,false,true,true),lte=new State(false,false,false,true),
            gap=new State(false,false,false,false),joining=new State(true,false,true,true);
        for(boolean manual:new boolean[]{false,true}){
            NetPlan p=new NetPlan();p.manual=manual;p.sync();
            NetworkRules.Transitions t=new NetworkRules.Transitions();
            check(t.next(p,wifi,true,false,false)==KEEP);
            for(int i=0;i<20;i++){
                check(t.next(p,both,true,true,false)==WIFI_OFF);
                check(t.next(p,both,true,true,false)==KEEP);
                check(t.next(p,vpn,false,true,false)==KEEP);
                check(p.dns(vpn,"",true,"dns.google").equals(DnsProfile.OFF));
                t.radioDisabled();
                check(t.next(p,gap,false,false,false)==KEEP);
                check(t.next(p,lte,false,false,true)==KEEP);
                check(p.dns(lte,"",false,"dns.google").equals("dns.google"));
                for(int j=0;j<10;j++)check(t.next(p,lte,false,false,true)==KEEP);
                check(t.next(p,wifi,true,false,false)==KEEP);
                check(p.dns(wifi,"Home",false,"dns.google").equals(DnsProfile.OFF));
            }
            t=new NetworkRules.Transitions();
            check(t.next(p,both,true,true,false)==WIFI_OFF);
            check(t.next(p,vpn,false,true,false)==KEEP);
            check(t.next(p,joining,true,true,false)==KEEP);
            check(t.next(p,both,true,true,false)==VPN_OFF);
            check(t.next(p,both,true,true,false)==KEEP);
            check(t.next(p,wifi,true,false,false)==KEEP);
            check(t.next(p,both,true,true,false)==WIFI_OFF);
            check(t.next(p,lte,false,false,true)==KEEP);
            check(t.next(p,vpn,false,true,false)==KEEP);
            check(t.next(p,lte,false,false,true)==KEEP);
        }
        NetPlan custom=new NetPlan();custom.manual=true;custom.sync();
        custom.except[0]=custom.except[1]=custom.except[2]=0;
        NetworkRules.Transitions t=new NetworkRules.Transitions();
        check(t.next(custom,both,true,true,true)==KEEP);
        check(t.next(custom,vpn,false,true,true)==WIFI_ON);
        check(t.next(custom,vpn,false,true,true)==KEEP);
        check(t.next(custom,wifi,true,false,true)==VPN_ON);
        check(t.next(custom,wifi,true,false,true)==KEEP);
        check(t.next(custom,both,true,true,true)==KEEP);
    }
    public static void main(String[] args){
        transitionChecks();System.out.println("Transition checks passed: "+n);n=0;
        NetPlan setup=new NetPlan();
        setup.dnsWifi.add("Office");setup.wifiClients.add("example.happ");setup.sync();
        check(setup.effective().dnsWifi.isEmpty()&&setup.effective().wifiClients.isEmpty());
        check(setup.effective().dns(new State(true,true,false,false),"Cafe",false,"dns.google").equals(DnsProfile.OFF));
        setup.manual=true;setup.sync();
        check(setup.effective().dnsWifi.contains("Office")&&setup.effective().wifiClients.contains("example.happ"));
        java.util.Set<String> available=new java.util.LinkedHashSet<>(java.util.Arrays.asList("example.happ","example.second"));
        check(setup.launchClient("example.second",available).equals("example.happ"));
        setup.wifiClients.clear();
        check(setup.launchClient("example.second",available).equals("example.second"));
        check(setup.launchClient("",available).isEmpty());
        available.remove("example.second");check(setup.launchClient("",available).equals("example.happ"));
        System.out.println("Default isolation and VPN selection checks: "+n);n=0;
        simple();
        System.out.println("Manual presets, all 64 combinations: "+n+" checks");n=0;
        scenarios();
        System.out.println("Scenario checks passed: "+n);n=0;
        NetworkRules r=new NetworkRules();
        State w=new State(true,true,false,false),v=new State(false,false,true,true),
              both=new State(true,true,true,false),pending=new State(true,false,true,false);
        check(r.next(both,true,false)==NONE);
        check(r.next(v,true,false)==NONE);
        check(r.next(pending,true,false)==WAIT_WIFI);
        check(r.next(both,true,false)==DROP_TAILSCALE);
        check(r.next(both,true,false)==NONE);
        check(r.next(w,false,false)==NONE);
        check(r.next(both,true,false)==DROP_WIFI);
        check(r.next(both,true,false)==NONE);
        r.next(w,false,false);check(r.next(both,false,false)==UNKNOWN);
        r.next(w,false,true);check(r.next(both,false,true)==DROP_WIFI);
        for(State s:new State[]{w,v,both,pending})check(s.dns("d.net").equals("@off"));
        check(new State(false,false,false,true).dns("d.net").equals("d.net"));
        check(new State(false,false,false,false).dns("d.net").isEmpty());
        String line="NetworkAgentInfo{network{123} Transports: WIFI|VPN OwnerUid: 10155 }";
        check(NetworkRules.owns(line,123,10155));check(!NetworkRules.owns(line,123,1015));
        check(!NetworkRules.owns(line,12,10155));check(!NetworkRules.owns("unavailable",123,10155));
        check(NetworkRules.matchesWifi("Wifi is connected to \"Home\"","Home"));
        check(!NetworkRules.matchesWifi("Wifi is connected to \"Home2\"","Home"));
        check(!NetworkRules.matchesWifi("Wifi is connected to \"Home\"","home"));
        check(!NetworkRules.matchesWifi("Wifi is connected to \"<unknown ssid>\"","<unknown ssid>"));
        check(NetworkRules.matchesWifi("WifiInfo: SSID: \"Test 5G\", BSSID: 00","Test 5G"));
        check(DnsProfile.source(true,true,"old.net").equals("@saved"));
        check(DnsProfile.source(true,false,"").equals("@saved"));
        check(DnsProfile.source(true,false,"@off").equals("@saved"));
        check(DnsProfile.source(true,false,"abc.net").equals("abc.net"));
        check(DnsProfile.source(false,true,"abc.net").isEmpty());
        check(DnsProfile.mobileMode("null").equals("opportunistic"));
        check(DnsProfile.mobileMode("abc.net").equals("hostname"));
        PauseRule a=new PauseRule();a.paused=true;
        a.resumed("maps",true,true,1);check(!a.check(2));
        a.left("other");check(!a.check(3));
        a.left("maps");check(a.check(4));
        a.resumed("other",false,true,5);check(a.check(6));
        a.resumed("maps",true,true,7);a.left(null);check(a.check(8));
        PauseRule b=new PauseRule();b.resumed("maps",true,false,1);check(b.check(2));
        b.resumed("other",false,false,10);check(b.check(3009));check(!b.check(3010));
        State cell=new State(false,false,false,true);
        for(String profile:new String[]{"first.net","second.net",DnsProfile.SAVED}){
            check(cell.dns(profile).equals(profile));
            check(w.dns(profile).equals(DnsProfile.OFF));
            check(v.dns(profile).equals(DnsProfile.OFF));
            check(both.dns(profile).equals(DnsProfile.OFF));
        }
        java.util.Set<String> known=java.util.Set.of("Home","Работа 5G");
        check(NetworkRules.wifiName("Wifi is connected to \"Работа 5G\"").equals("Работа 5G"));
        check(NetworkRules.wifiName("WifiInfo: SSID: \"Cafe\", BSSID: 00").equals("Cafe"));
        check(NetworkRules.wifiName("Wifi is connected to <unknown ssid>").isEmpty());
        check(!NetworkRules.unfamiliar("Home",known));
        check(!NetworkRules.unfamiliar("Работа 5G",known));
        check(!NetworkRules.unfamiliar("",known));
        check(!NetworkRules.unfamiliar("Cafe",java.util.Set.of()));
        check(NetworkRules.unfamiliar("home",known));
        for(String profile:new String[]{"dns.example",DnsProfile.SAVED}){
            check(w.dns(profile,NetworkRules.unfamiliar("Cafe",known)).equals(profile));
            check(w.dns(profile,NetworkRules.unfamiliar("Home",known)).equals(DnsProfile.OFF));
            check(both.dns(profile,true).equals(DnsProfile.OFF));
            check(v.dns(profile,true).equals(DnsProfile.OFF));
            check(cell.dns(profile,false).equals(profile));
        }
        java.util.HashSet<String> catalog=new java.util.HashSet<>();
        for(String[] group:DnsProfile.servers)for(int mode=0;mode<3;mode++){
            String h=group[mode];if(h.isEmpty())continue;
            check(catalog.add(h));check(DnsProfile.normalize(h).equals(h));check(DnsProfile.tier(h)==mode);
        }
        for(String first:catalog)for(String other:catalog)
            check(DnsProfile.compatible(first,other)==(!first.equals(other)&&DnsProfile.tier(first)==DnsProfile.tier(other)));
        check(!DnsProfile.compatible(DnsProfile.SAVED,"dns.google"));
        check(!DnsProfile.compatible("family.cloudflare-dns.com","one.one.one.one"));
        String main="local.dns.nextdns.io",alt="demo.d.adguard-dns.com";
        check(DnsProfile.tier("dns10.quad9.net")==0);
        check(DnsProfile.tier("dns.quad9.net")==1);
        check(DnsProfile.pair(DnsProfile.SAVED,alt,false,true));
        check(DnsProfile.pair(main,alt,true,true));
        check(!DnsProfile.pair(main,main,true,true));
        check(!DnsProfile.pair(main,"https://invalid/",true,true));
        check(!DnsProfile.pair("family.cloudflare-dns.com",alt,false,true));
        check(DnsProfile.original(alt,main,alt).equals(main));
        check(DnsProfile.original(main,"","").equals(main));
        check(DnsProfile.original("manual.example",main,alt).equals("manual.example"));
        check(DnsProfile.original("null",main,alt).isEmpty());
        check(DnsProfile.original(alt,"",alt).equals(alt));
        String personal="  mFocusedApp=ActivityRecord{193ab u0 com.example/.Main t810}";
        String managed=personal.replace("u0","u10");
        check(ProfilePolicy.focused(personal,0)==ProfilePolicy.PERSONAL);
        check(ProfilePolicy.focused(managed,0)==110);
        check(ProfilePolicy.focused(personal.replace("com.example","net.typeblog.shelter"),0)==ProfilePolicy.SHELTER);
        check(ProfilePolicy.focused("mFocusedApp=null",0)==ProfilePolicy.UNKNOWN);
        check(ProfilePolicy.classify("  1: id=10, name=Work, type=profile.MANAGED, flags=32",10)==ProfilePolicy.WORK);
        check(ProfilePolicy.classify("  2: id=11, name=Private, type=profile.PRIVATE, flags=0",11)==ProfilePolicy.PRIVATE);
        check(ProfilePolicy.classify("  1: id=10, name=Work, type=profile.MANAGED, flags=32",1)==ProfilePolicy.UNKNOWN);
        for(boolean wFlag:new boolean[]{false,true})for(boolean pFlag:new boolean[]{false,true}){
            check(!ProfilePolicy.pause(ProfilePolicy.PERSONAL,wFlag,pFlag));
            check(ProfilePolicy.pause(ProfilePolicy.WORK,wFlag,pFlag)==wFlag);
            check(ProfilePolicy.pause(ProfilePolicy.SHELTER,wFlag,pFlag)==wFlag);
            check(ProfilePolicy.pause(ProfilePolicy.PRIVATE,wFlag,pFlag)==pFlag);
            check(ProfilePolicy.pause(ProfilePolicy.UNKNOWN,wFlag,pFlag)==(wFlag||pFlag));
        }
        System.out.println("Network and app rule checks passed: "+n);
    }
}
