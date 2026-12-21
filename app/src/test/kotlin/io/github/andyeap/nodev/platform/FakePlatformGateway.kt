package io.github.andyeap.nodev.platform

/** Implementasi in-memory [PlatformGateway] untuk menguji perilaku tanpa perangkat. */
class FakePlatformGateway(
    var setupGranted: Boolean = true,
    silentlyBlocksWrites: Boolean = false,
    private val advancedProtectionActive: Boolean = false,
    private val manufacturer: String = "Google",
) : PlatformGateway {

    /** Kanal yang penulisannya diabaikan diam-diam (Write tetap melapor `Written`). */
    var blockedSettings: Set<GlobalSetting> =
        if (silentlyBlocksWrites) GlobalSetting.entries.toSet() else emptySet()

    /** Semua kanal diblokir. */
    var silentlyBlocksWrites: Boolean
        get() = blockedSettings.containsAll(GlobalSetting.entries)
        set(value) {
            blockedSettings = if (value) GlobalSetting.entries.toSet() else emptySet()
        }

    private val values = mutableMapOf<GlobalSetting, Boolean>()
    private var policy = NodevPolicy()
    private var snapshot: AdbSnapshot? = null
    private var persistentError: PersistentError? = null
    private var wirelessPeer: WirelessPeer? = null
    private val wirelessPeerListeners = mutableListOf<() -> Unit>()

    var currentTimeMillis: Long = 0L

    var notificationAccess: Boolean = false

    var wirelessNotificationState: WirelessNotificationState = WirelessNotificationState.Unknown

    var surfaceRefreshCount = 0
        private set

    override fun read(setting: GlobalSetting): Boolean = values[setting] ?: false

    override fun write(setting: GlobalSetting, enabled: Boolean): WriteResult {
        if (!setupGranted) return WriteResult.NotGranted
        if (setting !in blockedSettings) values[setting] = enabled
        return WriteResult.Written
    }

    override fun hasSetupGrant(): Boolean = setupGranted

    override fun isAdvancedProtectionActive(): Boolean = advancedProtectionActive

    override fun manufacturer(): String = manufacturer

    override fun loadPolicy(): NodevPolicy = policy

    override fun savePolicy(policy: NodevPolicy) {
        this.policy = policy
    }

    override fun loadAdbSnapshot(): AdbSnapshot? = snapshot

    override fun saveAdbSnapshot(snapshot: AdbSnapshot) {
        this.snapshot = snapshot
    }

    override fun clearAdbSnapshot() {
        snapshot = null
    }

    override fun loadPersistentError(): PersistentError? = persistentError

    override fun savePersistentError(error: PersistentError) {
        persistentError = error
    }

    override fun clearPersistentError() {
        persistentError = null
    }

    override fun loadWirelessPeer(): WirelessPeer? = wirelessPeer

    override fun saveWirelessPeer(peer: WirelessPeer) {
        wirelessPeer = peer
        wirelessPeerListeners.toList().forEach { it() }
    }

    override fun clearWirelessPeer() {
        val hadPeer = wirelessPeer != null
        wirelessPeer = null
        if (hadPeer) wirelessPeerListeners.toList().forEach { it() }
    }

    override fun hasNotificationAccess(): Boolean = notificationAccess

    override fun wirelessNotificationState(): WirelessNotificationState =
        if (!notificationAccess) WirelessNotificationState.Unknown else wirelessNotificationState

    override fun nowMillis(): Long = currentTimeMillis

    override fun observeWirelessPeerChanges(listener: () -> Unit): () -> Unit {
        wirelessPeerListeners += listener
        return { wirelessPeerListeners -= listener }
    }

    override fun requestSurfaceRefresh() {
        surfaceRefreshCount++
    }
}
