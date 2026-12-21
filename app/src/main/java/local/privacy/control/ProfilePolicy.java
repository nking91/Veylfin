// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import java.util.regex.*;

final class ProfilePolicy {
    static final int UNKNOWN=-1, PERSONAL=0, WORK=1, PRIVATE=2, SHELTER=3;
    private static final Pattern FOCUS=Pattern.compile("^\\s*mFocusedApp=ActivityRecord\\{[^}]*?\\bu(\\d+)\\s+([^/\\s}]+)/");
    private static final Pattern USER=Pattern.compile("^\\s*\\d+: id=(\\d+), name=.*?, type=(?:android\\.os\\.usertype\\.)?profile\\.(MANAGED|PRIVATE), flags=");
    static int focused(String line,int own){
        Matcher m=FOCUS.matcher(line);
        if(!m.find())return UNKNOWN;
        int uid=Integer.parseInt(m.group(1));
        if(uid!=own)return uid+100;
        return m.group(2).equals("net.typeblog.shelter")?SHELTER:PERSONAL;
    }
    static int classify(String line,int id){
        Matcher m=USER.matcher(line);
        if(!m.find()||Integer.parseInt(m.group(1))!=id)return UNKNOWN;
        return m.group(2).equals("MANAGED")?WORK:PRIVATE;
    }
    static boolean pause(int kind,boolean work,boolean space){
        if(!work&&!space)return false;
        if(kind==PERSONAL)return false;
        if(kind==WORK||kind==SHELTER)return work;
        if(kind==PRIVATE)return space;
        return true;
    }
}
