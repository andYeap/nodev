package io.github.andyeap.nodev.widget

import android.widget.TextView
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.view.View
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.core.NodevController
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class WidgetSyncTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val manager: AppWidgetManager = AppWidgetManager.getInstance(app)

    private var circleId = 0
    private var capsuleId = 0
    private var dialId = 0

    @Before
    fun setUp() {
        shadowOf(app).grantPermissions("android.permission.WRITE_SECURE_SETTINGS")
        val shadow = shadowOf(manager)
        circleId = shadow.createWidget(CircleWidgetProvider::class.java, R.layout.widget_circle)
        capsuleId = shadow.createWidget(CapsuleWidgetProvider::class.java, R.layout.widget_capsule)
        dialId = shadow.createWidget(DialWidgetProvider::class.java, R.layout.widget_dial)
    }

    private fun isOnVisible(id: Int): Boolean =
        shadowOf(manager).getViewFor(id).findViewById<View>(R.id.on_group).visibility == View.VISIBLE

    private fun isOffVisible(id: Int): Boolean =
        shadowOf(manager).getViewFor(id).findViewById<View>(R.id.off_group).visibility == View.VISIBLE

    private fun allOn() = listOf(circleId, capsuleId, dialId).all(::isOnVisible)

    @Test
    fun `refresh permukaan memperbarui ketiga widget sesuai Developer State`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.requestSurfaceRefresh()
        assertEquals(true, listOf(circleId, capsuleId, dialId).all(::isOffVisible))

        gateway.write(GlobalSetting.DevelopmentSettings, true)
        gateway.requestSurfaceRefresh()

        assertEquals(true, allOn())
    }

    @Test
    fun `state ON menampilkan teks status ON di ketiga widget`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.write(GlobalSetting.DevelopmentSettings, true)
        gateway.requestSurfaceRefresh()

        listOf(circleId, capsuleId, dialId).forEach { id ->
            val text = shadowOf(manager).getViewFor(id).findViewById<TextView>(R.id.on_status).text.toString()
            assertEquals("widget $id", "ON", text)
        }
    }

    @Test
    fun `toggle internal lewat controller menyinkronkan widget`() {
        NodevController(AndroidPlatformGateway(app)).toggle()

        assertEquals(true, allOn())
    }

    @Test
    fun `BOOT_COMPLETED memperbarui widget`() {
        AndroidPlatformGateway(app).write(GlobalSetting.DevelopmentSettings, true)

        CircleWidgetProvider().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))

        assertEquals(true, isOnVisible(circleId))
    }

    @Test
    fun `tanpa Setup Grant widget menampilkan SETUP`() {
        shadowOf(app).denyPermissions("android.permission.WRITE_SECURE_SETTINGS")

        AndroidPlatformGateway(app).requestSurfaceRefresh()

        val view = shadowOf(manager).getViewFor(dialId)
        assertEquals("SETUP", view.findViewById<TextView>(R.id.off_status).text.toString())
    }

    @Test
    fun `ketukan widget lewat broadcast membaca state aktual dan membaliknya`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.write(GlobalSetting.DevelopmentSettings, true)

        CircleWidgetProvider().onReceive(app, Intent(NodevWidgetProvider.ACTION_TOGGLE))

        assertEquals(false, gateway.read(GlobalSetting.DevelopmentSettings))
    }
}
