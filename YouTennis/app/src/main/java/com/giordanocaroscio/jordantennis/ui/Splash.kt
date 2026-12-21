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
import com.giordanocaroscio.jordantennis.ui.theme.Court
import com.giordanocaroscio.jordantennis.ui.theme.CourtBackground
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.theme.TextMain
import kotlinx.coroutines.delay

/** Logo e nome dell'app affiancati. */
@Composable
fun Wordmark(height: Dp, fontSize: TextUnit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.ic_y_logo), contentDescription = null, modifier = Modifier.size(height))
        Spacer(Modifier.width(height * 0.28f))
        Text("YouTennis", color = TextMain, fontSize = fontSize, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
    }
}

/** Schermata iniziale: solo sfondo con il campo e il logo, che appare in dissolvenza. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.92f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(700)) }
    LaunchedEffect(Unit) { scale.animateTo(1f, tween(900)) }
    LaunchedEffect(Unit) { delay(1700); onDone() }

    Box(Modifier.fillMaxSize()) {
        CourtBackground(Court.CLAY, Modifier.fillMaxSize())
        Column(
            Modifier.align(Alignment.Center).alpha(alpha.value).graphicsLayer { scaleX = scale.value; scaleY = scale.value },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_y_logo), contentDescription = null, modifier = Modifier.size(120.dp))
            Spacer(Modifier.height(22.dp))
            Text("YouTennis", color = TextMain, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
        }
    }
}
