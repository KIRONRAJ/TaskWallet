package com.example.taskwallet.ui.analytics

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ChartData(
    val color: Color,
    val value: Float
)

@Composable
fun DonutChart(
    data: List<ChartData>,
    modifier: Modifier = Modifier,
    thickness: Dp = 30.dp,
    gapDegree: Float = 2f,
    centerContent: @Composable () -> Unit = {}
) {
    val totalValue = data.sumOf { it.value.toDouble() }.toFloat()
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(key1 = data) {
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(200.dp)) {
            var startAngle = -90f
            data.forEach { item ->
                val sweepAngle = (item.value / totalValue) * 360f
                drawArc(
                    color = item.color,
                    startAngle = startAngle + gapDegree / 2,
                    sweepAngle = (sweepAngle - gapDegree) * animatedProgress.value,
                    useCenter = false,
                    style = Stroke(width = thickness.toPx(), cap = StrokeCap.Round)
                )
                startAngle += sweepAngle
            }
        }
        centerContent()
    }
}
