// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import static local.privacy.control.SetupFlow.*;
public final class SetupTest {
    public static void main(String[] args){
        if(initial(100,100)!=WELCOME||initial(100,101)!=COMPLETE||initial(0,0)!=WELCOME)
            throw new AssertionError("installation");
        int cases=0, limit=1<<Step.values().length;
        for(int grants=0;grants<limit;grants++)for(int later=0;later<limit;later++){
            int skipped=later;
            for(Step s:Step.values()){
                if(((grants|later)&bit(s))!=0)continue;
                if(next(grants,skipped)!=s||next(grants|bit(s),skipped)==s)throw new AssertionError(s);
                skipped|=bit(s);
            }
            if(next(grants,skipped)!=null)throw new AssertionError("finish");
            cases++;
        }
        System.out.println("Setup combinations passed: "+cases);
    }
}
