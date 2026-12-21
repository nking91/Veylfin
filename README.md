<p align="center">
  <img src="docs/media/veylfin.png" width="100%" alt="Veylfin">
</p>

<p align="center">
  <strong>Choose a mock location. Set rules for Wi-Fi, VPN and Private DNS on Android.</strong>
</p>

<p align="center">
  <a href="https://github.com/nking91/Veylfin/releases/tag/v0.8.1-alpha.3"><img alt="0.8.1-alpha.3" src="https://img.shields.io/badge/release-0.8.1--alpha.3-5474df?style=flat-square"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-24735f?style=flat-square">
  <a href="LICENSE"><img alt="GPL-3.0-only" src="https://img.shields.io/badge/license-GPL--3.0--only-445576?style=flat-square"></a>
  <a href="https://github.com/nking91/Veylfin/actions/workflows/android.yml"><img alt="Android checks" src="https://github.com/nking91/Veylfin/actions/workflows/android.yml/badge.svg?branch=main"></a>
  <a href="https://github.com/nking91/Veylfin/releases"><img alt="Release asset downloads" src="https://img.shields.io/github/downloads/nking91/Veylfin/total?style=flat-square&amp;color=3868b2"></a>
</p>

<p align="center">
  <a href="https://github.com/nking91/Veylfin/releases/download/v0.8.1-alpha.3/Veylfin-0.8.1-alpha.3.apk"><img height="34" alt="Download APK" src="https://img.shields.io/badge/Download_APK-2357c8?style=for-the-badge"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.privacy.control.preview%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fnking91%2FVeylfin%22%2C%22author%22%3A%22nking91%22%2C%22name%22%3A%22Veylfin%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Atrue%7D%22%7D"><img height="34" alt="Add to Obtainium" src="https://img.shields.io/badge/Add_to_Obtainium-293b66?style=for-the-badge"></a>
</p>

<p align="center">
  <strong>English</strong> · <a href="README.ru.md">Русский</a> &nbsp; / &nbsp;
  <a href="https://github.com/nking91/Veylfin/releases">Releases</a> · <a href="PRIVACY.md">Privacy</a> · <a href="BUILDING.md">Build</a> · <a href="https://github.com/nking91/Veylfin/issues/new/choose">Report a bug</a>
</p>

Use either feature on its own. Pick a point on the offline map to test how an app behaves in another city. Or keep your VPN connected on unfamiliar Wi-Fi and let Android manage Private DNS on mobile data.

> [!IMPORTANT]
> **Alpha for testing.** Mock location affects the whole device. Apps may see your real location during pauses. Network rules can disconnect your VPN, turn off Private DNS or switch to metered data.

## Seven themes

Choose a look in **Settings → Theme**. Tap any screenshot to see it full size.

<p align="center">
  <a href="docs/media/ocean.png"><img width="32%" src="docs/media/ocean.png" alt="Veylfin · Ocean"></a>
  <a href="docs/media/outline.png"><img width="32%" src="docs/media/outline.png" alt="Veylfin · Outline"></a>
  <a href="docs/media/comic.png"><img width="32%" src="docs/media/comic.png" alt="Veylfin · Comic"></a>
</p>

<p align="center">Ocean &nbsp; · &nbsp; Outline &nbsp; · &nbsp; Comic</p>

<details>
<summary>Show four more themes</summary>

<p align="center">
  <a href="docs/media/obtainium.png"><img width="24%" src="docs/media/obtainium.png" alt="Veylfin · Graphite"></a>
  <a href="docs/media/amber.png"><img width="24%" src="docs/media/amber.png" alt="Veylfin · Amber"></a>
  <a href="docs/media/steel.png"><img width="24%" src="docs/media/steel.png" alt="Veylfin · Steel"></a>
  <a href="docs/media/crimson.png"><img width="24%" src="docs/media/crimson.png" alt="Veylfin · Crimson"></a>
</p>

<p align="center">Graphite &nbsp; · &nbsp; Amber &nbsp; · &nbsp; Steel &nbsp; · &nbsp; Crimson</p>

</details>

## Get started

1. **Install the signed APK** using the button above or [browse releases](https://github.com/nking91/Veylfin/releases). For automatic checks, choose **Add to Obtainium** and confirm the import. If adding the repository manually, enable **Include pre-releases** so the alpha appears.
2. **Choose a language** with the globe on the first screen. Skip permissions for features you do not use. Tap the lock to reopen setup.
3. **For mock GPS**, choose Veylfin in Android’s Developer options → Select mock location app. Enable precise location and notifications. Select a point on the map and tap Start.
4. **For network rules**, authorize Veylfin through [Shizuku](https://github.com/RikkaApps/Shizuku) in ADB mode. Review the rules before enabling automation.

## What changes on your phone?

| Feature | Behavior |
| --- | --- |
| App and profile exceptions | Pause mock location across the device. App exceptions use usage access. Profile detection requires Shizuku. |
| Default network rules | Starting a VPN on Wi-Fi turns Wi-Fi off. Stopping the VPN leaves Wi-Fi off. On mobile data without VPN, Veylfin restores Android’s Private DNS profile. |
| Manual rules | Choose networks, VPN clients and a DNS provider. Tailscale has dedicated controls. Other clients depend on their Quick Settings tile and may support detection only. |
| Unfamiliar Wi-Fi | Optional protection keeps an active VPN connected. A familiar network name alone cannot establish trust. |

### Privacy and updates

Veylfin has no Android internet permission or built-in analytics. Optional address searches use the Android geocoder, which may send the query or coordinates to a provider. Mock GPS does not hide your IP address. [Read about permissions](PRIVACY.md).

Stop both services before updating or uninstalling. Check Private DNS before clearing data. The signed release can update Angler without clearing settings. Local builds use a different key. [Verify the signature](BUILDING.md) · [Import configuration](Veylfin-Obtainium.json)

## Help test Veylfin

[Report a bug](https://github.com/nking91/Veylfin/issues/new/choose) with your Android version, device model and steps to reproduce it. Remove real locations, network names and private DNS identifiers. [Report security issues privately](SECURITY.md).

Independently maintained by [nking91](https://github.com/nking91). Copyright © 2026 nking91. Distributed under [GPL-3.0-only](LICENSE), without warranty.

[Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md) · [Third-party licenses](NOTICE) · [Artwork](ARTWORK.md)
