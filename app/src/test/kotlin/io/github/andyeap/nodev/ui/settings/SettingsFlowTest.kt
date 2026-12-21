package io.github.andyeap.nodev.ui.settings

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.NodevPolicy
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class SettingsFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var openedDeveloperOptions = 0
    private var openedNotificationAccess = 0

    private fun app(gateway: FakePlatformGateway, fontScale: Float = 1f) {
        val holder = HomeStateHolder(gateway) {}
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                NodevTheme {
                    NodevApp(
                        holder,
                        onCopyCommand = {},
                        onOpenDeveloperOptions = { openedDeveloperOptions++ },
                        onOpenNotificationAccess = { openedNotificationAccess++ },
                    )
                }
            }
        }
    }

    @Test
    fun `tombol gear di Home membuka Pengaturan dan Kembali menutupnya`() {
        app(FakePlatformGateway())

        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Debugging Sync").assertIsDisplayed()

        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithText("NODEV").assertIsDisplayed()
    }

    @Test
    fun `Pengaturan menampilkan kebijakan aktual dan menyimpan perubahannya`() {
        val gateway = FakePlatformGateway()
        app(gateway)
        rule.onNodeWithContentDescription("Settings").performClick()

        rule.onNodeWithText("Debugging Sync").performClick()
        rule.onNodeWithText("ADB Restore").performClick()

        assertEquals(NodevPolicy(debuggingSync = false, adbRestore = true), gateway.loadPolicy())
    }

    @Test
    fun `Pengaturan menampilkan status Setup Grant dan kartu Full Reset`() {
        app(FakePlatformGateway())
        rule.onNodeWithContentDescription("Settings").performClick()

        rule.onNodeWithText("Setup Grant", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Granted", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Full Reset", substring = true).assertExists()
        rule.onNodeWithText("Open Developer Options").performScrollTo().performClick()

        assertEquals(1, openedDeveloperOptions)
    }

    @Test
    fun `Pengaturan menampilkan kartu opsional Akses Notifikasi nonaktif beserta catatan privasi dan tombol pintas`() {
        app(FakePlatformGateway(setupGranted = true).apply { notificationAccess = false })
        rule.onNodeWithContentDescription(context.getString(R.string.cd_settings)).performClick()

        rule.onNodeWithText(context.getString(R.string.notification_access_title)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.notification_access_disabled)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.notification_access_body)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.action_open_notification_access)).performScrollTo().performClick()

        assertEquals(1, openedNotificationAccess)
    }

    @Test
    fun `Pengaturan menampilkan status Akses Notifikasi aktif setelah izin diberikan`() {
        val gateway = FakePlatformGateway(setupGranted = true).apply { notificationAccess = true }
        app(gateway)
        rule.onNodeWithContentDescription(context.getString(R.string.cd_settings)).performClick()

        rule.onNodeWithText(context.getString(R.string.notification_access_title)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.notification_access_enabled)).performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "in-w360dp-h800dp")
    fun `kartu Akses Notifikasi berbahasa Indonesia tampil lengkap pada font 200 persen`() {
        app(FakePlatformGateway(setupGranted = true).apply { notificationAccess = true }, fontScale = 2f)
        rule.onNodeWithContentDescription(context.getString(R.string.cd_settings)).performClick()

        rule.onNodeWithText(context.getString(R.string.notification_access_title)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.notification_access_enabled)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.action_open_notification_access)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `alur Setup Grant tidak pernah meminta Akses Notifikasi`() {
        app(FakePlatformGateway(setupGranted = false).apply { notificationAccess = false })

        val matches = rule.onAllNodesWithText(context.getString(R.string.notification_access_title), substring = true)
            .fetchSemanticsNodes()
        assertEquals(0, matches.size)
    }
}
