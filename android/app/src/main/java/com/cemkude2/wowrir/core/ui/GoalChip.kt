package com.cemkude2.wowrir.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.ClaySurface
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.Sage

@Composable
fun GoalChip(
    label: String,
    current: Int,
    target: Int,
    modifier: Modifier = Modifier
) {
    val done = current >= target
    val fill by animateColorAsState(
        targetValue = if (done) Sage.copy(alpha = 0.22f) else ClaySurface,
        label = "goalFill"
    )
    val border by animateColorAsState(
        targetValue = if (done) Sage else ClayBorder,
        label = "goalBorder"
    )
    val doneLabel = stringResource(R.string.state_ready)
    val openLabel = stringResource(R.string.state_off)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = fill,
        border = BorderStroke(1.5.dp, border),
        tonalElevation = 0.dp,
        modifier = modifier
            .height(30.dp)
            .semantics { stateDescription = if (done) doneLabel else openLabel }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (done) Sage else InkSoft
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.value_fraction, current, target),
                style = MaterialTheme.typography.labelMedium,
                color = if (done) Sage else Ink
            )
            if (done) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = Sage,
                    modifier = Modifier.height(14.dp).width(14.dp)
                )
            }
        }
    }
}
