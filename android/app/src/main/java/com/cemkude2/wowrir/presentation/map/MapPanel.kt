package com.cemkude2.wowrir.presentation.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.di.ServiceLocator
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.ClaySurface
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkFaint
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.Parchment
import com.cemkude2.wowrir.core.theme.ParchmentAlt
import com.cemkude2.wowrir.core.theme.Sage
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.theme.Wheat
import com.cemkude2.wowrir.core.ui.GoalChip
import com.cemkude2.wowrir.core.ui.PrimaryButton
import com.cemkude2.wowrir.core.ui.SectionBadge
import kotlin.random.Random

@Composable
fun MapPanel(
    onBack: () -> Unit,
    onStart: (Int) -> Unit
) {
    val mapViewModel: MapViewModel = viewModel(factory = ServiceLocator.factory)
    val state by mapViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        mapViewModel.refresh()
    }

    val speckles = remember {
        val random = Random(21)
        List(150) { Offset(random.nextFloat(), random.nextFloat()) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Parchment, ParchmentAlt, ClaySurface)))
    ) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.12f }
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            speckles.forEach { point ->
                drawCircle(
                    color = ClayBorder.copy(alpha = 0.5f),
                    radius = 1.6f * density,
                    center = Offset(point.x * size.width, point.y * size.height)
                )
            }
            val steps = 7
            var previous = Offset(size.width * 0.2f, size.height)
            for (step in 1..steps) {
                val progress = step.toFloat() / steps
                val next = Offset(
                    x = size.width * (if (step % 2 == 0) 0.25f else 0.75f),
                    y = size.height * (1f - progress)
                )
                drawLine(
                    color = ClayBorder,
                    start = previous,
                    end = next,
                    strokeWidth = 6f * density,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(16f * density, 13f * density)
                    )
                )
                previous = next
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ParchmentAlt,
                    border = BorderStroke(1.5.dp, ClayBorder),
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.icon_home),
                            contentDescription = stringResource(R.string.cd_home),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.map_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ClaySurface,
                    border = BorderStroke(1.5.dp, ClayBorder),
                    tonalElevation = 0.dp
                ) {
                    Text(
                        text = stringResource(
                            R.string.value_fraction,
                            state.highest + 1,
                            state.sectionCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = state.lockedNotice,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = stringResource(R.string.map_locked_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = Terracotta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                )
            }

            if (state.sections.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.map_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 4.dp,
                        bottom = 12.dp
                    ),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    items(state.sections, key = { it.index }) { section ->
                        SectionNode(
                            section = section,
                            selected = section.index == state.selected,
                            shakeToken = if (section.index == state.shakeIndex) state.shakeToken else 0,
                            onClick = { mapViewModel.select(section.index) }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = ParchmentAlt,
                border = BorderStroke(2.dp, ClayBorder),
                shadowElevation = 18.dp,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    val chosen = state.sections.getOrNull(state.selected)
                    if (chosen == null) {
                        Text(
                            text = stringResource(R.string.map_pick),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoalChip(
                                label = stringResource(R.string.goal_ew),
                                current = 0,
                                target = chosen.eastWest
                            )
                            GoalChip(
                                label = stringResource(R.string.goal_ns),
                                current = 0,
                                target = chosen.northSouth
                            )
                            GoalChip(
                                label = stringResource(R.string.goal_cross),
                                current = 0,
                                target = chosen.crossings
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        PrimaryButton(
                            text = stringResource(R.string.map_start),
                            onClick = { onStart(chosen.index) },
                            iconRes = R.drawable.ic_play,
                            height = 58.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionNode(
    section: MapSectionUi,
    selected: Boolean,
    shakeToken: Int,
    onClick: () -> Unit
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeToken) {
        if (shakeToken > 0) {
            shake.animateTo(
                targetValue = 1f,
                animationSpec = repeatable(
                    iterations = 4,
                    animation = tween(durationMillis = 70),
                    repeatMode = RepeatMode.Reverse
                )
            )
            shake.snapTo(0f)
        }
    }
    val border by animateColorAsState(
        targetValue = when {
            !section.unlocked -> ClayBorder
            section.current || selected -> Terracotta
            else -> Sage
        },
        label = "nodeBorder"
    )
    val stateLabel = if (section.unlocked) {
        stringResource(R.string.state_ready)
    } else {
        stringResource(R.string.state_locked)
    }
    Row(
        horizontalArrangement = if (section.index % 2 == 0) Arrangement.Start else Arrangement.End,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (section.unlocked) ParchmentAlt else ClaySurface.copy(alpha = 0.7f),
            border = BorderStroke(if (selected) 3.dp else 2.dp, border),
            shadowElevation = if (selected) 14.dp else 8.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .width(230.dp)
                .graphicsLayer { translationX = shake.value * 12f }
                .semantics { stateDescription = stateLabel }
                .clickable(onClick = onClick)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                if (section.unlocked) {
                    SectionBadge(
                        number = section.index + 1,
                        accent = if (section.current) Terracotta else Sage
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = InkFaint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(section.nameRes),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (section.unlocked) Ink else InkFaint
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (section.unlocked) {
                        Text(
                            text = stringResource(section.flavourRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft
                        )
                        if (section.best > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_star),
                                    contentDescription = null,
                                    tint = Wheat,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.value_plain, section.best),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSoft
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.map_locked_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkFaint
                        )
                    }
                }
            }
        }
    }
}
