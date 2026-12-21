<img src="Veylfin.svg" width="92" alt="Veylfin">

# Veylfin

**Android 10+ · 0.8.1-alpha.3 · GPL-3.0-only**

[Русский и подробное руководство](README.ru.md) · [Privacy](PRIVACY.md) · [Build](BUILDING.md) · [Security](SECURITY.md) · [Changes](CHANGELOG.md)

Veylfin lets you choose a mock location and set rules for Wi-Fi, VPN and Android Private DNS. You can use either feature independently. The app has no INTERNET permission.

**Alpha warning.** Mock location is device-wide. App and profile exceptions pause it for everyone. Apps may see your real location during pauses or transitions. Network rules can disconnect a VPN, disable encrypted DNS or move traffic onto metered mobile data. Test your setup before relying on it.

## Updates with Obtainium

[Add Veylfin to Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.privacy.control.preview%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fnking91%2FVeylfin%22%2C%22author%22%3A%22nking91%22%2C%22name%22%3A%22Veylfin%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Atrue%7D%22%7D) · [Import configuration](Veylfin-Obtainium.json)

Confirm the import in Obtainium. The configuration tracks GitHub Releases, including pre-releases. To add manually, paste `https://github.com/nking91/Veylfin` and enable **Include pre-releases**. Enable background checks in Obtainium and allow it to install apps when Android prompts. Android may still request confirmation. Do not select tracking-only mode.

## Get started

1. Install the signed APK from [Releases](https://github.com/nking91/Veylfin/releases) or [build a local copy](BUILDING.md). Stop both services before updating. The signed APK keeps the Angler package ID and certificate. Install over the previous signed build without clearing data.
2. Choose a language using the globe on the welcome screen. Grant only the permissions you need. The lock icon opens the setup guide again.
3. For mock GPS, select Veylfin under Developer options → Select mock location app. Enable precise location and notifications. Pick a point and start the service. Usage access enables app exceptions.
4. For network automation or profile detection, start [Shizuku](https://github.com/RikkaApps/Shizuku) in ADB mode and authorize Veylfin. Review the rule summary before starting.
5. Check the notification and network status after each change. Stop both services before uninstalling. Check Private DNS in Android before clearing storage.

## Network behavior

Default rules use the system DNS profile on mobile data without VPN. They can turn Private DNS off on Wi-Fi or VPN. Manual mode lets you choose exceptions and specific networks. Protection on unfamiliar Wi-Fi can keep a VPN connected. Wi-Fi names alone cannot prove a network is trustworthy.

Veylfin uses an existing VPN app. Tailscale has dedicated controls. Other clients depend on their Quick Settings tile and Android version. Some clients support detection only. The offline map is an overview. Optional Android address searches may use an external provider.

## Project

Maintained independently by **nking91**. See [contribution guidelines](CONTRIBUTING.md) for bug reports. Please remove personal information before sharing screenshots.

Copyright © 2026 nking91. Veylfin is distributed under [GNU GPL version 3 only](LICENSE), without warranty. See [NOTICE](NOTICE) for third-party components and [dependency details](BUILDING.md#dependencies).

[Artwork inventory and open questions (Russian)](ARTWORK.md)
