package com.example.clinicreminders

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.clinicreminders.ui.navigation.ClinicNavGraph
import com.example.clinicreminders.ui.theme.ClinicRemindersTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as ClinicRemindersApplication

        setContent {
            ClinicRemindersTheme {
                AppRoot(container = app.container)
            }
        }
    }
}

@Composable
private fun AppRoot(container: AppContainer) {
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        container.initialize()
        initialized = true
    }

    if (!initialized) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val token by container.sessionManager.token.collectAsStateWithLifecycle()
    ClinicNavGraph(
        container = container,
        isLoggedIn = !token.isNullOrBlank(),
    )
}
