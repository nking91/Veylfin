// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import java.util.*;

final class NetPlan {
    static final int NONE=0, ALWAYS=1, RULES=2, DEFAULT=3;
    static final int DNS=0,VPN=1,WIFI=2;
    static final int MOBILE=0, WLAN=1, OTHER=2, TUNNEL=3, WITHOUT=4;
    final int[] mode={DEFAULT,DEFAULT,DEFAULT};
    // -1 disable, 0 leave unchanged, +1 enable.
    final int[][] action={{1,-1,1,-1,0},{0,-1,0,0,0},{0,0,0,-1,0}};
    final Set<String> dnsWifi=new LinkedHashSet<>(),vpnWifi=new LinkedHashSet<>(),
        dnsClients=new LinkedHashSet<>(),wifiClients=new LinkedHashSet<>();
    boolean manual;
    // DNS excludes Wi-Fi, VPN. VPN excludes Wi-Fi, DNS. Wi-Fi excludes VPN, DNS.
    final int[] except={3,1,1};
    static boolean wanted(int mask,boolean first,boolean second){
        return (mask&((first?1:0)|(second?2:0)))==0;
    }
    boolean privateDns(boolean wifi,boolean vpn){return wanted(except[DNS],wifi,vpn);}
    boolean tunnel(boolean wifi,boolean dns){return wanted(except[VPN],wifi,dns);}
    boolean radio(boolean vpn,boolean dns){return wanted(except[WIFI],vpn,dns);}
    boolean stable(){
        for(int i=0;i<4;i++){
            boolean w=(i&1)!=0,v=(i&2)!=0,d=privateDns(w,v);
            if(w==radio(v,d)&&v==tunnel(w,d))return true;
        }
        return false;
    }
    void sync(){
        dnsClients.clear();dnsClients.addAll(wifiClients);
        vpnWifi.clear();vpnWifi.addAll(dnsWifi);
        for(int i=0;i<3;i++)mode[i]=manual?RULES:DEFAULT;
    }
    NetPlan effective(){return manual?this:new NetPlan();}
    String launchClient(String last,Set<String> installed){
        if(!wifiClients.isEmpty()){
            if(wifiClients.size()==1)return wifiClients.iterator().next();
            if(wifiClients.contains(last)&&installed.contains(last))return last;
            return wifiClients.iterator().next();
        }
        if(installed.contains(last))return last;
        return installed.size()==1?installed.iterator().next():"";
    }
    boolean active(){return mode[DNS]!=NONE||mode[VPN]!=NONE||mode[WIFI]!=NONE;}
    boolean switching(){return mode[VPN]!=NONE||mode[WIFI]!=NONE;}
    int transport(int row, NetworkRules.State state,String name){
        if(mode[row]<RULES)return mode[row]==ALWAYS?1:0;
        if(!state.wifi())return state.mobile()?action[row][MOBILE]:0;
        Set<String> names=row==DNS?dnsWifi:vpnWifi;
        if(names.isEmpty())return action[row][WLAN];
        if(!NetworkRules.validName(name))return 0;
        return action[row][names.contains(name)?WLAN:OTHER];
    }
    String dns(NetworkRules.State state,String name,boolean matched,String host){
        if(mode[DNS]==NONE||host.isEmpty())return "";
        if(manual){
            boolean wifi=state.wifi()&&(dnsWifi.isEmpty()||dnsWifi.contains(name));
            return privateDns(wifi,state.vpn()&&matched)?host:DnsProfile.OFF;
        }
        int value=transport(DNS,state,name);
        if(mode[DNS]>=RULES&&state.vpn()&&matched&&action[DNS][TUNNEL]!=0)
            value=action[DNS][TUNNEL];
        return value>0?host:value<0?DnsProfile.OFF:"";
    }
    int wifi(boolean initial,boolean connected,boolean matched,boolean lost,boolean lastMatched,boolean mobile){
        if(mode[WIFI]==NONE)return 0;
        if(mode[WIFI]==ALWAYS)return 1;
        if(connected&&matched&&(!initial||mode[WIFI]==RULES))return action[WIFI][TUNNEL];
        if(lost&&lastMatched)return action[WIFI][WITHOUT];
        return mobile?action[WIFI][MOBILE]:0;
    }
    boolean conflict(){
        if(mode[WIFI]>=RULES&&action[WIFI][MOBILE]>0&&action[WIFI][TUNNEL]<0)return true;
        if(mode[VPN]==ALWAYS&&mode[WIFI]>=RULES&&action[WIFI][TUNNEL]<0&&action[WIFI][WITHOUT]>0)return true;
        if(mode[VPN]<RULES||mode[WIFI]<RULES)return false;
        int on=action[WIFI][TUNNEL];
        return (on>0&&(action[VPN][WLAN]<0||(!vpnWifi.isEmpty()&&action[VPN][OTHER]<0)))
            || (on<0&&(action[VPN][WLAN]>0||(!vpnWifi.isEmpty()&&action[VPN][OTHER]>0)))
            || (action[WIFI][WITHOUT]>0&&action[VPN][MOBILE]>0&&
                 (action[VPN][WLAN]<0||(!vpnWifi.isEmpty()&&action[VPN][OTHER]<0)));
    }
}
