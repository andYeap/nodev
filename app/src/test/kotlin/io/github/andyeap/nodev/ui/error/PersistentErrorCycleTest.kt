package io.github.andyeap.nodev.ui.error

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Siklus **Persistent Error**: muncul, bertahan, Coba lagi, Tutup, dan pemicu luar. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class PersistentErrorCycleTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var holder: HomeStateHolder

    private fun launch(gateway: FakePlatformGateway) {
        holder = HomeStateHolder(gateway) {}
        rule.setContent { NodevTheme { NodevApp(holder, onCopyCommand = {}) } }
    }

    private val readAfterWriteText = "Android did not apply the change. The setting kept its old value."

    @Test
    fun `Coba lagi yang masih gagal mempertahankan banner`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)
        launch(gateway)
        rule.onNodeWithContentDescription("Developer Options").performClick()
        rule.onNodeWithText(readAfterWriteText).assertIsDisplayed()

        rule.onNodeWithText("Try again").performClick()

        rule.onNodeWithText(readAfterWriteText).assertIsDisplayed()
        assertTrue(gateway.loadPersistentError() == PersistentError.ReadAfterWrite)
    }

    @Test
    fun `Coba lagi yang berhasil menghapus banner dan error tersimpan`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)
        launch(gateway)
        rule.onNodeWithContentDescription("Developer Options").performClick()

        gateway.silentlyBlocksWrites = false
        rule.onNodeWithText("Try again").performClick()

        rule.onNodeWithText(readAfterWriteText).assertDoesNotExist()
        assertNull(gateway.loadPersistentError())
        assertTrue(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `Tutup menghapus error dan tidak muncul lagi saat layar dibuka ulang`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)
        launch(gateway)
        rule.onNodeWithContentDescription("Developer Options").performClick()

        rule.onNodeWithText("Dismiss").performClick()
        rule.onNodeWithText(readAfterWriteText).assertDoesNotExist()

        holder = HomeStateHolder(gateway) {}
        assertNull(holder.ui.error)
    }

    @Test
    fun `error dari pemicu luar langsung terlihat saat Home kembali aktif`() {
        val gateway = FakePlatformGateway()
        launch(gateway)
        rule.onNodeWithText(readAfterWriteText).assertDoesNotExist()

        gateway.savePersistentError(PersistentError.Aapm)
        rule.runOnIdle { holder.refresh() }

        rule.onNodeWithText("Advanced Protection Mode blocked this change.", substring = true).assertIsDisplayed()
    }

    @Test
    fun `AAPM aktif menampilkan pesan penyebab AAPM`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true, advancedProtectionActive = true)
        launch(gateway)

        rule.onNodeWithContentDescription("Developer Options").performClick()

        rule.onNodeWithText("Advanced Protection Mode blocked this change.", substring = true).assertIsDisplayed()
    }
}
