package io.github.andyeap.nodev

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.widget.NodevWidgetProvider
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme

class MainActivity : ComponentActivity() {

    private lateinit var holder: HomeStateHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        holder = HomeStateHolder(AndroidPlatformGateway(this)) {
            window.decorView.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }
        lifecycle.addObserver(
            LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) {
                    holder.refresh()
                    NodevWidgetProvider.updateAll(this)
                } },
        )
        setContent {
            NodevTheme {
                NodevApp(holder, onCopyCommand = ::copyToClipboard, onOpenDeveloperOptions = ::openDeveloperOptions)
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("nodev", text))
    }

    private fun openDeveloperOptions() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
    }
}
