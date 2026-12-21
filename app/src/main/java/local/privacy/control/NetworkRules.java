// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
final class NetworkRules {
    enum Action { NONE, DROP_TAILSCALE, DROP_WIFI, UNKNOWN, WAIT_WIFI }
    record State(boolean wifi, boolean trusted, boolean vpn, boolean mobile) {
        String dns(String host) { return dns(host,false); }
        String dns(String host,boolean unfamiliar){
            if(vpn)return DnsProfile.OFF;
            if(wifi)return unfamiliar?host:DnsProfile.OFF;
            return mobile?host:"";
        }
    }
    private State last;
    private boolean joining;
    Action next(State s,boolean tailscale,boolean any){
        State old=last; last=s;
        if(!s.wifi||!s.vpn){joining=false;return Action.NONE;}
        if(old==null||(!old.wifi&&!old.vpn))return Action.NONE;
        if(!old.wifi&&old.vpn)joining=true;
        if(joining){
            if(!s.trusted)return Action.WAIT_WIFI;
            joining=false;
            return Action.DROP_TAILSCALE;
        }
        if(!old.vpn&&old.wifi)return tailscale||any?Action.DROP_WIFI:Action.UNKNOWN;
        return Action.NONE;
    }
    boolean needOwner(State s){
        return last!=null&&last.wifi&&!last.vpn&&s.wifi&&s.vpn;
    }
    static boolean validName(String name){
        return name!=null&&!name.trim().isEmpty()&&!name.equals("<unknown ssid>")&&
            !name.contains("\"")&&!name.contains("\r")&&!name.contains("\n")&&
            name.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=32;
    }
    static String wifiName(String line){
        String prefix="Wifi is connected to \"";
        String info="WifiInfo: SSID: \"";
        String name="";
        if(line.startsWith(prefix)&&line.endsWith("\"")&&line.length()>prefix.length())
            name=line.substring(prefix.length(),line.length()-1);
        else if(line.startsWith(info)){
            int end=line.indexOf("\", BSSID",info.length());
            if(end>info.length())name=line.substring(info.length(),end);
        }
        return validName(name)?name:"";
    }
    static boolean unfamiliar(String name,java.util.Set<String> known){
        return !known.isEmpty()&&validName(name)&&!known.contains(name);
    }
    static boolean matchesWifi(String line,String name){
        if(name==null||name.isEmpty()||name.contains("\"")||name.contains("\n")||name.contains("\r")||name.equals("<unknown ssid>"))return false;
        String quoted="\""+name+"\"";
        return line.equals("Wifi is connected to "+quoted)||
            line.startsWith("WifiInfo: SSID: "+quoted+", BSSID:")||
            line.startsWith("WifiInfo: SSID: "+quoted+", BSSID=");
    }
    static boolean owns(String line,int id,int uid){
        return id>0 && uid>=10000 && line.contains("NetworkAgentInfo") &&
            (line.contains("network{"+id+"}")||line.contains("network="+id+" ")) &&
            line.matches(".*\\bVPN\\b.*") && line.matches(".*\\bOwnerUid:\\s*"+uid+"\\b.*");
    }
    // Keep ownership across duplicate callbacks and Wi-Fi validation delays.
    static final class Transitions {
        enum Step { KEEP, WIFI_OFF, VPN_OFF, WIFI_ON, VPN_ON }
        private boolean wifi,vpn,preferWifi;
        private Step issued=Step.KEEP;
        private boolean wifiRequested;
        void radioDisabled(){wifiRequested=false;if(issued==Step.WIFI_ON)issued=Step.KEEP;}
        void retryStart(){if(issued==Step.VPN_ON)issued=Step.KEEP;}
        Step next(NetPlan plan,NetworkRules.State s,boolean wifiMatch,boolean vpnMatch,boolean dns){
            boolean w=s.wifi()&&wifiMatch,v=s.vpn()&&vpnMatch;
            boolean enteredWifi=w&&!wifi,enteredVpn=v&&!vpn;
            if(enteredVpn)preferWifi=false;
            else if(enteredWifi)preferWifi=true;
            if(w!=wifi||v!=vpn)issued=Step.KEEP;
            wifi=w;vpn=v;
            if(s.wifi())wifiRequested=false;
            boolean blockWifi=plan.manual?!plan.radio(v,dns):v;
            boolean blockVpn=plan.manual?!plan.tunnel(w,dns):w;
            Step step=Step.KEEP;
            if(w&&v&&blockWifi&&blockVpn){
                if(!preferWifi)step=Step.WIFI_OFF;
                else if(s.trusted())step=Step.VPN_OFF;
            }else if(w&&blockWifi)step=Step.WIFI_OFF;
            else if(v&&blockVpn&&(!w||s.trusted()))step=Step.VPN_OFF;
            else if(plan.manual){
                // An exception is a constraint, never a request to start both radios on LTE.
                boolean startWifi=plan.except[NetPlan.WIFI]==0;
                boolean startVpn=plan.except[NetPlan.VPN]==0;
                if(!s.wifi()&&!wifiRequested&&!blockWifi&&startWifi){
                    wifiRequested=true;step=Step.WIFI_ON;
                }else if(!s.vpn()&&!blockVpn&&(s.mobile()||s.trusted())&&startVpn)
                    step=Step.VPN_ON;
            }
            if(step==issued)return Step.KEEP;
            issued=step;
            return step;
        }
    }
}
