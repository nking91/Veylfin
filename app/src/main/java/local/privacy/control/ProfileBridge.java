// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.os.*;
import java.io.*;

// Only return the active profile category. No package names or profile IDs leave this service.
public final class ProfileBridge extends Binder {
    private static final String TOKEN="local.privacy.control.focus.v1";
    private int cached=-1,category=ProfilePolicy.UNKNOWN;
    private long expires;
    public ProfileBridge(){}
    static int read(IBinder binder)throws Exception{
        Parcel request=Parcel.obtain(),result=Parcel.obtain();
        try{
            request.writeInterfaceToken(TOKEN);
            if(!binder.transact(1,request,result,0))return ProfilePolicy.UNKNOWN;
            result.readException();return result.readInt();
        }finally{request.recycle();result.recycle();}
    }
    private int query(boolean focus,int id)throws Exception{
        ProcessBuilder command=focus?new ProcessBuilder("/system/bin/dumpsys","-t","2","window","displays"):
                                    new ProcessBuilder("/system/bin/cmd","user","list","-v");
        java.lang.Process child=command.start();
        try(BufferedReader in=new BufferedReader(new InputStreamReader(child.getInputStream()))){
            String line;int answer=ProfilePolicy.UNKNOWN;
            while((line=in.readLine())!=null){
                int n=focus?ProfilePolicy.focused(line,id):ProfilePolicy.classify(line,id);
                if(n==ProfilePolicy.UNKNOWN)continue;
                if(!focus)return n;
                if(answer!=ProfilePolicy.UNKNOWN&&answer!=n)return ProfilePolicy.UNKNOWN;
                answer=n;
            }
            return answer;
        }finally{child.destroyForcibly();}
    }
    private int current(int own)throws Exception{
        int k=query(true,own);
        if(k<100)return k;
        if(cached!=k||SystemClock.elapsedRealtime()>=expires){
            category=query(false,k-100);
            cached=k;expires=SystemClock.elapsedRealtime()+30000;
        }
        return category;
    }
    private final BridgeCaller caller=new BridgeCaller();
    @Override protected synchronized boolean onTransact(int code,Parcel p,Parcel r,int flags)throws RemoteException{
        if(code==16777115){caller.destroy();return true;}
        if(code!=1)return super.onTransact(code,p,r,flags);
        p.enforceInterface(TOKEN);caller.enforce();
        int value=ProfilePolicy.UNKNOWN;
        try{
            if(android.os.Process.myUid()==2000)value=current(Binder.getCallingUid()/100000);
        }catch(Exception ignored){}
        r.writeNoException();r.writeInt(value);return true;
    }
}
