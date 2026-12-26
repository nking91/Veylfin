// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

// Text rules for the diagnostic log, kept free of Android classes for JVM tests.
final class LogText {
    /** Messages of this type are written by Veylfin and contain no user data. */
    static final class Fault extends java.io.IOException {
        Fault(String message){super(message);}
    }
    static String server(String key){
        if(key==null||key.isEmpty())return "none";
        if(DnsProfile.AUTO.equals(key))return "automatic";
        if(DnsProfile.OFF.equals(key))return "off";
        if(DnsProfile.tier(key)>=0)return key;
        String name=key.toLowerCase(java.util.Locale.ROOT);
        for(String known:new String[]{"nextdns.io","adguard-dns.com"})if(name.endsWith("."+known))return "personal *."+known;
        return "personal";
    }
    // Other exception messages can quote typed coordinates or hostnames, so only types and frames are kept.
    static String describe(Throwable e){
        StringBuilder out=new StringBuilder();
        for(int depth=0;e!=null&&depth<4;depth++,e=e.getCause()){
            if(depth>0)out.append("\n    caused by ");
            out.append(e.getClass().getName());
            if(e instanceof Fault)out.append(": ").append(e.getMessage());
            int n=0;
            for(StackTraceElement at:e.getStackTrace()){
                if(n++==12)break;
                out.append("\n    at ").append(at);
            }
        }
        return out.toString();
    }
    static String tail(String text,int size){
        if(text.length()<=size)return text;
        int start=text.indexOf('\n',text.length()-size);
        return start<0?"":text.substring(start+1);
    }
}
