// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import static local.privacy.control.UiLanguage.tr;
import java.util.Locale;
final class DnsProfile {
    static String[] providers(){return new String[]{"Cloudflare",tr("Яндекс","Yandex"),"AdGuard","Google","Quad9"};}
    static String[] levels(){return new String[]{tr("Обычный","Standard"),tr("Защита","Protection"),tr("Детский","Family")};}
    static final String[][] servers={
        {"one.one.one.one","security.cloudflare-dns.com","family.cloudflare-dns.com"},
        {"common.dot.dns.yandex.net","safe.dot.dns.yandex.net","family.dot.dns.yandex.net"},
        {"unfiltered.adguard-dns.com","","family.adguard-dns.com"},
        {"dns.google","",""},{"dns10.quad9.net","dns.quad9.net",""}
    };
    static int tier(String key){
        if(key==null||key.isEmpty())return -1;
        for(String[] group:servers)for(int i=0;i<group.length;i++)if(key.equals(group[i]))return i;
        return -1;
    }
    static String title(String key){
        int i=tier(key);
        if(i>=0)for(int j=0;j<servers.length;j++)if(key.equals(servers[j][i]))return providers()[j]+" · "+levels()[i];
        return "Android";
    }
    static boolean validServer(String value){
        try{return value!=null&&value.equals(normalize(value));}catch(IllegalArgumentException ex){return false;}
    }
    static final String AUTO="@auto", OFF="@off";
    static String normalize(String s){
        String name=s.trim().toLowerCase(Locale.ROOT);
        if(name.length()>253||!name.contains(".")||!name.matches("[a-z0-9.-]+"))throw new IllegalArgumentException();
        String[] parts=name.split("\\.",-1);
        for(String part:parts)if(part.isEmpty()||part.length()>63||part.startsWith("-")||part.endsWith("-"))
            throw new IllegalArgumentException();
        if(!parts[parts.length-1].matches("[a-z][a-z0-9-]*"))throw new IllegalArgumentException();
        return name;
    }
    enum Status { UNKNOWN, PENDING, MATCH, OTHER, UNVERIFIED }
    static Status check(String target,boolean known,boolean active,String reported){
        if(!known||target.isEmpty())return Status.UNKNOWN;
        if(AUTO.equals(target))return reported!=null?Status.OTHER:Status.UNVERIFIED;
        if(target.equalsIgnoreCase(reported))return active?Status.MATCH:Status.PENDING;
        return Status.OTHER;
    }
}
