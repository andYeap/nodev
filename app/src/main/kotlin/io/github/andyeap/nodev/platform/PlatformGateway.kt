package io.github.andyeap.nodev.platform

/** Kanal **Developer State** yang tersimpan di `Settings.Global`. */
enum class GlobalSetting(val key: String) {
    DevelopmentSettings("development_settings_enabled"),
    UsbDebugging("adb_enabled"),
    WirelessDebugging("adb_wifi_enabled"),
}

enum class WriteResult {
    /** Perintah tulis diterima OS. Pembacaan ulang tetap wajib untuk memastikan nilainya. */
    Written,

    /** **Setup Grant** (`WRITE_SECURE_SETTINGS`) belum diberikan. */
    NotGranted,
}

/** Kebijakan pengguna: **Debugging Sync** (default ON) dan **ADB Restore** (default OFF). */
data class NodevPolicy(
    val debuggingSync: Boolean = true,
    val adbRestore: Boolean = false,
)

/** Status USB Debugging yang diingat untuk **ADB Restore**. */
data class AdbSnapshot(val usbDebugging: Boolean)

/** Error yang tetap tampil sampai teratasi atau ditutup pengguna. */
enum class PersistentError(val partial: Boolean) {
    /** Pembacaan ulang menunjukkan nilai tidak berubah setelah penulisan. */
    ReadAfterWrite(partial = false),

    /** Advanced Protection Mode memblokir perubahan. */
    Aapm(partial = false),

    /** Developer Options sudah berubah, tetapi USB atau Wireless Debugging tidak mengikuti. */
    ChannelsReadAfterWrite(partial = true),

    /** Seperti [ChannelsReadAfterWrite], dengan Advanced Protection Mode aktif. */
    ChannelsAapm(partial = true),
}

/** Batas antara logika inti nodev dan Android OS. */
interface PlatformGateway {
    fun read(setting: GlobalSetting): Boolean

    fun write(setting: GlobalSetting, enabled: Boolean): WriteResult

    /** Apakah **Setup Grant** (`WRITE_SECURE_SETTINGS`) sudah aktif. */
    fun hasSetupGrant(): Boolean

    /** Deteksi Advanced Protection Mode (`AdvancedProtectionManager`, API 36+). */
    fun isAdvancedProtectionActive(): Boolean

    fun manufacturer(): String

    fun loadPolicy(): NodevPolicy

    fun savePolicy(policy: NodevPolicy)

    fun loadAdbSnapshot(): AdbSnapshot?

    fun saveAdbSnapshot(snapshot: AdbSnapshot)

    fun clearAdbSnapshot()

    fun loadPersistentError(): PersistentError?

    fun savePersistentError(error: PersistentError)

    fun clearPersistentError()

    /** Meminta Home Screen Widget dan Quick Settings Tile memperbarui tampilannya. */
    fun requestSurfaceRefresh()
}
