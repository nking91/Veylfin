// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;

/** One instance per guard, accessed only on its worker thread. */
final class NetworkPolicy {
    enum Action { NONE, WIFI_OFF, VPN_OFF }
    private boolean wifi, vpn, conflict;

    static String target(String selected, boolean mobile, boolean wifi, boolean vpn) {
        if (selected.isEmpty()) return "";
        return mobile && !wifi && !vpn ? selected : DnsProfile.OFF;
    }

    // Only an explicit legacy "use Android" choice supersedes a saved hostname.
    static boolean legacySystemChoice(boolean migrated, boolean hasFlag, boolean system) {
        return !migrated && hasFlag && system;
    }

    Action transition(boolean hasWifi, boolean hasVpn) {
        Action action = Action.NONE;
        if (hasWifi && hasVpn && !conflict) {
            // If history is unavailable, preserve the tunnel.
            action = vpn && !wifi ? Action.VPN_OFF : Action.WIFI_OFF;
        }
        wifi = hasWifi;
        vpn = hasVpn;
        conflict = wifi && vpn;
        return action;
    }
}
