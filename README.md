# nodev

Utilitas Android untuk menyalakan dan mematikan Developer Options secara terprogram (**Soft Toggle**) tanpa prompt restart dari Settings bawaan. Satu ketukan dari layar Home, Quick Settings Tile, atau Home Screen Widget.

Target: Android 16 (`targetSdk = 36`, `minSdk = 30`). Kotlin + Jetpack Compose + Material 3. Lisensi MIT.

## Cara kerja singkat

nodev menulis `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED` memakai izin `WRITE_SECURE_SETTINGS`. Izin itu diberikan **sekali** lewat ADB (**Setup Grant**) dan bertahan lintas reboot:

```
adb shell pm grant io.github.andyeap.nodev android.permission.WRITE_SECURE_SETTINGS
```

Setiap perubahan diverifikasi dengan *read-after-write*. Kegagalan (termasuk blokir Advanced Protection Mode) tampil persisten dengan aksi `Coba lagi` dan `Tutup`.

Opsi di Pengaturan: **Debugging Sync** (ikut mematikan USB/Wireless Debugging, default aktif), **ADB Restore** (memulihkan USB Debugging saat ON, default mati), dan pintasan **Full Reset**.

## Build dan tes

Butuh JDK 21 dan Android SDK 36.

```
./gradlew testDebugUnitTest assembleDebug
```

Rilis: push tag `v*` memicu `.github/workflows/release.yml` yang membuat APK dan GitHub Release. Tanpa secret `NODEV_KEYSTORE_*`, APK ditandatangani dengan kunci debug.

## Dokumentasi

- `DESIGN.md`: kontrak visual (Nothing OS Sculptural Hardware v2.2)
- `GLOSSARY.md`: istilah domain
- `docs/adr/`: keputusan arsitektur
- `docs/wireless-broadcast.md`: kontrak explicit broadcast status peer Wireless Debugging (untuk `wconnect` dan skrip PC lain)
- `docs/research/android-16-toggle-developer-options.md`: riset teknis
- `docs/verification/realme-13-plus-android-16.md`: checklist uji fisik

## Lisensi

MIT (lihat `LICENSE`). Font Doto dan JetBrains Mono berlisensi SIL OFL 1.1 (lihat `NOTICE.md`).
