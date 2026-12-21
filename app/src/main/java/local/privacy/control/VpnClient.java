// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.*;
import android.content.pm.*;
import android.net.VpnService;
import android.service.quicksettings.TileService;
import java.util.*;

final class VpnClient {
    static Set<String> installed(Context c){
        Set<String> result=new LinkedHashSet<>();
        for(ResolveInfo info:c.getPackageManager().queryIntentServices(new Intent(VpnService.SERVICE_INTERFACE),0)){
            ServiceInfo service=info.serviceInfo;
            if(service!=null&&"android.permission.BIND_VPN_SERVICE".equals(service.permission))
                result.add(service.packageName);
        }
        return result;
    }
    static List<ComponentName> tiles(Context c,String pkg){
        List<ComponentName> list=new ArrayList<>();
        if(pkg==null||pkg.isEmpty()||!installed(c).contains(pkg))return list;
        Intent intent=new Intent(TileService.ACTION_QS_TILE).setPackage(pkg);
        for(ResolveInfo info:c.getPackageManager().queryIntentServices(intent,0)){
            ServiceInfo service=info.serviceInfo;
            if(service!=null&&service.exported&&pkg.equals(service.packageName)&&
                "android.permission.BIND_QUICK_SETTINGS_TILE".equals(service.permission))
                list.add(new ComponentName(pkg,service.name));
        }
        return list;
    }
    static String label(Context c,String pkg){
        try{return c.getPackageManager().getApplicationLabel(c.getPackageManager().getApplicationInfo(pkg,0)).toString();}
        catch(Exception ignored){return pkg;}
    }
}
