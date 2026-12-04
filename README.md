# Wallpaper Changer

Android app that switches your wallpaper at set times of day. Each entry is an image, the time it starts,
and where it goes: home screen, lock screen, or both. The two screens can change together or on
separate schedules.

## Install

**[Download Wallpaper Changer for Android](https://github.com/R0x7/wallpaper-changer/releases/latest/download/WallpaperChanger.apk)**
— open that link on the phone, then allow installs from your browser when Android asks.
It always points at the newest build. Needs Android 10 or newer.

## Using it

1. **Add wallpaper** → pick an image → pick the time it starts → pick the screen(s).
2. Tap an entry to delete it.

An image stays up from its start time until the next entry for that screen starts, wrapping past
midnight. So a screen needs at least two entries to change during the day:

| Image | From  | Screen               |
|-------|-------|----------------------|
| day   | 07:00 | Home and lock screen |
| night | 21:00 | Home screen          |
| moon  | 23:00 | Lock screen          |

Home shows *day* 07:00–21:00 and *night* 21:00–07:00; lock shows *day* 07:00–23:00 and *moon* 23:00–07:00.

The right wallpaper is put up as soon as you add an entry, and again after a reboot or a time-zone
change. If changes arrive late, exempt the app from battery optimisation: some phones hold back alarms
for apps you haven't opened in a while.

## How builds work

Every push to `main` runs [`.github/workflows/build.yml`](.github/workflows/build.yml): GitHub tests and
builds the APK, signs it with the release key (stored encrypted in `signing/`, unlocked by the
`WALLPAPER_KEY_PASSPHRASE` repository secret), and publishes it as the latest release. Each build gets a
higher version number, so installing a new one updates the app in place and keeps your wallpapers.
Details on the key are in [`signing/README.md`](signing/README.md).

## Working on it locally (optional)

Open the folder in [Android Studio](https://developer.android.com/studio) and run it on a phone, or run
`./gradlew test assembleDebug`. Local builds use your computer's debug key, so uninstall the released app
before installing one.
