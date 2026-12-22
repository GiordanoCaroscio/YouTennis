package com.giordanocaroscio.jordantennis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.giordanocaroscio.jordantennis.data.Reminders
import com.giordanocaroscio.jordantennis.ui.theme.ThemeState
import com.giordanocaroscio.jordantennis.ui.SplashScreen
import com.giordanocaroscio.jordantennis.ui.TennisApp
import com.giordanocaroscio.jordantennis.ui.TennisViewModel
import com.giordanocaroscio.jordantennis.ui.theme.TennisTheme

class MainActivity : ComponentActivity() {
    private val vm: TennisViewModel by viewModels { TennisViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Barre di sistema trasparenti con icone chiare sopra gli sfondi del campo
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        Reminders.createChannel(this)
        ThemeState.load(this)
        setContent {
            TennisTheme {
                // Schermata iniziale solo all'apertura, non quando ruoti o torni nell'app
                var splash by rememberSaveable { mutableStateOf(savedInstanceState == null) }
                Crossfade(targetState = splash, animationSpec = tween(500), label = "splash") { show ->
                    if (show) SplashScreen { splash = false } else TennisApp(vm)
                }
            }
        }
    }
}
