package io.github.kozakusek.stoneit.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.kozakusek.stoneit.StoneitApp
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.today.TodayRoot
import io.github.kozakusek.stoneit.ui.today.TodayViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<TodayViewModel> {
        viewModelFactory {
            initializer {
                with(application as StoneitApp) { TodayViewModel(database, store, clock, dayEnd, weekStart) }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as StoneitApp
        app.housekeeping.start()
        lifecycleScope.launch {
            // On opening and at the start of every minute, so the day changes even if the app is left open.
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    viewModel.refreshToday()
                    delay(MINUTE - app.clock().millis() % MINUTE)
                }
            }
        }
        setContent {
            StoneitTheme { TodayRoot(viewModel) }
        }
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
