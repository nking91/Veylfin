# Privacy · Конфиденциальность

Veylfin · 31 December 2026 (0.8.2-alpha.2)

Veylfin works locally. It has no INTERNET permission, built-in analytics or developer backend. Android services and other apps may connect to the internet.

Location
Selecting Veylfin in Developer options allows mock coordinates. Precise location supports the mock service and location checks. Mocking affects the entire device. Apps with location access may see the real location during pauses and transitions. App and profile rules do not provide isolation. Mock GPS does not hide your IP address.

Search
The overview map is offline. When you request a search or address via Android's geocoder, the system provider may receive your query or coordinates. Its own privacy terms apply.

Apps and networks
Usage access supports app exceptions. Android grants broader access than just identifying the foreground app. Veylfin checks available apps and network status. Shizuku in ADB mode lets Veylfin detect the active profile, change Private DNS, turn off Wi-Fi and attempt to disconnect an active VPN. While a DNS provider is selected, a foreground service monitors the default network: it applies Private DNS on cellular only, with Private DNS off on Wi-Fi or VPN, and attempts to resolve Wi-Fi/VPN conflicts. These privileges are broad and can be revoked in Shizuku; automatic switching may stop working if revoked. When Private DNS is off, system DNS queries may be unencrypted. DNS and VPN providers may process network traffic.

Storage
The selected point, favorites, exceptions, DNS servers and DNS recovery data are encrypted locally with an Android Keystore key. Language, theme, setup progress and service flags use app-private preferences. Veylfin does not record location history. Service notifications may be visible on the lock screen.

Log
The diagnostic log stays in app storage unless you copy or send it. It records DNS, network type and GPS service events, errors and crashes. It leaves out coordinates, Wi-Fi names and personal DNS hostnames. A report you share includes the phone model and Android version. You can clear the log or turn it off in Settings.

Removal
Stop mock GPS and choose No custom DNS or restore the previous DNS first. Verify the Android DNS setting before removal. Clearing storage or uninstalling removes local settings and can prevent DNS restoration. Revoke permissions in Android and Shizuku.

## Русский

Veylfin · 31 декабря 2026 г. (0.8.2-alpha.2)

Приложение работает локально. У него нет разрешения INTERNET, встроенной аналитики или сервера разработчика. Системные службы и другие приложения могут обращаться к сети.

Местоположение
Выбор Veylfin в настройках разработчика разрешает задавать фиктивные координаты. Точная геопозиция нужна для службы подмены и проверки координат. Подмена влияет на весь телефон. При паузах и переключениях приложения с доступом к геолокации могут получить настоящее местоположение. Правила приложений и профилей не обеспечивают изоляцию. Подмена не скрывает IP-адрес.

Поиск
Обзорная карта работает без сети. При запросе поиска или адреса через геокодер Android системный поставщик может получить текст запроса или координаты. У него действуют собственные правила обработки данных.

Приложения и сеть
Для исключений Veylfin использует статистику активности приложений. Android предоставляет более широкий доступ, чем определение приложения на экране. Veylfin проверяет доступные приложения и состояние сети. Через Shizuku в режиме ADB приложение определяет активный профиль, меняет частный DNS, выключает Wi-Fi и пытается отключить активный VPN. Пока выбран DNS-поставщик, служба с уведомлением отслеживает основное сетевое соединение: включает частный DNS только в мобильной сети, отключает его на Wi-Fi и при VPN, а также пытается устранять одновременное подключение Wi-Fi и VPN. Это широкие полномочия. Их можно отозвать в Shizuku, но автоматическое переключение может перестать работать. Когда частный DNS выключен, системные DNS-запросы могут идти без шифрования. Поставщики DNS и VPN могут обрабатывать сетевой трафик.

Хранение
Выбранная точка, избранное, исключения, серверы DNS и сведения для возврата DNS хранятся на телефоне в зашифрованном виде с ключом Android Keystore. Язык, тема, состояние настройки и служебные флаги хранятся в закрытых настройках приложения. Veylfin не ведёт историю перемещений. Уведомления показывают состояние служб и могут быть видны на заблокированном экране.

Журнал
Журнал хранится в памяти приложения, пока вы сами его не скопируете или не отправите. В нём события DNS, тип сети, работа службы GPS, ошибки и сбои. Координаты, имена Wi-Fi и личные адреса DNS не записываются. В отчёт для отправки добавляются модель телефона и версия Android. Журнал можно очистить или отключить в настройках.

Удаление
Сначала остановите подмену и выберите «Без своего DNS» или верните прежний DNS. Перед удалением проверьте системную настройку DNS. Удаление приложения или очистка данных удаляет локальные настройки и может лишить Veylfin возможности вернуть прежний DNS. Доступы можно отозвать в Android и Shizuku.
