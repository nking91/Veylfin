// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.os.*;
import java.io.*;
import java.util.concurrent.TimeUnit;
import rikka.shizuku.Shizuku;

// Shizuku user service that reads and replaces Android Private DNS. No shell interpreter or remote command strings.
public final class SystemBridge extends Binder {
    static final int VERSION=30;
    private static final int SNAPSHOT=11, REPLACE=12, WIFI=13, VPN_OFF=14;
    private static final String TOKEN="local.privacy.control.network.v2";
    private static final String MODE="private_dns_mode", HOST="private_dns_specifier";
    public SystemBridge(){}
    static boolean authorized(){
        try{return Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==0&&Shizuku.getUid()==2000;}
        catch(Exception e){return false;}
    }
    /** For the diagnostic log only. */
    static String access(){
        try{
            if(!Shizuku.pingBinder())return "not running";
            if(Shizuku.checkSelfPermission()!=0)return "permission missing";
            return Shizuku.getUid()==2000?"ready":"unsupported uid "+Shizuku.getUid();
        }catch(Exception e){return "unavailable";}
    }
    private static String request(IBinder b,int code,String value)throws Exception{
        Parcel p=Parcel.obtain(),r=Parcel.obtain();
        try{
            p.writeInterfaceToken(TOKEN);p.writeString(value);
            if(!b.transact(code,p,r,0))throw new LogText.Fault("bridge rejected request "+code);
            r.readException();
            boolean ok=r.readInt()==1;String answer=r.readString();
            if(!ok)throw new LogText.Fault(answer);
            return answer;
        }finally{p.recycle();r.recycle();}
    }
    static String snapshot(IBinder b)throws Exception{
        return DnsState.parse(request(b,SNAPSHOT,"")).encode();
    }
    static void replace(IBinder b,String before,String after)throws Exception{
        request(b,REPLACE,before+";"+after);
    }
    static void wifi(IBinder b,boolean on)throws Exception{request(b,WIFI,on?"on":"off");}
    static void dropVpn(IBinder b)throws Exception{request(b,VPN_OFF,"");}
    private static String exec(String... args)throws Exception{
        String step=args.length>3?args[1]+" "+args[3]:args[args.length-1];
        java.lang.Process p=new ProcessBuilder(args).redirectErrorStream(true).start();
        try{
            if(!p.waitFor(3,TimeUnit.SECONDS))throw new LogText.Fault("settings "+step+": timeout");
            try(BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream()))){
                String line=in.readLine();
                if(p.exitValue()==0)return line==null?"":line.trim();
                boolean denied=false;
                for(int i=0;line!=null&&i<8;i++,line=in.readLine())denied|=line.contains("SecurityException")||line.contains("Permission");
                throw new LogText.Fault("settings "+step+": exit "+p.exitValue()+(denied?", permission denied by the system":""));
            }
        }finally{p.destroyForcibly();}
    }
    private static DnsState state()throws Exception{
        String mode=get(MODE),host=get(HOST);
        try{return new DnsState(mode,host);}
        catch(IllegalArgumentException e){throw new LogText.Fault("unsupported Private DNS value in Android");}
    }
    private static void replace(String pair)throws Exception{
        String[] parts=pair.split(";",-1);
        if(parts.length!=2)throw new LogText.Fault("bad request");
        DnsState old=DnsState.parse(parts[0]),next=DnsState.parse(parts[1]);
        if(!state().encode().equals(parts[0]))throw new LogText.Fault("Private DNS changed during the request");
        try{
            if(!old.host.equals(next.host))set(HOST,next.host);
            if(!old.mode.equals(next.mode))set(MODE,next.mode);
        }catch(Exception e){
            try{if(get(HOST).equals(next.host)&&get(MODE).equals(old.mode))set(HOST,old.host);}
            catch(Exception ignored){}
            throw e;
        }
        if(!state().encode().equals(parts[1]))throw new LogText.Fault("Android did not keep the new Private DNS value");
    }
    private static String get(String key)throws Exception{return exec("/system/bin/settings","get","global",key);}
    private static void set(String key,String value)throws Exception{
        if("null".equals(value))exec("/system/bin/settings","delete","global",key);
        else exec("/system/bin/settings","put","global",key,value);
        if(!get(key).equals(value))throw new LogText.Fault("settings put "+key+": value not saved");
    }

    private static void wifi(String value)throws Exception{
        exec("/system/bin/svc","wifi","on".equals(value)?"enable":"disable");
    }
    private static void dropVpn()throws Exception{
        String pkg=vpnPackage();
        if(pkg.isEmpty())throw new LogText.Fault("no active VPN");
        if("com.tailscale.ipn".equals(pkg)){
            // A tile toggles state and could reconnect a tunnel just disconnected.
            exec("/system/bin/am","broadcast","-n","com.tailscale.ipn/.IPNReceiver",
                    "-a","com.tailscale.ipn.DISCONNECT_VPN");
            return;
        }
        String tile=vpnTile(pkg);
        if(!tile.isEmpty())exec("/system/bin/cmd","statusbar","click-tile",tile);
        else throw new LogText.Fault("VPN has no Quick Settings tile");
    }
    private static String vpnPackage()throws Exception{
        java.lang.Process p=new ProcessBuilder("/system/bin/dumpsys","-t","3","connectivity").start();
        try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))){
            String line;int uid=-1;
            while((line=in.readLine())!=null){
                if(!line.contains("VPN")||!line.contains("OwnerUid:"))continue;
                int i=line.indexOf("OwnerUid:");if(i<0)continue;
                String rest=line.substring(i+9).trim();
                int end=0;while(end<rest.length()&&Character.isDigit(rest.charAt(end)))end++;
                if(end>0){uid=Integer.parseInt(rest.substring(0,end));break;}
            }
            if(uid<0)return "";
            java.lang.Process q=new ProcessBuilder("/system/bin/cmd","package","list","packages","--uid",String.valueOf(uid)).start();
            try(java.io.BufferedReader pin=new java.io.BufferedReader(new java.io.InputStreamReader(q.getInputStream()))){
                String pl=pin.readLine();
                if(pl!=null&&pl.startsWith("package:")){
                    String name=pl.substring(8).trim();
                    int sp=name.indexOf(' ');
                    return sp>0?name.substring(0,sp):name;
                }
            }
            return "";
        }finally{p.destroyForcibly();}
    }
    private static String vpnTile(String pkg)throws Exception{
        java.lang.Process p=new ProcessBuilder("/system/bin/cmd","statusbar","get-tiles").redirectErrorStream(true).start();
        try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))){
            String line=in.readLine();
            if(line==null)return "";
            for(String part:line.split(",")){
                String t=part.trim();
                if(t.startsWith(pkg+"/"))return t;
            }
            return "";
        }finally{p.destroyForcibly();}
    }
    private final BridgeCaller caller=new BridgeCaller();
    @Override protected synchronized boolean onTransact(int code,Parcel p,Parcel r,int flags)throws RemoteException{
        if(code==16777115){caller.destroy();return true;}
        if(code!=SNAPSHOT&&code!=REPLACE&&code!=WIFI&&code!=VPN_OFF)return super.onTransact(code,p,r,flags);
        p.enforceInterface(TOKEN);caller.enforce();
        String value=p.readString(),answer="";
        boolean ok=false;
        try{
            if(android.os.Process.myUid()!=2000)throw new LogText.Fault("Shizuku is not in ADB mode");
            if(code==SNAPSHOT)answer=state().encode();
            else if(code==REPLACE)replace(value);
            else if(code==WIFI)wifi(value);
            else dropVpn();
            ok=true;
        }catch(LogText.Fault e){answer=e.getMessage();}
        catch(Exception e){answer="bridge "+e.getClass().getSimpleName();}
        r.writeNoException();r.writeInt(ok?1:0);r.writeString(answer);return true;
    }
}
