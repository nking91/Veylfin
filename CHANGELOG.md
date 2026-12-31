# Changelog

## 0.8.2-alpha.2 · 2026-12-27

- Preserve the selected DNS provider when the old Android preference is missing. If alpha.1 already cleared your choice, select the provider once after updating.
- Apply and verify Private DNS before switching VPN or Wi-Fi. Recheck after network transitions.
- Avoid duplicate disconnects on repeated callbacks. Tailscale uses one explicit disconnect broadcast.
- Show a warning if Private DNS remains active on Wi-Fi or VPN.

## 0.8.2-alpha.1 · 2026-12-26

- Add the Copper theme.
- Use Private DNS on cellular only; disable it on Wi-Fi or VPN.
- Automatically switch between Wi-Fi and VPN; keep Shizuku connected for faster DNS changes.
- Add a local diagnostic log in Settings with copy, send, clear and an off switch.
- Show a checkmark only for the selected DNS provider; simplify adding and selecting a custom provider.
- Accept a new DNS selection after Android's DNS setting was changed.
- Fix an app launch crash after the network service update.
- Remove old configurable network rules, backup DNS and unknown Wi-Fi protection; retain saved personal DNS servers.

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
