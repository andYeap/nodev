# Riset Teknis: Toggle Developer Options di Android 16 (API 36) Tanpa Restart

> **Ringkasan Eksekutif:** **Ya, memungkinkan.** Aplikasi utilitas Android dapat menyalakan dan mematikan `Developer Options` di Android 16 (API 36) secara terprogram tanpa memicu dialog restart dari Settings UI dengan memodifikasi `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED` (`0`/`1`) menggunakan izin `android.permission.WRITE_SECURE_SETTINGS` yang diberikan sekali lewat `adb shell pm grant`. Namun, pendekatan ini **tidak otomatis menjalankan logika cleanup/reset** yang biasanya dilakukan oleh Settings UI (`onDeveloperOptionsDisabled()` pada tiap controller), sehingga flag terkait seperti `adb_enabled` dan `adb_wifi_enabled` harus ditangani secara eksplisit oleh aplikasi, dan perilaku proprietary OEM serta interaksi dengan Advanced Protection Mode (AAPM) tetap perlu diverifikasi langsung di perangkat target.

---

## 1. Penyebab Prompt Restart Saat Mematikan Developer Options di Android 16

Di AOSP (`platform/packages/apps/Settings`, branch `android16-release` dan `main`), alur mematikan Developer Options lewat UI dikelola oleh [`DevelopmentSettingsDashboardFragment.java`](https://android.googlesource.com/platform/packages/apps/Settings/+/android16-release/src/com/android/settings/development/DevelopmentSettingsDashboardFragment.java).

### Kapan dialog konfirmasi / restart muncul?

Ketika user mematikan master switch Developer Options di Settings UI, method `disableDeveloperOptions()` memeriksa apakah ada *preference controller* tertentu yang **tidak berada pada nilai default**. Berdasarkan sumber AOSP (`DevelopmentSettingsDashboardFragment.java`), controller/fitur yang memicu pemeriksaan nilai non-default meliputi:

- **Bluetooth A2DP hardware offload** (`BluetoothA2dpHwOffloadPreferenceController`, property `persist.bluetooth.a2dp_offload.disabled`).
- **Bluetooth LE Audio hardware offload** (`BluetoothLeAudioHwOffloadPreferenceController`, property `persist.bluetooth.leaudio_offload.disabled`).
- **NFC Snoop Log / NFC Verbose Vendor Log**.
- **ANGLE sebagai system graphics driver** (`GraphicsDriverEnableAngleAsSystemDriverController`).
- **16 KB page size mode** (`Enable16kUtils`), yaitu opsi developer untuk boot perangkat dengan ukuran halaman memori 16 KB (didokumentasikan untuk Android 15 QPR / Android 16 di [Android Developers, 16 KB page sizes](https://developer.android.com/guide/practices/page-sizes)).

Selain itu, beberapa opsi developer lain seperti **Memory Tagging Extension (MTE / `memtag`)** (`DevelopmentMemtagPagePreferenceController`) dan override Desktop Mode memiliki dialog reboot tersendiri (`RebootConfirmationDialogFragment` / `RebootConfirmationDialogHost`) saat diubah. Dokumentasi resmi [Android Developers, Arm MTE](https://developer.android.com/ndk/guides/arm-mte) menegaskan bahwa mengaktifkan MTE di Developer Options memerlukan reboot perangkat untuk menginisialisasi mode tag checking perangkat keras.

Jika salah satu controller yang diperiksa `disableDeveloperOptions()` berada di luar nilai default, `DevelopmentSettingsDashboardFragment` tidak langsung mematikan Developer Options, melainkan menampilkan [`DisableDevSettingsDialogFragment`](https://android.googlesource.com/platform/packages/apps/Settings/+/refs/heads/main/src/com/android/settings/development/DisableDevSettingsDialogFragment.java) (`DisableDevSettingsDialogFragment.show(this)`).

```java
// Ringkasan pola dari DevelopmentSettingsDashboardFragment.java (AOSP)
if (/* controller offload/log/ANGLE/16k berada di default value */) {
    DevelopmentSettingsEnabler.setDevelopmentSettingsEnabled(getContext(), false);
    final SystemPropPoker poker = SystemPropPoker.getInstance();
    poker.blockPokes();
    for (AbstractPreferenceController controller : mPreferenceControllers) {
        if (controller instanceof DeveloperOptionsPreferenceController) {
            ((DeveloperOptionsPreferenceController) controller)
                .onDeveloperOptionsDisabled();
        }
    }
    poker.unblockPokes();
    poker.poke();
} else {
    DisableDevSettingsDialogFragment.show(this /* host */);
}
```

### Apakah restart *selalu* diminta di AOSP Android 16?

**Tidak.** Di AOSP Android 16, restart/konfirmasi lewat `DisableDevSettingsDialogFragment` **bersifat kondisional**, hanya muncul bila ada fitur low-level yang berada di state non-default sehingga membutuhkan reset/reboot agar aman kembali ke konfigurasi standar.

> **Catatan keterbatasan & perilaku OEM:** Bila sebuah perangkat Android 16 **selalu** memunculkan dialog restart meskipun tidak ada opsi A2DP/LE Audio offload, NFC log, ANGLE, atau 16 KB page size yang diubah, perilaku tersebut kemungkinan besar berasal dari modifikasi Settings app proprietary milik OEM (tidak open-source) atau adanya opsi non-default tambahan yang diperiksa oleh build OEM tersebut. Hal ini tidak dapat diverifikasi dari repositori AOSP publik.

---

## 2. API, Setting Global, dan Permission Resmi

### Global Settings yang relevan

| Konstanta / Key | Namespace | Fungsi | Sumber Primer |
| --- | --- | --- | --- |
| `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED` (`"development_settings_enabled"`) | `Settings.Global` | Flag global apakah Developer Options aktif (`1`) atau nonaktif (`0`). | [Settings.Global](https://developer.android.com/reference/android/provider/Settings.Global) |
| `Settings.Global.ADB_ENABLED` (`"adb_enabled"`) | `Settings.Global` | Flag global apakah USB debugging (ADB) aktif (`1`) atau nonaktif (`0`). | [Settings.Global](https://developer.android.com/reference/android/provider/Settings.Global) |
| `Settings.Global.ADB_WIFI_ENABLED` (`"adb_wifi_enabled"`) | `Settings.Global` | Flag global untuk Wireless Debugging (diperkenalkan Android 11 / API 30). Dimonitor oleh `AdbDebuggingManager` dan dikelola UI oleh `WirelessDebuggingPreferenceController`. | [AdbDebuggingManager / AOSP](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/core/java/com/android/server/adb/AdbDebuggingManager.java) |

Pembacaan status Developer Options di AOSP sendiri dilakukan lewat `DevelopmentSettingsEnabler.isDevelopmentSettingsEnabled(Context)` (di `packages/SettingsLib/src/com/android/settingslib/development/DevelopmentSettingsEnabler.java`), yang menggabungkan tiga syarat:
1. Nilai `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED` bernilai aktif.
2. User saat ini adalah admin user (`um.isAdminUser()`).
3. Tidak ada user restriction `UserManager.DISALLOW_DEBUGGING_FEATURES`.

### `android.permission.WRITE_SECURE_SETTINGS`

- Di [`frameworks/base/core/res/AndroidManifest.xml`](https://android.googlesource.com/platform/frameworks/base/+/android16-release/core/res/AndroidManifest.xml) (termasuk branch `android16-release`), izin `android.permission.WRITE_SECURE_SETTINGS` didefinisikan dengan `protectionLevel` yang mencakup flag `development`:
  ```xml
  <permission android:name="android.permission.WRITE_SECURE_SETTINGS"
              android:protectionLevel="signature|privileged|development|role|installer" />
  ```
- Aplikasi biasa tidak bisa mendapatkan izin ini lewat dialog runtime normal. Namun, karena flag `development`, izin ini dapat diberikan secara eksplisit melalui `adb shell`:
  ```bash
  adb shell pm grant <package_name> android.permission.WRITE_SECURE_SETTINGS
  ```
- Di sisi enforcement, [`SettingsProvider.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/packages/SettingsProvider/src/com/android/providers/settings/SettingsProvider.java) memeriksa izin `WRITE_SECURE_SETTINGS` (serta pengecualian UID sistem/shell atau evaluasi AppOps) sebelum mengizinkan penulisan ke tabel `Global` maupun `Secure`.

### Perubahan Android 16 (API 36) & Advanced Protection Mode (AAPM)

- Berdasarkan hasil penelusuran dokumentasi resmi `developer.android.com` dan `android16-release`, tidak ada dokumentasi yang menyatakan pencabutan flag `development` dari `WRITE_SECURE_SETTINGS` maupun larangan baru bagi pemegang izin tersebut untuk memanggil `Settings.Global.putInt(...)` pada Android 16. (Perubahan perilaku utama Android 16 yang terdokumentasi berfokus pada adaptive layout/large screens, edge-to-edge, 16 KB page size, dll.)
- **Advanced Protection Mode (AAPM):** Android 16 memperkenalkan [`AdvancedProtectionManager`](https://developer.android.com/reference/android/security/advancedprotection/AdvancedProtectionManager) (dengan izin `android.permission.QUERY_ADVANCED_PROTECTION_MODE`) sebagai mode keamanan terpusat untuk pengguna berisiko tinggi. Dokumentasi resmi menyebutkan AAPM memperketat permukaan serangan (memblokir sideloading, jaringan berisiko seperti 2G/WEP, dan koneksi USB yang tidak diizinkan).
- *Catatan verifikasi:* Interaksi persis antara AAPM aktif dan penulisan terprogram `DEVELOPMENT_SETTINGS_ENABLED` / `ADB_ENABLED` melalui `WRITE_SECURE_SETTINGS` belum terlihat detail baris-per-barisnya di hasil penelusuran AOSP publik, sehingga wajib diuji bila pengguna mengaktifkan AAPM.

---

## 3. Perilaku `Settings.Global.putInt` Secara Terprogram

### Apakah bisa menyalakan & mematikan Developer Options tanpa dialog restart?

**Ya.** Memanggil:
```kotlin
Settings.Global.putInt(
    contentResolver,
    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
    if (enabled) 1 else 0
)
```
menulis langsung ke `SettingsProvider` tanpa melewati UI `DevelopmentSettingsDashboardFragment`. Akibatnya:
- Saat nilai diubah ke `0`, `DisableDevSettingsDialogFragment` **tidak akan muncul** dari aplikasi kita.
- Saat nilai diubah ke `1`, menu Developer Options langsung kembali aktif tanpa harus mengetuk Build Number 7 kali.

**Pengecualian kecil jika halaman Settings sedang terbuka:** `DevelopmentSettingsDashboardFragment` mendaftarkan `ContentObserver` (`mDeveloperSettingsObserver`) pada URI `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED`. Jika user membuka halaman Developer Options saat aplikasi/ADB mengubah nilainya menjadi `0`, observer tersebut mendeteksi ketidakcocokan dengan state `mSwitchBar`, memanggil `disableDeveloperOptions()`, lalu menutup fragment (`finishFragment()`). Jika halaman Developer Options **sedang tidak dibuka**, observer tidak aktif dan `disableDeveloperOptions()` tidak berjalan.

### Langkah reset apa yang *tidak* otomatis berjalan?

Jika aplikasi hanya menulis `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED = 0` saat halaman Settings tertutup, seluruh callback `onDeveloperOptionsDisabled()` / `onDeveloperOptionsSwitchDisabled()` milik subclass `DeveloperOptionsPreferenceController` **tidak dieksekusi**, dan `SystemPropPoker.poke()` juga **tidak dipanggil**. Akibatnya:

1. **Wireless Debugging (`adb_wifi_enabled`) tidak otomatis mati.** Di AOSP, `WirelessDebuggingPreferenceController.onDeveloperOptionsSwitchDisabled()` secara eksplisit memanggil `Settings.Global.putInt(..., Settings.Global.ADB_WIFI_ENABLED, AdbPreferenceController.ADB_SETTING_OFF)`. Tanpa memanggil ini sendiri, `adb_wifi_enabled` bisa tetap bernilai `1`.
2. **USB Debugging (`adb_enabled`) tidak di-reset oleh UI controller.** `AdbPreferenceController` / `AbstractEnableAdbPreferenceController` tidak dipanggil. Apakah `AdbService` sendiri otomatis mematikan `adbd` saat hanya `development_settings_enabled` berubah ke `0` tidak terlihat terjamin di potongan AOSP yang terverifikasi, sehingga aman dianggap **tetap aktif kecuali app secara eksplisit mengubah `adb_enabled = 0`** (perlu diuji di perangkat).
3. **Opsi & system property developer lainnya tetap bertahan.** Contohnya:
   - `persist.bluetooth.a2dp_offload.disabled` / `persist.bluetooth.leaudio_offload.disabled`
   - `Settings.Global.OTA_DISABLE_AUTOMATIC_UPDATE`
   - NFC snoop/verbose log, ANGLE graphics driver, 16 KB page size mode, animation scales, mock location, stay awake, dsb.

**Implikasi desain:** Ini adalah *trade-off* yang menguntungkan bagi pengguna developer: pengaturan personal (seperti skala animasi atau konfigurasi tampilan) tidak ikut hancur tiap kali toggle dimatikan. Namun, bila tujuan mematikan Developer Options adalah agar aplikasi lain (mis. app perbankan/keamanan) tidak mendeteksi status debugging aktif, **`nodev` harus secara eksplisit mengatur `adb_enabled` dan `adb_wifi_enabled` ke `0`** (bukan hanya `development_settings_enabled`).

### Apakah `adb shell pm grant WRITE_SECURE_SETTINGS` bertahan setelah Developer Options dimatikan dan perangkat di-restart?

- Secara arsitektur permission Android, izin dengan flag `PROTECTION_FLAG_DEVELOPMENT` (termasuk `WRITE_SECURE_SETTINGS`) dikelola secara khusus oleh `PermissionManagerService` / `PermissionManagerServiceImpl`: bukan seperti runtime permission biasa yang bisa di-grant/revoke otomatis. Komentar/logika di AOSP menyatakan bahwa permission development dipertahankan status granted-nya berdasarkan status yang sudah tersimpan sebelumnya.
- Status grant tersebut disimpan di penyimpanan state permission sistem (persisten di disk), **tidak terikat pada nilai `DEVELOPMENT_SETTINGS_ENABLED` saat runtime**, sehingga tetap bertahan setelah Developer Options dimatikan maupun setelah perangkat di-restart (hilang hanya jika app di-uninstall, di-revoke via `pm revoke`, atau factory reset).
- *Catatan jujur:* Potongan kode AOSP yang terindeks tidak menampilkan seluruh diff spesifik `android16-release` untuk `PermissionRegistry`; karena itu, verifikasi langsung pasca-disable dan pasca-reboot tetap dimasukkan ke checklist uji di bagian 5.

### Pengaturan tambahan khusus OEM *(catatan lapangan, bukan AOSP)*

> [!NOTE]
> Informasi di bawah ini berasal dari perilaku skin OEM proprietary (tidak open-source) dan dokumentasi komunitas/pengguna alat seperti FMD/Shizuku/Tasker, **bukan** dari dokumentasi resmi AOSP atau `developer.android.com`.

- **Xiaomi (MIUI / HyperOS):** Perintah `adb shell pm grant <pkg> android.permission.WRITE_SECURE_SETTINGS` sering ditolak kecuali opsi **USB debugging (Security settings)** juga diaktifkan di Developer Options (umumnya membutuhkan koneksi internet/SIM/akun Mi saat mengaktifkan opsi tersebut).
- **Oppo / Realme / OnePlus (ColorOS / OxygenOS / Realme UI 7):** Secara default, `com.android.shell` (UID `2000`) tidak diberi `GRANT_RUNTIME_PERMISSIONS` sehingga `adb shell pm grant` (maupun Wireless Debugging dan Shizuku non-root) gagal dengan `SecurityException`. Sebelum menjalankan `pm grant`, aktifkan **Disable permission monitoring** (label Indonesia: **Nonaktifkan pemantauan izin**; di sebagian build ColorOS 16 / Realme UI 7 bernama **Disable system optimization**) di Developer Options, pastikan mode USB berada pada **Transfer file / Android Auto**, dan bila masih ditolak lakukan **1x reboot** dengan opsi tetap aktif. Setelah izin `WRITE_SECURE_SETTINGS` berhasil diberikan, pengguna dapat mencoba mematikan kembali opsi tersebut untuk menghindari potensi efek samping (seperti refresh rate tertahan pada layar LTPO), namun apakah izin bertahan pasca-reboot bervariasi antar build OEM dan perlu diuji langsung di perangkat target.
- Perilaku apakah OEM tertentu mencabut atau memblokir penulisan `development_settings_enabled` / `adb_enabled` setelah `pm grant` selesai juga bervariasi antar build dan tidak dapat dijamin dari AOSP.

---

## 4. Perbandingan Pendekatan Aplikasi Utilitas di Android 16

| Pendekatan | Bisa toggle tanpa restart? | Setup Awal | Bertahan lintas reboot & dev-off? | Catatan Utama |
| --- | --- | --- | --- | --- |
| **`TileService` + `WRITE_SECURE_SETTINGS`** | **Ya** (tulis `Settings.Global` langsung) | 1x `adb shell pm grant` | **Ya** | Paling stabil, cepat, tanpa daemon background, tidak tergantung Wi-Fi/ADB tetap hidup. |
| **Shizuku (Wireless Debugging)** | Ya *saat hidup*, tapi **gagal hidup kembali** | Pair Wireless Debugging + start tiap reboot | **Tidak** | Mematikan Developer Options/Wireless Debugging mematikan daemon Shizuku; ia tidak bisa menyalakannya lagi. |
| **`DevicePolicyManager` (`setGlobalSetting` / `DISALLOW_DEBUGGING_FEATURES`)** | Terbatas / Tidak praktis | `dpm set-device-owner` (tanpa akun/user lain) | Ya (sebagai Device Owner) | `setGlobalSetting(DEVELOPMENT_SETTINGS_ENABLED)` **no-op sejak API 23**. `DISALLOW_DEBUGGING_FEATURES` hanya mematikan fitur debugging dan butuh setup Device Owner yang sangat invasif. |
| **`AccessibilityService`** | **Tidak terjamin** (ikut UI Settings) | Aktifkan izin Accessibility | Ya | Tetap melewati `DevelopmentSettingsDashboardFragment`, sehingga **tetap memicu dialog restart** jika ada opsi non-default / paksaan OEM; rapuh terhadap perubahan UI. |

### Detail tambahan per pendekatan

#### A. `TileService` + `WRITE_SECURE_SETTINGS` (Direkomendasikan)
Menggunakan API resmi [`android.service.quicksettings.TileService`](https://developer.android.com/reference/android/service/quicksettings/TileService) untuk menyediakan tombol 1-tap di Quick Settings. Tidak memerlukan foreground service atau aksesibilitas sensitif. Setelah izin `WRITE_SECURE_SETTINGS` diberikan sekali via ADB, aplikasi bisa membaca dan mengubah `Settings.Global` kapan saja secara lokal.

#### B. Shizuku (Kurang cocok untuk runtime toggle)
Berdasarkan panduan resmi [Shizuku Setup (`shizuku.rikka.app`)](https://shizuku.rikka.app/guide/setup/):
- Shizuku non-root pada Android 11+ berjalan melalui **Wireless Debugging** (`adb_wifi_enabled`).
- Daemon Shizuku **berhenti setiap kali perangkat reboot**, dan juga berhenti saat Wireless Debugging dimatikan (perhatikan bahwa jika Developer Options dimatikan lewat UI Settings, `WirelessDebuggingPreferenceController` eksplisit menulis `adb_wifi_enabled = 0`).
- Akibatnya, jika `nodev` memakai Shizuku untuk mematikan Developer Options dan ikut mematikan Wireless Debugging, **Shizuku langsung mati dan tidak bisa dipakai untuk menyalakan Developer Options kembali** tanpa user menyalakannya manual lagi. Shizuku hanya cocok sebagai alternatif alat bantu setup awal untuk menjalankan `pm grant WRITE_SECURE_SETTINGS` tanpa komputer.

#### C. `DevicePolicyManager` (Tidak direkomendasikan)
- Menurut dokumentasi dan kode sumber [`DevicePolicyManager.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/core/java/android/app/admin/DevicePolicyManager.java) serta [`DevicePolicyManagerService.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/devicepolicy/java/com/android/server/devicepolicy/DevicePolicyManagerService.java) (dan referensi resmi [`DevicePolicyManager`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager)):
  - Memanggil `setGlobalSetting()` untuk `Settings.Global.DEVELOPMENT_SETTINGS_ENABLED` **sudah tidak berefek (deprecated / masuk daftar `GLOBAL_SETTINGS_DEPRECATED`) sejak Android 6.0 (API 23 / `Build.VERSION_CODES.M`)**.
  - `Settings.Global.ADB_ENABLED` masih terdokumentasi dapat diubah oleh Device Owner, dengan anjuran resmi menggunakan user restriction [`UserManager.DISALLOW_DEBUGGING_FEATURES`](https://developer.android.com/reference/android/os/UserManager#DISALLOW_DEBUGGING_FEATURES) (`"no_debugging_features"`).
- Menjadikan aplikasi sebagai Device Owner via `adb shell dpm set-device-owner` mensyaratkan **tidak ada akun Google/aplikasi maupun secondary user/work profile** di perangkat (biasanya mengharuskan hapus semua akun atau factory reset), sehingga sama sekali tidak praktis untuk aplikasi utilitas pengguna umum.

#### D. `AccessibilityService` (Tidak cocok)
Karena mengotomatisasi klik pada UI Settings (`DevelopmentSettingsDashboardFragment`), pendekatan ini **tetap memicu seluruh logika validasi AOSP/OEM**, termasuk `DisableDevSettingsDialogFragment` dan prompt restart. Selain itu, selector teks/ID UI rapuh terhadap pembaruan OS dan variasi OEM.

---

## 5. Rekomendasi Arsitektur (`nodev`) & Checklist Uji Android 16

### Arsitektur minimal yang direkomendasikan

1. **Permission di `AndroidManifest.xml`:**
   ```xml
   <uses-permission
       android:name="android.permission.WRITE_SECURE_SETTINGS"
       tools:ignore="ProtectedPermissions" />
   ```
2. **Komponen inti:**
   - **`DevOptionsRepository` (single source of truth):**
     - `hasWriteSecureSettingsPermission(): Boolean` (cek `ContextCompat.checkSelfPermission`).
     - `readState(): DevOptionsState`: membaca `DEVELOPMENT_SETTINGS_ENABLED`, `ADB_ENABLED`, dan `ADB_WIFI_ENABLED` (default `0`).
     - `setDeveloperOptionsEnabled(enabled: Boolean, syncDebuggingFlags: Boolean)`: menulis `DEVELOPMENT_SETTINGS_ENABLED`, dan (bila opsi aktif saat mematikan) ikut menulis `ADB_ENABLED = 0` dan `ADB_WIFI_ENABLED = 0`. Menangkap `SecurityException` dan mengembalikan hasil terstruktur (bukan crash).
     - Opsional: menyimpan status terakhir `adb_enabled` sebelum dimatikan jika user ingin fitur *restore* saat dinyalakan kembali (off-by-default demi keamanan).
   - **`DevOptionsTileService` (`TileService`):**
     - `onStartListening()`: baca state & perbarui status tile (`STATE_ACTIVE`, `STATE_INACTIVE`, atau `STATE_UNAVAILABLE` bila izin belum diberikan).
     - `onClick()`: toggle state. Jika `WRITE_SECURE_SETTINGS` belum diberikan, arahkan ke `MainActivity` untuk panduan setup.
     - Opsional: daftarkan `ContentObserver` hanya di antara `onStartListening()` dan `onStopListening()` untuk menyinkronkan state tile bila user mengubah toggle dari Settings app.
   - **`MainActivity` (UI ringan):**
     - Status izin `WRITE_SECURE_SETTINGS` + perintah setup 1x yang mudah disalin:
       ```bash
       adb shell pm grant <package_name> android.permission.WRITE_SECURE_SETTINGS
       ```
     - Indikator real-time untuk 3 flag: `development_settings_enabled`, `adb_enabled`, `adb_wifi_enabled`.
     - Switch konfigurasi: *"Ikut matikan USB & Wireless Debugging saat Developer Options dimatikan"* (direkomendasikan **ON** secara default).
     - Peringatan jelas bahwa opsi low-level (A2DP/LE Audio offload, ANGLE, 16 KB page size, MTE) tidak di-reset otomatis dan tetap butuh Settings UI/reboot bila ingin dikembalikan ke default.

### Risiko & keterbatasan yang harus dikomunikasikan ke user

- **Sesi ADB langsung terputus** bila opsi *"Ikut matikan USB & Wireless Debugging"* aktif.
- **Tidak menyembunyikan modifikasi sistem lain:** Jika sebuah aplikasi keamanan/perbankan juga memeriksa `adb_enabled`, `adb_wifi_enabled`, bootloader unlock, atau properti sistem lain, mematikan `development_settings_enabled` saja mungkin tidak cukup.
- **Konfigurasi low-level tidak ter-reset:** Mengubah `DEVELOPMENT_SETTINGS_ENABLED = 0` secara terprogram tidak me-reset A2DP/LE Audio hardware offload, ANGLE, NFC log, 16 KB page size, atau MTE.
- **Variasi OEM:** Skin OEM tertentu mungkin memerlukan opsi tambahan saat setup `pm grant` atau punya pemeriksaan internal tambahan pada `SettingsProvider` / `AdbService`.

### Checklist verifikasi nyata di perangkat Android 16

Sebelum merilis atau menetapkan perilaku default `nodev`, jalankan pengujian berikut langsung di perangkat Android 16 target:

1. **Verifikasi setup izin 1x:**
   - Jalankan `adb shell pm grant <pkg> android.permission.WRITE_SECURE_SETTINGS`.
   - Cek di perangkat OEM (bila Xiaomi/Oppo/Realme/OnePlus) apakah perlu toggle keamanan tambahan terlebih dahulu.
2. **Baseline perilaku Settings UI:**
   - Pastikan semua opsi A2DP/LE Audio offload, NFC log, ANGLE, dan 16 KB page size berada di nilai default. Matikan Developer Options lewat Settings UI → catat apakah perangkat *tetap* meminta restart (indikasi kustomisasi OEM) atau tidak.
3. **Toggle terprogram via `TileService` (Settings tertutup):**
   - Posisi awal: `development_settings_enabled=1`, `adb_enabled=1`, `adb_wifi_enabled=1`.
   - Matikan lewat tile (mode hanya `development_settings_enabled=0`) → verifikasi lewat `settings get global` apakah `adb_enabled` dan `adb_wifi_enabled` ikut berubah ke `0` atau tetap `1` di perangkat tersebut.
   - Verifikasi **tidak ada dialog restart** dan perangkat tidak reboot.
4. **Toggle terprogram dengan `syncDebuggingFlags=true`:**
   - Pastikan `development_settings_enabled=0`, `adb_enabled=0`, dan `adb_wifi_enabled=0` setelah 1 tap, lalu pastikan tidak ada prompt restart.
5. **Re-enable tanpa Build Number:**
   - Tap tile untuk menyalakan lagi → buka Settings app dan pastikan menu Developer Options langsung muncul kembali dan tidak ada opsi dev yang ikut ter-reset.
6. **Sinkronisasi saat halaman Settings sedang terbuka:**
   - Buka halaman Developer Options di Settings, lalu ubah `development_settings_enabled` ke `0` via `adb shell settings put global development_settings_enabled 0` → verifikasi perilaku `mDeveloperSettingsObserver` (apakah fragment menutup dan menjalankan cleanup controller).
7. **Persistensi izin pasca-off & pasca-reboot:**
   - Matikan Developer Options lewat tile, reboot perangkat, lalu nyalakan Developer Options kembali lewat tile **tanpa** menyambungkan ADB. Pastikan izin `WRITE_SECURE_SETTINGS` masih granted dan toggle berhasil.
8. **Uji kondisi non-default (jika relevan di perangkat):**
   - Cek apakah perangkat mendukung 16 KB page size / MTE / ANGLE dan konfirmasi perilaku peringatan di aplikasi.
9. **Uji kompatibilitas dengan aplikasi sensitif (opsional):**
   - Bila tujuan utama user adalah memakai app yang sensitif terhadap Developer Options/ADB, uji perilaku app tersebut saat (a) hanya `development_settings_enabled=0`, vs (b) ketiganya (`development_settings_enabled`, `adb_enabled`, `adb_wifi_enabled`) bernilai `0`.
10. **Uji Advanced Protection Mode (bila tersedia dan dipakai):**
    - Aktifkan AAPM, lalu uji apakah `TileService` tetap diizinkan mengubah `development_settings_enabled` dan `adb_enabled`, atau apakah OS memblokirnya.

---

## Daftar Sumber Primer

1. **Android Open Source Project (AOSP), `DevelopmentSettingsDashboardFragment.java` (`android16-release`):**  
   https://android.googlesource.com/platform/packages/apps/Settings/+/android16-release/src/com/android/settings/development/DevelopmentSettingsDashboardFragment.java
2. **AOSP, `DevelopmentSettingsDashboardFragment.java` (`main`):**  
   https://android.googlesource.com/platform/packages/apps/Settings/+/refs/heads/main/src/com/android/settings/development/DevelopmentSettingsDashboardFragment.java
3. **AOSP, `DisableDevSettingsDialogFragment.java`:**  
   https://android.googlesource.com/platform/packages/apps/Settings/+/refs/heads/main/src/com/android/settings/development/DisableDevSettingsDialogFragment.java
4. **AOSP, `development_settings.xml`:**  
   https://android.googlesource.com/platform/packages/apps/Settings/+/refs/heads/main/res/xml/development_settings.xml
5. **AOSP, `WirelessDebuggingPreferenceController.java`:**  
   https://android.googlesource.com/platform/packages/apps/Settings/+/refs/heads/main/src/com/android/settings/development/WirelessDebuggingPreferenceController.java
6. **AOSP, `AdbPreferenceController.java`:**  
   https://android.googlesource.com/platform/packages/apps/Settings/+/refs/heads/main/src/com/android/settings/development/AdbPreferenceController.java
7. **AOSP, `DevelopmentSettingsEnabler.java`:**  
   https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/packages/SettingsLib/src/com/android/settingslib/development/DevelopmentSettingsEnabler.java
8. **AOSP, `core/res/AndroidManifest.xml` (`android16-release`, definisi `WRITE_SECURE_SETTINGS`):**  
   https://android.googlesource.com/platform/frameworks/base/+/android16-release/core/res/AndroidManifest.xml
9. **AOSP, `SettingsProvider.java`:**  
   https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/packages/SettingsProvider/src/com/android/providers/settings/SettingsProvider.java
10. **AOSP, `Settings.java`:**  
    https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/core/java/android/provider/Settings.java
11. **AOSP, `AdbDebuggingManager.java`:**  
    https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/core/java/com/android/server/adb/AdbDebuggingManager.java
12. **AOSP, `DevicePolicyManager.java`:**  
    https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/core/java/android/app/admin/DevicePolicyManager.java
13. **AOSP, `DevicePolicyManagerService.java`:**  
    https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/devicepolicy/java/com/android/server/devicepolicy/DevicePolicyManagerService.java
14. **Android Developers, `Settings.Global` API Reference:**  
    https://developer.android.com/reference/android/provider/Settings.Global
15. **Android Developers, `TileService` API Reference:**  
    https://developer.android.com/reference/android/service/quicksettings/TileService
16. **Android Developers, `DevicePolicyManager` API Reference:**  
    https://developer.android.com/reference/android/app/admin/DevicePolicyManager
17. **Android Developers, `UserManager` API Reference (`DISALLOW_DEBUGGING_FEATURES`):**  
    https://developer.android.com/reference/android/os/UserManager
18. **Android Developers, `AdvancedProtectionManager` API Reference:**  
    https://developer.android.com/reference/android/security/advancedprotection/AdvancedProtectionManager
19. **Android Developers, 16 KB page sizes:**  
    https://developer.android.com/guide/practices/page-sizes
20. **Android Developers, Arm Memory Tagging Extension (MTE):**  
    https://developer.android.com/ndk/guides/arm-mte
21. **Shizuku Official Documentation, Setup Guide (Wireless Debugging):**  
    https://shizuku.rikka.app/guide/setup/
