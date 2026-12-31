<p align="center">
  <img src="docs/media/veylfin.png" width="100%" alt="Veylfin">
</p>

<p align="center">
  <strong>Choose a mock location and a Private DNS provider for cellular data on Android.</strong>
</p>

<p align="center">
  <a href="https://github.com/nking91/Veylfin/releases/tag/v0.8.2-alpha.2"><img alt="0.8.2-alpha.2" src="https://img.shields.io/badge/release-0.8.2--alpha.2-5474df?style=flat-square"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-24735f?style=flat-square">
  <a href="LICENSE"><img alt="GPL-3.0-only" src="https://img.shields.io/badge/license-GPL--3.0--only-445576?style=flat-square"></a>
  <a href="https://github.com/nking91/Veylfin/actions/workflows/android.yml"><img alt="Android checks" src="https://github.com/nking91/Veylfin/actions/workflows/android.yml/badge.svg?branch=main"></a>
  <a href="https://github.com/nking91/Veylfin/releases"><img alt="Release asset downloads" src="https://img.shields.io/github/downloads/nking91/Veylfin/total?style=flat-square&amp;color=3868b2"></a>
</p>

<p align="center">
  <a href="https://github.com/nking91/Veylfin/releases/download/v0.8.2-alpha.2/Veylfin-0.8.2-alpha.2.apk"><img height="34" alt="Download APK" src="https://img.shields.io/badge/Download_APK-2357c8?style=for-the-badge"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.privacy.control.preview%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fnking91%2FVeylfin%22%2C%22author%22%3A%22nking91%22%2C%22name%22%3A%22Veylfin%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Atrue%7D%22%7D"><img height="34" alt="Add to Obtainium" src="https://img.shields.io/badge/Add_to_Obtainium-293b66?style=for-the-badge"></a>
</p>

<p align="center">
  <strong>English</strong> · <a href="README.ru.md">Русский</a> &nbsp; / &nbsp;
  <a href="https://github.com/nking91/Veylfin/releases">Releases</a> · <a href="PRIVACY.md">Privacy</a> · <a href="BUILDING.md">Build</a> · <a href="https://github.com/nking91/Veylfin/issues/new/choose">Report a bug</a>
</p>

Use either feature on its own. Pick a point on the offline map to test how an app behaves in another city. Or pick a Private DNS provider for mobile data; Veylfin switches Private DNS off on Wi-Fi or VPN.

> [!IMPORTANT]
> **Alpha for testing (0.8.2-alpha.2).** Automated checks passed; physical device testing on GrapheneOS is pending. Mock location affects the whole device. Apps may see your real location during pauses.

## Eight themes

Choose a look in **Settings → Theme**. Tap any screenshot to see it full size.

<p align="center">
  <a href="docs/media/ocean.png"><img width="32%" src="docs/media/ocean.png" alt="Veylfin · Ocean"></a>
  <a href="docs/media/outline.png"><img width="32%" src="docs/media/outline.png" alt="Veylfin · Outline"></a>
  <a href="docs/media/comic.png"><img width="32%" src="docs/media/comic.png" alt="Veylfin · Comic"></a>
</p>

<p align="center">Ocean &nbsp; · &nbsp; Outline &nbsp; · &nbsp; Comic</p>

<details>
<summary>Show four more screenshots</summary>

<p align="center">
  <a href="docs/media/obtainium.png"><img width="24%" src="docs/media/obtainium.png" alt="Veylfin · Graphite"></a>
  <a href="docs/media/amber.png"><img width="24%" src="docs/media/amber.png" alt="Veylfin · Amber"></a>
  <a href="docs/media/steel.png"><img width="24%" src="docs/media/steel.png" alt="Veylfin · Steel"></a>
  <a href="docs/media/crimson.png"><img width="24%" src="docs/media/crimson.png" alt="Veylfin · Crimson"></a>
</p>

<p align="center">Graphite &nbsp; · &nbsp; Amber &nbsp; · &nbsp; Steel &nbsp; · &nbsp; Crimson</p>

Copper is also available in Settings → Theme.

</details>

## Get started

1. **Install the signed APK** using the button above or [browse releases](https://github.com/nking91/Veylfin/releases). For automatic checks, choose **Add to Obtainium** and confirm the import. If adding the repository manually, enable **Include pre-releases** so the alpha appears.
2. **Choose a language** with the globe on the first screen. Skip permissions for features you do not use. Tap the lock to reopen setup.
3. **For mock GPS**, choose Veylfin in Android’s Developer options → Select mock location app. Enable precise location and notifications. Select a point on the map and tap Start.
4. **For custom DNS**, authorize Veylfin through [Shizuku](https://github.com/RikkaApps/Shizuku) in ADB mode. Then pick a server in the Network card. Keep Shizuku running and authorized for automatic switching. If alpha.1 already cleared your choice, select the provider once after updating.

## What changes on your phone?

| Feature | Behavior |
| --- | --- |
| App and profile exceptions | Pause mock location across the device. App exceptions use usage access. Profile detection requires Shizuku. |
| Custom DNS | Uses the selected provider on cellular data only when neither Wi-Fi nor VPN is active. On Wi-Fi or VPN, Android Private DNS is set to Off. A foreground service applies and verifies settings after network changes using Shizuku. If the selected server is unreachable, Android may lose DNS resolution instead of falling back. |
| Network switching | With a provider selected, Veylfin attempts to keep Wi-Fi and VPN mutually exclusive. If Wi-Fi joins an active VPN, it attempts to disconnect the VPN; if a VPN joins Wi-Fi, it attempts to turn off Wi-Fi. When the initial state is ambiguous, it attempts to preserve the VPN. This behavior depends on Shizuku and the device/VPN app. |
| Log | Settings → Log records DNS, network and GPS events, errors and crashes on the phone. It leaves out coordinates, Wi-Fi names and personal DNS hostnames. |

If Private DNS stays active on Wi-Fi or VPN, check the Network card, Shizuku and Settings → Log. Turning off Android Private DNS can leave system DNS queries unencrypted; VPNs and individual apps may use their own DNS. Network switching is not a guarantee of VPN routing, encryption or isolation. Choose **No custom DNS** to return Android to automatic mode and stop the network guard.

### Privacy and updates

Veylfin has no Android internet permission or built-in analytics. Optional address searches use the Android geocoder, which may send the query or coordinates to a provider. Mock GPS does not hide your IP address. [Read about permissions](PRIVACY.md).

Stop mock GPS before updating. Choose No custom DNS or restore the previous DNS before uninstalling or clearing data; verify the Android setting first. The signed release can update Angler without clearing settings. Local builds use a different key. [Verify the signature](BUILDING.md) · [Import configuration](Veylfin-Obtainium.json)

## Help test Veylfin

[Report a bug](https://github.com/nking91/Veylfin/issues/new/choose) with your Android version, device model and steps to reproduce it. Remove real locations, network names and private DNS identifiers. [Report security issues privately](SECURITY.md).

Independently maintained by [nking91](https://github.com/nking91). Copyright © 2026 nking91. Distributed under [GPL-3.0-only](LICENSE), without warranty.

[Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md) · [Third-party licenses](NOTICE) · [Artwork](ARTWORK.md)
