package io.github.kozakusek.stoneit.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.today.TodayScreen
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private var today by mutableStateOf(LocalDate.now())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StoneitTheme {
                // The button leads nowhere until the New habit screen exists.
                TodayScreen(today = today, onNewHabit = {})
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The app may have been left open since another day.
        today = LocalDate.now()
    }
}
