# Veylfin 0.8.2-alpha.2 · Android 10+

Veylfin (formerly Angler) provides mock GPS and automatic network switching with a selected Private DNS provider. The two features work independently. This is a pre-release for testing (versionCode 47).

- Install the signed [APK](https://github.com/nking91/Veylfin/releases/download/v0.8.2-alpha.2/Veylfin-0.8.2-alpha.2.apk) from the [release](https://github.com/nking91/Veylfin/releases/tag/v0.8.2-alpha.2). Stop mock GPS before updating and install over a compatible, identically signed Angler or Veylfin build without clearing data.
- The selected Private DNS provider is used on cellular only, with Private DNS off on Wi-Fi or VPN. The network guard verifies the Android DNS setting after transitions. It attempts to keep Wi-Fi and VPN mutually exclusive; actual switching depends on Shizuku, the device and the VPN client.
- DNS selection is preserved during migration. If alpha.1 already cleared the provider, select it once again after updating. Repeated callbacks do not issue duplicate VPN disconnects; Tailscale uses one explicit disconnect command.
- Shizuku in ADB mode must remain available for automatic network changes. Check the Network card and Log if Private DNS remains active on Wi-Fi or VPN. Mock GPS affects the whole device and may expose your real position during pauses. Network switching is not a guarantee of VPN routing or encryption.
- Automated checks passed for the published release. Physical device testing on GrapheneOS is pending.

## Русский

Veylfin — новое название Angler. Подмена GPS и автоматическое переключение сети с выбранным частным DNS работают независимо. Это предварительный выпуск для тестирования (versionCode 47).

- Установите подписанный [APK](https://github.com/nking91/Veylfin/releases/download/v0.8.2-alpha.2/Veylfin-0.8.2-alpha.2.apk) из [выпуска](https://github.com/nking91/Veylfin/releases/tag/v0.8.2-alpha.2). Перед обновлением остановите подмену GPS. Если подпись совпадает, установите APK поверх Angler или Veylfin без очистки данных.
- Выбранный частный DNS используется только в мобильной сети без Wi-Fi и VPN. На Wi-Fi и при VPN частный DNS отключается. Служба проверяет системную настройку после перехода и пытается исключить одновременную работу Wi-Fi и VPN. Результат зависит от Shizuku, устройства и VPN-клиента.
- Исправлен сброс выбранного DNS при переносе настроек. Если в alpha.1 сервер уже пропал, выберите его заново один раз. Повторные события перехода не вызывают двойного отключения VPN; для Tailscale используется одна команда отключения.
- Для автоматического переключения Shizuku должен оставаться доступным в режиме ADB. Если частный DNS остался активным на Wi-Fi или при VPN, проверьте состояние сети и журнал. Подмена GPS действует на весь телефон. При паузах приложения могут увидеть настоящие координаты. Переключение сети не гарантирует защищённый маршрут или шифрование.
- Автоматические проверки опубликованного выпуска пройдены. Тестирование на реальном устройстве с GrapheneOS ещё предстоит.

[Add to Obtainium · Добавить в Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.privacy.control.preview%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fnking91%2FVeylfin%22%2C%22author%22%3A%22nking91%22%2C%22name%22%3A%22Veylfin%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Atrue%7D%22%7D)

Pre-releases enabled · Предварительные выпуски включены

## SHA-256

Published APK · `85e90c842fd09fb5690e366c4a824301871f9e13fb9616897921df38b7a37514`

Signing certificate fingerprint · `bcde04eb040e6c21d5a697ab9821fde0710983501e1e462dfd2ef2762fa506d5`

[Build and signature verification · Сборка и проверка подписи](BUILDING.md)
