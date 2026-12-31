# Changelog

## 0.8.2-alpha.2 · 2026-12-27

- Preserve the selected DNS provider when the old Android preference is missing. If alpha.1 already cleared your choice, select the provider once after updating.
- Apply and verify Private DNS before switching VPN or Wi-Fi. Recheck after network transitions.
- Avoid duplicate disconnects on repeated callbacks. Tailscale uses one explicit disconnect broadcast.
- Show a warning if Private DNS remains active on Wi-Fi or VPN.

## 0.8.2-alpha.1 · 2026-12-26

- New Copper theme, matched to a dark copper launcher.
- Private DNS applies on mobile only and turns off on Wi-Fi and VPN.
- Wi-Fi and VPN never stay on together: enabling one turns the other off.
- Faster DNS apply: Shizuku stays connected.
- Custom DNS: add and select, no delete dialog.
- Checkmark only on the selected DNS provider.


### Earlier development notes · 2026-12-26

These entries preserve the intermediate changes from December 26. The version identifiers below are historical development notes, not the current release behavior; the published 0.8.2-alpha.2 (December 27) supersedes them.

#### 0.8.2-alpha.3 · 2026-12-26

- Custom DNS: add and select only. Delete dialog removed.


#### 0.8.2-alpha.2 · 2026-12-26

- Checkmark only on the selected DNS provider.
- Selected DNS turns on for mobile and off on Wi-Fi and VPN.


#### 0.8.2-alpha.1 · 2026-12-26

- Remove network automation, backup DNS and unknown Wi-Fi protection. The old default rules turned Private DNS off on Wi-Fi and with VPN and ignored the selected server.
- Apply the selected DNS directly to Android for every network. No background service or notification.
- Accept a new selection after DNS was changed or removed in Android settings. Previously this stopped with an error.
- Show whether Android uses the selected server.
- Add a local diagnostic log in Settings with copy, send, clear and an off switch.
- Reduce Shizuku commands to reading and changing Private DNS.

## 0.8.1-alpha.3 · 2026-12-21

- Add Obtainium enrollment in Settings → About and in both guides.
- Ship an import file that includes pre-releases. Keep the existing signing identity for updates.

## 0.8.1-alpha.2 · 2026-12-21

- Rename Angler to Veylfin. Preserve the package ID, storage format, launcher aliases and signing identity.
- Add the GitHub project link in About and update the two-tone title.
- Remove unused legacy string resources and check English and Russian resource coverage.

## 0.8.1-alpha.1 · 2026-12-21

- Replace raster icons and provider marks with standalone vectors. Rename the flat theme to Graphite.
- Record artwork provenance and mark this build as alpha pending broader device testing.

## 0.8.0-beta.1 · 2026-12-21

- Added GPL-3.0-only terms, credits, Shizuku MIT notice and English/Russian privacy information to Settings → About.
- Hide unconfigured repository and donation links.
- Check dependency hashes and bundled licenses. Run network, policy, onboarding and language suites from the build script.
- Keep package name and signing identity for updates from 0.7.5. No new Android permissions.

## Previous preview builds

- 0.7.5 — language selection on the welcome screen.
- 0.7.4 — guided first launch and permission checks.
- 0.7.3 — Outline theme.
- 0.7.2 — Comic theme.
