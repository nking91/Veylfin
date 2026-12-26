// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import java.util.Locale;

public final class Appearance extends android.app.Application {
    static String choice(Context c){
        return c.getSharedPreferences("appearance",0).getString("locale","");
    }
    static Context localized(Context base){
        String system=Resources.getSystem().getConfiguration().getLocales().get(0).getLanguage();
        UiLanguage.english=UiLanguage.useEnglish(choice(base),system);
        Configuration config=new Configuration();
        config.setLocale(Locale.forLanguageTag(UiLanguage.english?"en":"ru"));
        return base.createConfigurationContext(config);
    }
    @Override public void onCreate(){
        super.onCreate();
        EventLog.init(this);
        localized(this);
    }
}
