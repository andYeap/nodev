# Gunakan WRITE_SECURE_SETTINGS untuk Soft Toggle

Untuk melakukan **Soft Toggle** Developer Options di Android 16 tanpa memicu dialog restart Settings UI, `nodev` menulis langsung ke `Settings.Global` menggunakan izin `android.permission.WRITE_SECURE_SETTINGS` yang diberikan sekali melalui **Setup Grant** (`adb shell pm grant`). Izin bertipe `development` ini bertahan lintas reboot dan tetap berlaku meski Developer Options sedang dimatikan, sehingga toggle dua arah (OFF maupun ON) dapat bekerja secara lokal tanpa daemon latar belakang.

## Considered Options

- **Shizuku (Wireless Debugging)**: Ditolak untuk operasi runtime karena daemon Shizuku bergantung pada Wireless Debugging; saat **Debugging Sync** mematikan Developer Options dan Wireless Debugging, Shizuku ikut berhenti dan tidak bisa dipakai untuk menyalakannya kembali. (Masih relevan dipertimbangkan di masa depan hanya sebagai helper opsional untuk **Setup Grant** satu kali tanpa PC.)
- **Device Owner (`DevicePolicyManager`)**: Ditolak karena `setGlobalSetting(DEVELOPMENT_SETTINGS_ENABLED)` sudah no-op sejak Android 6.0 (API 23), sementara penunjukan Device Owner mensyaratkan perangkat tanpa akun/profil lain sehingga tidak praktis untuk penggunaan harian.
- **`AccessibilityService`**: Ditolak karena mengotomatisasi UI `DevelopmentSettingsDashboardFragment` tetap memicu dialog restart AOSP/OEM dan rapuh terhadap perubahan tampilan antar ROM.

## Consequences

- Pengguna wajib menjalankan **Setup Grant** satu kali melalui ADB via PC (dengan langkah tambahan pada sebagian OEM, seperti *Disable permission monitoring* di Realme UI/ColorOS atau *USB debugging (Security settings)* di Xiaomi HyperOS/MIUI).
- Menulis langsung ke `Settings.Global` melewati logika cleanup `onDeveloperOptionsDisabled()` milik Settings UI, sehingga `nodev` wajib menangani **Debugging Sync** secara eksplisit serta mengomunikasikan bahwa opsi low-level (seperti 16 KB page size, MTE, ANGLE, atau Bluetooth offload) tetap memerlukan Settings bawaan + reboot untuk di-reset penuh.
