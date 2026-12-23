package com.cemkude2.wowrir.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.di.ServiceLocator
import com.cemkude2.wowrir.core.theme.DuskDeep
import com.cemkude2.wowrir.core.theme.DuskMid
import com.cemkude2.wowrir.core.theme.DuskWarm
import com.cemkude2.wowrir.core.theme.InkFaint
import com.cemkude2.wowrir.core.theme.Parchment
import com.cemkude2.wowrir.core.theme.Sage
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.theme.Wheat
import kotlin.random.Random

private data class Mote(val x: Float, val y: Float, val radius: Float, val alpha: Float, val drift: Float)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val state by splashViewModel.state.collectAsStateWithLifecycle()
    var handed by remember { mutableStateOf(false) }

    LaunchedEffect(state.finished) {
        if (state.finished && !handed) {
            handed = true
            onFinished()
        }
    }

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val reveal by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "splashReveal"
    )

    val loop = rememberInfiniteTransition(label = "splashLoop")
    val drift by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val breathe by loop.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val ring by loop.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring"
    )

    val motes = remember {
        val random = Random(7)
        List(34) {
            Mote(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 1.5f + random.nextFloat() * 2.5f,
                alpha = 0.10f + random.nextFloat() * 0.16f,
                drift = 0.4f + random.nextFloat() * 0.8f
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(DuskDeep)) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DuskDeep.copy(alpha = 0.95f),
                            DuskMid.copy(alpha = 0.93f),
                            DuskWarm.copy(alpha = 0.90f)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Terracotta.copy(alpha = 0.14f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.18f, size.height * 0.18f)
            )
            drawCircle(
                color = Sage.copy(alpha = 0.10f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.84f, size.height * 0.84f)
            )
            motes.forEach { mote ->
                val travelled = (mote.y - drift * mote.drift + 1f) % 1f
                drawCircle(
                    color = Wheat.copy(alpha = mote.alpha),
                    radius = mote.radius * density,
                    center = Offset(mote.x * size.width, travelled * size.height)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .graphicsLayer {
                            rotationZ = ring
                            scaleX = breathe
                            scaleY = breathe
                            alpha = reveal
                        }
                        .shadow(18.dp, CircleShape)
                        .clip(CircleShape)
                        .background(DuskMid.copy(alpha = 0.92f))
                        .border(3.dp, Wheat.copy(alpha = 0.55f), CircleShape)
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            scaleX = 0.78f + 0.22f * reveal
                            scaleY = 0.78f + 0.22f * reveal
                            alpha = reveal
                        }
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall,
                color = Parchment,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(reveal)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelLarge,
                color = Wheat.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(reveal)
            )
            Spacer(modifier = Modifier.height(44.dp))
            LinearProgressIndicator(
                color = Terracotta,
                trackColor = Parchment.copy(alpha = 0.14f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                modifier = Modifier
                    .width(184.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                color = InkFaint,
                textAlign = TextAlign.Center
            )
        }
        Text(
            text = stringResource(R.string.splash_disclaimer),
            style = MaterialTheme.typography.labelSmall,
            color = InkFaint.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )
    }
}
