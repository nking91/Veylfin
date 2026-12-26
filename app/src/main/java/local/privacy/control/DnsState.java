// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

// Preserve unset settings separately from an explicit Android mode.
final class DnsState {
    final String mode,host;
    DnsState(String mode,String host){
        if(!("off".equals(mode)||"opportunistic".equals(mode)||"hostname".equals(mode)||"null".equals(mode)))
            throw new IllegalArgumentException();
        // Android or another app may have stored a hostname that Veylfin itself would not accept.
        if(!host.isEmpty()&&!host.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,252}"))throw new IllegalArgumentException();
        this.mode=mode;this.host=host;
    }
    static DnsState parse(String s){
        int i=s.indexOf('|');
        if(i<0)throw new IllegalArgumentException();
        return new DnsState(s.substring(0,i),s.substring(i+1));
    }
    String encode(){return mode+"|"+host;}
    DnsState target(String server){
        if(DnsProfile.AUTO.equals(server))return new DnsState("opportunistic",host);
        if(DnsProfile.OFF.equals(server))return new DnsState("off","");
        return new DnsState("hostname",DnsProfile.normalize(server));
    }
    /** The state to return to later. A change made outside Veylfin becomes the new starting point. */
    static String original(String now,String saved,String expected){
        return saved.isEmpty()||!now.equals(expected)?now:saved;
    }
}
