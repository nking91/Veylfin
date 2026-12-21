// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.*;
import android.security.keystore.*;
import android.util.Base64;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import org.json.*;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Vault {
    private static final String ALIAS="privacy.places.1";
    private static SecretKey key(boolean create)throws Exception{
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(ks.containsAlias(ALIAS))return (SecretKey)ks.getKey(ALIAS,null);
        if(!create)throw new KeyStoreException();
        KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
        return g.generateKey();
    }
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("private_v3",0);}
    static JSONObject load(Context c)throws Exception{
        return readSlot(c,"rules");
    }
    static synchronized JSONObject readSlot(Context c,String slot)throws Exception{
        String encoded=prefs(c).getString(slot,null);
        if(encoded==null)return new JSONObject();
        boolean bound=encoded.startsWith("v2:");
        if(bound)encoded=encoded.substring(3);
        if(!bound&&("dnsSession".equals(slot)||"security".equals(slot)))throw new GeneralSecurityException();
        String[] pair=encoded.split(":",-1);
        if(pair.length!=2)throw new GeneralSecurityException();
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,Base64.decode(pair[0],2)));
        if(bound)cipher.updateAAD(("angler/v2/"+slot).getBytes(UTF_8));
        JSONObject data=new JSONObject(new String(cipher.doFinal(Base64.decode(pair[1],2)),UTF_8));
        if(!bound){
            if("dnsBaseline".equals(slot)&&!data.has("system")||"dnsRecovery".equals(slot)&&!data.has("main")
                ||"rules".equals(slot)&&(data.has("main")||data.has("system")))throw new GeneralSecurityException();
            writeSlot(c,slot,data);
        }
        return data;
    }
    static void save(Context c,JSONObject data)throws Exception{
        writeSlot(c,"rules",data);
    }
    static synchronized void writeSlot(Context c,String slot,JSONObject data)throws Exception{
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE,key(true));
        cipher.updateAAD(("angler/v2/"+slot).getBytes(UTF_8));
        String value="v2:"+Base64.encodeToString(cipher.getIV(),2)+":"+Base64.encodeToString(cipher.doFinal(data.toString().getBytes(UTF_8)),2);
        if(!prefs(c).edit().putString(slot,value).commit())throw new java.io.IOException();
    }
    static Set<String> knownWifi(JSONObject o)throws Exception{
        Set<String> result=new LinkedHashSet<>();
        if(o.has("knownWifi")){
            JSONArray names=o.getJSONArray("knownWifi");
            for(int i=0;i<names.length();i++){
                String name=names.getString(i);
                if(NetworkRules.validName(name))result.add(name);
            }
        }
        return result;
    }
    static Set<String> apps(JSONObject o)throws Exception{
        Set<String> result=new TreeSet<>();
        if(o.has("apps")){
            JSONArray a=o.getJSONArray("apps");
            for(int i=0;i<a.length();i++)result.add(a.getString(i));
        }
        return result;
    }
    static Place read(JSONArray a)throws Exception{
        return new Place(a.getDouble(0),a.getDouble(1),a.getString(2));
    }
    static JSONArray pack(Place p)throws Exception{return new JSONArray().put(p.lat).put(p.lon).put(p.name);}
    static Place selected(JSONObject o)throws Exception{return o.has("target")?read(o.getJSONArray("target")):Place.DEFAULT;}
}
