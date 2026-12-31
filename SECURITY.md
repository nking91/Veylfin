# Security · Безопасность

Report security concerns privately to the maintainer, nking91. Use GitHub's **Security → Report a vulnerability** if available. If private reporting is unavailable, ask for a private channel without disclosing details. Do not post raw diagnostics, account details, location history, DNS identifiers, Wi-Fi names or credentials.

При обнаружении проблемы безопасности сообщите nking91 по закрытому каналу. Если кнопки приватного сообщения об уязвимости нет, запросите канал связи без описания уязвимости. Не публикуйте сетевые параметры, координаты, ключи или журналы устройства.

## Scope of this alpha

* Shizuku grants broad ADB capabilities. Only grant it to a build you trust. With a DNS provider selected, Veylfin uses Shizuku to manage Private DNS, Wi-Fi and VPN during network transitions. Revoking Shizuku may prevent automatic switching.
* App rules depend on delayed Android usage events. Profile detection can fail. Location pauses affect the whole device.
* Private DNS is selected on cellular only and set to Off on Wi-Fi or VPN. The guard attempts to keep Wi-Fi and VPN mutually exclusive; a transition can disconnect the VPN or turn off Wi-Fi. Check the Network card and Log if switching fails. On Wi-Fi or VPN, system DNS queries may be unencrypted; a VPN or app may use its own DNS.
* Android's DNS setting may persist after removal. Choose No custom DNS or restore the previous DNS through Shizuku, then verify the Android setting before uninstalling or clearing data.
* A reported status is not a guarantee of VPN routing, encrypted traffic or anonymity.
* Local rules use Android Keystore and AES-GCM. This does not protect an unlocked or compromised device from all local access.
* No independent security audit or broad device compatibility certification is claimed. GrapheneOS physical-device testing is pending for 0.8.2-alpha.2.
