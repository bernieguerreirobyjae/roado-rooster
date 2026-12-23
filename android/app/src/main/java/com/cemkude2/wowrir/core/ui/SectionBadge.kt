package com.cemkude2.wowrir.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.theme.Parchment

@Composable
fun SectionBadge(
    number: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    diameter: Dp = 30.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(diameter)
            .background(accent, CircleShape)
            .border(1.5.dp, Parchment.copy(alpha = 0.5f), CircleShape)
    ) {
        Text(
            text = stringResource(R.string.value_plain, number),
            style = MaterialTheme.typography.labelMedium,
            color = Parchment
        )
    }
}
