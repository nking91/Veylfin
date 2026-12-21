// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import static local.privacy.control.UiLanguage.tr;

import android.app.Activity;
import android.app.AlertDialog;
import org.json.*;
import java.util.*;
import android.location.*;
import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.Date;
import static android.net.NetworkCapabilities.*;

public final class MainActivity extends Activity {
    @Override protected void attachBaseContext(android.content.Context base){
        super.attachBaseContext(Appearance.localized(base));
    }

    private static final int BG=0xff0d0e12, CARD=0xff191b21,
        WHITE=0xfff2f5ff, MUTED=0xffced9ef, INK=0xff233149;
    private boolean flat(){return sea==SeaTheme.OBTAINIUM;}
    private final int[] fullIcons={R.drawable.ui_0,R.drawable.ui_1,R.drawable.ui_2,R.drawable.ui_3,R.drawable.ui_4,R.drawable.ui_5,R.drawable.ui_6,R.drawable.ui_7,R.drawable.ui_8,R.drawable.ui_9,R.drawable.ui_10,R.drawable.ui_11,R.drawable.ui_12,R.drawable.ui_13,R.drawable.ui_14,R.drawable.ui_15,R.drawable.dns_icon_6};
    private final int[] flatIcons={R.drawable.line_pin,R.drawable.line_map,R.drawable.line_tune,R.drawable.line_users,R.drawable.line_grid,R.drawable.line_target,R.drawable.line_globe,R.drawable.line_wifi,R.drawable.line_cell,R.drawable.line_shield,R.drawable.line_bolt,R.drawable.line_reload,R.drawable.line_search,R.drawable.line_star,R.drawable.line_lock,R.drawable.line_folder,R.drawable.line_server};
    private boolean comic(){return sea==SeaTheme.COMIC;}
    private final int[] comicIcons={R.drawable.comic_pin,R.drawable.comic_map,R.drawable.comic_tune,R.drawable.comic_users,R.drawable.comic_grid,R.drawable.comic_target,R.drawable.comic_globe,R.drawable.comic_wifi,R.drawable.comic_cell,R.drawable.comic_shield,R.drawable.comic_bolt,R.drawable.comic_reload,R.drawable.comic_search,R.drawable.comic_star,R.drawable.comic_lock,R.drawable.comic_folder,R.drawable.comic_server};
    private int comicIcon(int id){
        for(int i=0;i<fullIcons.length;i++)if(fullIcons[i]==id)return comicIcons[i];
        if(id==R.drawable.line_bell)return R.drawable.comic_bell;
        if(id==R.drawable.line_palette)return R.drawable.comic_palette;
        if(id==R.drawable.line_heart)return R.drawable.comic_heart;
        if(id==R.drawable.line_info)return R.drawable.comic_info;
        if(id==R.drawable.dns_icon_7)return R.drawable.comic_reload;
        return id;
    }
    private boolean outline(){return sea==SeaTheme.OUTLINE;}
    private final int[] outlineIcons={R.drawable.outline_pin,R.drawable.outline_map,R.drawable.outline_tune,R.drawable.outline_users,R.drawable.outline_grid,R.drawable.outline_target,R.drawable.outline_globe,R.drawable.outline_wifi,R.drawable.outline_cell,R.drawable.outline_shield,R.drawable.outline_bolt,R.drawable.outline_reload,R.drawable.outline_search,R.drawable.outline_star,R.drawable.outline_lock,R.drawable.outline_folder,R.drawable.outline_server};
    private int outlineIcon(int id){
        for(int i=0;i<fullIcons.length;i++)if(fullIcons[i]==id)return outlineIcons[i];
        if(id==R.drawable.line_bell)return R.drawable.outline_bell;
        if(id==R.drawable.line_palette)return R.drawable.outline_palette;
        if(id==R.drawable.line_heart)return R.drawable.outline_heart;
        if(id==R.drawable.line_info)return R.drawable.outline_info;
        if(id==R.drawable.dns_icon_7)return R.drawable.outline_reload;
        return id;
    }
    private void artwork(ImageView view,int id){
        if(outline()){view.setImageResource(outlineIcon(id));return;}
        if(comic()){view.setImageResource(comicIcon(id));return;}
        if(!flat()&&id==R.drawable.line_bell)id=R.drawable.ui_bell;
        if(flat()){
            for(int i=0;i<fullIcons.length;i++)if(fullIcons[i]==id){id=flatIcons[i];break;}
            boolean line=id==R.drawable.line_bell||id==R.drawable.line_palette||
                id==R.drawable.line_heart||id==R.drawable.line_info;
            for(int candidate:flatIcons)if(id==candidate)line=true;
            if(line){
                view.setBackground(shape(0xffb3c9ed,11));
                view.setColorFilter(0xff102f61);
                int pad=dp(6);view.setPadding(pad,pad,pad,pad);
            }
        }
        view.setImageResource(id);
    }
    private void section(String value){
        if(!flat())return;
        TextView label=text(body,0,16,WHITE);label.setText(value);
        label.setPadding(dp(4),dp(10),0,dp(9));
    }
    private int BLUE=0xffc7e4ff;
    private LinearLayout body,nav;
    private ScrollView scroll;
    private TextView stamp;
    private NetRow wifiRow,cellRow,vpnRow,dnsRow;
    private ConnectivityManager cm;
    private boolean registered,visible;
    private int tab;
    private int dp(int px){return Math.round(px*getResources().getDisplayMetrics().density);}
    private SeaTheme sea;
    private Glass glass(int kind){return new Glass(kind,getResources().getDisplayMetrics().density,sea);}
    private final class Sheet extends AlertDialog.Builder{
        Sheet(Activity a){super(a);}
        @Override public AlertDialog create(){
            AlertDialog d=super.create();
            Window w=d.getWindow();
            if(w!=null){
                w.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(glass(Glass.MODAL),dp(10)));
                w.setDimAmount(.5f);
                if(getPreferences(MODE_PRIVATE).getBoolean("secure",true))w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            return d;
        }
    }
    private GradientDrawable shape(int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
    }
    private LinearLayout stack(LinearLayout parent,boolean row){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(l,-1,-2);return l;
    }
    private TextView text(LinearLayout parent,int id,int size,int color){
        TextView t=new TextView(this);if(id!=0)t.setText(id);
        if(comic()&&size>=18)t.setTypeface(android.graphics.Typeface.create("sans-serif-condensed",3));
        t.setTextSize(size);t.setTextColor(outline()?(color==WHITE?0xffffffff:color==MUTED?0xffbbbbbb:color):color);t.setPadding(0,dp(4),0,dp(4));
        parent.addView(t,-1,-2);return t;
    }
    private LinearLayout card(int color){
        LinearLayout c=stack(body,false);c.setBackground(glass(Glass.PANEL));
        c.setPadding(dp(18),dp(13),dp(18),dp(13));
        ((LinearLayout.LayoutParams)c.getLayoutParams()).bottomMargin=dp(12);return c;
    }
    private RippleDrawable feedback(int normal,int pressed,int wave){
        StateListDrawable fill=new StateListDrawable();
        fill.addState(new int[]{android.R.attr.state_pressed},shape(comic()&&normal==BLUE?0xffffa542:sea==SeaTheme.OCEAN?pressed:sea.panel,22));
        fill.addState(new int[]{android.R.attr.state_focused},shape(comic()&&normal==BLUE?0xffffa542:sea==SeaTheme.OCEAN?pressed:sea.panel,22));
        android.graphics.drawable.Drawable base=normal==BLUE?glass(Glass.PRIMARY):
            normal==0xff263a58?glass(Glass.SELECTED):
            normal==0xff1d2029||normal==INK?glass(Glass.SECONDARY):
            shape(normal==CARD||normal==BG||normal==0xff14161d?0:normal,22);
        fill.addState(new int[0],base);
        return new RippleDrawable(ColorStateList.valueOf(wave),fill,shape(WHITE,22));
    }
    private void tap(View v){
        // No ignore flags. Android controls whether touch feedback is enabled.
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }
    private Switch toggle(LinearLayout parent,int label,boolean initial){
        Switch sw=new Switch(this);
        if(outline()){
            sw.setThumbTintList(OutlineStyle.CONTROLS);
            sw.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{0xff80242b,0xff484848}));
        }
        sw.setText(label);sw.setTextColor(WHITE);sw.setTextSize(17);
        sw.setMinHeight(dp(48));sw.setChecked(initial);sw.setSwitchPadding(dp(10));
        sw.setBackground(feedback(INK,0xff304c78,0x55ffffff));
        sw.setPadding(dp(8),dp(6),dp(8),dp(6));
        parent.addView(sw,-1,-2);return sw;
    }
    private void protect(boolean enabled){
        if(enabled)getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }
    private Button button(LinearLayout parent,int id,boolean selected,View.OnClickListener action){
        Button b=new Button(this);b.setAllCaps(false);if(comic())b.setTypeface(android.graphics.Typeface.create("sans-serif-condensed",3));b.setText(id);b.setTextSize(parent==nav?13:15);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(48));b.setPadding(dp(5),dp(7),dp(5),dp(7));
        b.setTextColor(selected?((flat()||outline())?WHITE:0xff102340):outline()?0xffffffff:BLUE);b.setBackgroundTintList(null);
        b.setBackground(selected?feedback(BLUE,0xff84aff7,0x60214172)
                                :feedback(0xff1d2029,0xff364965,0x6097bdff));
        if(id==R.string.less||id==R.string.more){
            b.setTextSize(23);
            b.setContentDescription(getString(id==R.string.less?R.string.zoom_out:R.string.zoom_in));
        }
        b.setOnClickListener(v->{tap(v);action.onClick(v);});
        LinearLayout.LayoutParams lp=parent.getOrientation()==LinearLayout.HORIZONTAL?
          new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(2),dp(3),dp(2),dp(3));parent.addView(b,lp);return b;
    }
    private void info(int title,int msg){
        LinearLayout c=card(CARD),line=stack(c,true);
        badge(line,title==R.string.local?R.drawable.ui_14:title==R.string.data?R.drawable.dns_icon_6:R.drawable.ui_9);
        text(line,title,18,WHITE);text(c,msg,15,MUTED);
    }
    private static final String SETUP_STAGE="setupStage", DEFERRED="setupLater";
    private static final int ASK_PRECISE=101, ASK_NOTICES=102, ASK_BRIDGE=103;
    private Welcome welcome;

    private int setupStage(){
        android.content.SharedPreferences prefs=getPreferences(MODE_PRIVATE);
        if(prefs.contains(SETUP_STAGE))return prefs.getInt(SETUP_STAGE,SetupFlow.WELCOME);
        int stage=SetupFlow.WELCOME;
        try{
            android.content.pm.PackageInfo info=getPackageManager().getPackageInfo(getPackageName(),0);
            stage=SetupFlow.initial(info.firstInstallTime,info.lastUpdateTime);
        }catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
        prefs.edit().putInt(SETUP_STAGE,stage).apply();
        return stage;
    }
    private void restartWelcome(){
        getPreferences(MODE_PRIVATE).edit().putInt(SETUP_STAGE,SetupFlow.WELCOME).remove(DEFERRED).apply();
        recreate();
    }
    private final class Welcome {
        private int stage,later;
        private SetupFlow.Step current;
        private boolean done;
        Welcome(int stage){
            this.stage=stage;
            later=getPreferences(MODE_PRIVATE).getInt(DEFERRED,0);
        }
        private void go(int page){
            if(done)return;
            stage=page;
            getPreferences(MODE_PRIVATE).edit().putInt(SETUP_STAGE,page).putInt(DEFERRED,later).apply();
            render();
        }
        private void back(){
            if(stage==SetupFlow.WELCOME)finish();
            else {later=0;go(stage-1);}
        }
        private boolean ready(SetupFlow.Step s){
            try{
                return switch(s){
                    case MOCK -> CzechService.selected(MainActivity.this);
                    case LOCATION -> getSystemService(LocationManager.class).isLocationEnabled();
                    case PRECISE -> granted(ACCESS_FINE_LOCATION);
                    case NOTIFICATIONS -> noticesReady();
                    case USAGE -> CzechService.usage(MainActivity.this);
                    case BRIDGE -> NetworkService.authorized();
                };
            }catch(RuntimeException ignored){return false;}
        }
        private void check(){
            if(done||isFinishing()||isDestroyed()||stage!=SetupFlow.ACCESS)return;
            int grants=0;
            for(SetupFlow.Step s:SetupFlow.Step.values())if(ready(s))grants|=SetupFlow.bit(s);
            SetupFlow.Step next=SetupFlow.next(grants,later);
            if(next==null){
                done=true;
                getPreferences(MODE_PRIVATE).edit().putInt(SETUP_STAGE,SetupFlow.COMPLETE).remove(DEFERRED).apply();
                recreate();
                return;
            }
            current=next;
            permissionPage();
        }
        private void languageButton(LinearLayout parent){
            String name=UiLanguage.english?"English":"Русский";
            LinearLayout chip=stack(parent,true);
            chip.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
            chip.setMinimumHeight(dp(48));
            chip.setPadding(dp(12),dp(4),dp(12),dp(4));
            chip.setBackground(feedback(0xff1d2029,0xff364965,0x5597bdff));
            ImageView globe=new ImageView(MainActivity.this);
            artwork(globe,R.drawable.ui_6);
            chip.addView(globe,dp(26),dp(26));
            TextView label=text(chip,0,15,WHITE);
            label.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
            label.setPadding(dp(7),0,0,0);
            label.setText(name+"  ▾");
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            chip.setContentDescription(tr("Выбрать язык","Choose language")+", "+name);
            chip.setFocusable(true);
            chip.setOnClickListener(v->{tap(v);languagePicker();});
        }
        private LinearLayout page(int icon,String progress,String title,String content){
            body.removeAllViews();
            scroll.scrollTo(0,0);
            LinearLayout panel=card(CARD);
            panel.setPadding(dp(22),dp(25),dp(22),dp(20));
            android.content.res.Configuration config=getResources().getConfiguration();
            boolean first=stage==SetupFlow.WELCOME;
            boolean compact=first&&(config.screenWidthDp<360||config.fontScale>1.15f);
            if(compact){
                LinearLayout tools=stack(panel,true);
                tools.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
                tools.setPadding(0,0,0,dp(10));
                languageButton(tools);
            }
            LinearLayout top=stack(panel,true);
            ImageView image=new ImageView(MainActivity.this);
            if(icon==R.mipmap.angler_fish)image.setImageResource(icon);else artwork(image,icon);
            top.addView(image,dp(54),dp(54));
            TextView counter=text(top,0,15,BLUE);
            counter.setPadding(dp(14),0,0,0);
            counter.setText(first&&!compact?"1 / 2":progress);
            if(first&&!compact){
                counter.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
                languageButton(top);
            }
            TextView headline=text(panel,0,26,WHITE);
            headline.setPadding(0,dp(20),0,dp(10));headline.setText(title);
            headline.setAccessibilityHeading(true);
            panel.setAccessibilityPaneTitle(title);
            paragraph(panel,content);
            return panel;
        }
        private void paragraph(LinearLayout panel,String value){
            TextView line=text(panel,0,16,MUTED);
            line.setLineSpacing(dp(3),1f);line.setText(value);
            line.setPadding(0,dp(4),0,dp(17));
        }
        private void action(LinearLayout panel,String label,boolean primary,Runnable work){
            Button b=button(panel,android.R.string.ok,primary,v->{
                if(!done&&panel.getParent()==body)work.run();
            });
            b.setText(label);
        }
        private void render(){
            if(stage==SetupFlow.WELCOME){
                LinearLayout p=page(R.mipmap.angler_fish,"Veylfin   ·   1 / 2",
                    tr("Добро пожаловать в Veylfin","Welcome to Veylfin"),
                    tr("Решай, какое местоположение показывать приложениям и как телефон подключается к сети.",
                       "Choose what location apps see and how your phone connects to the network."));
                menuNote(p,R.drawable.ui_0,tr("Подмена GPS","Mock GPS"),
                    tr("Выбери точку на карте. После запуска приложения смогут получать её координаты вместо твоих.",
                       "Pick a point on the map. Once you start mock GPS, apps can receive those coordinates instead of yours."));
                menuNote(p,R.drawable.ui_6,tr("Управление сетью","Network controls"),
                    tr("Настрой, когда использовать Wi-Fi, VPN и частный DNS. Например, на незнакомой сети можно сохранить VPN.",
                       "Set rules for Wi-Fi, VPN and Private DNS. For example, keep your VPN connected on unfamiliar Wi-Fi."));
                action(p,tr("Далее","Next"),true,()->go(SetupFlow.PRIVACY));
            }else if(stage==SetupFlow.PRIVACY){
                LinearLayout p=page(R.drawable.ui_14,"Veylfin   ·   2 / 2",
                    tr("Как защищаются данные","How your data is protected"),
                    tr("Veylfin хранит выбранные точки и правила на телефоне в зашифрованном виде. История перемещений не записывается.",
                       "Veylfin encrypts saved places and rules on your device. It does not record your location history."));
                paragraph(p,tr("Подмена действует на весь телефон. Во время паузы приложения с доступом к геолокации могут увидеть настоящее место. Подмена GPS не скрывает IP-адрес.",
                    "Mock GPS applies across the device. While paused, apps with location access can see your real location. Mock GPS does not hide your IP address."));
                paragraph(p,tr("Дальше ты сам выдашь нужные доступы. Любой шаг можно отложить и вернуться к нему через замок. Подмена и правила запускаются отдельно.",
                    "Next, choose which permissions to grant. You can defer any step and return via the lock icon. Start mock GPS and network rules separately."));
                action(p,tr("Настроить разрешения","Set up permissions"),true,()->go(SetupFlow.ACCESS));
                action(p,tr("Назад","Back"),false,this::back);
            }else check();
        }
        private void menuNote(LinearLayout panel,int icon,String title,String content){
            LinearLayout row=stack(panel,true);badge(row,icon);text(row,0,18,WHITE).setText(title);
            paragraph(panel,content);
        }
        private void step(int icon,String title,String why,String how,String label,Runnable task){
            SetupFlow.Step step=current;
            LinearLayout p=page(icon,tr("Доступы","Permissions")+"   ·   "+(step.ordinal()+1)+" / "+SetupFlow.Step.values().length,title,why);
            paragraph(p,how);
            action(p,label,true,()->{if(ready(step))check();else task.run();});
            action(p,tr("Настроить позже","Set up later"),false,()->{
                later|=SetupFlow.bit(step);go(SetupFlow.ACCESS);
            });
        }
        private void settings(Intent intent,String fallback){
            try{startActivity(intent.setPackage("com.android.settings"));}
            catch(RuntimeException e){open(fallback);}
        }
        private void permissionPage(){
            boolean preciseAsked=getPreferences(MODE_PRIVATE).getBoolean("askedPrecise",false);
            boolean askNotices=android.os.Build.VERSION.SDK_INT>=33&&!granted(android.Manifest.permission.POST_NOTIFICATIONS)
                &&!getPreferences(MODE_PRIVATE).getBoolean("askedNotices",false);
            String settingsLabel=tr("Открыть настройки","Open settings");
            String allow=tr("Разрешить","Allow");
            switch(current){
                case MOCK -> step(R.drawable.ui_0,tr("Выбери Veylfin для подмены","Select Veylfin for mock GPS"),
                    tr("Так Android узнает, какое приложение может задавать координаты.",
                       "This tells Android which app may provide mock locations."),
                    tr("В разделе «Для разработчиков» нажми «Выбрать приложение для фиктивных местоположений» → Veylfin. Вернись сюда.\n\nЕсли раздел скрыт, открой «О телефоне» и нажми «Номер сборки» 7 раз.",
                       "In Developer options, tap Select mock location app → Veylfin. Then return here.\n\nIf Developer options is hidden, open About phone and tap Build number seven times."),
                    tr("Для разработчиков","Developer options"),MainActivity.this::developerSettings);
                case LOCATION -> step(R.drawable.ui_1,tr("Включи геолокацию","Turn on location"),
                    tr("Для работы с координатами нужна включённая служба геолокации Android.",
                       "Android location services must be on for mock GPS to work."),
                    tr("Включи «Использовать местоположение» и вернись в Veylfin.",
                       "Turn on Use location, then return to Veylfin."),settingsLabel,()->open(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                case PRECISE -> step(R.drawable.ui_5,tr("Точная геопозиция","Precise location"),
                    tr("Этот доступ нужен для службы подмены GPS и проверки координат.",
                       "Veylfin needs this permission to run mock GPS and check coordinates."),
                    preciseAsked?tr("Открой «Разрешения» → «Местоположение». Разреши доступ при использовании приложения и включи точную геопозицию.",
                       "Open Permissions → Location. Allow access while using the app and enable precise location."):
                       tr("Выбери «Точное» и «При использовании приложения».",
                       "Select Precise and While using the app."),preciseAsked?settingsLabel:allow,()->{
                        if(preciseAsked)settings(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())),Settings.ACTION_APPLICATION_SETTINGS);
                        else{
                            getPreferences(MODE_PRIVATE).edit().putBoolean("askedPrecise",true).apply();
                            requestPermissions(new String[]{ACCESS_FINE_LOCATION,ACCESS_COARSE_LOCATION},ASK_PRECISE);
                        }
                    });
                case NOTIFICATIONS -> step(R.drawable.line_bell,tr("Уведомления","Notifications"),
                    tr("В уведомлении видно, когда работает подмена GPS. Оттуда её можно остановить.",
                       "A notification shows when mock GPS is running and lets you stop it."),
                    askNotices?tr("В окне Android нажми «Разрешить».","Tap Allow in the Android prompt."):
                       tr("Включи уведомления Veylfin и категорию подмены GPS, если она есть.",
                       "Enable notifications for Veylfin and the mock GPS channel if listed."),askNotices?allow:settingsLabel,()->{
                        if(askNotices){
                            getPreferences(MODE_PRIVATE).edit().putBoolean("askedNotices",true).apply();
                            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},ASK_NOTICES);
                        }else settings(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()),Settings.ACTION_SETTINGS);
                    });
                case USAGE -> step(R.drawable.ui_4,tr("Статистика использования","Usage access"),
                    tr("Для исключений Veylfin определяет, какое приложение на экране. Android даёт доступ к истории использования приложений.",
                       "For app exceptions, Veylfin checks which app is on screen. Android grants access to app usage history."),
                    tr("Выбери Veylfin → «Разрешить доступ» и вернись. Если исключения не нужны, отложи шаг.",
                       "Select Veylfin, enable usage access and return. Skip this step if you don’t use app exceptions."),
                    settingsLabel,()->settings(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS,Uri.parse("package:"+getPackageName())),Settings.ACTION_USAGE_ACCESS_SETTINGS));
                case BRIDGE -> bridgePage();
            }
        }
        private boolean canRequestBridge(){
            try{return rikka.shizuku.Shizuku.pingBinder()&&rikka.shizuku.Shizuku.getUid()==2000
                &&rikka.shizuku.Shizuku.checkSelfPermission()!=0;}
            catch(Exception e){return false;}
        }
        private void bridgePage(){
            boolean request=canRequestBridge();
            Intent launch=getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
            step(R.drawable.ui_10,tr("Доступ через Shizuku","Shizuku access"),
                tr("Для сетевых правил и исключений профилей нужны широкие права ADB. Они позволяют менять системные настройки Wi-Fi и DNS.",
                   "Network rules and profile exceptions need broad ADB privileges. These allow changes to system Wi-Fi and DNS settings."),
                request?tr("Разреши Veylfin доступ в окне Shizuku.","Allow Veylfin in the Shizuku prompt."):
                launch==null?tr("Shizuku не найден. Установи его отдельно для этих функций или отложи шаг.",
                    "Shizuku was not found. Install it separately for these features or skip this step."):
                    tr("Запусти Shizuku в режиме ADB без root и вернись. Если доступ заблокирован, разреши Veylfin в списке приложений Shizuku.",
                       "Start Shizuku in ADB mode without root and return. If blocked, allow Veylfin in Shizuku’s app list."),
                request?tr("Разрешить доступ","Grant access"):launch==null?tr("Проверить снова","Check again"):tr("Открыть Shizuku","Open Shizuku"),()->{
                    try{
                        if(canRequestBridge())rikka.shizuku.Shizuku.requestPermission(ASK_BRIDGE);
                        else if(launch!=null)startActivity(launch);
                        else check();
                    }catch(Exception e){message(tr("Проверь запуск Shizuku","Check that Shizuku is running"));check();}
                });
        }
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);rikka.shizuku.Shizuku.addRequestPermissionResultListener(shizResult);
        try{sea=SeaTheme.valueOf(getPreferences(MODE_PRIVATE).getString("seaTheme","OCEAN"));}
        catch(IllegalArgumentException ex){sea=SeaTheme.OCEAN;}
        BLUE=sea.accent;
        protect(getPreferences(MODE_PRIVATE).getBoolean("secure",true));
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(glass(Glass.SKY));
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
        });
        getWindow().setStatusBarColor(sea.top);getWindow().setNavigationBarColor(sea.bottom);
        setContentView(root);
        LinearLayout header=stack(root,true);header.setPadding(dp(18),dp(12),dp(12),dp(8));
        heading=text(header,0,21,WHITE);heading.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        if(!comic())heading.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
        FrameLayout indicator=new FrameLayout(this);
        header.addView(indicator,dp(48),dp(48));
        ImageView shieldIcon=new ImageView(this);artwork(shieldIcon,R.drawable.ui_14);
        indicator.addView(shieldIcon,new FrameLayout.LayoutParams(dp(35),dp(35),Gravity.CENTER));
        accessDot=new TextView(this);accessDot.setTextSize(13);accessDot.setGravity(Gravity.CENTER);
        accessDot.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        indicator.addView(accessDot,new FrameLayout.LayoutParams(dp(21),dp(21),Gravity.END|Gravity.BOTTOM));
        indicator.setOnClickListener(v->{tap(v);accessDialog();});
        indicator.setContentDescription(tr("Доступы","Permissions"));
        accessDot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        gear=new ImageButton(this);
        gear.setBackground(feedback(BG,INK,0x55ffffff));gear.setPadding(dp(6),dp(6),dp(6),dp(6));gear.setScaleType(ImageView.ScaleType.FIT_CENTER);
        gear.setOnClickListener(v->{tap(v);show(tab==0||tab==4||tab==5?2:0);});header.addView(gear,dp(48),dp(48));
        scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);scroll.addView(body,-1,-2);
        body.setPadding(dp(16),dp(4),dp(16),dp(16));
        nav=stack(root,true);nav.setPadding(dp(8),dp(6),dp(8),dp(10));
        nav.setVisibility(View.GONE);cm=getSystemService(ConnectivityManager.class);
        int stage=setupStage();
        if(stage!=SetupFlow.COMPLETE){
            tab=-1;
            header.setVisibility(View.GONE);
            scroll.setFillViewport(true);
            body.setGravity(Gravity.CENTER_VERTICAL);
            body.setPadding(dp(18),dp(24),dp(18),dp(24));
            welcome=new Welcome(stage);
            welcome.render();
            return;
        }
        show(state!=null&&state.getBoolean("settings")?2:0);
    }
    private Place chosen=Place.DEFAULT,draft;
    private Atlas atlas;
    private EditText titleField,query;
    private TextView draftLine;
    private int searchId;
    private void say(int id){Toast.makeText(this,id,Toast.LENGTH_LONG).show();}
    private boolean editable(){
        if(CzechService.running||CzechService.pending(this)){say(R.string.stop_first);return false;}
        return true;
    }
    private EditText input(LinearLayout l,int hint){
        EditText e=new EditText(this);e.setHint(hint);e.setSingleLine(true);e.setTextColor(WHITE);
        e.setSaveEnabled(false);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        e.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(180)});
        l.addView(e,-1,-2);return e;
    }
    private void preview(Place p){
        draft=p;draftLine.setText(p.coords());titleField.setText(p.name);
        if(atlas!=null)atlas.focus(p);
        searchId++;
    }
    private Place named(){return new Place(draft.lat,draft.lon,titleField.getText().toString());}
    private void setTarget(Place p){
        if(!editable())return;
        try{
            Vault.save(this,Vault.load(this).put("target",Vault.pack(p)));
            chosen=p;show(0);
        }catch(Exception e){say(R.string.vault_error);}
    }
    private void favorites(boolean add){
        try{
            JSONObject data=Vault.load(this);
            JSONArray fav=data.optJSONArray("fav");if(fav==null)fav=new JSONArray();
            if(add){
                Place p=named();
                for(int i=fav.length()-1;i>=0;i--)if(Vault.read(fav.getJSONArray(i)).coords().equals(p.coords()))fav.remove(i);
                fav.put(Vault.pack(p));Vault.save(this,data.put("fav",fav));say(R.string.saved);return;
            }
            if(fav.length()==0){say(R.string.empty_fav);return;}
            List<Place> found=new ArrayList<>();
            for(int i=0;i<fav.length();i++)found.add(Vault.read(fav.getJSONArray(i)));
            listPlaces(found,true);
        }catch(Exception e){say(R.string.vault_error);}
    }
    private void listPlaces(List<Place> found,boolean favorites){
        if(found.isEmpty()){say(R.string.no_matches);return;}
        String[] names=new String[found.size()];
        for(int i=0;i<names.length;i++)names[i]=found.get(i).toString();
        new Sheet(this).setTitle(favorites?R.string.favorites:R.string.pick)
          .setItems(names,(dialog,i)->{
            Place p=found.get(i);
            if(!favorites){preview(p);return;}
            new Sheet(this).setMessage(names[i])
              .setPositiveButton(R.string.pick,(d,k)->preview(p))
              .setNegativeButton(android.R.string.cancel,null)
              .setNeutralButton(R.string.remove,(d,k)->{
                try{
                    JSONObject o=Vault.load(this);JSONArray a=o.getJSONArray("fav");
                    a.remove(i);Vault.save(this,o);say(R.string.saved);
                }catch(Exception e){say(R.string.vault_error);}
              }).show();
          }).show();
    }
    private void localFind(){
        String s=query.getText().toString().trim();
        if(s.isEmpty()){say(R.string.query_hint);return;}
        try{preview(Place.parse(s,""));return;}catch(IllegalArgumentException ignored){}
        List<Place> result=new ArrayList<>();
        if(atlas!=null)for(int i=0;i<atlas.keys.size();i++)
            if(atlas.keys.get(i).contains(s.toLowerCase(java.util.Locale.ROOT)))result.add(atlas.cities.get(i));
        listPlaces(result,false);
    }
    private void onlineFind(){
        final String s=query.getText().toString().trim();
        if(s.isEmpty()){say(R.string.query_hint);return;}
        if(!Geocoder.isPresent()){say(R.string.no_matches);return;}
        if(!visible)return;
        new Sheet(this).setMessage(R.string.query_consent)
          .setNegativeButton(android.R.string.cancel,null)
          .setPositiveButton(R.string.once,(dialog,j)->{
            int id=++searchId;say(R.string.resolving);
            Geocoder g=new Geocoder(getApplicationContext(),java.util.Locale.getDefault());
            new Thread(()->{
                List<Place> found=new ArrayList<>();
                try{
                    List<Address> list=g.getFromLocationName(s,8);
                    if(list!=null)for(Address a:list)if(a.hasLatitude()&&a.hasLongitude())
                        found.add(new Place(a.getLatitude(),a.getLongitude(),a.getAddressLine(0)==null?s:a.getAddressLine(0)));
                }catch(Exception ignored){}
                main.post(()->{if(visible&&tab==3&&id==searchId&&!isFinishing())listPlaces(found,false);});
            },"PlaceSearch").start();
          }).show();
    }
    private void mapTab(){
        LinearLayout c=card(CARD);
        LinearLayout search=stack(c,true);badge(search,R.drawable.ui_12);
        query=input(search,R.string.query_hint);
        query.setOnEditorActionListener((v,a,e)->{localFind();return true;});
        LinearLayout r=stack(c,true);
        button(r,R.string.offline_find,true,v->localFind());
        button(r,R.string.online_find,false,v->onlineFind());
        draftLine=text(c,0,17,BLUE);
        try{
            atlas=new Atlas(this,chosen,this::preview);
            atlas.setContentDescription(getString(R.string.map_help));
            c.addView(atlas,-1,dp(232));
        }catch(Exception e){atlas=null;say(R.string.map_error);}
        r=stack(c,true);
        button(r,R.string.less,false,v->{if(atlas!=null)atlas.zoom(.5);});
        button(r,R.string.czech,false,v->preview(Place.DEFAULT));
        button(r,R.string.more,false,v->{if(atlas!=null)atlas.zoom(2);});
        text(c,R.string.map_help,13,MUTED);
        titleField=input(c,R.string.label);preview(chosen);
        button(c,R.string.apply_point,true,v->setTarget(named()));
        r=stack(c,true);
        button(r,R.string.star,false,v->favorites(true));
        menu(c,R.drawable.ui_13,getString(R.string.favorites),()->favorites(false));
    }
    private TextView heading;
    private ImageButton gear;
    private boolean appsOpen,networkOpen;
    private LinearLayout fold(LinearLayout parent,String title,boolean apps){
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        TextView toggle=menu(parent,apps?R.drawable.ui_4:R.drawable.ui_10,title,()->{
            if(apps){appsOpen=!appsOpen;if(appsOpen&&panel.getChildCount()==0)ruleCard(panel);}
            else networkOpen=!networkOpen;
            reveal(panel,apps?appsOpen:networkOpen);
        });
        parent.addView(panel,-1,-2);panel.setTag(toggle);
        reveal(panel,apps?appsOpen:networkOpen);
        return panel;
    }
    private void reveal(LinearLayout panel,boolean open){
        TextView arrow=(TextView)panel.getTag();
        panel.setVisibility(open?View.VISIBLE:View.GONE);
        arrow.setText(open?"⌄":"›");
        if(android.os.Build.VERSION.SDK_INT>=30)
            ((View)arrow.getParent()).setStateDescription(open?tr("Развёрнуто","Expanded"):tr("Свёрнуто","Collapsed"));
    }
    private TextView menu(LinearLayout parent,int icon,String title,Runnable run){
        LinearLayout line=stack(parent,true);
        line.setMinimumHeight(dp(58));line.setPadding(dp(4),dp(7),dp(8),dp(7));
        line.setBackground(feedback(CARD,0xff32496b,0x55ffffff));
        line.setFocusable(true);line.setOnClickListener(v->{tap(v);run.run();});
        badge(line,icon);
        TextView name=text(line,0,17,WHITE);name.setText(title);
        name.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=text(line,0,23,MUTED);arrow.setText("›");
        arrow.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return arrow;
    }
    private void appList(LinearLayout c){
        try{
            JSONObject data=Vault.load(this);
            Set<String> selected=Vault.apps(data);
            int[] mode={data.optBoolean("allApps",selected.isEmpty())?0:data.optBoolean("startOn",false)?2:1};
            String[] labelsMode={tr("Всегда","Always"),tr("Кроме выбранных","Except selected"),tr("Только для выбранных","Only selected")};
            RadioGroup group=new RadioGroup(this);c.addView(group,-1,-2);
            for(int i=0;i<3;i++){
                RadioButton r=new RadioButton(this);if(outline())r.setButtonTintList(OutlineStyle.CONTROLS);r.setId(View.generateViewId());
                r.setText(labelsMode[i]);r.setTextColor(WHITE);r.setTextSize(16);r.setMinHeight(dp(48));
                group.addView(r,-1,-2);if(mode[0]==i)group.check(r.getId());
            }
            text(c,0,13,MUTED).setText(tr("Исключения профилей действуют отдельно. При паузе реальные координаты доступны всему телефону.","Profile exceptions apply separately. Your real location is available device-wide while paused."));
            LinearLayout selection=stack(c,false);
            TextView desc=text(selection,0,15,BLUE);
            Runnable explain=()->{
                desc.setText(mode[0]==1?tr("Отключать подмену для","Disable mock location for"):tr("Включать подмену для","Enable mock location for"));
                selection.setVisibility(mode[0]==0?View.GONE:View.VISIBLE);
            };
            group.setOnCheckedChangeListener((w,id)->{tap(w);mode[0]=w.indexOfChild(w.findViewById(id));explain.run();});
            explain.run();
            EditText search=input(selection,R.string.search_apps);
            android.content.pm.PackageManager pm=getPackageManager();
            Map<String,android.content.pm.ResolveInfo> icons=new HashMap<>();
            Map<String,String> labels=new HashMap<>();
            for(String key:selected)labels.put(key,key);
            for(android.content.pm.ResolveInfo a:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
                String key=a.activityInfo.packageName;
                if(!key.equals(getPackageName())){icons.put(key,a);labels.put(key,a.loadLabel(pm).toString());}
            }
            List<String> all=new ArrayList<>(labels.keySet());
            all.sort((a,b)->selected.contains(a)!=selected.contains(b)?(selected.contains(a)?-1:1):labels.get(a).compareToIgnoreCase(labels.get(b)));
            ArrayList<String> items=new ArrayList<>(all);
            TextView count=text(selection,0,14,BLUE);
            Runnable update=()->count.setText(tr("Выбрано · ","Selected · ")+selected.size());update.run();
            ListView list=new ListView(this);list.setDividerHeight(0);
            BaseAdapter adapter=new BaseAdapter(){
                public int getCount(){return items.size();}
                public String getItem(int i){return items.get(i);}
                public long getItemId(int i){return i;}
                public View getView(int i,View old,ViewGroup parent){
                    String key=getItem(i);
                    LinearLayout row=new LinearLayout(MainActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(0,dp(8),0,dp(8));
                    ImageView icon=new ImageView(MainActivity.this);
                    if(icons.containsKey(key))icon.setImageDrawable(icons.get(key).loadIcon(pm));
                    row.addView(icon,dp(36),dp(36));LinearLayout names=stack(row,false);
                    names.setPadding(dp(10),0,0,0);names.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
                    text(names,0,15,WHITE).setText(labels.get(key));TextView sub=text(names,0,12,MUTED);
                    sub.setText(key);sub.setSingleLine(true);sub.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                    CheckBox box=new CheckBox(MainActivity.this);if(outline())box.setButtonTintList(OutlineStyle.CONTROLS);box.setChecked(selected.contains(key));
                    box.setFocusable(false);box.setClickable(false);row.addView(box,dp(42),dp(44));
                    row.setBackground(feedback(CARD,INK,0x33ffffff));return row;
                }
            };
            list.setAdapter(adapter);
            list.setOnItemClickListener((parent,row,index,id)->{
                tap(row);String key=items.get(index);
                if(!selected.remove(key))selected.add(key);adapter.notifyDataSetChanged();update.run();
            });
            list.setOnTouchListener((v,e)->{v.getParent().requestDisallowInterceptTouchEvent(e.getActionMasked()!=MotionEvent.ACTION_UP&&e.getActionMasked()!=MotionEvent.ACTION_CANCEL);return false;});
            selection.addView(list,-1,dp(268));
            search.addTextChangedListener(new android.text.TextWatcher(){
                public void beforeTextChanged(CharSequence t,int a,int b,int d){}
                public void onTextChanged(CharSequence t,int a,int b,int d){}
                public void afterTextChanged(android.text.Editable t){
                    items.clear();String q=t.toString().trim().toLowerCase(Locale.ROOT);
                    for(String key:all)if((labels.get(key)+" "+key).toLowerCase(Locale.ROOT).contains(q))items.add(key);
                    adapter.notifyDataSetChanged();
                }
            });
            button(c,R.string.dns_save,true,v->{
                if(mode[0]!=0&&selected.isEmpty()){message(tr("Выбери приложения","Select apps"));return;}
                if(CzechService.running){
                    new Sheet(this).setMessage(tr("Остановить подмену для сохранения? Реальные координаты станут доступны. После сохранения включи подмену заново.","Stop mock location to save? Your real location will be available. Restart after saving."))
                    .setPositiveButton(tr("Остановить","Stop"),(d,i)->{stopService(new Intent(this,CzechService.class));main.postDelayed(()->{if(visible&&tab==0)saveApps(selected,mode[0]);},650);})
                    .setNegativeButton(android.R.string.cancel,null).show();
                }else saveApps(selected,mode[0]);
            });
        }catch(Exception e){say(R.string.vault_error);}
    }
    private void saveApps(Set<String> selected,int mode){
        if(!editable())return;
        try{
            Vault.save(this,Vault.load(this).put("apps",new JSONArray(selected)).put("startOn",mode==2).put("allApps",mode==0));
            appsOpen=false;show(0);say(R.string.saved);

        }catch(Exception e){say(R.string.vault_error);}
    }
    private TextView netStatus;
    private Button netAction;
    private boolean savedMode(){return getPreferences(MODE_PRIVATE).getBoolean("savedDns",true)||desired.isEmpty()||DnsProfile.system(desired);}
    private String dnsSource(){return savedMode()?systemTitle():desiredLabel;}
    private void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private void paintAuto(){
        if(netStatus==null||netAction==null)return;
        if(supplier!=null&&!dnsSource().contentEquals(supplier.getText()))supplier.setText(dnsSource());
        boolean active=NetworkService.running;
        netStatus.setText(NetworkService.problem?NetworkService.status:active?tr("●  Автоматизация активна","●  Automation active"):tr("Автоматизация выключена","Automation off"));
        netStatus.setTextColor(outline()?(NetworkService.problem?sea.accent:0xffeeeeee):NetworkService.problem?0xffffa794:active?0xff83edbe:MUTED);
        if(active&&!NetworkService.dnsWarning.isEmpty()&&!NetworkService.dnsWarning.equals(NetworkService.status))
            netStatus.append("\n"+NetworkService.dnsWarning);
        if(NetworkService.restoring||!active&&DnsJournal.pending(this))netStatus.setText(NetworkService.restoring?
            tr("Возврат DNS…","Restoring DNS…"):tr("Проверь DNS · Безопасность","Check DNS · Security"));
        if(active&&NetworkService.unfamiliar)netStatus.append(tr("\nНезнакомая сеть","\nUnknown network"));
        netAction.setText(active?tr("Остановить","Stop"):tr("Запустить","Start"));
    }
    private final Runnable netTick=new Runnable(){
        public void run(){if(visible){paintAuto();if(++accessTicks%4==0)updateAccess();main.postDelayed(this,1200);}}
    };
    private void wifiList(Set<String> names,Runnable redraw){wifiList(names,redraw,false);}
    private void wifiList(Set<String> names,Runnable redraw,boolean allowEmpty){
        try{
            LinearLayout panel=new LinearLayout(this);
            panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(20),dp(6),dp(20),dp(6));
            text(panel,0,14,MUTED).setText(tr("По одному имени в строке. Регистр важен. Имя сети можно подделать.","One name per line. Case sensitive. Network names can be spoofed."));
            EditText field=new EditText(this);
            field.setSaveEnabled(false);field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            field.setMinLines(2);field.setMaxLines(5);field.setHint(tr("Домашняя сеть\nРабота","Home network\nWork"));
            field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            field.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
            field.setText(String.join("\n",names));panel.addView(field,-1,-2);
            Button add=button(panel,R.string.wifi_list,false,v->currentNetwork(current->{
                if(!field.isAttachedToWindow())return;
                String value=field.getText().toString();
                if(!Arrays.asList(value.split("\n")).contains(current))
                    field.append((value.isEmpty()||value.endsWith("\n")?"":"\n")+current);
                else message(tr("Сеть уже в списке","Already listed"));
            }));
            add.setText(tr("＋ Добавить текущий Wi-Fi","＋ Add current Wi-Fi"));
            ScrollView view=new ScrollView(this);view.addView(panel);
            AlertDialog dialog=new Sheet(this).setTitle(R.string.wifi_list).setView(view)
                .setPositiveButton(tr("Сохранить","Save"),null).setNegativeButton(android.R.string.cancel,null).show();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                Set<String> result=new LinkedHashSet<>();
                for(String name:field.getText().toString().split("\n")){
                    if(name.isEmpty())continue;
                    if(!NetworkRules.validName(name)){field.setError(tr("Проверь имя сети · до 32 байт без кавычек","Check the name · up to 32 bytes without quotes"));return;}
                    result.add(name);
                }
                if(!allowEmpty&&result.isEmpty()){field.setError(tr("Укажи сеть или выбери «Любая сеть»","Enter a network or choose Any network"));return;}
                names.clear();names.addAll(result);dialog.dismiss();redraw.run();
            });
        }catch(Exception e){say(R.string.vault_error);}
    }
    private final String[] targets={"DNS","VPN","Wi-Fi"};
    private String[][] ruleLabels(){return new String[][]{
        {tr("Всегда","Always"),tr("Кроме Wi-Fi","Except on Wi-Fi"),tr("Кроме VPN","Except with VPN"),tr("Кроме Wi-Fi и VPN","Except on Wi-Fi or VPN")},
        {tr("Всегда","Always"),tr("Кроме Wi-Fi","Except on Wi-Fi"),tr("Кроме DNS","Except with DNS"),tr("Кроме Wi-Fi и DNS","Except on Wi-Fi or DNS")},
        {tr("Всегда","Always"),tr("Кроме VPN","Except with VPN"),tr("Кроме DNS","Except with DNS"),tr("Кроме VPN и DNS","Except with VPN or DNS")}};}
    private final int[] icons={R.drawable.dns_icon_6,R.drawable.ui_9,R.drawable.ui_7};
    private NetPlan plan;
    private TextView supplier;
    private void automationCard(LinearLayout c){
        try{plan=PlanStore.read(this);}catch(Exception e){plan=null;text(c,R.string.vault_error,15,MUTED);return;}
        netAction=button(c,R.string.rules,true,v->manageAuto());
        LinearLayout form=new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        c.addView(form,0,new LinearLayout.LayoutParams(-1,-2));
        drawForm(form);paintAuto();
    }
    private void drawForm(LinearLayout form){
        String[][] choices=ruleLabels();
        form.removeAllViews();
        LinearLayout line=stack(form,true);
        Button normal=button(line,R.string.rules,!plan.manual,v->selectMode(form,false));
        normal.setText(tr("По умолчанию","Default"));
        Button custom=button(line,R.string.rules,plan.manual,v->selectMode(form,true));
        custom.setText(tr("Вручную","Manual"));
        normal.setTextSize(14);custom.setTextSize(14);
        if(plan.manual){
            for(int i:new int[]{0,2,1}){
                final int key=i;
                entry(form,icons[key],targets[key],choices[key][plan.except[key]],()->{
                    new Sheet(this).setTitle(targets[key])
                      .setSingleChoiceItems(choices[key],plan.except[key],(d,index)->{
                        d.dismiss();
                        try{
                            NetPlan next=PlanStore.read(this);next.except[key]=index;
                            commit(form,next);
                        }catch(Exception e){say(R.string.vault_error);}
                      }).setNegativeButton(tr("Отмена","Cancel"),null).show();
                });
            }
        }else{
            Button note=button(form,R.string.rules,false,v->defaultsInfo());
            note.setText(tr("ⓘ  Как это работает","ⓘ  How it works"));
            text(form,0,14,MUTED).setText(tr("Любой Wi-Fi · Любой VPN · DNS из Android","Any Wi-Fi · Any VPN · Android DNS"));
            supplier=null;
            return;
        }
        TextView heading=text(form,0,13,MUTED);heading.setText(tr("ВЫБОР","SELECTION"));heading.setPadding(dp(6),dp(14),0,dp(2));
        entry(form,icons[2],tr("Сети Wi-Fi","Wi-Fi networks"),scope(plan.dnsWifi,tr("Любая сеть","Any network")),()->{
            try{
                NetPlan next=PlanStore.read(this);
                Picker p=new Picker(tr("Сети Wi-Fi","Wi-Fi networks"));
                p.row(10,tr("Любая сеть","Any network"),tr("Все сети Wi-Fi","All Wi-Fi networks"),next.dnsWifi.isEmpty(),()->{next.dnsWifi.clear();commit(form,next);});
                p.row(10,tr("Добавить текущий Wi-Fi","Add current Wi-Fi"),tr("В список выбранных сетей","Add to selected networks"),false,()->currentNetwork(name->{
                    if(!form.isAttachedToWindow()||!plan.manual)return;
                    next.dnsWifi.add(name);commit(form,next);message(tr("В списке · ","Listed · ")+name);
                }));
                p.row(11,tr("Конкретные сети","Specific networks"),tr("Выбрать по имени","Select by name"),!next.dnsWifi.isEmpty(),()->wifiList(next.dnsWifi,()->commit(form,next)));
                p.show();
            }catch(Exception e){say(R.string.vault_error);}
        });
        String vpn=scope(plan.wifiClients,tr("Любой VPN","Any VPN"));
        if(plan.wifiClients.size()==1)try{
            vpn=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(vpn,0)).toString();
        }catch(Exception ignored){}
        entry(form,icons[1],tr("Приложения VPN","VPN apps"),vpn,()->{
            try{
                NetPlan next=PlanStore.read(this);
                clientScope(next.wifiClients,()->commit(form,next));
            }catch(Exception e){say(R.string.vault_error);}
        });
        supplier=entry(form,icons[0],tr("Поставщик DNS","DNS provider"),dnsSource(),this::dnsPicker);
    }
    private String scope(Set<String> names,String any){
        return names.isEmpty()?any:names.size()==1?names.iterator().next():tr("Выбрано · ","Selected · ")+names.size();
    }
    private void defaultsInfo(){
        new Sheet(this).setTitle(tr("По умолчанию","Default"))
            .setMessage(tr("На мобильной сети без VPN используется DNS Android. Любой Wi-Fi или VPN выключает частный DNS.\n\nПодключение любого Wi-Fi с интернетом отключает активный VPN, если клиент поддерживает управление. Подключение любого VPN выключает Wi-Fi. После отключения VPN телефон остаётся на мобильной сети с частным DNS. Если мобильной связи нет, Wi-Fi нужно включить вручную.\n\nЕсли включена защита чужих сетей, на них VPN сохраняется, а без VPN используется выбранный DNS.","Android DNS is used on mobile data without VPN. Any Wi-Fi or VPN disables private DNS.\n\nConnecting to Wi-Fi with internet disconnects the active VPN if the client supports it. Connecting to a VPN turns off Wi-Fi. Disconnecting leaves the phone on mobile data with private DNS. Without mobile service, turn on Wi-Fi manually.\n\nUnknown Wi-Fi protection keeps VPN connected on those networks and uses the selected DNS without VPN."))
            .setPositiveButton(tr("Понятно","Got it"),null).show();
    }
    private void selectMode(LinearLayout form,boolean manual){
        if(manual==plan.manual){if(!manual)defaultsInfo();return;}
        try{
            NetPlan next=PlanStore.read(this);next.manual=manual;
            if(manual&&NetworkService.running){
                new Sheet(this).setTitle(tr("Применить ручные правила?","Apply manual rules?"))
                  .setMessage(describe(next)+tr("\nМогут измениться подключение VPN и расход мобильных данных.","\nVPN connectivity and mobile data usage may change."))
                  .setPositiveButton(tr("Применить","Apply"),(d,i)->commit(form,next)).setNegativeButton(tr("Отмена","Cancel"),null).show();
            }else commit(form,next);
        }catch(Exception e){say(R.string.vault_error);}
    }
    private String describe(NetPlan value){
        String[][] choices=ruleLabels();
        if(!value.manual)return tr("По умолчанию\n","Default\n");
        StringBuilder b=new StringBuilder();
        for(int i:new int[]{0,2,1})b.append(targets[i]).append(" · ").append(choices[i][value.except[i]]).append("\n");
        return b.toString();
    }
    private void commit(LinearLayout form,NetPlan next){
        if(next.manual&&!next.stable()){
            new Sheet(this).setTitle(tr("Правила зациклятся","Conflicting rules"))
              .setMessage(tr("Одно правило отменяет другое. Выбери «Всегда» для одного пункта, затем настрой остальные.","One rule reverses another. Select Always for one item, then adjust the others."))
              .setPositiveButton(tr("Понятно","Got it"),null).show();return;
        }
        try{
            PlanStore.save(this,next);plan=next;drawForm(form);
            if(NetworkService.running)reloadDns();
            paintAuto();updateAccess();
        }catch(Exception e){say(R.string.vault_error);}
    }
    private TextView entry(LinearLayout parent,int icon,String title,String hint,Runnable click){
        LinearLayout row=stack(parent,true);
        if(flat()&&parent.getChildCount()>1){
            View separator=new View(this);separator.setBackgroundColor(sea.top);
            parent.addView(separator,parent.getChildCount()-1,new LinearLayout.LayoutParams(-1,dp(1)));
        }
        row.setMinimumHeight(dp(62));row.setPadding(dp(5),dp(6),dp(7),dp(6));
        row.setBackground(feedback(0x00000000,0xff32496b,0x55ffffff));
        row.setFocusable(true);row.setOnClickListener(v->{tap(v);click.run();});
        badge(row,icon);LinearLayout words=stack(row,false);
        words.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView t=text(words,0,17,WHITE);t.setText(title);t.setPadding(0,0,0,0);
        TextView sub=text(words,0,13,MUTED);sub.setText(hint);sub.setPadding(0,dp(2),0,0);
        TextView arrow=text(row,0,22,MUTED);arrow.setText("›");arrow.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
        return sub;
    }
    private void clientScope(Set<String> clients,Runnable redraw){
        Picker p=new Picker(tr("Выбор VPN","Select VPN"));
        Set<String> chosen=new LinkedHashSet<>(clients);
        Map<String,String> labels=new TreeMap<>();
        for(String key:clients)labels.put(key,key);
        android.content.pm.PackageManager pm=getPackageManager();
        for(android.content.pm.ResolveInfo a:pm.queryIntentServices(new Intent(VpnService.SERVICE_INTERFACE),0)){
            if(!"android.permission.BIND_VPN_SERVICE".equals(a.serviceInfo.permission))continue;
            labels.put(a.serviceInfo.packageName,a.serviceInfo.applicationInfo.loadLabel(pm).toString());
        }
        p.row(9,tr("Любой VPN","Any VPN"),tr("Без ограничений","No restrictions"),clients.isEmpty(),()->{clients.clear();redraw.run();});
        text(p.box,0,14,MUTED).setText(tr("Выбери VPN. Для управления через шторку добавь плитку подключения и один раз запусти VPN вручную. При нескольких отмеченных VPN запускается последний активный или первый выбранный.","Select a VPN. For Quick Settings control, add its tile and connect manually once. With multiple VPNs, the last active or first selected one starts."));
        for(String key:labels.keySet()){
            CheckBox cb=new CheckBox(this);if(outline())cb.setButtonTintList(OutlineStyle.CONTROLS);int tiles=VpnClient.tiles(this,key).size();
            cb.setText(labels.get(key)+" · "+(NetworkService.TS.equals(key)?tr("команды","commands"):tiles==1?tr("через плитку","via tile"):tr("только реакция","detect only")));cb.setTextColor(WHITE);
            cb.setMinHeight(dp(48));cb.setChecked(chosen.contains(key));
            cb.setOnCheckedChangeListener((w,on)->{tap(w);if(on)chosen.add(key);else chosen.remove(key);});
            p.box.addView(cb,-1,-2);
        }
        button(p.box,R.string.dns_save,true,v->{
            if(chosen.isEmpty()){message(tr("Выбери VPN или нажми «Любой VPN»","Select a VPN or tap Any VPN"));return;}
            clients.clear();clients.addAll(chosen);p.dialog.dismiss();redraw.run();
        });p.show();
    }
    private int accessTicks;
    private TextView accessDot;
    private boolean needStats,needProfiles;
    private int resumeSetup;
    private void readNeeds(){
        try{
            JSONObject data=Vault.load(this);
            needStats=!data.optBoolean("allApps",false)&&!Vault.apps(data).isEmpty();
            needProfiles=data.optBoolean("skipWork")||data.optBoolean("skipPrivate");
        }catch(Exception e){needStats=true;needProfiles=true;}
    }
    private boolean requiresBridge(){return needProfiles||(plan!=null&&plan.active());}
    private boolean noticesReady(){
        return CzechService.notices(this)&&(android.os.Build.VERSION.SDK_INT<33||granted(android.Manifest.permission.POST_NOTIFICATIONS));
    }
    private void updateAccess(){
        if(accessDot==null||tab!=0||lm==null)return;
        boolean gps=CzechService.selected(this)&&lm.isLocationEnabled()&&granted(ACCESS_FINE_LOCATION);
        boolean stats=!needStats||CzechService.usage(this);
        boolean bridge=NetworkService.authorized();
        boolean ok=gps&&noticesReady()&&stats&&(!requiresBridge()||bridge);
        boolean blocked=!noticesReady()||(!gps&&(!requiresBridge()||!bridge));
        accessDot.setText(ok?"✓":blocked?"×":"!");
        accessDot.setTextColor(ok?0xff85f6b6:blocked?0xffffa7ac:0xffffcd89);
        accessDot.setBackground(feedback(ok?0xff103d32:blocked?0xff53252f:0xff46371c,INK,0x33ffffff));
        ((View)accessDot.getParent()).setContentDescription(ok?tr("Доступы получены","Permissions granted"):tr("Проверить доступы","Check permissions"));
    }
    private void accessDialog(){
        readNeeds();Picker p=new Picker(tr("Доступы","Permissions"));
        boolean mock=CzechService.selected(this);
        p.row(12,tr("Подмена GPS","Mock GPS"),mock?tr("Выбрано","Selected"):tr("Выбери Veylfin","Select Veylfin"),mock,this::mockDialog);
        boolean location=lm.isLocationEnabled();
        p.row(13,tr("Местоположение","Location"),location?tr("Включено","On"):tr("Включить в Android","Turn on in Android"),location,()->open(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
        boolean fine=granted(ACCESS_FINE_LOCATION);
        p.row(14,tr("Точность","Accuracy"),fine?tr("Разрешена","Allowed"):tr("Нужна точная геопозиция","Precise location required"),fine,()->appSettings(R.string.cz_permission));
        if(needStats){
            boolean stats=CzechService.usage(this);
            p.row(15,tr("Статистика","Usage access"),stats?tr("Разрешена","Allowed"):tr("Для правил приложений","For app rules"),stats,this::usageDialog);
        }
        p.row(16,tr("Уведомления","Notifications"),noticesReady()?tr("Разрешены","Allowed"):tr("Разрешить","Allow"),noticesReady(),this::notificationDialog);
        if(requiresBridge()){
            boolean ready=NetworkService.authorized();
            p.row(17,"Shizuku",ready?tr("Доступ получен","Access granted"):tr("Для сети и профилей","For networks and profiles"),ready,()->{if(!ready)shizuku(88);});
        }
        p.row(17,tr("Первая настройка","Setup guide"),tr("Пройти по шагам","Walk through permissions"),false,this::restartWelcome);
        p.show();
    }
    private void shizuku(int code){
        if(NetworkService.authorized()){afterBridge(code);return;}
        boolean live=false;
        try{live=rikka.shizuku.Shizuku.pingBinder()&&rikka.shizuku.Shizuku.checkSelfPermission()!=0;}catch(Exception ignored){}
        boolean request=live;
        new Sheet(this).setTitle("Shizuku")
          .setMessage(request?tr("Разреши Veylfin доступ к Shizuku. Это широкие права ADB.","Grant Veylfin access to Shizuku. This gives broad ADB privileges."):tr("Запусти Shizuku в режиме ADB без root и вернись. Доступ даёт широкие права управления телефоном.","Start Shizuku in ADB mode without root and return. This grants broad device control."))
          .setPositiveButton(request?tr("Разрешить","Allow"):tr("Открыть Shizuku","Open Shizuku"),(d,i)->{
            try{
                if(request)rikka.shizuku.Shizuku.requestPermission(code);
                else{
                    Intent launch=getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
                    if(launch==null){message(tr("Shizuku не найден в этом профиле","Shizuku missing in this profile"));return;}
                    resumeSetup=code;startActivity(launch);
                }
            }catch(Exception e){resumeSetup=0;message(tr("Проверь запуск Shizuku в режиме ADB","Check that Shizuku is running in ADB mode"));}
          }).setNegativeButton(tr("Отмена","Cancel"),null).show();
    }
    private void afterBridge(int code){
        if(isFinishing()||tab!=0)return;
        if(!NetworkService.authorized()){message(tr("Проверь разрешение и режим ADB в Shizuku","Check Shizuku permission and ADB mode"));return;}
        updateAccess();message(tr("Доступ получен","Access granted"));
        if(code==89&&pendingQuick!=null){Runnable job=pendingQuick;pendingQuick=null;job.run();return;}
        if(code==86&&!NetworkService.running)manageAuto();
        if(code==87&&!CzechService.running)prepareCzech();
    }
    @Override protected void onResume(){
        super.onResume();if(welcome!=null){welcome.check();return;}updateAccess();
        if(tab==5)show(5);
        int code=resumeSetup;resumeSetup=0;
        if(tab!=0||code==0)return;
        if(code==90){
            if(CzechService.selected(this)&&!CzechService.running&&!CzechService.pending(this))prepareCzech();
        }else if(code==91){
            if(CzechService.usage(this)&&!CzechService.running)prepareCzech();
        }else{
            try{
                if(rikka.shizuku.Shizuku.pingBinder())shizuku(code);
                else message(tr("Shizuku ещё не запущен","Shizuku is not running"));
            }catch(Exception e){message(tr("Проверь Shizuku","Check Shizuku"));}
        }
    }
    private final rikka.shizuku.Shizuku.OnRequestPermissionResultListener shizResult=(code,result)->{
        if(code==ASK_BRIDGE)runOnUiThread(()->{
            if(welcome!=null){
                if(result!=0)message(tr("Разреши Veylfin в Shizuku или отложи этот шаг","Allow Veylfin in Shizuku or skip this step"));
                welcome.check();
            }
        });
        if(code>=86&&code<=89)runOnUiThread(()->{
            if(result==0)afterBridge(code);
            else message(tr("Доступ к Shizuku не выдан","Shizuku permission denied"));
        });
    };
    @Override protected void onDestroy(){
        if(pendingJob!=null){visible=false;pendingJob.finish(null);}
        stopFix();rikka.shizuku.Shizuku.removeRequestPermissionResultListener(shizResult);super.onDestroy();
    }
    private void openNetworkNotices(){
        try{startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));}
        catch(Exception e){appSettings(R.string.cz_notification);}
    }
    private void stopNetwork(){
        try{
            if(NetworkService.running&&!NetworkService.restoring)
                startService(new Intent(this,NetworkService.class).setAction("stop"));
        }catch(RuntimeException e){message(tr("Останови автоматизацию через уведомление","Stop automation from the notification"));}
    }
    private void manageAuto(){
        if(NetworkService.restoring||pendingJob!=null){message(tr("Дождись завершения операции","Wait for the current operation"));return;}
        if(!NetworkService.running&&DnsJournal.pending(this)){show(4);return;}
        if(NetworkService.running){stopNetwork();return;}
        if(plan==null||!plan.active()){message(tr("Все три пункта настроены вручную. Выбери режим автоматизации.","All three items are set manually. Select an automation mode."));return;}
        if(android.os.Build.VERSION.SDK_INT>=33&&!granted(android.Manifest.permission.POST_NOTIFICATIONS)){
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},44);return;
        }
        if(!getSystemService(android.app.NotificationManager.class).areNotificationsEnabled()){openNetworkNotices();return;}
        android.app.NotificationChannel channel=getSystemService(android.app.NotificationManager.class).getNotificationChannel(NetworkService.CHANNEL);
        if(channel!=null&&channel.getImportance()==android.app.NotificationManager.IMPORTANCE_NONE){
            message(tr("Разреши уведомления автоматизации","Allow automation notifications"));show(5);return;
        }
        if(!NetworkService.authorized()){shizuku(86);return;}
        String summary=describe(plan);
        new Sheet(this).setTitle(tr("Запустить автоматизацию?","Start automation?"))
          .setMessage(summary+(plan.mode[0]!=0?"\nDNS · "+(plan.manual?dnsSource():tr("из Android","from Android"))+tr(". При выключении DNS возможны незашифрованные запросы.",". Turning DNS off may allow unencrypted queries."):"")+
            (plan.switching()?tr("\nПосле отключения VPN Wi-Fi сам не включится, кроме режима Wi-Fi «Всегда». Проверь мобильные данные. Возможны расходы на мобильную связь и перерыв соединения.","\nWi-Fi stays off after VPN disconnects unless Wi-Fi is set to Always. Check mobile data. Charges and interruptions may occur."):"")+
            tr("\nПри остановке Veylfin попытается вернуть прежний DNS. Wi-Fi и VPN останутся как есть.","\nStopping will attempt to restore DNS. Wi-Fi and VPN stay as they are."))
          .setPositiveButton(tr("Запустить","Start"),(d,i)->{
            try{startForegroundService(new Intent(this,NetworkService.class).putExtra("saved",savedMode()));}
            catch(Exception e){message(tr("Не удалось запустить правила","Could not start rules"));}
          }).setNegativeButton(android.R.string.cancel,null).show();
    }
    private void usageDialog(){usageDialog(false);}
    private void usageDialog(boolean resume){
        new Sheet(this).setTitle(R.string.usage).setMessage(R.string.usage_info)
            .setPositiveButton(tr("Открыть доступ","Grant access"),(d,i)->{
                if(resume)resumeSetup=91;
                try{startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS,Uri.parse("package:"+getPackageName())));}
                catch(Exception e){open(Settings.ACTION_USAGE_ACCESS_SETTINGS);}
            }).setNeutralButton(tr("О приложении","About"),(d,i)->{
                try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}
                catch(Exception e){open(Settings.ACTION_APPLICATION_SETTINGS);}
            }).setNegativeButton(android.R.string.cancel,null).show();
    }
    private void ruleCard(LinearLayout c){appList(c);}
    private void show(int page){
        searchId++;
        atlas=null;query=null;draft=null;draftLine=null;titleField=null;
        try{chosen=Vault.selected(Vault.load(this));}catch(Exception e){say(R.string.vault_error);}
        resetPoint(R.string.idle);
        ((View)accessDot.getParent()).setVisibility(page==0?View.VISIBLE:View.GONE);readNeeds();netStatus=null;netAction=null;tab=page;body.removeAllViews();nav.removeAllViews();scroll.scrollTo(0,0);
        heading.setText(tab==0?"Veylfin":tab==5?tr("Уведомления","Notifications"):tab==4?tr("Безопасность","Security"):tab==3?tr("Карта","Map"):tr("Настройки","Settings"));
        if(outline())OutlineStyle.title(heading,tab==0,getResources().getDisplayMetrics().density);
        gear.setImageResource(tab==0?(outline()?R.drawable.outline_tune:comic()?R.drawable.comic_tune:flat()?R.drawable.line_tune:R.drawable.ui_2):R.drawable.back);
        if(tab==0)gear.clearColorFilter();else gear.setColorFilter(WHITE);
        gear.setContentDescription(tab==0||tab==4||tab==5?tr("Настройки","Settings"):tr("Главная","Home"));
        if(tab==0){
            czechCard();networkCard();refresh();updateAccess();
        }else if(tab==3){mapTab();}
        else if(tab==4)securityScreen();
        else if(tab==5)notificationSettings();
        else preferencesScreen();
    }
    @Override protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);
        b.putBoolean("settings",tab==2);
    }
    private final String[] locales={"","ru","en"};
    private String[] languages(){return new String[]{tr("Как в системе","System default"),"Русский","English"};}
    private final int[] launcherIcons={R.mipmap.angler_fish,R.drawable.mono_shield,R.drawable.mono_lock,
        R.drawable.ui_9,R.drawable.ui_14,R.drawable.ui_6,R.drawable.ui_0,R.mipmap.angler_mono,R.drawable.shield,R.mipmap.angler_white};
    private String[] iconTitles(){
        return new String[]{tr("Удильщик","Anglerfish"),tr("Светлый щит","Light shield"),tr("Тёмный замок","Dark lock"),
            tr("Щит","Shield"),tr("Замок","Lock"),tr("Глобус","Globe"),tr("Метка","Pin"),tr("Силуэт","Silhouette"),tr("Классика","Classic"),tr("На белом","On white")};
    }
    private android.content.ComponentName launcher(int index){
        return new android.content.ComponentName(this,getPackageName()+".Launch"+index);
    }
    private int currentIcon(){
        for(int i=1;i<launcherIcons.length;i++)
            if(getPackageManager().getComponentEnabledSetting(launcher(i))==1)return i;
        return 0;
    }
    private void preferencesScreen(){
        section(tr("Оформление","Appearance"));
        LinearLayout visual=card(CARD);
        int lang=Math.max(0,Arrays.asList(locales).indexOf(Appearance.choice(this)));
        entry(visual,R.drawable.ui_6,tr("Язык","Language"),languages()[lang],this::languagePicker);
        entry(visual,(flat()||comic()||outline())?R.drawable.line_palette:R.mipmap.angler_fish,tr("Тема","Theme"),themeName(sea),this::themePicker);
        int icon=currentIcon();
        entry(visual,outline()?R.drawable.outline_grid:comic()?R.drawable.comic_grid:flat()?R.drawable.line_grid:launcherIcons[icon],tr("Значок","App icon"),iconTitles()[icon],this::iconPicker);
        section(tr("Параметры приложения","App settings"));
        LinearLayout privacy=card(CARD);
        Switch shield=toggle(privacy,R.string.capture,getPreferences(MODE_PRIVATE).getBoolean("secure",true));
        shield.setBackground(null);shield.setPadding(0,0,0,0);
        shield.setOnCheckedChangeListener((w,on)->{
            tap(w);protect(on);
            getPreferences(MODE_PRIVATE).edit().putBoolean("secure",on).apply();
        });
        text(privacy,R.string.capture_note,14,MUTED);
        menu(privacy,R.drawable.line_bell,tr("Уведомления","Notifications"),()->show(5));
        entry(privacy,R.drawable.ui_9,tr("Безопасность","Security"),
            DnsJournal.pending(this)&&!NetworkService.running?tr("Проверь DNS","Check DNS"):tr("Wi-Fi, DNS и данные","Wi-Fi, DNS and data"),()->show(4));
        section(tr("Описание","About"));
        LinearLayout project=card(CARD);
        entry(project,(flat()||comic()||outline())?R.drawable.line_info:R.mipmap.angler_fish,tr("О приложении","About"),"Veylfin · 0.8.1-alpha.3",this::about);
        if(!getString(R.string.support_url).trim().isEmpty())
            entry(project,(flat()||comic()||outline())?R.drawable.line_heart:R.drawable.ui_10,tr("Поддержать","Support"),tr("Добровольный донат","Optional donation"),this::support);
    }
    private void saveSecurity(JSONObject security){
        try{
            Vault.writeSlot(this,"security",security);
            if(NetworkService.running)reloadDns();
        }catch(Exception e){say(R.string.vault_error);}
        show(4);
    }
    private void securityScreen(){
        LinearLayout wifi=card(CARD);
        try{
            JSONObject security=Vault.readSlot(this,"security");
            Set<String> names=Vault.knownWifi(security);
            Switch guard=toggle(wifi,R.string.wifi_guard,security.optBoolean("guard",false));
            guard.setBackground(null);guard.setPadding(0,0,0,0);
            guard.setOnCheckedChangeListener((w,on)->{
                tap(w);
                try{saveSecurity(security.put("guard",on));}catch(Exception e){say(R.string.vault_error);}
            });
            text(wifi,0,14,MUTED).setText(tr(
                "При работающей автоматизации на незнакомой сети Veylfin не отключает VPN. Без VPN используется выбранный DNS. Если имя сети скрыто, сеть считается незнакомой. Само имя можно подделать.",
                "While automation runs, Veylfin keeps VPN connected on unknown Wi-Fi. Without VPN it uses your selected DNS. Hidden names count as unknown. Network names can be spoofed."));
            entry(wifi,R.drawable.ui_7,tr("Знакомые сети","Known networks"),
                names.isEmpty()?tr("Все сети незнакомые","All networks are unknown"):String.join(", ",names),
                ()->wifiList(names,()->{
                    try{saveSecurity(security.put("knownWifi",new JSONArray(names)));}
                    catch(Exception e){say(R.string.vault_error);}
                },true));
        }catch(Exception e){text(wifi,R.string.vault_error,15,MUTED);}
        LinearLayout dns=card(CARD);
        text(dns,0,18,WHITE).setText(tr("Возврат DNS","DNS recovery"));
        text(dns,0,14,MUTED).setText(tr(
            "При остановке Veylfin возвращает прежний режим и адрес DNS через Shizuku. Если DNS изменён вручную, выбор сохраняется.",
            "When stopped, Veylfin restores the prior DNS mode and hostname via Shizuku. Manual changes are preserved."));
        if(NetworkService.running||NetworkService.restoring){
            text(dns,0,15,BLUE).setText(NetworkService.running?tr("Автоматизация активна","Automation active"):tr("Возврат DNS…","Restoring DNS…"));
        }else if(DnsJournal.pending(this)){
            text(dns,0,15,0xffffcb80).setText(tr("Нужно проверить DNS","Check DNS settings"));
            menu(dns,R.drawable.ui_11,tr("Восстановить","Restore"),this::recoverDns);
        }else text(dns,0,14,BLUE).setText(tr("Нет ожидающих изменений","No pending changes"));

        LinearLayout storage=card(CARD);
        entry(storage,R.drawable.ui_14,tr("Проверить настройки","Verify settings"),
            tr("Целостность зашифрованных данных","Encrypted data integrity"),this::verifyVault);
        text(storage,0,14,MUTED).setText(tr(
            "Пауза GPS действует на весь телефон. Приложения с доступом к геолокации могут получить реальные координаты, в том числе в фоне.",
            "GPS pauses apply device-wide. Apps with location permission may receive your real location, including in the background."));
    }
    private void verifyVault(){
        try{
            PlanStore.read(this);
            for(String slot:new String[]{"security","dnsSession","dnsBaseline","dnsRecovery"})
                Vault.readSlot(this,slot);
            message(tr("Зашифрованные настройки прочитаны без ошибок","Encrypted settings verified"));
        }catch(Exception e){say(R.string.vault_error);}
    }
    private void recoverDns(){
        once(b->NetworkService.running||NetworkService.restoring?"busy":DnsJournal.restore(this,b),result->{
            if("changed".equals(result)){
                new Sheet(this).setTitle(tr("DNS изменён","DNS changed"))
                  .setMessage(tr("Системный DNS отличается от последней настройки Veylfin. Оставить текущий DNS и удалить запись восстановления?",
                    "Android DNS differs from the last Veylfin setting. Keep the current DNS and discard the recovery record?"))
                  .setNegativeButton(android.R.string.cancel,null)
                  .setPositiveButton(tr("Оставить","Keep"),(d,i)->{
                      if(NetworkService.running||NetworkService.restoring)return;
                      try{DnsJournal.clear(this);show(4);}catch(Exception e){say(R.string.vault_error);}
                  }).show();
                return;
            }
            message("restored".equals(result)||"none".equals(result)?tr("DNS восстановлен","DNS restored"):
                tr("Проверь Shizuku и DNS в Android","Check Shizuku and Android DNS"));
            if("restored".equals(result)||"none".equals(result)){
                NetworkService.problem=false;
                getSystemService(android.app.NotificationManager.class).cancel(NetworkService.NOTICE+1);
            }
            if(tab==4)show(4);
        });
    }
    private String themeName(SeaTheme theme){
        return switch(theme){
            case OUTLINE -> tr("Контур","Outline");
            case COMIC -> tr("Комикс","Comic");
            case OBTAINIUM -> tr("Графит","Graphite");
            case AMBER -> tr("Янтарь","Amber");
            case STEEL -> tr("Сталь","Steel");
            case CRIMSON -> tr("Багрянец","Crimson");
            case OCEAN -> tr("Океан","Ocean");
        };
    }
    private void themePicker(){
        Picker p=new Picker(tr("Тема","Theme"));
        for(SeaTheme theme:SeaTheme.values()){
            LinearLayout row=stack(p.box,true);
            row.setPadding(dp(12),dp(10),dp(12),dp(10));
            row.setMinimumHeight(dp(68));
            row.setBackground(feedback(sea==theme?0xff263a58:0,theme.panel,0x55ffffff));
            View swatch=new View(this);
            GradientDrawable sample=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{theme.start,theme.light,theme.base,theme.bottom});
            sample.setCornerRadius(dp(13));sample.setStroke(dp(1),theme.accent);
            if(theme==SeaTheme.OUTLINE)swatch.setBackgroundResource(R.drawable.outline_sample);
            else if(theme==SeaTheme.COMIC)swatch.setBackgroundResource(R.drawable.comic_bolt);else swatch.setBackground(sample);row.addView(swatch,dp(44),dp(44));
            TextView title=text(row,0,17,WHITE);
            title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
            title.setPadding(dp(14),0,0,0);title.setText(themeName(theme));
            if(sea==theme){
                TextView check=text(row,0,20,theme.accent);
                check.setText("✓");check.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
            }
            row.setFocusable(true);
            row.setOnClickListener(v->{
                tap(v);p.dialog.dismiss();
                if(sea==theme)return;
                getPreferences(MODE_PRIVATE).edit().putString("seaTheme",theme.name()).apply();
                recreate();
            });
        }
        p.show();
    }
    private void languagePicker(){
        Picker p=new Picker(tr("Язык","Language"));
        String[] names=languages();
        for(int i=0;i<names.length;i++){
            int n=i;
            p.rowIcon(R.drawable.ui_6,names[i],"",Appearance.choice(this).equals(locales[i]),()->{
                if(Appearance.choice(this).equals(locales[n]))return;
                getSharedPreferences("appearance",0).edit().putString("locale",locales[n]).apply();
                recreate();
            });
        }
        p.show();
    }
    private void iconPicker(){
        Picker p=new Picker(tr("Значок","App icon"));
        String[] names=iconTitles();
        int selected=currentIcon();
        for(int i:new int[]{0,9,7,8,1,2,3,4,5,6}){
            int n=i;
            p.rowIcon(launcherIcons[i],names[i],i==0||i==8||i==9?"Veylfin":i<3||i==7?tr("Монохром","Monochrome"):tr("Стекло","Glass"),
                i==selected,()->switchIcon(n));
        }
        p.show();
    }
    private void switchIcon(int n){
        android.content.pm.PackageManager pm=getPackageManager();
        try{
            if(android.os.Build.VERSION.SDK_INT>=33){
                ArrayList<android.content.pm.PackageManager.ComponentEnabledSetting> changes=new ArrayList<>();
                for(int i=0;i<launcherIcons.length;i++)
                    changes.add(new android.content.pm.PackageManager.ComponentEnabledSetting(launcher(i),i==n?1:2,1));
                pm.setComponentEnabledSettings(changes);
            }else{
                pm.setComponentEnabledSetting(launcher(n),1,1);
                for(int i=0;i<launcherIcons.length;i++)if(i!=n)pm.setComponentEnabledSetting(launcher(i),2,1);
            }
            show(2);
            message(tr("Значок на рабочем столе может обновиться с задержкой","The launcher may take a moment to update"));
        }catch(RuntimeException error){message(tr("Не удалось сменить значок","Could not switch icons"));}
    }
    private void about(){
        Picker p=new Picker(tr("О приложении","About"));
        text(p.box,0,18,WHITE).setText("Veylfin · 0.8.1-alpha.3");
        text(p.box,0,16,MUTED).setText(tr(
            "Я разрабатываю Veylfin самостоятельно. Исходный код открыт по лицензии GNU GPL версии 3. Приложение предоставляется без гарантий.",
            "I develop Veylfin independently. Its source is available under GNU GPL version 3 only. The app comes without warranty."));
        if(!getString(R.string.repository_url).trim().isEmpty())
            projectLink(p,R.string.repository_url,"GitHub",tr("Исходный код","Source code"),R.drawable.ui_15);
        p.rowIcon(R.drawable.ui_11,"Obtainium",tr("Добавить для обновлений · включая альфа-версии","Track updates · includes alpha releases"),false,()->{
            try{
                Intent add=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(getString(R.string.obtainium_config)));
                add.setPackage("dev.imranr.obtainium");
                startActivity(add);
            }catch(RuntimeException missing){
                try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(getString(R.string.obtainium_link))));}
                catch(RuntimeException e){message(tr("Скопируйте адрес репозитория GitHub в Obtainium","Add the GitHub repository URL in Obtainium"));}
            }
        });
        p.rowIcon(R.drawable.ui_14,tr("Конфиденциальность","Privacy"),tr("Данные и разрешения","Data and permissions"),false,
            ()->legalText(tr("Конфиденциальность","Privacy"),UiLanguage.english?"privacy-en.txt":"privacy-ru.txt"));
        p.rowIcon(R.drawable.ui_15,tr("Лицензия Veylfin","Veylfin license"),"GPL-3.0-only",false,
            ()->legalText("GNU GPL v3","GPL-3.0.txt"));
        p.rowIcon(R.drawable.ui_6,tr("Авторы и компоненты","Credits and components"),"nking91 · Natural Earth · Shizuku",false,
            ()->legalText("Veylfin","NOTICE.txt"));
        p.rowIcon(R.drawable.ui_15,"Shizuku API 13.1.5","MIT",false,
            ()->legalText("Shizuku API","Shizuku-MIT.txt"));
        p.show();
    }
    private void legalText(String title,String asset){
        try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(
                getAssets().open("legal/"+asset),java.nio.charset.StandardCharsets.UTF_8))){
            StringBuilder contents=new StringBuilder();
            String line;
            while((line=reader.readLine())!=null)contents.append(line).append('\n');
            Picker p=new Picker(title);
            TextView t=text(p.box,0,15,WHITE);
            t.setText(contents.toString());
            t.setPadding(dp(8),0,dp(8),dp(10));
            p.show();
        }catch(java.io.IOException e){message(tr("Не удалось открыть документ","Could not open document"));}
    }
    private void support(){
        Picker p=new Picker(tr("Поддержать","Support"));
        text(p.box,0,16,MUTED).setText(tr("Если Veylfin вам полезен, вы можете поддержать мою работу добровольным донатом. Спасибо за помощь в развитии проекта!",
            "If Veylfin helps you, you can support my work with an optional donation. Thank you for helping the project grow!"));
        projectLink(p,R.string.support_url,tr("Донат","Donate"),tr("Поддержать разработку","Support development"),R.drawable.ui_10);
        p.show();
    }
    private void projectLink(Picker p,int id,String title,String hint,int icon){
        android.net.Uri url=android.net.Uri.parse(getString(id).trim());
        if(!"https".equals(url.getScheme())||url.getHost()==null||
                (id==R.string.repository_url&&!"github.com".equalsIgnoreCase(url.getHost()))){
            text(p.box,0,16,BLUE).setText(title+tr(" · Ссылка появится позже"," · Link coming soon"));
            return;
        }
        p.rowIcon(icon,title,hint,false,()->{
            try{startActivity(new Intent(Intent.ACTION_VIEW,url));}
            catch(RuntimeException e){message(tr("Не удалось открыть ссылку","Could not open link"));}
        });
    }
    @Override public void onBackPressed(){if(welcome!=null){welcome.back();return;}if(tab!=0)show(tab==4||tab==5?2:0);else super.onBackPressed();}
    private final android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());
    private LocationManager lm;
    private LocationListener listener;
    private Location point;
    private TextView position,address;
    private Button lookup,clear,locate;
    private int generation;
    private boolean awaiting;
    private LinearLayout details;
    private TextView disclosure;

    private void expandCheck(boolean expanded){
        if(!expanded)resetPoint(R.string.idle);
        reveal(details,expanded);
    }
    private boolean testOnly=true;
    private final java.util.Set<String> sources=new java.util.LinkedHashSet<>();
    private Location cachedMock;
    private int gpsInfo;
    private static boolean marked(Location v){
        return android.os.Build.VERSION.SDK_INT>=31?v.isMock():v.isFromMockProvider();
    }
    private static String label(Location value){
        String p=value.getProvider();
        return "gps".equals(p)?"GPS":"network".equals(p)?"Network":"fused".equals(p)?"Fused":"Android";
    }
    private void consider(Location v){
        if(!testOnly||v==null)return;
        long previous=cachedMock==null?0:cachedMock.getElapsedRealtimeNanos();
        if(FixPolicy.recentMock(marked(v),android.os.SystemClock.elapsedRealtimeNanos(),
                v.getElapsedRealtimeNanos(),previous))cachedMock=v;
    }
    private void showPoint(Location value,boolean cached){
        stopFix();cachedMock=null;point=value;
        boolean fine=granted(ACCESS_FINE_LOCATION),mock=marked(value);
        String source=label(value);
        String coords=String.format(java.util.Locale.US,fine?"%.5f, %.5f":"%.2f, %.2f",
            value.getLatitude(),value.getLongitude());
        String time=android.text.format.DateFormat.getTimeFormat(MainActivity.this).format(new Date(value.getTime()));
        String accuracy=value.hasAccuracy()?getString(R.string.meters,Math.round(value.getAccuracy())):getString(R.string.unknown);

        position.setText((cached?getString(R.string.cached)+"\n":"")+source+" · "+coords+"\n"+(fine?"":getString(R.string.approx)+" · ")+accuracy+" · "+time+
            "\n"+getString(mock?R.string.mock:R.string.unmarked));
        address.setText(R.string.pending_address);address.setVisibility(View.VISIBLE);
        lookup.setEnabled(true);lookup.setVisibility(View.VISIBLE);
        locate.setText(R.string.find_place);locate.setEnabled(true);
    }
    private void noResult(){
        String summary=String.join(", ",sources);
        int status=gpsInfo;
        if(testOnly && cachedMock!=null && granted(ACCESS_COARSE_LOCATION)
                && FixPolicy.recentMock(marked(cachedMock),android.os.SystemClock.elapsedRealtimeNanos(),
                    cachedMock.getElapsedRealtimeNanos(),0)){
            showPoint(cachedMock,true);
        }else resetPoint(testOnly?R.string.no_mock:R.string.no_fix);
        if(!summary.isEmpty())position.append("\n"+getString(R.string.received,summary));
        if(testOnly&&status!=0)position.append("\n"+getString(status));
    }
    private final Runnable timeout=this::noResult;
    private final Runnable addressTimeout=()->{generation++;address.setText(R.string.no_address);lookup.setEnabled(true);};

    private TextView czState;
    private Button czAction;
    private boolean lastRunning;
    private final Runnable updateCz=new Runnable(){
        public void run(){
            if(!visible||tab!=0||czState==null)return;
            boolean active=CzechService.running;
            if(lastRunning!=active){resetPoint(R.string.idle);lastRunning=active;}
            boolean dirty=!active&&CzechService.pending(MainActivity.this);
            int state=dirty?R.string.cz_dirty:CzechService.message;
            czState.setTextColor(outline()?(active&&state==R.string.cz_ok?0xffffffff:state==R.string.cz_idle?0xffbbbbbb:sea.accent):active&&state==R.string.cz_ok?0xff83e4b7:state==R.string.cz_idle?MUTED:0xffffcd89);
            String value=getString(state);
            if(active&&CzechService.paused)value+="\n"+getString(R.string.pause_risk);

            if(!value.contentEquals(czState.getText()))czState.setText(value);
            czAction.setText(active?R.string.cz_stop:dirty?R.string.cz_cleanup:R.string.cz_start);
            main.postDelayed(this,1000);
        }
    };
    private boolean profilesOpen;
    private void profileCard(LinearLayout parent){
        JSONObject data;
        try{data=Vault.load(this);}catch(Exception e){say(R.string.vault_error);return;}
        boolean work=data.optBoolean("skipWork",false),space=data.optBoolean("skipPrivate",false);
        int count=(work?1:0)+(space?1:0);
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);
        TextView row=menu(parent,R.drawable.ui_3,tr("Профили","Profiles")+(count==0?"":"  ·  "+count),()->{
            profilesOpen=!profilesOpen;reveal(c,profilesOpen);
        });
        parent.addView(c,-1,-2);c.setTag(row);reveal(c,profilesOpen);
        text(c,0,16,BLUE).setText(tr("Без подмены","No mock location"));
        Switch sw=toggle(c,R.string.profile_work_label,work);
        Switch sp=toggle(c,R.string.profile_private_label,space);
        sw.setOnCheckedChangeListener((w,on)->tap(w));
        sp.setOnCheckedChangeListener((w,on)->tap(w));
        text(c,0,14,MUTED).setText(tr("Когда открыто приложение из отмеченного профиля, подмена приостанавливается на всём телефоне. Рабочий профиль включает и сам Shelter. Возврат через 3 с после выхода.","Opening an app from a selected profile pauses mock location device-wide. The work profile includes Shelter. Resumes 3 seconds after leaving."));
        text(c,0,14,MUTED).setText(tr("Shizuku проверяет активный профиль с задержкой. Пока профиль неизвестен, доступно реальное место. Фоновые приложения отдельно не изолируются.","Shizuku detects the active profile with a delay. Real location is available while the profile is unknown. Background apps are not isolated."));
        button(c,R.string.dns_save,true,v->{
            boolean a=sw.isChecked(),b=sp.isChecked();
            if(CzechService.running){
                new Sheet(this).setTitle(tr("Остановить подмену?","Stop mock location?"))
                    .setMessage(tr("Для изменения профилей подмена остановится. Запусти её снова после сохранения.","Changing profiles stops mock location. Restart after saving."))
                    .setPositiveButton(tr("Сохранить","Save"),(d,i)->{
                        stopService(new Intent(this,CzechService.class));saveProfiles(a,b);
                    }).setNegativeButton(android.R.string.cancel,null).show();
            }else saveProfiles(a,b);
        });
    }
    private void saveProfiles(boolean work,boolean space){
        try{
            Vault.save(this,Vault.load(this).put("skipWork",work).put("skipPrivate",space));
            profilesOpen=false;show(0);say(R.string.saved);
        }catch(Exception e){say(R.string.vault_error);}
    }
    private void czechCard(){
        LinearLayout c=card(CARD);
        LinearLayout h=stack(c,true);badge(h,R.drawable.ui_0);
        text(h,R.string.gps_heading,19,WHITE);
        text(c,0,16,WHITE).setText(chosen.toString());
        czState=text(c,CzechService.message,15,MUTED);
        czAction=button(c,R.string.cz_start,true,v->{
            if(CzechService.running){
                expandCheck(false);stopService(new Intent(this,CzechService.class));
            }else if(CzechService.pending(this)){
                if(!CzechService.selected(this)){mockDialog();return;}
                CzechService.message=CzechService.release(this)?R.string.cz_idle:R.string.cz_dirty;
            }else prepareCzech();
            main.removeCallbacks(updateCz);updateCz.run();
        });
        menu(c,R.drawable.ui_1,tr("Карта","Map"),()->show(3));
        LinearLayout options=new LinearLayout(this);options.setOrientation(LinearLayout.VERTICAL);
        TextView arrow=menu(c,R.drawable.ui_2,tr("Настройки","Settings"),()->{
            boolean open=options.getVisibility()!=View.VISIBLE;
            if(!open)expandCheck(false);
            reveal(options,open);
        });
        c.addView(options,-1,-2);options.setTag(arrow);reveal(options,false);
        options.setPadding(dp(12),0,0,0);
        profileCard(options);
        LinearLayout appPanel=fold(options,tr("Приложения","Apps"),true);
        if(appsOpen)ruleCard(appPanel);
        locationDetails(options);
        main.removeCallbacks(updateCz);updateCz.run();
    }
    private void mockDialog(){mockDialog(false);}
    private void mockDialog(boolean resume){
        new Sheet(this).setTitle(tr("Приложение для подмены","Mock location app"))
            .setMessage(R.string.cz_choose)
            .setPositiveButton(tr("Открыть","Open"),(d,i)->{if(resume)resumeSetup=90;developerSettings();})
            .setNegativeButton(android.R.string.cancel,null).show();
    }
    private void notificationDialog(){
        android.app.NotificationManager nm=getSystemService(android.app.NotificationManager.class);
        boolean channel=nm.areNotificationsEnabled() && nm.getNotificationChannel(CzechService.CHANNEL)!=null;
        new Sheet(this).setTitle(tr("Уведомления","Notifications"))
            .setMessage(channel?tr("Включи уведомления категории «Подмена».","Enable mock location notifications."):tr("Разреши уведомления Veylfin. В них можно остановить подмену.","Allow Veylfin notifications to stop mock location from the notification."))
            .setPositiveButton(tr("Открыть","Open"),(d,i)->{
                Intent target=new Intent(channel?Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS:Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .setPackage("com.android.settings").putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName());
                if(channel)target.putExtra(Settings.EXTRA_CHANNEL_ID,CzechService.CHANNEL);
                try{startActivity(target);}catch(RuntimeException e){appSettings(R.string.cz_notification);}
            }).setNegativeButton(android.R.string.cancel,null).show();
    }
    private void prepareCzech(){
        if(!CzechService.selected(this)){mockDialog(true);return;}
        readNeeds();
        if(needStats&&!CzechService.usage(this)){usageDialog(true);return;}
        if(needProfiles&&!NetworkService.authorized()){shizuku(87);return;}
        if(!lm.isLocationEnabled()){explain(R.string.disabled,Settings.ACTION_LOCATION_SOURCE_SETTINGS);return;}
        if(!granted(ACCESS_FINE_LOCATION)){
            requestPermissions(new String[]{ACCESS_FINE_LOCATION,ACCESS_COARSE_LOCATION},42);return;
        }
        if(android.os.Build.VERSION.SDK_INT>=33&&!granted(android.Manifest.permission.POST_NOTIFICATIONS)){
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},43);return;
        }
        if(!CzechService.notices(this)){notificationDialog();return;}
        if(getPreferences(MODE_PRIVATE).getBoolean("mockNoticeAccepted",false)){
            launchMock();return;
        }
        new Sheet(this).setTitle(R.string.cz_title).setMessage(chosen.toString()+"\n\n"+getString(R.string.cz_warning))
          .setNegativeButton(android.R.string.cancel,null)
          .setPositiveButton(R.string.cz_start,(d,i)->{
            getPreferences(MODE_PRIVATE).edit().putBoolean("mockNoticeAccepted",true).apply();
            launchMock();
          }).show();
    }
    private void launchMock(){
        try{
            resetPoint(R.string.idle);
            startForegroundService(new Intent(this,CzechService.class));
        }catch(RuntimeException e){CzechService.message=R.string.cz_fail;}
    }
    private void explain(int hint,String action){
        new Sheet(this).setMessage(hint).setNegativeButton(android.R.string.cancel,null)
          .setPositiveButton(R.string.settings,(d,i)->open(action)).show();
    }
    private void appSettings(int hint){
        new Sheet(this).setMessage(hint).setNegativeButton(android.R.string.cancel,null)
          .setPositiveButton(R.string.settings,(d,i)->{
            try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:"+getPackageName())).setPackage("com.android.settings"));}
            catch(RuntimeException e){open(Settings.ACTION_SETTINGS);}
          }).show();
    }
    private void locationDetails(LinearLayout parent){
        lm=getSystemService(LocationManager.class);
        disclosure=menu(parent,R.drawable.ui_5,tr("Координаты","Coordinates"),()->expandCheck(details.getVisibility()!=View.VISIBLE));
        details=stack(parent,false);details.setTag(disclosure);
        LinearLayout c=details;

        position=text(c,R.string.idle,16,WHITE);
        address=text(c,0,16,MUTED);
        address.setVisibility(View.GONE);
        position.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        address.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        locate=button(c,R.string.find_place,true,v->askPoint());
        LinearLayout row=stack(c,true);
        lookup=button(row,R.string.lookup,false,v->confirmAddress());
        clear=button(row,R.string.hide,false,v->expandCheck(false));
        expandCheck(false);
    }
    private void stopFix(){
        main.removeCallbacks(timeout);
        if(listener!=null){
            try{lm.removeUpdates(listener);}catch(SecurityException ignored){}
            listener=null;
        }
    }
    private void resetPoint(int message){
        generation++;awaiting=false;stopFix();main.removeCallbacks(addressTimeout);
        point=null;cachedMock=null;gpsInfo=0;sources.clear();
        if(position==null)return;
        position.setText(message);address.setText("");address.setVisibility(View.GONE);
        lookup.setVisibility(View.GONE);clear.setVisibility(View.GONE);
        locate.setEnabled(true);locate.setText(R.string.find_place);
    }
    private boolean granted(String permission){
        return checkSelfPermission(permission)==android.content.pm.PackageManager.PERMISSION_GRANTED;
    }
    private void askPoint(){
        resetPoint(R.string.idle);
        if(CzechService.running){
            requestPoint(true);
            return;
        }
        int ticket=generation;
        new Sheet(this).setTitle(R.string.find_place).setMessage(R.string.actual)
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(R.string.show_once,(d,i)->{
                if(visible&&tab==0&&ticket==generation&&!CzechService.running)requestPoint(false);
            }).show();
    }
    private void requestPoint(boolean simulated){
        testOnly=simulated;
        if(!lm.isLocationEnabled()){
            new Sheet(this).setMessage(R.string.disabled)
              .setPositiveButton(R.string.settings,(d,i)->open(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
              .setNegativeButton(android.R.string.cancel,null).show();return;
        }
        if(!granted(ACCESS_COARSE_LOCATION)){
            awaiting=true;
            requestPermissions(new String[]{ACCESS_FINE_LOCATION,ACCESS_COARSE_LOCATION},41);
        }else startFix();
    }
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
        super.onRequestPermissionsResult(code,permissions,results);
        if(code==ASK_PRECISE||code==ASK_NOTICES){
            if(welcome!=null)welcome.check();
            return;
        }
        if(code==44){
            if(granted(android.Manifest.permission.POST_NOTIFICATIONS)&&tab==0&&!NetworkService.running)manageAuto();
            else openNetworkNotices();return;
        }
        if((code==42||code==43)&&tab==0&&!isFinishing()){
            if(code==42&&!granted(ACCESS_FINE_LOCATION))appSettings(R.string.cz_permission);
            else if(code==43&&(!granted(android.Manifest.permission.POST_NOTIFICATIONS)||!CzechService.notices(this)))notificationDialog();
            else prepareCzech();
            return;
        }
        if(code!=41||testOnly!=CzechService.running||!awaiting||tab!=0||!visible)return;
        awaiting=false;
        if(granted(ACCESS_COARSE_LOCATION))startFix();else resetPoint(R.string.refused);
    }
    private void startFix(){
        resetPoint(R.string.looking);
        locate.setEnabled(false);locate.setText(R.string.looking);
        clear.setVisibility(View.VISIBLE);
        final int ticket=generation;
        boolean fine=granted(ACCESS_FINE_LOCATION);
        try{
            final long requested=android.os.SystemClock.elapsedRealtimeNanos();
            listener=new LocationListener(){
                public void onLocationChanged(Location value){
                    if(ticket!=generation||listener!=this||!visible||tab!=0||testOnly!=CzechService.running)return;
                    long measured=value.getElapsedRealtimeNanos();
                    if(measured<requested){consider(value);return;}
                    boolean mock=marked(value);
                    if(!mock){
                        sources.add(label(value));
                        if("gps".equals(value.getProvider()))gpsInfo=R.string.gps_plain;
                    }
                    if(!FixPolicy.accept(testOnly,mock,requested,android.os.SystemClock.elapsedRealtimeNanos(),measured))return;
                    showPoint(value,false);
                }
                public void onStatusChanged(String p,int s,Bundle b){}
                public void onProviderEnabled(String p){}
                public void onProviderDisabled(String p){/* Other providers may still deliver. */}
            };
            main.postDelayed(timeout,25000);
            gpsInfo=fine?R.string.gps_unavailable:R.string.gps_permission;
            boolean subscribed=false;
            for(String provider:new String[]{"fused","network","gps"}){
                if("gps".equals(provider)&&!fine)continue;
                try{
                    if(!lm.isProviderEnabled(provider))continue;
                    if(testOnly){
                        try{consider(lm.getLastKnownLocation(provider));}
                        catch(IllegalArgumentException|SecurityException ignored){}
                    }
                    lm.requestLocationUpdates(provider,1000L,0f,listener,android.os.Looper.getMainLooper());
                    if("gps".equals(provider))gpsInfo=R.string.gps_silent;
                    subscribed=true;
                    if(!testOnly)break;
                }catch(SecurityException|IllegalArgumentException ignored){}
            }
            if(!subscribed)noResult();
            else if(cachedMock!=null)position.setText(R.string.wait_cached);
        }catch(SecurityException|IllegalArgumentException ex){resetPoint(R.string.no_fix);}
    }
    private void confirmAddress(){
        if(point==null)return;
        int ticket=generation;
        new Sheet(this).setTitle(R.string.lookup).setMessage(R.string.consent)
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(R.string.once,(d,i)->{
                if(ticket==generation&&point!=null&&visible&&granted(ACCESS_COARSE_LOCATION))resolve();
            }).show();
    }
    private void resolve(){
        if(!Geocoder.isPresent()){address.setText(R.string.no_address);return;}
        final int ticket=++generation;
        double lat=point.getLatitude(),lon=point.getLongitude();
        lookup.setEnabled(false);address.setText(R.string.resolving);
        main.postDelayed(addressTimeout,15000);
        Geocoder decoder=new Geocoder(getApplicationContext(),java.util.Locale.getDefault());
        new Thread(()->{
            String line=null;
            try{
                java.util.List<Address> found=decoder.getFromLocation(lat,lon,1);
                if(found!=null&&!found.isEmpty())line=found.get(0).getAddressLine(0);
            }catch(java.io.IOException|RuntimeException ignored){}
            final String result=line;
            main.post(()->{
                if(ticket!=generation||!visible||tab!=0)return;
                main.removeCallbacks(addressTimeout);lookup.setEnabled(true);
                if(result==null||result.trim().isEmpty())address.setText(R.string.no_address);
                else address.setText(getString(R.string.near,result));
            });
        },"AddressLookup").start();
    }
    private void open(String action){
        if(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS.equals(action)){developerSettings();return;}
        try{
            Intent i=new Intent(action).setPackage("com.android.settings");startActivity(i);
        }catch(android.content.ActivityNotFoundException|SecurityException e){
            if(!Settings.ACTION_SETTINGS.equals(action))open(Settings.ACTION_SETTINGS);
            else Toast.makeText(this,R.string.no,Toast.LENGTH_SHORT).show();
        }
    }

    private String desired="",desiredLabel="";
    private boolean mobileOnly;


    private static final String SETTINGS_KEY=":settings:fragment_args_key";
    private void preferenceScreen(String action,String key,int tipText){
        android.os.Bundle args=new android.os.Bundle();
        args.putString(SETTINGS_KEY,key);
        Intent target=new Intent(action).setPackage("com.android.settings")
            .putExtra(SETTINGS_KEY,key).putExtra(":settings:show_fragment_args",args);
        try{startActivity(target);say(tipText);}
        catch(android.content.ActivityNotFoundException|SecurityException ex){
            new Sheet(this).setMessage(tipText).setPositiveButton(android.R.string.ok,null).show();
        }
    }
    private void developerSettings(){
        preferenceScreen(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,"mock_location_app",R.string.mock_hint);
    }
    private Runnable pendingQuick;
    private OneShot pendingJob;
    private interface Command {String run(android.os.IBinder binder)throws Exception;}
    private final class OneShot implements android.content.ServiceConnection {
        final Command command;
        final java.util.function.Consumer<String> done;
        final rikka.shizuku.Shizuku.UserServiceArgs args=
            new rikka.shizuku.Shizuku.UserServiceArgs(new android.content.ComponentName(MainActivity.this,QuickBridge.class))
                .daemon(false).processNameSuffix("quick").debuggable(false).version(27);
        final Runnable timeout=()->finish(null);
        OneShot(Command cmd,java.util.function.Consumer<String> callback){command=cmd;done=callback;}
        void start(){
            pendingJob=this;main.postDelayed(timeout,12000);
            try{rikka.shizuku.Shizuku.bindUserService(args,this);}catch(Exception e){finish(null);}
        }
        public void onServiceConnected(android.content.ComponentName n,android.os.IBinder binder){
            if(pendingJob!=this)return;
            new Thread(()->{
                try{
                    String value=command.run(binder);
                    main.post(()->finish(value));
                }catch(Exception e){main.post(()->finish(null));}
            },"QuickSetting").start();
        }
        public void onServiceDisconnected(android.content.ComponentName n){main.post(()->finish(null));}
        void finish(String value){
            if(pendingJob!=this)return;
            pendingJob=null;main.removeCallbacks(timeout);
            try{rikka.shizuku.Shizuku.unbindUserService(args,this,true);}catch(Exception ignored){}
            if(!isFinishing()&&!isDestroyed()&&visible)done.accept(value);
        }
    }
    private void once(Command command,java.util.function.Consumer<String> done){
        if(pendingJob!=null){message(tr("Запрос уже выполняется","Request in progress"));return;}
        if(!NetworkService.authorized()){
            pendingQuick=()->once(command,done);shizuku(89);return;
        }
        new OneShot(command,done).start();
    }
    private void currentNetwork(java.util.function.Consumer<String> done){
        once(SystemBridge::currentWifi,value->{
            if(!NetworkRules.validName(value)){message(tr("Не удалось прочитать имя Wi-Fi. Подключись к сети или введи имя вручную.","Cannot read Wi-Fi name. Connect or enter the name manually."));return;}
            done.accept(value);
        });
    }
    private String fallback="";
    private void loadDns(){
        mine.clear();desired="";desiredLabel="Android";fallback="";
        try{
            JSONObject data=Vault.load(this);
            JSONObject profiles=data.optJSONObject("dnsProfiles");
            if(profiles!=null)for(Iterator<String> it=profiles.keys();it.hasNext();){
                String k=it.next();if(DnsProfile.validServer(k)&&DnsProfile.tier(k)<0)mine.put(k,profiles.optString(k,tr("Свой DNS","Custom DNS")));
            }
            String key=data.optString("dnsSelected","");
            if(mine.containsKey(key)&&data.optBoolean("personalSelected",false)){desired=key;desiredLabel=labelDns(key);}
            if(DnsProfile.tier(key)>=0){desired=key;desiredLabel=DnsProfile.title(key);}
            String f=data.optString("reserve","");
            if(canBack(f))fallback=f;
        }catch(Exception e){say(R.string.vault_error);}
    }
    private void reloadDns(){
        if(!NetworkService.running)return;
        try{startService(new Intent(this,NetworkService.class).setAction(NetworkService.RELOAD).putExtra("saved",savedMode()));}
        catch(Exception e){message(tr("Запусти правила заново","Restart rules"));}
    }
    private void chooseServer(String key){
        try{
            JSONObject data=Vault.load(this);
            if(!key.equals(desired))data.remove("reserve");
            Vault.save(this,data.put("dnsSelected",key).put("personalSelected",mine.containsKey(key)));
            getPreferences(MODE_PRIVATE).edit().putBoolean("savedDns",key.isEmpty()).apply();
            loadDns();reloadDns();refresh();paintAuto();
            if(!NetworkService.dnsEnabled)message(tr("Сохранено для автоматизации","Saved for automation"));
        }catch(Exception e){say(R.string.vault_error);}
    }
    private final Map<String,String> mine=new LinkedHashMap<>();
    private static final int[] artwork={R.drawable.dns_icon_0,R.drawable.dns_icon_1,R.drawable.dns_icon_2,
        R.drawable.dns_icon_3,R.drawable.dns_icon_4,R.drawable.dns_icon_5,R.drawable.dns_icon_6,R.drawable.dns_icon_7,R.drawable.dns_icon_8,R.drawable.ui_9,R.drawable.ui_7,R.drawable.ui_15,R.drawable.ui_0,R.drawable.ui_1,R.drawable.ui_5,R.drawable.ui_4,R.drawable.ui_14,R.drawable.ui_10};
    private String labelDns(String key){return mine.containsKey(key)?mine.get(key):DnsProfile.title(key);}
    private String systemTitle(){
        String name=NetworkService.primaryLabel;
        return name.isEmpty()||name.equals("Android")?tr("Из Android","From Android"):name+" · Android";
    }
    private int art(String key){
        if(key.endsWith(".nextdns.io"))return 8;
        if(key.endsWith(".adguard-dns.com")||key.endsWith(".adguard.com"))return 2;
        for(int i=0;i<DnsProfile.providers().length;i++)
            if(!key.isEmpty()&&Arrays.asList(DnsProfile.servers[i]).contains(key))return i;
        return 6;
    }
    private final class Picker {
        final android.app.Dialog dialog=new android.app.Dialog(MainActivity.this);
        final LinearLayout box;
        Picker(String title){
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout root=new LinearLayout(MainActivity.this);root.setOrientation(LinearLayout.VERTICAL);
            root.setBackground(glass(Glass.MODAL));root.setPadding(dp(14),dp(15),dp(14),dp(10));
            TextView t=text(root,0,22,WHITE);t.setText(title);t.setPadding(dp(10),dp(6),0,dp(13));
            ScrollView scroll=new ScrollView(MainActivity.this);
            root.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
            box=new LinearLayout(MainActivity.this);box.setOrientation(LinearLayout.VERTICAL);scroll.addView(box,-1,-2);
            Button done=button(root,android.R.string.cancel,false,v->dialog.dismiss());done.setText(tr("Закрыть","Close"));
            dialog.setContentView(root);Window w=dialog.getWindow();
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
            if(getPreferences(MODE_PRIVATE).getBoolean("secure",true))w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        void row(int image,String name,String hint,boolean selected,Runnable action){
            rowIcon(artwork[image],name,hint,selected,action,true);
        }
        void rowIcon(int resource,String name,String hint,boolean selected,Runnable action){
            rowIcon(resource,name,hint,selected,action,false);
        }
        void rowIcon(int resource,String name,String hint,boolean selected,Runnable action,boolean themed){
            LinearLayout line=stack(box,true);line.setPadding(dp(10),dp(7),dp(8),dp(7));
            line.setMinimumHeight(dp(64));line.setBackground(feedback(selected?0xff263a58:0xff14161d,0xff32496b,0x55ffffff));
            ImageView icon=new ImageView(MainActivity.this);if(themed||comic()||outline())artwork(icon,resource);else icon.setImageResource(resource);
            int size=38;line.addView(icon,dp(size),dp(size));
            LinearLayout titles=stack(line,false);titles.setPadding(dp(13),0,dp(4),0);
            titles.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
            TextView label=text(titles,0,17,WHITE);label.setText(name);label.setPadding(0,0,0,0);
            if(!hint.isEmpty()){TextView sub=text(titles,0,13,selected?BLUE:MUTED);sub.setText(hint);sub.setPadding(0,dp(2),0,0);}
            TextView arrow=text(line,0,21,selected?0xff84e5c4:MUTED);arrow.setText(selected?"✓":"›");
            arrow.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
            line.setFocusable(true);line.setOnClickListener(v->{tap(v);dialog.dismiss();action.run();});
        }
        void show(){
            dialog.show();int width=Math.min(dp(440),getResources().getDisplayMetrics().widthPixels-dp(32));
            dialog.getWindow().setLayout(width,WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
    private void dnsPicker(){
        loadDns();
        Picker p=new Picker(tr("Поставщик","Provider"));
        String[] hints={tr("Обычный, защита, детский","Standard, protection, family"),tr("Обычный, защита, детский","Standard, protection, family"),tr("Обычный и детский","Standard and family"),tr("Обычный","Standard"),tr("Обычный и защита","Standard and protection")};
        for(int j=0;j<DnsProfile.providers().length;j++){
            final int i=j;
            p.row(i,DnsProfile.providers()[i],hints[i],!savedMode()&&Arrays.asList(DnsProfile.servers[i]).contains(desired),()->levels(i));
        }
        p.row(5,tr("Из Android","From Android"),systemTitle().equals(tr("Из Android","From Android"))?tr("Системный сервер","System server"):NetworkService.primaryLabel,savedMode(),()->chooseServer(""));
        p.row(6,tr("Свой DNS","Custom DNS"),mine.isEmpty()?tr("Добавить сервер","Add server"):tr("Сохранено · ","Saved · ")+mine.size(),!savedMode()&&mine.containsKey(desired),this::personal);
        p.row(7,tr("Резерв","Backup"),fallback.isEmpty()?tr("Не выбран","Not selected"):labelDns(fallback),false,this::backupPicker);
        p.show();
    }
    private void personal(){
        if(mine.isEmpty()){newServer(false);return;}
        Picker p=new Picker(tr("Свои DNS","Custom servers"));
        for(String key:mine.keySet()){
            boolean chosen=!savedMode()&&key.equals(desired);
            p.row(art(key),labelDns(key),chosen?tr("Основной","Primary"):key.equals(fallback)?tr("Резерв","Backup"):tr("Личный","Personal"),chosen,()->personalActions(key));
        }
        p.row(6,tr("Добавить","Add"),tr("Имя сервера DNS-over-TLS","DNS-over-TLS hostname"),false,()->newServer(false));
        p.show();
    }
    private void newServer(boolean forBackup){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(24),dp(6),dp(24),0);
        EditText title=input(form,R.string.dns_name),host=input(form,R.string.dns_host);
        title.setHint(tr("Название","Name"));host.setHint(tr("Имя хоста из настроек DNS","Hostname from DNS settings"));
        host.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(253)});
        host.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        text(form,0,14,MUTED).setText(tr("Вставь полное имя для частного DNS Android. Без https://, пути и порта. Профиль хранится на телефоне.","Enter the Android private DNS hostname without https://, path or port. The profile is stored locally."));
        AlertDialog d=new Sheet(this).setTitle(forBackup?tr("Свой резерв","Custom backup"):tr("Свой DNS","Custom DNS")).setView(form)
            .setPositiveButton(tr("Сохранить","Save"),null).setNegativeButton(android.R.string.cancel,null).create();
        if(getPreferences(MODE_PRIVATE).getBoolean("secure",true))d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try{
                String name=title.getText().toString().trim(),key=DnsProfile.normalize(host.getText().toString());
                if(name.isEmpty()||name.length()>36){title.setError(tr("От 1 до 36 символов","1 to 36 characters"));return;}
                if(DnsProfile.tier(key)>=0){host.setError(tr("Уже есть в каталоге","Already listed"));return;}
                if(forBackup&&!savedMode()&&key.equals(desired)){host.setError(tr("Уже используется как основной","Already primary"));return;}
                for(String k:mine.keySet())if(!key.equals(k)&&labelDns(k).equalsIgnoreCase(name)){title.setError(tr("Название занято","Name taken"));return;}
                JSONObject data=Vault.load(this),profiles=data.optJSONObject("dnsProfiles");
                if(profiles==null)profiles=new JSONObject();
                Vault.save(this,data.put("dnsProfiles",profiles.put(key,name)));
                d.dismiss();loadDns();
                if(forBackup)confirmBackup(key);else personalActions(key);
            }catch(IllegalArgumentException ex){host.setError(tr("Нужно имя хоста","Hostname required"));}
            catch(Exception e){say(R.string.vault_error);}
        });
    }
    private void personalActions(String key){
        Picker p=new Picker(labelDns(key));
        p.row(art(key),tr("Основной","Primary"),tr("Заменит имя DNS в Android","Replaces the Android DNS hostname"),!savedMode()&&key.equals(desired),()->chooseServer(key));
        if(canBack(key))p.row(7,tr("В резерв","Use as backup"),tr("Для выбранного сервера","For the selected server"),key.equals(fallback),()->confirmBackup(key));
        button(p.box,R.string.remove,false,v->{
            p.dialog.dismiss();
            if(key.equals(fallback)||(!savedMode()&&key.equals(desired))){message(tr("Сначала смени основной сервер или отключи резерв","Change the primary server or disable backup first"));return;}
            new Sheet(this).setMessage(tr("Удалить профиль с телефона? Системный DNS останется прежним.","Delete profile from this phone? System DNS stays unchanged."))
                .setPositiveButton(tr("Удалить","Delete"),(d,i)->{
                    try{JSONObject data=Vault.load(this);data.getJSONObject("dnsProfiles").remove(key);Vault.save(this,data);loadDns();}
                    catch(Exception e){say(R.string.vault_error);}
                }).setNegativeButton(android.R.string.cancel,null).show();
        });
        p.show();
    }
    private void levels(int provider){
        String[] desc={tr("Без фильтрации","Unfiltered"),tr("Опасные сайты","Blocks malicious sites"),tr("Опасные сайты и 18+","Blocks malicious and adult sites")};
        ArrayList<String> entries=new ArrayList<>(),keys=new ArrayList<>();
        for(int i=0;i<3;i++){
            String key=DnsProfile.servers[provider][i];if(key.isEmpty())continue;
            keys.add(key);entries.add((!savedMode()&&desired.equals(key)?"✓  ":"")+DnsProfile.levels()[i]+" · "+desc[i]);
        }
        new Sheet(this).setTitle(DnsProfile.providers()[provider])
            .setItems(entries.toArray(new String[0]),(d,i)->{
                String key=keys.get(i);
                new Sheet(this).setTitle(DnsProfile.title(key))
                  .setMessage(key+tr("\n\nПри применении сервер заменит имя DNS в Android. Поставщик увидит DNS-запросы. Фильтрация зависит от поставщика.","\n\nThis server will replace the Android DNS hostname. The provider will see your DNS queries. Filtering varies by provider."))
                  .setPositiveButton(tr("Выбрать","Select"),(a,j)->chooseServer(key)).setNegativeButton(android.R.string.cancel,null).show();
            }).setNegativeButton(tr("Назад","Back"),(d,i)->dnsPicker()).show();
    }
    private boolean canBack(String key){
        return DnsProfile.pair(savedMode()?DnsProfile.SAVED:desired,key,mine.containsKey(desired),mine.containsKey(key));
    }
    private void backupPicker(){
        loadDns();
        Picker p=new Picker(tr("Резерв","Backup"));
        p.row(7,tr("Выключен","Off"),tr("Без переключений","No switching"),fallback.isEmpty(),()->saveBackup(""));
        if(savedMode()||mine.containsKey(desired)){
            for(String key:mine.keySet())if(canBack(key))
                p.row(art(key),labelDns(key),tr("Личный DNS","Personal DNS"),key.equals(fallback),()->confirmBackup(key));
            p.row(6,tr("Свой DNS","Custom DNS"),tr("Добавить в резерв","Add backup"),false,()->newServer(true));
        }else for(String[] group:DnsProfile.servers)for(String key:group)
            if(canBack(key))p.row(art(key),labelDns(key),tr("Публичный DNS","Public DNS"),key.equals(fallback),()->confirmBackup(key));
        p.show();
    }
    private void confirmBackup(String key){
        if(!canBack(key)){message(tr("Нужен другой сервер","Choose another server"));return;}
        new Sheet(this).setTitle(tr("Резерв · ","Backup · ")+labelDns(key))
            .setMessage(tr("Основной · ","Primary · ")+dnsSource()+tr("\n\nПосле двух сбоев проверки Android запросы могут перейти на резерв. Фильтры могут отличаться. Сбой сети тоже может вызвать переход. Имя основного сервера сохраняется зашифрованным. Повторный запуск правил вернёт основной DNS на подходящей сети.","\n\nAfter two failed Android checks, queries may switch to the backup. Filters may differ. Network failures can also trigger a switch. The primary hostname is encrypted. Restarting rules restores primary DNS on a matching network."))
            .setPositiveButton(tr("Выбрать","Select"),(a,j)->saveBackup(key)).setNegativeButton(android.R.string.cancel,null).show();
    }
    private void saveBackup(String key){
        try{Vault.save(this,Vault.load(this).put("reserve",key));loadDns();reloadDns();paintAuto();say(R.string.saved);}
        catch(Exception e){say(R.string.vault_error);}
    }
    private void explainNetwork(int name,Policy.State state){
        boolean on=state==Policy.State.ON;
        String detail;
        if(state==Policy.State.UNKNOWN)
            detail=tr("Android не передал данные об этом подключении. Так бывает при смене сети или когда VPN скрывает тип соединения. Обнови данные позже.",
                      "Android did not report this connection. The network may be changing or a VPN may hide the transport. Refresh later.");
        else if(name==R.string.wifi)
            detail=on?tr("Android указывает Wi-Fi для текущего соединения. Доступ в интернет и безопасность сети проверяются отдельно.",
                         "Android reports Wi-Fi for this connection. This alone does not confirm internet access or network security."):
                      tr("Текущее соединение не использует Wi-Fi. Сам модуль Wi-Fi может быть включён.",
                         "This connection does not use Wi-Fi. The Wi-Fi radio may still be on.");
        else if(name==R.string.mobile)
            detail=on?tr("Соединение использует сеть оператора. Трафик может расходовать пакет мобильных данных.",
                         "This connection uses the carrier network. Data charges may apply."):
                      tr("Мобильная сеть не используется для этого соединения. Мобильные данные могут оставаться включёнными.",
                         "This connection does not use the cellular network. Mobile data may still be on.");
        else if(name==R.string.vpn)
            detail=on?tr("Veylfin подключён через VPN. Другие приложения и рабочий профиль могут использовать другой маршрут.",
                         "Veylfin uses a VPN. Other apps and the work profile may use a different route."):
                      tr("Android не показывает VPN для Veylfin. В других приложениях или профилях VPN может работать.",
                         "Android reports no VPN for Veylfin. Other apps or profiles may still use one.");
        else
            detail=on?tr("Android сообщает, что частный DNS активен. Системные DNS-запросы шифруются. Это не подтверждает блокировку рекламы или опасных сайтов.",
                         "Android reports Private DNS is active. System DNS queries are encrypted. This does not confirm ad or malware filtering."):
                      tr("Android не использует частный DNS на этом соединении. Запросы могут идти без шифрования. VPN и отдельные приложения могут использовать свой DNS.",
                         "Android Private DNS is inactive on this connection. Queries may be unencrypted. A VPN or individual apps may use their own DNS.");
        new Sheet(this).setTitle(getString(name)+" · "+getString(state==Policy.State.UNKNOWN?R.string.unknown:on?R.string.in_use:R.string.not_in_use))
            .setMessage(detail).setPositiveButton(tr("Понятно","Got it"),null).show();
    }
    private void notificationSettings(){
        android.app.NotificationManager nm=getSystemService(android.app.NotificationManager.class);
        String[] channels={CzechService.CHANNEL,NetworkService.CHANNEL,CzechService.ALERT,NetworkService.ERRORS};
        String[] labels={getString(R.string.cz_title),tr("Автоматизация","Automation"),getString(R.string.fault),tr("Сеть · ошибки","Network · errors")};
        int[] icons={R.drawable.ui_0,R.drawable.ui_10,R.drawable.ui_5,R.drawable.ui_6};
        LinearLayout c=card(CARD);
        entry(c,R.drawable.line_bell,tr("Все уведомления","All notifications"),
            nm.areNotificationsEnabled()?tr("Разрешены","Allowed"):tr("Отключены","Off"),this::openNetworkNotices);
        text(c,0,14,MUTED).setText(tr("Для работы GPS и автоматизации нужны уведомления. Чтобы убрать звук, выбери «Без звука» в нужной категории Android.",
          "GPS and automation need notifications. Choose Silent in an Android category to mute it."));
        LinearLayout categories=card(CARD);
        for(int i=0;i<channels.length;i++){
            String id=channels[i];
            android.app.NotificationChannel ch=nm.getNotificationChannel(id);
            if(ch==null){
                int importance=i<2?android.app.NotificationManager.IMPORTANCE_LOW:
                    i==2?android.app.NotificationManager.IMPORTANCE_HIGH:android.app.NotificationManager.IMPORTANCE_DEFAULT;
                ch=new android.app.NotificationChannel(id,labels[i],importance);
                if(i<2){ch.setSound(null,null);ch.enableVibration(false);ch.setShowBadge(false);}
                nm.createNotificationChannel(ch);
                ch=nm.getNotificationChannel(id);
            }
            boolean off=!nm.areNotificationsEnabled()||ch==null||ch.getImportance()==android.app.NotificationManager.IMPORTANCE_NONE;
            String status=off?tr("Отключены","Off"):ch.getImportance()<android.app.NotificationManager.IMPORTANCE_DEFAULT||ch.getSound()==null?
                tr("Без звука","Silent"):tr("Со звуком","Sound on");
            entry(categories,icons[i],labels[i],status,()->{
                try{startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,id));}
                catch(Exception e){openNetworkNotices();}
            });
        }
    }
    private final class NetRow {
        final LinearLayout row;
        final TextView label,badge;
        Policy.State status=Policy.State.UNKNOWN;
        NetRow(LinearLayout parent,int name){
            row=stack(parent,true);
            ((LinearLayout.LayoutParams)row.getLayoutParams()).bottomMargin=dp(6);
            row.setMinimumHeight(dp(48));
            row.setPadding(dp(4),dp(7),dp(8),dp(7));
            badge(row,name==R.string.wifi?R.drawable.ui_7:name==R.string.mobile?R.drawable.ui_8:
                name==R.string.vpn?R.drawable.ui_9:R.drawable.dns_icon_6);
            row.setBackground(feedback(CARD,0xff3d5880,0x66ffffff));
            row.setFocusable(true);
            row.setOnClickListener(v->{tap(v);refresh();explainNetwork(name,status);});
            label=text(row,name,16,WHITE);
            label.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
            badge=text(row,0,14,MUTED);
            badge.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
            badge.setMaxWidth(dp(124));
            badge.setPadding(dp(9),dp(5),dp(9),dp(5));
            badge.setGravity(Gravity.CENTER);
            badge.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            TextView arrow=text(row,0,24,BLUE);
            arrow.setText("ⓘ");arrow.setTextSize(17);arrow.setPadding(dp(9),0,0,0);
            arrow.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
            for(View child:new View[]{label,badge,arrow})child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        void render(Policy.State state){
            status=state;
            boolean on=state==Policy.State.ON,off=state==Policy.State.OFF;
            String value=getString(on?R.string.in_use:off?R.string.not_in_use:R.string.unknown);
            badge.setText((on?"✓ ":off?"× ":"– ")+value);
            badge.setTextColor(on?0xff85f6b6:off?0xffffa7ac:0xffd5dae5);
            if(outline()){
                badge.setBackground(null);
                badge.setTextColor(on?0xffffffff:off?sea.accent:0xffbbbbbb);
            }else badge.setBackground(shape(on?0xff103d32:off?0xff53252f:0xff384252,15));
            row.setContentDescription(label.getText()+", "+value+", "+tr("Что это значит","What this means"));
        }
    }
    private void badge(LinearLayout h,int icon){
        ImageView b=new ImageView(this);artwork(b,icon);
        
        int dim=dp(flat()||outline()?32:38);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dim,dim);lp.rightMargin=dp(12);h.addView(b,lp);
    }
    private void networkCard(){
        LinearLayout c=card(CARD);
        LinearLayout header=stack(c,true);
        badge(header,R.drawable.ui_6);TextView heading=text(header,R.string.live,19,WHITE);
        heading.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout reload=stack(header,true);
        reload.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
        reload.setPadding(dp(13),0,dp(14),0);
        reload.setMinimumHeight(dp(48));reload.setFocusable(true);
        reload.setContentDescription(getString(R.string.refresh));
        reload.setBackground(feedback(0xff1d2029,0xff364965,0x6097bdff));
        ImageView icon=new ImageView(this);
        artwork(icon,R.drawable.ui_11);
        reload.addView(icon,dp(28),dp(28));
        TextView caption=text(reload,R.string.refresh,15,BLUE);
        caption.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
        caption.setPadding(dp(7),0,0,0);
        caption.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        reload.setOnClickListener(v->{
            tap(v);
            icon.animate().cancel();icon.setRotation(0f);
            icon.animate().rotation(360f).setDuration(600)
                .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()).start();
            refresh();stamp.announceForAccessibility(stamp.getText());
        });
        stamp=text(c,0,13,MUTED);
        stamp.setPadding(0,dp(3),0,dp(10));
        wifiRow=new NetRow(c,R.string.wifi);
        cellRow=new NetRow(c,R.string.mobile);
        vpnRow=new NetRow(c,R.string.vpn);
        dnsRow=new NetRow(c,R.string.dns);
        loadDns();
        netStatus=text(c,0,14,MUTED);
        automationCard(fold(c,tr("Автоматизация","Automation"),false));
    }
    private void refresh(){
        if(tab!=0)return;
        NetworkCapabilities caps=null;LinkProperties link=null;boolean online=false,error=false;
        try{
            Network n=cm.getActiveNetwork();online=n!=null;
            if(online){caps=cm.getNetworkCapabilities(n);link=cm.getLinkProperties(n);}
            if(!java.util.Objects.equals(n,cm.getActiveNetwork()))error=true;
        }catch(SecurityException ex){error=true;}
        if(error){caps=null;link=null;}
        boolean wifi=caps!=null&&caps.hasTransport(TRANSPORT_WIFI);
        boolean mobile=caps!=null&&caps.hasTransport(TRANSPORT_CELLULAR);
        boolean vpn=caps!=null&&caps.hasTransport(TRANSPORT_VPN);
        boolean identified=caps!=null&&(vpn^caps.hasCapability(NET_CAPABILITY_NOT_VPN));
        boolean valid=caps!=null&&caps.hasCapability(NET_CAPABILITY_VALIDATED);
        boolean dns=link!=null&&link.isPrivateDnsActive();
        wifiRow.render(Policy.transport(caps!=null,vpn,wifi,mobile));
        cellRow.render(Policy.transport(caps!=null,vpn,mobile,wifi));
        vpnRow.render(Policy.status(identified,vpn));
        dnsRow.render(Policy.status(link!=null,dns));

        
        String clock=android.text.format.DateFormat.format("HH:mm:ss",new Date()).toString();
        int summary=error?R.string.unknown:!online?R.string.none:valid?R.string.net_ok:R.string.net_wait;
        stamp.setText(getString(summary)+"  ·  "+clock);
    }
    private final ConnectivityManager.NetworkCallback callback=new ConnectivityManager.NetworkCallback(){
        private void update(){runOnUiThread(()->{if(visible)refresh();});}
        @Override public void onAvailable(Network n){update();}
        @Override public void onLost(Network n){update();}
        @Override public void onCapabilitiesChanged(Network n,NetworkCapabilities c){update();}
        @Override public void onLinkPropertiesChanged(Network n,LinkProperties p){update();}
    };
    @Override protected void onStart(){
        super.onStart();if(welcome!=null)return;visible=true;updateAccess();netTick.run();main.removeCallbacks(updateCz);updateCz.run();
        try{cm.registerDefaultNetworkCallback(callback);registered=true;}
        catch(RuntimeException e){registered=false;}
        refresh();
    }
    @Override protected void onPause(){if(tab==0&&listener!=null)resetPoint(R.string.idle);super.onPause();}
    @Override protected void onStop(){
        if(tab==0&&details!=null)expandCheck(false);else resetPoint(R.string.idle);
        searchId++;main.removeCallbacks(updateCz);visible=false;if(registered){cm.unregisterNetworkCallback(callback);registered=false;}main.removeCallbacks(netTick);super.onStop();
    }
}
