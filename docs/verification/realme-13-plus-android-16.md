# Checklist verifikasi fisik: Realme 13+ 5G (Realme UI 7 / Android 16)

Jalankan sebelum menandai rilis. Sumber dan alasan tiap langkah ada di
`docs/research/android-16-toggle-developer-options.md` bagian 5. Catat hasil (lulus / gagal / catatan) di PR rilis.

Istilah mengikuti `GLOSSARY.md`. Paket: `io.github.andyeap.nodev`.

| # | Langkah | Cara | Hasil yang diharapkan |
| :-: | :--- | :--- | :--- |
| 1 | **Setup Grant** satu kali | `adb shell pm grant io.github.andyeap.nodev android.permission.WRITE_SECURE_SETTINGS`. Bila ditolak, aktifkan **Disable permission monitoring** di Developer Options (ColorOS/Realme UI), lalu ulangi. | Layar Setup pindah ke Home setelah `Cek izin` atau saat app kembali ke foreground. |
| 2 | Baseline Settings UI | Pastikan opsi low-level (A2DP/LE Audio offload, NFC log, ANGLE, 16 KB page size) default, lalu matikan Developer Options lewat Settings. | Catat apakah restart tetap diminta (indikasi kustomisasi OEM). |
| 3 | **Soft Toggle** dari QS Tile | Awal: `development_settings_enabled=1`, `adb_enabled=1`, `adb_wifi_enabled=1`. Matikan lewat tile dengan **Debugging Sync** nonaktif. | Tidak ada dialog restart; `adb_enabled` dan `adb_wifi_enabled` tetap `1` (cek `adb shell settings get global ...`). |
| 4 | **Debugging Sync** aktif | Aktifkan Debugging Sync di Pengaturan, ketuk dial sekali saat ON. | Ketiga nilai menjadi `0` dalam satu ketukan, tanpa prompt restart. |
| 5 | Nyalakan tanpa Build Number | Ketuk tile/dial untuk ON, buka Settings. | Menu Developer Options langsung muncul; opsi dev tidak ter-reset. |
| 6 | Halaman Developer Options terbuka | Buka halaman Developer Options, lalu `adb shell settings put global development_settings_enabled 0`. | Catat perilaku observer Settings (fragment menutup atau tidak). |
| 7 | Izin bertahan lintas reboot | Matikan lewat tile, reboot, nyalakan lagi lewat tile tanpa ADB. | Izin masih granted; toggle berhasil. Widget ikut benar setelah boot. |
| 8 | Kondisi non-default | Bila ada opsi 16 KB page size / MTE / ANGLE non-default, jalankan **Soft Toggle** OFF. | Opsi tetap bertahan; kartu **Full Reset** menjelaskan cara mereset. |
| 9 | Aplikasi sensitif (opsional) | Uji app yang peduli status debugging dengan hanya `development_settings_enabled=0` vs ketiganya `0`. | Catat perbedaan perilaku. |
| 10 | Advanced Protection Mode | Aktifkan AAPM, lalu coba **Soft Toggle** dari Home, Tile, dan Widget. | Bila diblokir: **Persistent Error** (pesan AAPM) tampil dengan `Coba lagi` dan `Tutup`, termasuk error dari Tile/Widget saat app dibuka. |
| 11 | Ubin kanal di Home | Dengan Developer Options ON, ketuk ubin **USB DEBUG** lalu **WIRELESS** (Wi-Fi tersambung). Matikan Developer Options dan ketuk ubin. | Ubin berbalik sesuai status nyata. Bila Wireless ditolak OS: **Persistent Error** khusus Wireless, **Coba lagi** hanya mengulang Wireless dan tidak mengubah Developer Options. Saat Developer Options OFF ubin redup dan tidak bisa diketuk. |
| 12 | Font 200% dan cold start | Setel skala font 200%, buka Home, Setup, dan Pengaturan. Pada mode terang matikan app lalu buka dari launcher. | Teks status tetap di dalam dial, aksi banner dan Setup tidak terpotong, tidak ada kilatan latar gelap sebelum kanvas terang. |

## Tambahan untuk v1

- **ADB Restore** aktif: OFF lalu ON memulihkan USB Debugging, dan Wireless Debugging tidak pernah menyala sendiri.
- Aksesibilitas: TalkBack membaca dial (`Developer Options`, status), switch Pengaturan, dan ubin kanal; font 200% tanpa teks terpotong; *Remove Animations* membuat transisi instan.
- Widget `1×1`, `2×1`, `2×2` di Light dan Dark: tampilan, ketukan membalik state aktual, Toast singkat.
- Landscape/tablet: konten terpusat dan maksimal `600dp`.
