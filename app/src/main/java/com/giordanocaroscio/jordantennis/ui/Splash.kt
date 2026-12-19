package com.giordanocaroscio.jordantennis.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giordanocaroscio.jordantennis.R
import com.giordanocaroscio.jordantennis.ui.theme.Bg
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.theme.TextMain
import kotlinx.coroutines.delay

/** Logo e nome dell'app affiancati. */
@Composable
fun Wordmark(height: Dp, fontSize: TextUnit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.ic_y_logo), contentDescription = null, modifier = Modifier.size(height))
        Spacer(Modifier.width(height * 0.28f))
        Text("YouTennis", color = TextMain, fontSize = fontSize, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp)
    }
}

/** Schermata iniziale sobria: fondo terra scuro, logo che appare in dissolvenza. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    val lift = remember { Animatable(12f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(700)) }
    LaunchedEffect(Unit) { lift.animateTo(0f, tween(700)) }
    LaunchedEffect(Unit) { delay(1800); onDone() }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(
            Modifier.align(Alignment.Center).alpha(alpha.value).graphicsLayer { translationY = lift.value * density },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_y_logo), contentDescription = null, modifier = Modifier.size(104.dp))
            Spacer(Modifier.height(22.dp))
            Text("YouTennis", color = TextMain, fontSize = 32.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text("CLASSIFICHE  ·  RISULTATI  ·  AGENDA", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        }
        Text(
            AUTHOR, color = Muted, fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp).alpha(alpha.value),
        )
    }
}
