// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.*;
import org.json.*;
import java.util.*;
final class PlanStore {
    static NetPlan read(Context c)throws Exception{
        JSONObject data=Vault.load(c),o=data.optJSONObject("simplePlan");
        NetPlan p=new NetPlan();
        if(o!=null){
            p.manual=o.getBoolean("manual");
            for(int i=0;i<3;i++){
                p.except[i]=o.getInt("except"+i);
                if(p.except[i]<0||p.except[i]>3)throw new JSONException("mode");
            }
            readList(o,"wifi",p.dnsWifi);readList(o,"clients",p.wifiClients);
        }else{
            JSONObject old=data.optJSONObject("plan");
            if(old!=null){
                readList(old,"dnsWifi",p.dnsWifi);
                if(p.dnsWifi.isEmpty())readList(old,"vpnWifi",p.dnsWifi);
                readList(old,"wifiClients",p.wifiClients);
                if(p.wifiClients.isEmpty())readList(old,"dnsClients",p.wifiClients);
            }else{
                p.dnsWifi.addAll(Vault.knownWifi(data));
                String name=data.optString("wifiName","");
                if(p.dnsWifi.isEmpty()&&NetworkRules.validName(name))p.dnsWifi.add(name);
            }
        }
        p.sync();
        return p;
    }
    private static void readList(JSONObject o,String key,Set<String> out)throws Exception{
        JSONArray a=o.getJSONArray(key);
        for(int i=0;i<a.length();i++)out.add(a.getString(i));
    }
    static void save(Context c,NetPlan p)throws Exception{
        p.sync();
        JSONObject o=new JSONObject().put("manual",p.manual);
        for(int i=0;i<3;i++)o.put("except"+i,p.except[i]);
        o.put("wifi",new JSONArray(p.dnsWifi)).put("clients",new JSONArray(p.wifiClients));
        Vault.save(c,Vault.load(c).put("simplePlan",o));
    }
}
