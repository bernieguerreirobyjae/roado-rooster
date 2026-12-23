package com.cemkude2.wowrir.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.theme.ClayBorder
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.ParchmentAlt
import com.cemkude2.wowrir.core.theme.Sage
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.theme.Wheat
import com.cemkude2.wowrir.core.ui.SectionBadge

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    val steps = listOf(
        R.string.howto_step_1 to Terracotta,
        R.string.howto_step_2 to Sage,
        R.string.howto_step_3 to Wheat,
        R.string.howto_step_4 to Terracotta
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentAlt,
        titleContentColor = Ink,
        textContentColor = InkSoft,
        iconContentColor = Terracotta,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        title = {
            Text(
                text = stringResource(R.string.howto_title),
                style = MaterialTheme.typography.titleLarge,
                color = Ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                steps.forEachIndexed { position, step ->
                    Row(verticalAlignment = Alignment.Top) {
                        SectionBadge(number = position + 1, accent = step.second, diameter = 26.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(step.first),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.close),
                    style = MaterialTheme.typography.titleSmall,
                    color = Terracotta
                )
            }
        },
        modifier = Modifier
    )
}
