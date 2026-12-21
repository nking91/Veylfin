// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
final class FixPolicy {
    static boolean recentMock(boolean mock,long now,long measured,long previous){
        return mock && measured>0 && measured>previous && measured<=now
            && now-measured<=60000000000L;
    }
    static boolean accept(boolean testOnly,boolean mock,long requested,long now,long measured){
        return measured>=requested && measured<=now && now-requested<=25000000000L
            && (!testOnly || mock);
    }
}
