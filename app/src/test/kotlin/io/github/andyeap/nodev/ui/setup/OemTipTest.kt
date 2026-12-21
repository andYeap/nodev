package io.github.andyeap.nodev.ui.setup

import org.junit.Assert.assertEquals
import org.junit.Test

class OemTipTest {

    @Test
    fun `Realme Oppo dan OnePlus memakai tips permission monitoring`() {
        listOf("realme", "OPPO", "OnePlus").forEach {
            assertEquals(it, OemTip.ColorOs, OemTip.forManufacturer(it))
        }
    }

    @Test
    fun `Xiaomi Redmi dan POCO memakai tips USB debugging security settings`() {
        listOf("Xiaomi", "Redmi", "POCO", "xiaomi").forEach {
            assertEquals(it, OemTip.Xiaomi, OemTip.forManufacturer(it))
        }
    }

    @Test
    fun `OEM lain memakai panduan ADB umum`() {
        listOf("samsung", "Google", "").forEach {
            assertEquals(it, OemTip.Generic, OemTip.forManufacturer(it))
        }
    }

    @Test
    fun `perintah grant tepat sesuai package dan izin`() {
        assertEquals(
            "adb shell pm grant io.github.andyeap.nodev android.permission.WRITE_SECURE_SETTINGS",
            GRANT_COMMAND,
        )
    }
}
