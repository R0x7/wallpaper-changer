# Wallpaper Changer

Android app that switches your wallpaper at set times of day. Each entry is an image, the time range it's
active, and where it goes: home screen, lock screen, or both. The two screens can change together or on
separate schedules.

## Install

**[Download Wallpaper Changer for Android](https://github.com/R0x7/wallpaper-changer/releases/latest/download/WallpaperChanger.apk)**
— open that link on the phone, then allow installs from your browser when Android asks.
It always points at the newest build. Needs Android 10 or newer.

## Using it

1. **Add wallpaper** → pick an image → pick the time it starts → pick the time it ends → pick the screen(s).
2. Tap an entry to delete it.

An image is active from its start time until its end time, wrapping past midnight (22:00–02:00 works).
Pick the same start and end time for an entry that's active all day. When several entries cover the
same moment on a screen, the one that started most recently wins. When none covers it, the screen keeps
whatever it was showing, so add an all-day entry if you want a fallback:

| Image | From  | Until  | Screen               |
|-------|-------|--------|----------------------|
| day   | 07:00 | (all day) | Home and lock screen |
| work  | 09:00 | 17:00  | Home screen          |
| moon  | 23:00 | 06:00  | Lock screen          |

Home shows *work* 09:00–17:00 and *day* the rest of the time; lock shows *moon* 23:00–06:00 and *day*
otherwise. Entries made before time ranges existed count as all-day, so they behave as they did.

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
