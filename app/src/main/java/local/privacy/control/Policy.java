// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

final class Policy {
    enum State { ON, OFF, UNKNOWN }
    static State status(boolean known,boolean used){
        return !known?State.UNKNOWN:used?State.ON:State.OFF;
    }
    static State transport(boolean caps,boolean vpn,boolean used,boolean alternate){
        return status(caps&&(!vpn||used||alternate),used);
    }
    enum Advice { OFFLINE, WAIT, UNKNOWN, CHOICE, TUNNEL, WIFI, DNS, READY, OTHER }
    static Advice assess(boolean online, boolean validated, boolean wifi, boolean cell,
                         boolean vpn, boolean known, boolean dns, boolean trial) {
        if (!online) return Advice.OFFLINE;
        if (!validated) return Advice.WAIT;
        if (!known) return Advice.UNKNOWN;
        if (vpn) return wifi && trial ? Advice.CHOICE : Advice.TUNNEL;
        if (wifi == cell) return Advice.OTHER;
        if (wifi) return Advice.WIFI;
        return dns ? Advice.READY : Advice.DNS;
    }
}
