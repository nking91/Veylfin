// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
final class PauseRule {
    boolean paused;
    private String current;
    void resumed(String pkg,boolean match,boolean startOn,long now){
        current=pkg;
        if(startOn)paused=!match;
        else foreground(match,now);
    }
    void left(String pkg){
        if(pkg==null||pkg.equals(current)){paused=true;current=null;}
    }
    private long resumeAt=Long.MAX_VALUE;
    void foreground(boolean excluded,long time){
        if(excluded){paused=true;resumeAt=Long.MAX_VALUE;}
        else if(paused&&resumeAt==Long.MAX_VALUE)resumeAt=time+3000;
    }
    boolean check(long time){
        if(time>=resumeAt){paused=false;resumeAt=Long.MAX_VALUE;}
        return paused;
    }
}
