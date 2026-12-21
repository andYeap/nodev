package io.github.andyeap.nodev.ui.setup

import androidx.annotation.StringRes
import io.github.andyeap.nodev.R

/** Perintah **Setup Grant** satu kali dari komputer. */
const val GRANT_COMMAND =
    "adb shell pm grant io.github.andyeap.nodev android.permission.WRITE_SECURE_SETTINGS"

/** Tips setup khusus OEM (catatan lapangan, bukan AOSP), dipilih otomatis dari `Build.MANUFACTURER`. */
enum class OemTip(@StringRes val title: Int, @StringRes val message: Int) {
    ColorOs(R.string.tip_coloros_title, R.string.tip_coloros_message),
    Xiaomi(R.string.tip_xiaomi_title, R.string.tip_xiaomi_message),
    Generic(R.string.tip_generic_title, R.string.tip_generic_message),
    ;

    companion object {
        fun forManufacturer(manufacturer: String): OemTip = when (manufacturer.trim().lowercase()) {
            "realme", "oppo", "oneplus" -> ColorOs
            "xiaomi", "redmi", "poco" -> Xiaomi
            else -> Generic
        }
    }
}
