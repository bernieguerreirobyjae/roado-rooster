package com.cemkude2.wowrir.presentation.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.theme.Ink
import com.cemkude2.wowrir.core.theme.InkSoft
import com.cemkude2.wowrir.core.theme.ParchmentAlt
import com.cemkude2.wowrir.core.theme.Sage
import com.cemkude2.wowrir.core.theme.Terracotta
import com.cemkude2.wowrir.core.ui.GoalChip

@Composable
fun PauseDialog(
    eastWest: Int,
    eastWestTarget: Int,
    northSouth: Int,
    northSouthTarget: Int,
    crossings: Int,
    crossingsTarget: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        containerColor = ParchmentAlt,
        titleContentColor = Ink,
        textContentColor = InkSoft,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.titleLarge,
                color = Ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoalChip(
                        label = stringResource(R.string.goal_ew),
                        current = eastWest,
                        target = eastWestTarget
                    )
                    GoalChip(
                        label = stringResource(R.string.goal_ns),
                        current = northSouth,
                        target = northSouthTarget
                    )
                    GoalChip(
                        label = stringResource(R.string.goal_cross),
                        current = crossings,
                        target = crossingsTarget
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.game_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.resume),
                    style = MaterialTheme.typography.titleSmall,
                    color = Sage
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onRestart) {
                    Text(
                        text = stringResource(R.string.restart),
                        style = MaterialTheme.typography.titleSmall,
                        color = Terracotta
                    )
                }
                TextButton(onClick = onMenu) {
                    Text(
                        text = stringResource(R.string.menu),
                        style = MaterialTheme.typography.titleSmall,
                        color = InkSoft
                    )
                }
            }
        }
    )
}
