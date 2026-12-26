# Security · Безопасность

Report security concerns privately to the maintainer, nking91. Use GitHub's **Security → Report a vulnerability** if available. If private reporting is unavailable, ask for a private channel without disclosing details. Do not post raw diagnostics, account details, location history, DNS identifiers, Wi-Fi names or credentials.

При обнаружении проблемы безопасности сообщите nking91 по закрытому каналу. Если кнопки приватного сообщения об уязвимости нет, запросите канал связи без описания уязвимости. Не публикуйте сетевые параметры, координаты, ключи или журналы устройства.

## Scope of this alpha

* Shizuku grants broad ADB capabilities. Only grant it to a build you trust. You can revoke it after choosing a DNS server.
* App rules depend on delayed Android usage events. Profile detection can fail. Location pauses affect the whole device.
* The selected DNS stays in Android settings after Veylfin is removed. Restoring the previous DNS requires Shizuku.
* A reported status is not a guarantee of VPN routing, encrypted traffic or anonymity.
* Local rules use Android Keystore and AES-GCM. This does not protect an unlocked or compromised device from all local access.
* No independent security audit or broad device compatibility certification is claimed.
