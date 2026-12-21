// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import static local.privacy.control.Policy.*;
public class PolicyTest {
    public static void main(String[] args) {
        for(String bad:new String[]{"","1.1.1.1","https://dns.google","a..net","a-.-b","dns","example.org:853","abc.net/","a.b c","abc.local.","@off","-abc.net"}){
            try{DnsProfile.normalize(bad);throw new AssertionError(bad);}catch(IllegalArgumentException expected){}
        }
        if(!DnsProfile.normalize("  DNS.Google ").equals("dns.google")
            ||!DnsProfile.normalize("a12b34.dns.nextdns.io").equals("a12b34.dns.nextdns.io")
            ||DnsProfile.check("dns.google",true,true,"DNS.GOOGLE")!=DnsProfile.Status.MATCH
            ||DnsProfile.check("dns.google",true,false,"dns.google")!=DnsProfile.Status.PENDING
            ||DnsProfile.check("dns.google",true,true,"dns.quad9.net")!=DnsProfile.Status.OTHER
            ||DnsProfile.check("dns.google",false,false,null)!=DnsProfile.Status.UNKNOWN
            ||DnsProfile.check(DnsProfile.OFF,true,false,null)!=DnsProfile.Status.UNVERIFIED
            ||DnsProfile.check(DnsProfile.AUTO,true,true,null)!=DnsProfile.Status.UNVERIFIED)
            throw new AssertionError("Private DNS");
        for(int i=0;i<32;i++){
            boolean only=(i&1)>0, known=(i&2)>0,m=(i&4)>0,w=(i&8)>0,v=(i&16)>0;
            String result=DnsProfile.target("dns.google",only,known,m,w,v);
            String expected="dns.google";
            if(only){
                if(!known||!(m||w||v)) expected="";
                else if(w||v) expected=DnsProfile.OFF;
            }
            if(!expected.equals(result))throw new AssertionError(i);
        }
        System.out.println("52 DNS checks passed");
        if(status(false,true)!=State.UNKNOWN||status(false,false)!=State.UNKNOWN
            ||status(true,true)!=State.ON||status(true,false)!=State.OFF
            ||transport(false,false,false,false)!=State.UNKNOWN
            ||transport(true,true,false,false)!=State.UNKNOWN
            ||transport(true,true,true,false)!=State.ON
            ||transport(true,false,false,true)!=State.OFF
            ||transport(true,true,false,true)!=State.OFF
            ||transport(true,true,true,true)!=State.ON)
            throw new AssertionError("Network states");
        System.out.println("10 network status checks passed");
        if(FixPolicy.accept(true,false,100,110,105)
           || !FixPolicy.accept(true,true,100,110,105)
           || FixPolicy.accept(true,true,100,110,99)
           || FixPolicy.accept(true,true,100,110,111)
           || FixPolicy.accept(true,true,100,26000000000L,101)
           || !FixPolicy.accept(false,false,100,110,105))
            throw new AssertionError("Location filter");
        System.out.println("6 location checks passed");
        long now=90000000000L;
        if(!FixPolicy.recentMock(true,now,now-1,0)
           || !FixPolicy.recentMock(true,now,now-60000000000L,0)
           || FixPolicy.recentMock(true,now,now-60000000001L,0)
           || FixPolicy.recentMock(false,now,now-1,0)
           || FixPolicy.recentMock(true,now,now+1,0)
           || FixPolicy.recentMock(true,now,now-2,now-1)
           || FixPolicy.recentMock(true,now,0,0))
            throw new AssertionError("Cache filter");
        System.out.println("7 cache checks passed");
        double lat=49.81758, lon=15.47416;
        if(!Place.DEFAULT.matches(true,lat,lon,100,100,101)
           || Place.DEFAULT.matches(false,lat,lon,100,100,101)
           || Place.DEFAULT.matches(true,lat+1,lon,100,100,101)
           || Place.DEFAULT.matches(true,lat,lon+1,100,100,101)
           || Place.DEFAULT.matches(true,lat,lon,99,100,101)
           || Place.DEFAULT.matches(true,lat,lon,102,100,101)
           || Place.DEFAULT.matches(true,lat,lon,100,100,11000000000L))
            throw new AssertionError("Czech point");
        System.out.println("7 Czech point checks passed");
        Place p=Place.parse("-34.6, -58.4","A");
        if(!p.matches(true,-34.6,-58.4,5,4,8)||p.matches(true,lat,lon,5,4,8))throw new AssertionError();
        for(String bad:new String[]{"91,2","-91,0","NaN 2","0 181","2","Infinity 0"}){
            try{Place.parse(bad,"");throw new AssertionError();}catch(IllegalArgumentException expected){}
        }
        PauseRule r=new PauseRule();
        if(r.check(0))throw new AssertionError();
        r.foreground(true,4);
        if(!r.check(50000))throw new AssertionError();
        r.foreground(false,51000);r.foreground(true,51500);
        if(!r.check(56000))throw new AssertionError();
        r.foreground(false,57000);
        if(!r.check(59999)||r.check(60000))throw new AssertionError();
        System.out.println("Place and pause checks passed");
        int count = 0;
        for (int mask=0;mask<256;mask++) {
            boolean on=(mask&1)>0,valid=(mask&2)>0,w=(mask&4)>0,m=(mask&8)>0,
              vpn=(mask&16)>0,known=(mask&32)>0,dns=(mask&64)>0,trial=(mask&128)>0;
            Advice result=assess(on,valid,w,m,vpn,known,dns,trial);
            Advice expected=Advice.OTHER;
            if(w^m) expected=w ? Advice.WIFI : (dns ? Advice.READY : Advice.DNS);
            if(vpn) expected=w && trial ? Advice.CHOICE : Advice.TUNNEL;
            if(!known) expected=Advice.UNKNOWN;
            if(!valid) expected=Advice.WAIT;
            if(!on) expected=Advice.OFFLINE;
            if(result!=expected) throw new AssertionError(mask+" "+result);
            count++;
        }
        System.out.println(count+" policy cases passed");
    }
}
