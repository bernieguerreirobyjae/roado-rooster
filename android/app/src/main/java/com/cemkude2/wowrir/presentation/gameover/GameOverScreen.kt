package com.cemkude2.wowrir.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.ClaySurface
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.Parchment
import com.cemkude2.wowrir.core.theme.ParchmentAlt
import com.cemkude2.wowrir.core.theme.Sage
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.theme.Wheat
import com.cemkude2.wowrir.core.ui.PrimaryButton
import com.cemkude2.wowrir.core.ui.SecondaryButton
import com.cemkude2.wowrir.core.ui.StatCard
import com.cemkude2.wowrir.domain.model.RoundOutcome

@Composable
fun GameOverScreen(
    outcome: RoundOutcome,
    sectionIndex: Int,
    score: Int,
    lanes: Int,
    crossings: Int,
    bestChain: Int,
    newBest: Boolean,
    onPlayAgain: () -> Unit,
    onMap: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(score) {
        gameOverViewModel.refresh()
    }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val enter by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "resultEnter"
    )

    val win = outcome == RoundOutcome.SECTION_OPENED
    val titleRes = when (outcome) {
        RoundOutcome.SECTION_OPENED -> R.string.result_win
        RoundOutcome.OUT_OF_MOVES -> R.string.result_moves
        RoundOutcome.STUMBLED -> R.string.result_stumble
        RoundOutcome.DUSK -> R.string.result_dusk
    }
    val accent = if (win) Sage else Terracotta

    Box(modifier = Modifier.fillMaxSize().background(Parchment)) {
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
                        if (win) {
                            listOf(
                                Wheat.copy(alpha = 0.55f),
                                ParchmentAlt.copy(alpha = 0.94f),
                                ClaySurface.copy(alpha = 0.98f)
                            )
                        } else {
                            listOf(
                                Ink.copy(alpha = 0.55f),
                                ParchmentAlt.copy(alpha = 0.95f),
                                ClaySurface.copy(alpha = 0.98f)
                            )
                        }
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp)
        ) {
            AnimatedVisibility(
                visible = newBest,
                enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Terracotta,
                    tonalElevation = 0.dp
                ) {
                    Text(
                        text = stringResource(R.string.result_new_best),
                        style = MaterialTheme.typography.labelMedium,
                        color = Parchment,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(118.dp)
                    .graphicsLayer {
                        scaleX = 0.7f + 0.3f * enter
                        scaleY = 0.7f + 0.3f * enter
                    }
                    .clip(CircleShape)
                    .background(ParchmentAlt)
                    .border(3.dp, accent.copy(alpha = 0.6f), CircleShape)
            ) {
                if (win) {
                    Image(
                        painter = painterResource(R.drawable.sprite_1),
                        contentDescription = stringResource(R.string.cd_section_sprite),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(76.dp)
                    )
                } else {
                    Canvas(modifier = Modifier.size(76.dp)) {
                        drawLine(
                            color = Terracotta,
                            start = Offset(size.width * 0.18f, size.height * 0.26f),
                            end = Offset(size.width * 0.82f, size.height * 0.46f),
                            strokeWidth = 10f * density
                        )
                        drawLine(
                            color = InkSoft,
                            start = Offset(size.width * 0.18f, size.height * 0.62f),
                            end = Offset(size.width * 0.82f, size.height * 0.80f),
                            strokeWidth = 10f * density
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.displaySmall,
                color = accent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (win) {
                    stringResource(R.string.result_win_note)
                } else {
                    stringResource(R.string.result_loss_note)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    label = stringResource(R.string.stat_score),
                    value = stringResource(R.string.value_plain, score),
                    accent = Terracotta,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_best),
                    value = stringResource(R.string.value_plain, state.bestScore),
                    accent = Wheat,
                    modifier = Modifier.weight(1f)
                )
            }
            if (lanes > 0 && crossings > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_lanes),
                        value = stringResource(R.string.value_plain, lanes),
                        accent = Sage,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_crossings),
                        value = stringResource(R.string.value_plain, crossings),
                        accent = InkSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (bestChain > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ParchmentAlt,
                    tonalElevation = 0.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.stat_best_chain),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.value_chain, bestChain),
                            style = MaterialTheme.typography.titleMedium,
                            color = Wheat
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                iconRes = R.drawable.ic_play,
                height = 60.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryButton(
                    text = stringResource(R.string.map),
                    onClick = onMap,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onMenu,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(ClayBorder)
        )
    }
}
