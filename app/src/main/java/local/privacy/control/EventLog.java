// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import android.content.Context;
import android.content.SharedPreferences;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

// Local diagnostic log. Never pass coordinates, network names or personal DNS hostnames here.
final class EventLog {
    private static final int LIMIT=96*1024;
    private static File file;
    private static SharedPreferences prefs;
    static synchronized void init(Context c){
        // Shizuku helper processes run as the shell user and have no app storage.
        if(android.os.Process.myUid()<10000)return;
        file=new File(c.getFilesDir(),"events.log");
        prefs=c.getSharedPreferences("diagnostics",0);
        Thread.UncaughtExceptionHandler system=Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{
            try{error("CRASH",error);}catch(Throwable ignored){}
            if(system!=null)system.uncaughtException(thread,error);
        });
    }
    static synchronized boolean enabled(){return prefs!=null&&prefs.getBoolean("enabled",true);}
    static synchronized void enable(boolean on){
        if(prefs==null)return;
        if(!on)add("LOG","off");
        prefs.edit().putBoolean("enabled",on).apply();
        if(on)add("LOG","on");
    }
    static synchronized void add(String area,String text){
        if(!enabled())return;
        String line=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS",Locale.ROOT).format(new Date())+"  "+area+"  "+text+"\n";
        try{
            Files.write(file.toPath(),line.getBytes(UTF_8),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
            if(file.length()>LIMIT)Files.write(file.toPath(),LogText.tail(read(),LIMIT/4).getBytes(UTF_8));
        }catch(IOException|RuntimeException ignored){}
    }
    static void error(String area,Throwable e){
        add(area,LogText.describe(e));
    }
    static synchronized String read(){
        try{return file==null||!file.exists()?"":new String(Files.readAllBytes(file.toPath()),UTF_8);}
        catch(IOException|RuntimeException e){return "";}
    }
    static synchronized void clear(){
        try{if(file!=null)Files.deleteIfExists(file.toPath());}catch(IOException|RuntimeException ignored){}
    }
}
