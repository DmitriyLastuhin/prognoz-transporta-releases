# Прогноз транспорта

Android-приложение с полной поддержкой TalkBack для незрячих и слабовидящих
пассажиров: прогноз общественного транспорта, избранные остановки, маршруты,
карта, объявление остановок в поездке и два города — основной и гостевой.

Текущая сборка: **versionCode 1320**, `25.12.2026-a11y-rebuild146` (обновления теперь приходят с GitHub).

Требуется **Android 10 и новее**.

## Документация

- [Что нового](CHANGELOG.md)
- [Архив истории разработки](docs/CHANGELOG_DEV.md)
- [Правила ведения документации](docs/DOCUMENTATION.md)
- [Помощь для пользователя](docs/HELP.md)
- [Релиз 1320](docs/RELEASE_1320.md)
- [Релиз 1319](docs/RELEASE_1319.md)
- [Релиз 1297](docs/RELEASE_1297.md)
- [Релиз 1296](docs/RELEASE_1296.md)
- [Релиз 1292](docs/RELEASE_1292.md)
- [Отчёт о работе с версии 1240](docs/POST_1292.md)
- [Ветки и выпуск версий](docs/BRANCHES.md)
- [Список релизов](docs/RELEASES.md)
- [GitHub — основной хостинг](docs/GITHUB.md)
- [Прежний хостинг GitFlic — история](docs/GITFLIC.md)
- [Подробная техническая история](source/README.md)

## Репозитории

- **Исходники:** приватный репозиторий
  [`DmitriyLastuhin/prognoz-transporta`](https://github.com/DmitriyLastuhin/prognoz-transporta)
  на GitHub.
- **Релизы и автообновление:** публичный репозиторий
  [`DmitriyLastuhin/prognoz-transporta-releases`](https://github.com/DmitriyLastuhin/prognoz-transporta-releases).
- В GitHub Release лежат `bus-update.apk` и `version.json`; публичная
  документация — `README.md`, `HELP.md`, `CHANGELOG.md`, `RELEASES.md`.
  Исходники и ключи в публичный репозиторий не попадают.
- Рабочая ветка разработки — `beta`, выпуск — только из `release`.
- Прежние репозитории GitFlic сохранены как запасная копия в remote `gitflic`.

## Структура

```
source/                 Android-проект (Gradle, Java)
source/README.md        подробная техническая история проекта
publish-update.ps1      публикация APK в GitHub Releases
Опубликовать.cmd        публикация в один клик
keystore/               ключ подписи (не коммитится)
```

## Сборка

Требования: JDK 17, Android SDK с платформой android-37.0 и build-tools 36.0.0, Gradle 9.9.2.

```powershell
cd source
gradle :app:assembleRelease
```

Готовый APK появляется в `source/app/build/outputs/apk/release/` и копируется
в корень проекта как `prognoz-transporta-<versionName>.apk`.

Для локальной сборки нужны `source/local.properties` с путём к SDK и
`source/keystore.properties` с параметрами ключа. Оба файла исключены из Git.

## Публикация и автообновление

Один клик:

```text
Опубликовать.cmd
```

`Опубликовать.cmd` запускает `publish-update.ps1`. Скрипт проверяет ветку
`release` и отсутствие незакоммиченных правок, находит самый свежий release-APK,
кладёт `bus-update.apk` и `version.json` в публичный репозиторий релизов,
создаёт GitHub Release с вложениями и описанием из `CHANGELOG.md`. Затем
обновляются публичные README, HELP, CHANGELOG и RELEASES, проверяется
скачивание из GitHub Releases, а APK копируется в локальную папку Яндекс Диска
и сверяется по SHA-256.

Исходный репозиторий сценарий не коммитит и не тегирует: после него нужно
закоммитить обновлённый `source/README.md`, поставить тег версии и отправить
ветки `release`, `main` и тег версии в `origin` (GitHub). Подробнее —
[docs/GITHUB.md](docs/GITHUB.md).

Проверка без публикации:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\publish-update.ps1 -CheckOnly
```

То же из оболочки: `Опубликовать.cmd -CheckOnly`.

Встроенное автообновление читает:

```text
https://github.com/DmitriyLastuhin/prognoz-transporta-releases/releases/latest/download/version.json
```

и скачивает APK:

```text
https://github.com/DmitriyLastuhin/prognoz-transporta-releases/releases/latest/download/bus-update.apk
```

`version.json` содержит `versionCode`, `versionName`, размер, SHA-256 и ссылку
на APK. Приложение проверяет подпись APK и versionCode перед установкой.

## GitHub Actions

В `.github/workflows/android-build.yml` настроена автоматическая проверочная
сборка debug APK при push в `main` или `release`, при запросе на слияние и
вручную. Workflow устанавливает platform android-37.0 и build-tools 36.0.0,
запускает Gradle 9.9.2 и загружает артефакт `app-debug`. Секреты для этой
проверки не нужны; выпуск по-прежнему публикуется подписанным локальным
`publish-update.ps1`.

## Данные

Границы городов для точного определения остановок на стыке городов:
© OpenStreetMap contributors, лицензия ODbL.

## Безопасность

В Git не попадают:

- `keystore/`, `*.jks`, `*.pass`;
- `keystore.properties`, `local.properties`;
- APK/AAB;
- `license_generator.html` (содержит секрет лицензий);
- `build/`, `.gradle/`, `.idea/`.

Репозиторий исходников приватный. Публичный только репозиторий релизов,
в котором нет кода и ключей.
