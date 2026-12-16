# Morphe Patches for VK Video TV

Патчи [Morphe](https://github.com/MorpheApp) для официального Android TV-приложения **VK Видео (`com.vk.tv`)**.

## Поддерживаемая версия

| Приложение | Пакет | Версия | Min SDK |
| --- | --- | --- | --- |
| VK Video TV | `com.vk.tv` | `2.44` (`24475`) | 28 |

> Проверено на живом Android TV (`armeabi-v7a`): вход в аккаунт, перемотка, качество и воспроизведение без рекламы работают.

## Список патчей

- **`Disable TV video ads`** (`TvVideoAdsPatch.kt`) — отключает pre-roll, mid-roll и post-roll рекламу в плеере (`TvPlayerAdsDelegate.kt`).
- **`Disable instream ad data & overlay`** (`TvInstreamAdPatch.kt`) — принудительно возвращает `false` для `InstreamAd.canPlay()` / `InstreamAd.autoplayPreroll()` и отключает привязку рекламного оверлея `VideoAdLayout.bind(...)`.
- **`Disable TV telemetry`** (`TvTelemetryPatch.kt`) — отключает отправку событий `VkMainTracker` и логирование/выгрузку `OneLog` / `OneLogImpl`.

## Требования

- **JDK 21**
- GitHub-аккаунт с правом `read:packages` (для загрузки плагина `app.morphe.patches` из GitHub Packages):
  ```powershell
  gh auth refresh -s read:packages
  ```
- Оригинальный APK или `.apks`-бандл `com.vk.tv` (`2.44`), положенный в корень проекта.

> Модули `:extensions:*` не используются, поэтому для сборки `:patches:jar` и запуска патчера Android SDK 36 не требуется.

## Сборка и патчинг

```powershell
$env:GITHUB_ACTOR = (gh api user --jq .login)
$env:GITHUB_TOKEN = (gh auth token)

# Собрать только JAR с патчами
.\gradlew.bat :patches:jar

# Смержить .apks (при необходимости), пропатчить и подписать -> vk-video-tv-morphe.apk
.\gradlew.bat :patches:patchVkVideo
```

## Установка на Android TV

Так как APK подписан локальным ключом Morphe (`patches/morphe.bks`), при первой установке поверх оригинального `com.vk.tv` нужно удалить оригинал:

```powershell
adb connect <IP_ТЕЛЕВИЗОРА>:5555
adb -s <IP_ТЕЛЕВИЗОРА>:5555 uninstall com.vk.tv
adb -s <IP_ТЕЛЕВИЗОРА>:5555 install -r vk-video-tv-morphe.apk
```

Последующие обновления, подписанные тем же `morphe.bks`, ставятся поверх через `adb install -r`.

## Лицензия

GNU General Public License v3.0 (см. [LICENSE](LICENSE)).
