// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.Context;
import android.os.IBinder;
import org.json.JSONObject;

// Write intent before touching Android, so the previous DNS can be restored later.
final class DnsJournal {
    private static final String SLOT="dnsSession";
    static boolean pending(Context c){return Vault.prefs(c).contains(SLOT);}
    static void clear(Context c)throws Exception{
        if(!Vault.prefs(c).edit().remove(SLOT).remove("dnsBaseline").remove("dnsRecovery").commit())
            throw new LogText.Fault("cannot clear DNS record");
    }
    /** The user picked this server, so it replaces whatever Android uses now. */
    static synchronized void choose(Context c,IBinder b,String target)throws Exception{
        String now=SystemBridge.snapshot(b);
        String next=DnsState.parse(now).target(target).encode();
        JSONObject j=Vault.readSlot(c,SLOT);
        j.put("original",DnsState.original(now,j.optString("original",""),j.optString("expected","")));
        Vault.writeSlot(c,SLOT,j.put("expected",next));
        if(!now.equals(next))SystemBridge.replace(b,now,next);
    }
    static synchronized String restore(Context c,IBinder b)throws Exception{
        if(!pending(c))return "none";
        JSONObject j=Vault.readSlot(c,SLOT);
        String now=SystemBridge.snapshot(b),before=j.getString("original");
        if(!before.equals(now)){
            if(!now.equals(j.getString("expected")))return "changed";
            SystemBridge.replace(b,now,before);
        }
        clear(c);return "restored";
    }
}
