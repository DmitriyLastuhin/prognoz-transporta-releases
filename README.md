# Прогноз транспорта

Android-приложение с полной поддержкой TalkBack для незрячих и слабовидящих
пассажиров: прогноз общественного транспорта, избранные остановки, маршруты,
карта, объявление остановок в поездке и два города — основной и гостевой.

## Репозитории

- **Исходники:** приватный репозиторий `DmitriyLastuhin/prognoz-transporta`.
- **Релизы и автообновление:** публичный репозиторий
  [prognoz-transporta-releases](https://github.com/DmitriyLastuhin/prognoz-transporta-releases/releases/latest).
- APK и `version.json` лежат в GitHub Releases. Исходники при этом остаются
  закрытыми: приложение скачивает только публичные файлы релиза.

## Структура

```
source/                 Android-проект (Gradle, Java)
source/README.md        подробная техническая история проекта
publish-update.ps1      публикация APK в GitHub Releases
Опубликовать.cmd        публикация в один клик
keystore/               ключ подписи (не коммитится)
```

## Сборка

Требования: JDK 17, Android SDK с build-tools 35.0.0, Gradle 8.9.

```powershell
cd source
gradle :app:assembleRelease
```

Готовый APK появляется в `source/app/build/outputs/apk/release/` и копируется
в корень проекта как `Прогноз_транспорта-<versionName>.apk`.

Для локальной сборки нужны `source/local.properties` с путём к SDK и
`source/keystore.properties` с параметрами ключа. Оба файла исключены из Git.

## Публикация и автообновление

Один клик:

```text
Опубликовать.cmd
```

Скрипт сам находит самый свежий APK, создаёт GitHub Release в публичном
репозитории релизов, загружает `bus-update.apk` и `version.json`, после чего
скачивает APK по публичной ссылке и сверяет SHA-256.

Проверка без публикации:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\publish-update.ps1 -CheckOnly
```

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

В `.github/workflows/android-build.yml` настроена проверочная сборка debug APK
при push и pull request. Для подписанной release-сборки нужны GitHub Secrets
с keystore и паролями; в репозиторий их добавлять нельзя.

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
в котором нет кода и ключей — только APK и `version.json`.
