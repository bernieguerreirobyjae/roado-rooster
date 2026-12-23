package com.cemkude2.wowrir.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.DuskMid
import com.cemkude2.wowrir.core.theme.DuskWarm
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.Parchment
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.theme.TileAccents
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.Cell

private val TileSprites = listOf(
    R.drawable.sprite_1,
    R.drawable.sprite_2,
    R.drawable.sprite_3,
    R.drawable.sprite_4,
    R.drawable.sprite_5
)

private val TileSymbols = listOf(
    R.string.sym_clay,
    R.string.sym_sage,
    R.string.sym_wheat,
    R.string.sym_slate,
    R.string.sym_plum
)

@Composable
fun TrailBoard(
    board: Board,
    tileSize: Dp,
    gap: Dp,
    selected: Int,
    symbols: Boolean,
    enabled: Boolean,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(gap),
        modifier = modifier
    ) {
        for (row in 0 until board.rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (col in 0 until board.cols) {
                    val index = board.index(row, col)
                    if (index >= board.cells.size) continue
                    TrailTile(
                        cell = board.cells[index],
                        size = tileSize,
                        selected = index == selected,
                        symbols = symbols,
                        enabled = enabled,
                        onClick = { onTileTap(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrailTile(
    cell: Cell,
    size: Dp,
    selected: Boolean,
    symbols: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val lift by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 700f),
        label = "tileLift"
    )
    when {
        cell.isCrossing -> CrossingCell(planks = cell.planks, size = size)
        cell.isTile -> {
            val accent = TileAccents[cell.color % TileAccents.size]
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = lift
                        scaleY = lift
                    }
                    .background(accent.copy(alpha = 0.26f), RoundedCornerShape(10.dp))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) Terracotta else accent.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = enabled, onClick = onClick)
            ) {
                Image(
                    painter = painterResource(TileSprites[cell.color % TileSprites.size]),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size - 10.dp)
                )
                if (cell.mud) {
                    Box(
                        modifier = Modifier
                            .size(size)
                            .background(DuskWarm.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    )
                }
                if (symbols) {
                    Text(
                        text = stringResource(TileSymbols[cell.color % TileSymbols.size]),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink.copy(alpha = 0.6f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 3.dp, top = 1.dp)
                    )
                }
            }
        }
        else -> Box(
            modifier = Modifier
                .size(size)
                .background(ClayBorder.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
        )
    }
}

@Composable
private fun CrossingCell(planks: Int, size: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(InkSoft, RoundedCornerShape(8.dp))
            .border(2.dp, Ink, RoundedCornerShape(8.dp))
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 5.dp)
        ) {
            repeat(if (planks > 1) 3 else 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(DuskMid, RoundedCornerShape(2.dp))
                )
            }
        }
        if (planks > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .size(6.dp)
                    .background(Parchment.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
            )
        }
    }
}

