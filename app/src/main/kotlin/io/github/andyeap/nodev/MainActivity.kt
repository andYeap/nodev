package io.github.andyeap.nodev

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.ui.home.HomeScreen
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
            LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) holder.refresh() },
        )
        setContent {
            NodevTheme {
                HomeScreen(
                    ui = holder.ui,
                    onToggle = holder::onDialClick,
                    onDismissError = holder::onDismissError,
                    onOpenSettings = {},
                )
            }
        }
    }
}
