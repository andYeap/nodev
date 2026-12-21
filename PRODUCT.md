# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Dua kelompok yang dianggap setara oleh pemilik produk:

- **Developer dan power user** yang sering menyalakan dan mematikan Developer Options untuk debug harian dan ingin satu ketukan tanpa dialog restart dari Settings bawaan.
- **Pengguna yang menjaga Developer Options tetap mati** di aplikasi sensitif (banking, e-wallet) tetapi tetap butuh USB debugging sewaktu-waktu.

Semuanya paham ADB dan sideload APK: **Setup Grant** dijalankan sekali dari komputer. Perangkat acuan uji adalah Realme 13+ 5G (Realme UI 7, Android 16).

## Product Purpose

nodev menyalakan dan mematikan Developer Options di Android secara terprogram (**Soft Toggle**) dari layar Home, Quick Settings Tile, atau Home Screen Widget, tanpa dialog restart Settings dan tanpa mereset opsi developer low-level (16 KB page size, MTE, ANGLE, Bluetooth offload). Keberhasilan berarti: satu ketukan, status yang ditampilkan selalu sama dengan status sistem sebenarnya, dan kegagalan tidak pernah tersembunyi.

## Positioning

Menulis `Settings.Global` langsung lewat izin `WRITE_SECURE_SETTINGS` yang diberikan sekali dan bertahan lintas reboot, sehingga toggle dua arah bekerja lokal tanpa daemon latar belakang, tanpa Shizuku, dan tanpa AccessibilityService (lihat `docs/adr/0001-use-write-secure-settings-for-soft-toggle.md`).

## Operating Context

- Dipakai berulang dan sekilas: dari Home, dari Quick Settings (termasuk saat layar terkunci, lewat `unlockAndRun`), dan dari widget `1×1`, `2×1`, `2×2`.
- Setiap perubahan diverifikasi dengan read-after-write. Kegagalan, termasuk blokir Advanced Protection Mode, tampil sebagai **Persistent Error** dengan aksi pemulihan, bukan Toast.
- Opsi di Pengaturan: **Debugging Sync** (default aktif), **ADB Restore** (default mati), pintasan **Full Reset**.
- Rilis lewat tag `v*` yang memicu `.github/workflows/release.yml`.

## Capabilities and Constraints

- `minSdk = 30`, `targetSdk = 36`, Kotlin + Jetpack Compose + Material 3; widget memakai `RemoteViews` tanpa polling.
- Istilah domain mengikuti `GLOSSARY.md` (Developer State, Soft Toggle, Debugging Sync, Setup Grant, Full Reset, ADB Restore, Persistent Error).
- Belum terbukti di perangkat fisik: deteksi Advanced Protection Mode (`QUERY_ADVANCED_PROTECTION_MODE`) dan perilaku OEM Realme UI baru diverifikasi lewat tes JVM; langkahnya ada di `docs/verification/realme-13-plus-android-16.md`.
- Kontrak visual terkunci di `DESIGN.md` (Nothing OS Sculptural Hardware v2.2).

## Brand Commitments

Nama `nodev`, lisensi MIT, font Doto dan JetBrains Mono (SIL OFL-1.1), kontrak visual di `DESIGN.md`. Bahasa antarmuka: Inggris (default) dan Indonesia setara; istilah GLOSSARY tetap Inggris di kedua locale.

## Evidence on Hand

- Mockup dan blueprint: `figcraft/nodev.figcraft`, `docs/design/*.png` (masih Title Case pada label Indonesia sampai diekspor ulang).
- `docs/research/android-16-toggle-developer-options.md` dan dua ADR di `docs/adr/`.
- 124 tes JVM/Robolectric dan checklist verifikasi fisik.
- **Tidak ada**: screenshot dari perangkat fisik, testimoni, jumlah pengguna, atau rencana toko aplikasi. Distribusi hanya GitHub Releases; jangan mengarang klaim di luar itu.

## Product Principles

1. **Status jujur.** Yang tampil selalu hasil pembacaan ulang, bukan harapan; kegagalan persisten dan bisa dipulihkan.
2. **Satu ketukan, nol kejutan.** Home tetap lapang: satu aksi utama, konfigurasi teknis di Pengaturan.
3. **Tidak menimpa pilihan pengguna.** Soft Toggle tidak mereset opsi low-level; ADB Restore hanya memulihkan yang sebelumnya aktif.
4. **Setup sekali, lalu hilang.** Setup Grant dijelaskan seringkas mungkin dan tidak muncul lagi setelah izin diberikan.

## Accessibility & Inclusion

WCAG AA (teks `>= 4.5:1`, non-teks `>= 3:1`), TalkBack dengan state description yang jelas, font scaling 200% tanpa clipping, target sentuh `>= 48 dp`, Remove Animations dihormati, navigasi keyboard/D-pad/Switch Access dengan cincin fokus terlihat, dan dua bahasa setara (EN dan ID).
