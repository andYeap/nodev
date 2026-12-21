package io.github.andyeap.nodev.ui.setup

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

class SetupFeedbackHolderTest {

    @Test
    fun `Cek izin tanpa izin menandai izin belum terdeteksi`() {
        val holder = HomeStateHolder(FakePlatformGateway(setupGranted = false)) {}

        holder.onCheckPermission()

        assertEquals(DialState.Setup, holder.ui.dial)
        assertTrue(holder.ui.setupCheckMissing)
    }

    @Test
    fun `refresh biasa tidak menandai izin hilang`() {
        val holder = HomeStateHolder(FakePlatformGateway(setupGranted = false)) {}
        holder.onCheckPermission()

        holder.refresh()

        assertFalse(holder.ui.setupCheckMissing)
    }

    @Test
    fun `Cek izin setelah izin diberikan keluar dari Setup tanpa penanda`() {
        val gateway = FakePlatformGateway(setupGranted = false)
        val holder = HomeStateHolder(gateway) {}
        gateway.setupGranted = true

        holder.onCheckPermission()

        assertEquals(DialState.Off, holder.ui.dial)
        assertFalse(holder.ui.setupCheckMissing)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class SetupFeedbackScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val missing = "Permission not detected yet. Run the command above, then check again."

    private fun app(gateway: FakePlatformGateway = FakePlatformGateway(setupGranted = false)) {
        val holder = HomeStateHolder(gateway) {}
        rule.setContent { NodevTheme { NodevApp(holder, onCopyCommand = {}) } }
    }

    @Test
    fun `awalnya tidak ada pesan status`() {
        app()

        rule.onNodeWithText(missing).assertDoesNotExist()
        rule.onNodeWithText("Command copied.").assertDoesNotExist()
    }

    @Test
    fun `Cek izin tanpa izin menjelaskan apa yang harus dilakukan`() {
        app()

        rule.onNodeWithText("Check permission").performClick()

        rule.onNodeWithText(missing).assertIsDisplayed()
    }

    @Test
    fun `dial Setup menyebut aksinya dan menjalankan pengecekan yang sama`() {
        app()

        rule.onNodeWithContentDescription("Check permission").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Setup required"),
        ).performClick()

        rule.onNodeWithText(missing).assertIsDisplayed()
    }

    @Test
    fun `Salin perintah menampilkan konfirmasi`() {
        app()

        rule.onNodeWithText("Copy command").performClick()

        rule.onNodeWithText("Command copied.").assertIsDisplayed()
    }

    @Test
    fun `judul Setup tidak mengulang label dial`() {
        app()

        rule.onNodeWithText("SETUP").assertIsDisplayed()
        rule.onNodeWithText("One-time setup").assertIsDisplayed()
    }
}


