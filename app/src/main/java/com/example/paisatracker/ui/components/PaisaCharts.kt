package com.example.paisatracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paisatracker.R
import com.example.paisatracker.formatPaisa
import com.example.paisatracker.ui.theme.ExpenseRed
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.IncomeGreen
import com.example.paisatracker.ui.theme.MintAccent
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted
import com.example.paisatracker.ui.theme.WarningGold
import kotlin.math.atan2

data class CategorySpendItem(
    val categoryName: String,
    val amountPaisa: Long,
    val color: Color
)

/**
 * Animated Donut Chart for Expense Categories.
 */
@Composable
fun PaisaCategoryDonutChart(
    modifier: Modifier = Modifier,
    items: List<CategorySpendItem>,
    totalPaisa: Long,
    strokeWidth: Dp = 28.dp
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(items) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    val activeItem = selectedIndex?.let { items.getOrNull(it) }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .pointerInput(items, totalPaisa) {
                    detectTapGestures { offset ->
                        if (totalPaisa <= 0 || items.isEmpty()) return@detectTapGestures
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        if (angle < 0) angle += 360f

                        var currentAngle = 270f
                        items.forEachIndexed { index, item ->
                            val sweep = (item.amountPaisa.toFloat() / totalPaisa) * 360f
                            val endAngle = (currentAngle + sweep) % 360f
                            if (angle >= currentAngle && angle <= currentAngle + sweep) {
                                selectedIndex = if (selectedIndex == index) null else index
                                return@detectTapGestures
                            }
                            currentAngle = (currentAngle + sweep) % 360f
                        }
                    }
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = (size.minDimension - strokeWidth.toPx() - 16.dp.toPx()) / 2f

            if (totalPaisa <= 0L || items.isEmpty()) {
                drawCircle(
                    color = Color(0xFFE5E7EB),
                    radius = radius,
                    center = center,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
                return@Canvas
            }

            var startAngle = 270f
            items.forEachIndexed { index, item ->
                val targetSweep = (item.amountPaisa.toFloat() / totalPaisa) * 360f
                val animatedSweep = targetSweep * progress.value
                val isSelected = selectedIndex == index
                val currentStroke = if (isSelected) strokeWidth.toPx() + 6.dp.toPx() else strokeWidth.toPx()

                drawArc(
                    color = item.color,
                    startAngle = startAngle,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = currentStroke, cap = StrokeCap.Butt)
                )

                startAngle += animatedSweep
            }
        }

        // Center Content Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = activeItem?.let { localizedCategoryName(it.categoryName).uppercase() }
                    ?: stringResource(R.string.total_expense),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(4.dp))
            val amountText = activeItem?.amountPaisa ?: totalPaisa
            Text(
                text = "रु ${amountText.formatPaisa()}",
                style = MaterialTheme.typography.titleLarge,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
            if (activeItem != null && totalPaisa > 0) {
                val pct = (activeItem.amountPaisa * 100f / totalPaisa).toInt()
                Text(
                    text = stringResource(R.string.percent_of_total, pct),
                    style = MaterialTheme.typography.labelMedium,
                    color = activeItem.color,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Animated Smooth Area Trend Chart.
 */
@Composable
fun PaisaMonthlyTrendChart(
    modifier: Modifier = Modifier,
    dataPoints: List<Float>,
    labels: List<String> = emptyList()
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(dataPoints) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    if (dataPoints.isEmpty()) return

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val maxVal = (dataPoints.maxOrNull() ?: 1f).coerceAtLeast(1f)
            val widthStep = size.width / (dataPoints.size - 1).coerceAtLeast(1)
            val animatedPoints = dataPoints.map { it * progress.value }

            val path = Path()
            val fillPath = Path()

            animatedPoints.forEachIndexed { index, valPx ->
                val x = index * widthStep
                val normalizedY = (valPx / maxVal)
                val y = size.height - (normalizedY * (size.height - 24.dp.toPx())) - 12.dp.toPx()

                if (index == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    val prevX = (index - 1) * widthStep
                    val prevY = size.height - ((animatedPoints[index - 1] / maxVal) * (size.height - 24.dp.toPx())) - 12.dp.toPx()
                    val controlX1 = prevX + widthStep / 2f
                    val controlX2 = prevX + widthStep / 2f
                    path.cubicTo(controlX1, prevY, controlX2, y, x, y)
                    fillPath.cubicTo(controlX1, prevY, controlX2, y, x, y)
                }
            }

            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            // Draw Area Gradient Fill
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ForestPrimary.copy(alpha = 0.25f),
                        ForestPrimary.copy(alpha = 0.01f)
                    )
                )
            )

            // Draw Curved Line
            drawPath(
                path = path,
                color = ForestPrimary,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw Data Dots
            animatedPoints.forEachIndexed { index, valPx ->
                val x = index * widthStep
                val normalizedY = (valPx / maxVal)
                val y = size.height - (normalizedY * (size.height - 24.dp.toPx())) - 12.dp.toPx()

                drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(x, y))
                drawCircle(color = ForestPrimary, radius = 3.dp.toPx(), center = Offset(x, y))
            }
        }

        if (labels.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

/**
 * Animated Budget Progress Bar with Threshold Badges.
 */
@Composable
fun PaisaBudgetProgressBar(
    modifier: Modifier = Modifier,
    spentPaisa: Long,
    budgetPaisa: Long
) {
    val percent = if (budgetPaisa > 0) {
        ((spentPaisa * 100f) / budgetPaisa).coerceIn(0f, 100f)
    } else 0f

    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(percent) {
        progressAnim.animateTo(
            targetValue = percent / 100f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    val barColor = when {
        percent >= 100f -> ExpenseRed
        percent >= 80f -> WarningGold
        else -> ForestPrimary
    }

    val statusBadge = when {
        percent >= 100f -> R.string.budget_exceeded to ExpenseRed
        percent >= 80f -> R.string.near_limit to WarningGold
        else -> R.string.on_track to IncomeGreen
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusBadge.second)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(statusBadge.first),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusBadge.second,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = stringResource(R.string.percent_used, percent.toInt()),
                style = MaterialTheme.typography.labelMedium,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MintSoft)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressAnim.value)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                barColor.copy(alpha = 0.8f),
                                barColor
                            )
                        )
                    )
            )
        }
    }
}
