// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.Context;
import android.os.IBinder;
import org.json.JSONObject;

// Write intent before touching Android. Only undo our last known state.
final class DnsJournal {
    private static final String SLOT="dnsSession";
    static boolean pending(Context c){return Vault.prefs(c).contains(SLOT);}
    static void clear(Context c)throws Exception{
        if(!Vault.prefs(c).edit().remove(SLOT).remove("dnsBaseline").remove("dnsRecovery").commit())
            throw new java.io.IOException();
    }
    static synchronized boolean apply(Context c,IBinder b,String target)throws Exception{
        String now=SystemBridge.snapshot(b);
        DnsState next=DnsState.parse(now).target(target);
        JSONObject j=Vault.readSlot(c,SLOT);
        if(j.length()==0)j.put("original",now);
        else if(!now.equals(j.getString("expected")))return false;
        if(now.equals(next.encode()))return true;
        j.put("expected",next.encode());
        Vault.writeSlot(c,SLOT,j);
        return SystemBridge.replace(b,now,next.encode());
    }
    static synchronized String restore(Context c,IBinder b)throws Exception{
        if(!pending(c))return "none";
        JSONObject j=Vault.readSlot(c,SLOT);
        String now=SystemBridge.snapshot(b),before=j.getString("original");
        if(!before.equals(now)){
            if(!now.equals(j.getString("expected")))return "changed";
            if(!SystemBridge.replace(b,now,before))throw new java.io.IOException();
        }
        clear(c);return "restored";
    }
}
