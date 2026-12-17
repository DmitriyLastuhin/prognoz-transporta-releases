# Прогноз транспорта

Android-приложение с полной поддержкой TalkBack для незрячих и слабовидящих
пассажиров: прогноз общественного транспорта, избранные остановки, маршруты,
карта, объявление остановок в поездке и два города — основной и гостевой.

Последний публичный релиз: **versionCode 1295**, `17.12.2026-a11y-rebuild121`.
Текущая бета: **versionCode 1296**, `17.12.2026-a11y-rebuild122-beta` (документация приведена к единому стандарту).

Требуется **Android 10 и новее**.

## Документация

- [Что нового](CHANGELOG.md)
- [Архив истории разработки](docs/CHANGELOG_DEV.md)
- [Правила ведения документации](docs/DOCUMENTATION.md)
- [Помощь для пользователя](docs/HELP.md)
- [Релиз 1295](docs/RELEASE_1295.md)
- [Релиз 1292](docs/RELEASE_1292.md)
- [Отчёт о работе с версии 1240](docs/POST_1292.md)
- [Ветки и выпуск версий](docs/BRANCHES.md)
- [Список релизов](docs/RELEASES.md)
- [Переезд на GitFlic](docs/GITFLIC.md)
- [Подробная техническая история](source/README.md)

## Репозитории

- **Исходники:** приватный репозиторий
  `lastuhin/prognoz-transporta` на GitFlic.
- **Релизы и автообновление:** публичный репозиторий
  [lastuhin/prognoz-transporta-releases](https://gitflic.ru/project/lastuhin/prognoz-transporta-releases).
- В публичном репозитории лежат только `README.md`, `HELP.md`, `CHANGELOG.md`,
  `RELEASES.md`, `bus-update.apk` и `version.json`. Исходники и ключи туда не
  попадают.
- Рабочая ветка разработки — `beta`, выпуск — только из `release`.

## Структура

```
source/                 Android-проект (Gradle, Java)
source/README.md        подробная техническая история проекта
publish-update.ps1      публикация APK в публичный репозиторий GitFlic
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

Скрипт сам находит самый свежий APK, копирует его в публичный репозиторий
GitFlic как `bus-update.apk`, создаёт `version.json`, коммитит и отправляет
изменения, ставит тег версии. Затем скачивает APK по публичной raw-ссылке
и сверяет SHA-256.

Проверка без публикации:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\publish-update.ps1 -CheckOnly
```

Встроенное автообновление читает:

```text
https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&file=version.json
```

и скачивает APK:

```text
https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&file=bus-update.apk
```

`version.json` содержит `versionCode`, `versionName`, размер, SHA-256 и ссылку
на APK. Приложение проверяет подпись APK и versionCode перед установкой.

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
