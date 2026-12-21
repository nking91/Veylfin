// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.os.Binder;
import java.io.*;
import java.util.concurrent.TimeUnit;

// This object lives only as long as a non-daemon Shizuku user service.
final class BridgeCaller {
    private static final String APP="local.privacy.control.preview";
    private int owner=-1;
    void enforce(){
        int uid=Binder.getCallingUid();
        if(android.os.Process.myUid()!=2000||uid<10000)throw new SecurityException();
        if(owner==uid)return;
        if(owner!=-1)throw new SecurityException();
        Process child=null;
        try{
            child=new ProcessBuilder("/system/bin/cmd","package","list","packages","-U",
                    "--user",Integer.toString(uid/100000),APP).start();
            if(!child.waitFor(3,TimeUnit.SECONDS)||child.exitValue()!=0)throw new SecurityException();
            try(BufferedReader in=new BufferedReader(new InputStreamReader(child.getInputStream()))){
                String line;
                while((line=in.readLine())!=null){
                    if(line.trim().equals("package:"+APP+" uid:"+uid)){owner=uid;return;}
                }
            }
        }catch(IOException|InterruptedException e){throw new SecurityException();}
        finally{if(child!=null)child.destroyForcibly();}
        throw new SecurityException();
    }
    void destroy(){
        int uid=Binder.getCallingUid();
        if(uid!=2000&&uid!=0)enforce();
        System.exit(0);
    }
}
