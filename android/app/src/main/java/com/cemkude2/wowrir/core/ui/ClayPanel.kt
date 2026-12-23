package com.cemkude2.wowrir.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.Parchment
import com.cemkude2.wowrir.core.theme.ParchmentAlt

@Composable
fun ClayPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    fill: Color = ParchmentAlt,
    border: Color = ClayBorder,
    borderWidth: Dp = 2.dp,
    elevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        shape = shape,
        color = fill,
        shadowElevation = elevation,
        tonalElevation = 0.dp,
        border = BorderStroke(borderWidth, border),
        modifier = modifier
    ) {
        Box {
            content()
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .background(Parchment.copy(alpha = 0.55f))
                )
            }
        }
    }
}
