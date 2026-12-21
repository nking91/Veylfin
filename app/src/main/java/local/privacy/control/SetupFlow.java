// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

/** Only deferrals and the introduction are persisted. Grants always come from Android. */
final class SetupFlow {
    enum Step { MOCK, LOCATION, PRECISE, NOTIFICATIONS, USAGE, BRIDGE }
    static final int COMPLETE=-1, WELCOME=0, PRIVACY=1, ACCESS=2;
    static int initial(long installed,long updated){
        return installed>0 && updated>installed ? COMPLETE : WELCOME;
    }
    static int bit(Step step){return 1<<step.ordinal();}
    static Step next(int granted,int deferred){
        for(Step s:Step.values())if(((granted|deferred)&bit(s))==0)return s;
        return null;
    }
}
