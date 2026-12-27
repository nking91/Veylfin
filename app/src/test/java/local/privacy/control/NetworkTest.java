// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
public class NetworkTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError(n);n++;}
    static boolean rejected(String mode,String host){
        try{new DnsState(mode,host);return false;}catch(IllegalArgumentException e){return true;}
    }
    static void dnsState(){
        String own="abc123.dns.nextdns.io";
        // A fresh phone, automatic mode, off and another server all switch to the selected one.
        for(String now:new String[]{"null|null","null|","opportunistic|null","off|null","off|dns.google","hostname|dns.google","hostname|DNS.Google"})
            check(DnsState.parse(now).target(own).encode().equals("hostname|"+own));
        check(DnsState.parse("hostname|"+own).target(DnsProfile.AUTO).encode().equals("opportunistic|"+own));
        for(String bad:new String[]{"a;b","a|b","a b","-x"})check(rejected("hostname",bad));
        check(rejected("other","dns.google"));
        // First use keeps the initial state, later picks keep it too.
        check(DnsState.original("off|null","","").equals("off|null"));
        check(DnsState.original("hostname|a.net","off|null","hostname|a.net").equals("off|null"));
        // DNS edited in Android settings no longer blocks a new selection.
        check(DnsState.original("opportunistic|a.net","off|null","hostname|a.net").equals("opportunistic|a.net"));
    }
    static void logText(){
        check(LogText.server("dns.google").equals("dns.google"));
        check(LogText.server("abc123.dns.nextdns.io").equals("personal *.nextdns.io"));
        check(LogText.server("dns.my-home.example").equals("personal"));
        check(LogText.server("").equals("none")&&LogText.server(DnsProfile.AUTO).equals("automatic"));
        check(!LogText.describe(new IllegalArgumentException("49.8, 15.4")).contains("49.8"));
        check(LogText.describe(new RuntimeException(new LogText.Fault("exit 255"))).contains("exit 255"));
        check(LogText.tail("one\ntwo\nthree\n",8).equals("three\n"));
        check(LogText.tail("one\n",50).equals("one\n"));
    }
    public static void main(String[] args){
        String server="abc123.dns.nextdns.io";
        check(!NetworkPolicy.legacySystemChoice(false,false,true));
        check(!NetworkPolicy.legacySystemChoice(true,true,true));
        check(!NetworkPolicy.legacySystemChoice(false,true,false));
        check(NetworkPolicy.legacySystemChoice(false,true,true));
        for(int mask=0;mask<8;mask++){
            boolean mobile=(mask&1)!=0,wifi=(mask&2)!=0,vpn=(mask&4)!=0;
            check(NetworkPolicy.target(server,mobile,wifi,vpn).equals(mask==1?server:DnsProfile.OFF));
            check(NetworkPolicy.target("",mobile,wifi,vpn).isEmpty());
        }
        NetworkPolicy guard=new NetworkPolicy();
        check(guard.transition(false,true)==NetworkPolicy.Action.NONE);
        check(guard.transition(true,true)==NetworkPolicy.Action.VPN_OFF);
        check(guard.transition(true,true)==NetworkPolicy.Action.NONE);
        check(guard.transition(true,false)==NetworkPolicy.Action.NONE);
        check(guard.transition(true,true)==NetworkPolicy.Action.WIFI_OFF);
        check(guard.transition(true,true)==NetworkPolicy.Action.NONE);
        check(new NetworkPolicy().transition(true,true)==NetworkPolicy.Action.WIFI_OFF);
        System.out.println("Network transition and migration checks passed: "+n);n=0;
        dnsState();System.out.println("Private DNS selection checks passed: "+n);n=0;
        logText();System.out.println("Log privacy checks passed: "+n);n=0;
        PauseRule a=new PauseRule();a.paused=true;
        a.resumed("maps",true,true,1);check(!a.check(2));
        a.left("other");check(!a.check(3));
        a.left("maps");check(a.check(4));
        a.resumed("other",false,true,5);check(a.check(6));
        a.resumed("maps",true,true,7);a.left(null);check(a.check(8));
        PauseRule b=new PauseRule();b.resumed("maps",true,false,1);check(b.check(2));
        b.resumed("other",false,false,10);check(b.check(3009));check(!b.check(3010));
        java.util.HashSet<String> catalog=new java.util.HashSet<>();
        for(String[] group:DnsProfile.servers)for(int mode=0;mode<3;mode++){
            String h=group[mode];if(h.isEmpty())continue;
            check(catalog.add(h));check(DnsProfile.normalize(h).equals(h));check(DnsProfile.tier(h)==mode);
        }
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
        System.out.println("DNS catalog and app rule checks passed: "+n);
    }
}
