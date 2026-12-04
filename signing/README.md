# Signing key

`release.jks.enc` is the Wallpaper Changer release keystore, encrypted with AES-256 (OpenSSL, PBKDF2,
200,000 iterations). The GitHub Actions workflow decrypts it with the repository secret
`WALLPAPER_KEY_PASSPHRASE` and signs every release APK with it.

- Alias: `wallpaperchanger` (keystore and key use the same passphrase)
- SHA-256: `69:58:E9:90:BA:C3:03:83:4C:87:86:7F:66:E7:58:EE:99:86:35:AB:F5:0B:E1:17:24:F4:2B:81:DE:88:F1:28`

**Keep the passphrase safe** (a password manager is ideal). Every update must be signed with this same
key, or phones won't install it over the old version. Without the passphrase this file can't be opened.

To decrypt locally (e.g. to sign from Android Studio):

```
openssl enc -d -aes-256-cbc -pbkdf2 -iter 200000 -in signing/release.jks.enc -out wallpaperchanger.jks
```
