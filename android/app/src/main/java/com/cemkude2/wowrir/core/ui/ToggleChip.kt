package com.cemkude2.wowrir.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
fun ToggleChip(
    label: String,
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fill by animateColorAsState(
        targetValue = if (checked) Sage.copy(alpha = 0.18f) else ClaySurface,
        label = "toggleFill"
    )
    val border by animateColorAsState(
        targetValue = if (checked) Sage else ClayBorder,
        label = "toggleBorder"
    )
    val onLabel = stringResource(R.string.state_on)
    val offLabel = stringResource(R.string.state_off)
    OutlinedButton(
        onClick = onCheckedChange,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (checked) 2.dp else 1.5.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fill,
            contentColor = if (checked) Ink else InkSoft
        ),
        modifier = modifier
            .height(48.dp)
            .semantics { stateDescription = if (checked) onLabel else offLabel }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (checked) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = Sage,
                    modifier = Modifier.height(18.dp).width(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = label, style = MaterialTheme.typography.titleSmall)
        }
    }
}
