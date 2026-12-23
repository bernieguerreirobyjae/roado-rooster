package com.cemkude2.wowrir.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.core.di.ServiceLocator
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.ClaySurface
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkFaint
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.Parchment
import com.cemkude2.wowrir.core.theme.ParchmentAlt
import com.cemkude2.wowrir.core.theme.Sage
import com.cemkude2.wowrir.core.theme.SagePressed
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.theme.TerracottaPressed
import com.cemkude2.wowrir.core.theme.Wheat
import com.cemkude2.wowrir.core.ui.ClayPanel
import com.cemkude2.wowrir.core.ui.GoalChip
import com.cemkude2.wowrir.core.ui.PrimaryButton
import com.cemkude2.wowrir.core.ui.StatCard
import com.cemkude2.wowrir.presentation.dialog.HowToPlayDialog
import com.cemkude2.wowrir.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    sectionIndex: Int,
    attempt: Int,
    onFinished: (RoundSummary) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(sectionIndex, attempt) {
        gameViewModel.startSection(sectionIndex, attempt)
    }

    LaunchedEffect(Unit) {
        gameViewModel.results.collect { summary -> onFinished(summary) }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    val shownScore by animateIntAsState(
        targetValue = state.score,
        animationSpec = tween(durationMillis = 400),
        label = "scoreCount"
    )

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
                        listOf(
                            Parchment.copy(alpha = 0.88f),
                            ParchmentAlt.copy(alpha = 0.94f),
                            ClaySurface.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
        ) {
            GameHeader(
                sectionNameRes = state.sectionNameRes,
                sectionIndex = state.sectionIndex,
                sectionCount = state.sectionCount,
                score = shownScore,
                onPause = { gameViewModel.pause() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                GoalChip(
                    label = stringResource(R.string.goal_ew),
                    current = state.eastWest,
                    target = state.eastWestTarget
                )
                GoalChip(
                    label = stringResource(R.string.goal_ns),
                    current = state.northSouth,
                    target = state.northSouthTarget
                )
                GoalChip(
                    label = stringResource(R.string.goal_cross),
                    current = state.crossingsBroken,
                    target = state.crossingsTarget
                )
            }

            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 6.dp)
            ) {
                val gap = 4.dp
                val frame = 8.dp
                val span = (maxWidth - 32.dp)
                    .coerceAtMost(380.dp)
                    .coerceAtMost(maxHeight - 8.dp)
                val tileRaw = (span - frame * 2 - gap * (GameConfig.BOARD_COLS - 1)) /
                    GameConfig.BOARD_COLS
                val tile = kotlin.math.floor(tileRaw.value).dp
                ClayPanel(
                    fill = ClaySurface,
                    border = ClayBorder,
                    shape = RoundedCornerShape(20.dp),
                    elevation = 10.dp,
                    modifier = Modifier.padding(0.dp)
                ) {
                    Box(modifier = Modifier.padding(frame - 2.dp)) {
                        TrailBoard(
                            board = state.board,
                            tileSize = tile,
                            gap = gap,
                            selected = state.selected,
                            symbols = state.symbols,
                            enabled = !state.busy && !state.paused,
                            onTileTap = { index -> gameViewModel.onTileTap(index) }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            )
            if (state.stumbleStreak > 0) {
                Text(
                    text = stringResource(R.string.game_stumble, state.stumbleStreak),
                    style = MaterialTheme.typography.labelSmall,
                    color = Terracotta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_moves),
                    value = stringResource(R.string.value_plain, state.moves),
                    accent = if (state.moves <= 3) TerracottaPressed else Terracotta,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                if (state.chainStep > 1) {
                    StatCard(
                        label = stringResource(R.string.stat_chain),
                        value = stringResource(R.string.value_chain, state.chainStep),
                        accent = Wheat,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                StatCard(
                    label = stringResource(R.string.stat_dash),
                    value = stringResource(
                        R.string.value_fraction,
                        state.dashCharges,
                        GameConfig.DASH_CHARGES
                    ),
                    accent = Sage,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                if (state.mudLeft > 0) {
                    StatCard(
                        label = stringResource(R.string.stat_mud),
                        value = stringResource(R.string.value_plain, state.mudLeft),
                        accent = InkSoft,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                color = ParchmentAlt,
                border = BorderStroke(2.dp, ClayBorder),
                shadowElevation = 16.dp,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    DashMeter(charges = state.dashCharges)
                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryButton(
                        text = stringResource(R.string.dash),
                        onClick = { gameViewModel.onDash() },
                        enabled = state.dashCharges >= GameConfig.DASH_CHARGES && !state.busy,
                        iconRes = R.drawable.ic_bolt,
                        startColor = Sage,
                        endColor = SagePressed,
                        height = 58.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = { gameViewModel.openRules() }) {
                        Text(
                            text = stringResource(R.string.rules),
                            style = MaterialTheme.typography.titleSmall,
                            color = InkSoft
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.banner != Banner.NONE,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(200)),
            modifier = Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 92.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Ink.copy(alpha = 0.85f),
                tonalElevation = 0.dp
            ) {
                Text(
                    text = if (state.banner == Banner.FEED_BONUS) {
                        stringResource(R.string.game_feed_bonus)
                    } else {
                        stringResource(R.string.game_reshuffled)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Parchment,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }

    if (state.paused && !state.finished) {
        PauseDialog(
            eastWest = state.eastWest,
            eastWestTarget = state.eastWestTarget,
            northSouth = state.northSouth,
            northSouthTarget = state.northSouthTarget,
            crossings = state.crossingsBroken,
            crossingsTarget = state.crossingsTarget,
            onResume = { gameViewModel.resume() },
            onRestart = { gameViewModel.restart() },
            onMenu = onMenu
        )
    }

    if (state.rulesVisible) {
        HowToPlayDialog(onDismiss = { gameViewModel.closeRules() })
    }
}

@Composable
private fun GameHeader(
    sectionNameRes: Int,
    sectionIndex: Int,
    sectionCount: Int,
    score: Int,
    onPause: () -> Unit
) {
    Surface(
        color = ParchmentAlt.copy(alpha = 0.92f),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ClaySurface,
                    border = BorderStroke(1.5.dp, ClayBorder),
                    tonalElevation = 0.dp,
                    modifier = Modifier.size(48.dp).clickable(onClick = onPause)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.icon_pause),
                            contentDescription = stringResource(R.string.cd_pause),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(sectionNameRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Text(
                        text = stringResource(
                            R.string.section_of,
                            sectionIndex + 1,
                            sectionCount
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    tint = Wheat,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.value_plain, score),
                    style = MaterialTheme.typography.titleMedium,
                    color = Terracotta,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(ClayBorder)
            )
        }
    }
}

@Composable
private fun DashMeter(charges: Int) {
    val fill by animateFloatAsState(
        targetValue = charges.toFloat() / GameConfig.DASH_CHARGES,
        animationSpec = tween(durationMillis = 320),
        label = "dashFill"
    )
    val ready = charges >= GameConfig.DASH_CHARGES
    val readyLabel = stringResource(R.string.state_ready)
    val lockedLabel = stringResource(R.string.state_locked)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = if (ready) readyLabel else lockedLabel }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(ClaySurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fill)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.horizontalGradient(listOf(Sage, SagePressed)))
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.game_chain_charge),
            style = MaterialTheme.typography.labelSmall,
            color = InkFaint
        )
    }
}
