// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.os.*;
import java.io.*;
import java.util.concurrent.TimeUnit;

// Shizuku user service. No shell interpreter, remote command strings or diagnostic output.
public class SystemBridge extends Binder {
    static final int DISABLE=2, RESTORE=3, OWNER=4, READY=5, MATCH=6, NAME=7, SERVER=8, TILE=9, READ_MODE=10, SNAPSHOT=11, REPLACE=12;
    static final String TOKEN="local.privacy.control.network.v1";
    private static final String MODE="private_dns_mode", HOST="private_dns_specifier";
    public SystemBridge(){}
    static boolean call(IBinder b,int code,String host,int id,int uid) throws Exception {
        Parcel p=Parcel.obtain(),r=Parcel.obtain();
        try{
            p.writeInterfaceToken(TOKEN);p.writeString(host);p.writeInt(id);p.writeInt(uid);
            if(!b.transact(code,p,r,0))throw new IOException();
            r.readException();return r.readInt()==1;
        }finally{p.recycle();r.recycle();}
    }
    private static String exec(String... args)throws Exception{
        java.lang.Process p=new ProcessBuilder(args).redirectErrorStream(true).start();
        try{
            if(!p.waitFor(3,TimeUnit.SECONDS)||p.exitValue()!=0)throw new IOException();
            try(BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream()))){
                String line=in.readLine();return line==null?"":line.trim();
            }
        }finally{p.destroyForcibly();}
    }
    static String snapshot(IBinder b)throws Exception{
        return DnsState.parse(readString(b,SNAPSHOT)).encode();
    }
    static boolean replace(IBinder b,String before,String after)throws Exception{
        return call(b,REPLACE,before+";"+after,0,0);
    }
    private static String state()throws Exception{
        return new DnsState(get(MODE),get(HOST)).encode();
    }
    private static boolean replace(String pair)throws Exception{
        String[] parts=pair.split(";",-1);
        if(parts.length!=2)return false;
        DnsState old=DnsState.parse(parts[0]),next=DnsState.parse(parts[1]);
        if(!state().equals(parts[0]))return false;
        try{
            if(!old.host.equals(next.host))set(HOST,next.host);
            if(!old.mode.equals(next.mode))set(MODE,next.mode);
            return state().equals(parts[1]);
        }catch(Exception e){
            if(get(HOST).equals(next.host)&&get(MODE).equals(old.mode))set(HOST,old.host);
            throw e;
        }
    }
    private static String get(String key)throws Exception{return exec("/system/bin/settings","get","global",key);}
    private static void set(String key,String value)throws Exception{
        if("null".equals(value))exec("/system/bin/settings","delete","global",key);
        else exec("/system/bin/settings","put","global",key,value);
        if(!get(key).equals(value))throw new IOException();
    }
    static String currentWifi(IBinder b)throws Exception{return readString(b,NAME);}
    static String currentMode(IBinder b)throws Exception{return readString(b,READ_MODE);}
    static String currentServer(IBinder b)throws Exception{return readString(b,SERVER);}
    private static String readString(IBinder b,int code)throws Exception{
        Parcel p=Parcel.obtain(),r=Parcel.obtain();
        try{
            p.writeInterfaceToken(TOKEN);
            if(!b.transact(code,p,r,0))return "";
            r.readException();return r.readString();
        }finally{p.recycle();r.recycle();}
    }
    private static String wifi()throws Exception{
        java.lang.Process p=new ProcessBuilder("/system/bin/cmd","wifi","status").start();
        try{
            if(!p.waitFor(3,TimeUnit.SECONDS)||p.exitValue()!=0)return "";
            try(BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream()))){
                String line;
                while((line=in.readLine())!=null){
                    String name=NetworkRules.wifiName(line.trim());
                    if(!name.isEmpty())return name;
                }
                return "";
            }
        }finally{p.destroyForcibly();}
    }
    private static boolean owner(int id,int uid)throws Exception{
        java.lang.Process p=new ProcessBuilder("/system/bin/dumpsys","-t","3","connectivity").start();
        try(BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream()))){
            String line;
            while((line=in.readLine())!=null)if(NetworkRules.owns(line,id,uid))return true;
            return false;
        }finally{p.destroyForcibly();}
    }
    private final BridgeCaller caller=new BridgeCaller();
    @Override protected synchronized boolean onTransact(int code,Parcel p,Parcel r,int flags)throws RemoteException{
        if(code==16777115){caller.destroy();return true;}
        if(code<DISABLE||code>REPLACE)return super.onTransact(code,p,r,flags);
        p.enforceInterface(TOKEN);caller.enforce();
        if(this instanceof QuickBridge&&code!=NAME&&code!=SNAPSHOT&&code!=REPLACE)
            throw new SecurityException();
        if(code==SNAPSHOT){
            String value="";
            try{value=state();}catch(Exception ignored){}
            r.writeNoException();r.writeString(value);return true;
        }
        if(code==NAME||code==SERVER||code==READ_MODE){
            String name="";
            try{if(android.os.Process.myUid()==2000)name=code==NAME?wifi():code==READ_MODE?get(MODE):DnsProfile.normalize(get(HOST));}catch(Exception ignored){}
            r.writeNoException();r.writeString(name);return true;
        }
        String host=p.readString();int id=p.readInt(),uid=p.readInt();
        boolean ok=false;
        try{
            if(android.os.Process.myUid()!=2000)throw new SecurityException();
            switch(code){
                case REPLACE:ok=replace(host);break;

                case DISABLE:case RESTORE:
                    exec("/system/bin/svc","wifi",code==DISABLE?"disable":"enable");ok=true;break;
                case OWNER:ok=owner(id,uid);break;
                case MATCH:ok=NetworkRules.validName(host)&&host.equals(wifi());break;
                case TILE:
                    android.content.ComponentName tile=android.content.ComponentName.unflattenFromString(host);
                    if(tile!=null&&tile.getPackageName().matches("[A-Za-z0-9._]+")&&
                       tile.getClassName().matches("[A-Za-z0-9._$]+")){
                        exec("/system/bin/cmd","statusbar","click-tile",tile.flattenToString());
                        ok=true;
                    }
                    break;
                case READY:ok=true;break;
            }
        }catch(Exception ignored){}
        r.writeNoException();r.writeInt(ok?1:0);return true;
    }
}
