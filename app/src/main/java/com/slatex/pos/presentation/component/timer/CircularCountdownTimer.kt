package com.slatex.pos.presentation.component.timer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.SlatexPosTheme
import kotlinx.coroutines.delay

@Composable
fun CircularCountdownTimer(
    totalSeconds: Int,
    size: Dp = 40.dp,
    strokeWidth: Dp = 6.dp,
    onFinished: () -> Unit
) {
    var remaining by remember { mutableIntStateOf(totalSeconds) }

    // Progress (1f → 0f)
    val progress = remaining / totalSeconds.toFloat()

    LaunchedEffect(totalSeconds) {
        while (remaining > 0) {
            delay(1000)
            remaining--
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .size(size),
        contentAlignment = Alignment.Center
    ) {

        // PROGRESS RING
        CircularProgressIndicator(
            progress = { progress },
            strokeWidth = strokeWidth,
            color = Color.Red,
            modifier = Modifier.fillMaxSize()
        )

        // TIMER TEXT
        Text(
            text = remaining.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = PrimaryLight,
                fontWeight = FontWeight.Bold
            )
        )
    }
}


@Preview(
    showBackground = true,
    widthDp = 120,
    heightDp = 120
)
@Composable
fun CircularCountdownTimerPreview() {
    SlatexPosTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularCountdownTimer(
                totalSeconds = 10,
                onFinished = { }
            )
        }
    }
}
