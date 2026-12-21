package io.github.andyeap.nodev.platform

/** Kanal **Developer State** yang tersimpan di `Settings.Global`. */
enum class GlobalSetting(val key: String) {
    DevelopmentSettings("development_settings_enabled"),
    UsbDebugging("adb_enabled"),
    WirelessDebugging("adb_wifi_enabled"),
}

/** Kanal debugging yang bisa diubah sendiri dari Home. */
enum class DebugChannel(val setting: GlobalSetting) {
    Usb(GlobalSetting.UsbDebugging),
    Wireless(GlobalSetting.WirelessDebugging),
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

/** Batas kedaluwarsa data **WirelessPeer** bila tidak ada heartbeat baru (90 detik). */
const val WIRELESS_PEER_TTL_MILLIS = 90_000L

/** Status listener notifikasi sistem Wireless Debugging. */
enum class WirelessNotificationState {
    /** Izin belum aktif, listener belum terhubung, baru terputus, atau gagal membaca notifikasi aktif. */
    Unknown,

    /** Listener terhubung dan tidak menemukan notifikasi sistem Wireless Debugging yang terhubung. */
    Inactive,

    /** Listener terhubung dan menemukan notifikasi sistem Wireless Debugging yang terhubung. */
    Active,
}

/** Data PC yang terakhir terhubung ke Wireless Debugging beserta timestamp deteksinya. */
data class WirelessPeer(
    val host: String,
    val lastSeenMillis: Long,
)

/**
 * Error yang tetap tampil sampai teratasi atau ditutup pengguna.
 * [partial]: Developer Options sudah berubah, kanal belum. [channel]: kegagalan satu kanal yang diketuk sendiri.
 */
enum class PersistentError(val partial: Boolean, val channel: DebugChannel? = null) {
    /** Pembacaan ulang menunjukkan nilai tidak berubah setelah penulisan. */
    ReadAfterWrite(partial = false),

    /** Advanced Protection Mode memblokir perubahan. */
    Aapm(partial = false),

    /** Developer Options sudah berubah, tetapi USB atau Wireless Debugging tidak mengikuti. */
    ChannelsReadAfterWrite(partial = true),

    /** Seperti [ChannelsReadAfterWrite], dengan Advanced Protection Mode aktif. */
    ChannelsAapm(partial = true),

    /** USB Debugging tidak berubah setelah diketuk sendiri. */
    UsbReadAfterWrite(partial = false, channel = DebugChannel.Usb),

    /** Seperti [UsbReadAfterWrite], dengan Advanced Protection Mode aktif. */
    UsbAapm(partial = false, channel = DebugChannel.Usb),

    /** Wireless Debugging tidak berubah setelah diketuk sendiri. */
    WirelessReadAfterWrite(partial = false, channel = DebugChannel.Wireless),

    /** Seperti [WirelessReadAfterWrite], dengan Advanced Protection Mode aktif. */
    WirelessAapm(partial = false, channel = DebugChannel.Wireless),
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

    fun loadWirelessPeer(): WirelessPeer?

    fun saveWirelessPeer(peer: WirelessPeer)

    fun clearWirelessPeer()

    /** Apakah izin opsional **Akses Notifikasi** sedang aktif untuk layanan listener nodev. */
    fun hasNotificationAccess(): Boolean

    /** Status terkini listener notifikasi sistem Wireless Debugging. */
    fun wirelessNotificationState(): WirelessNotificationState

    /** Waktu saat ini dalam milidetik untuk evaluasi TTL **WirelessPeer**. */
    fun nowMillis(): Long

    /**
     * Mendaftarkan [listener] yang dipanggil saat **WirelessPeer** disimpan/dihapus
     * atau status notifikasi sistem Wireless Debugging berubah.
     * Mengembalikan fungsi untuk melepas pendaftaran.
     */
    fun observeWirelessPeerChanges(listener: () -> Unit): () -> Unit

    /** Meminta Home Screen Widget dan Quick Settings Tile memperbarui tampilannya. */
    fun requestSurfaceRefresh()
}
