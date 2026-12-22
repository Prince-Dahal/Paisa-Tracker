package com.example.paisatracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paisatracker.R
import com.example.paisatracker.formatPaisa
import com.example.paisatracker.ui.components.GlassCard
import com.example.paisatracker.ui.components.Hero3DCard
import com.example.paisatracker.ui.components.PaisaBudgetProgressBar
import com.example.paisatracker.ui.components.PaisaButton
import com.example.paisatracker.ui.theme.CanvasBackground
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted
import java.util.Calendar

@Composable
fun BudgetScreen(
    monthlyTotalPaisa: Long,
    monthlyLimitPaisa: Long,
    onEditBudgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingPaisa = (monthlyLimitPaisa - monthlyTotalPaisa).coerceAtLeast(0L)
    val daysLeftInMonth = rememberDaysLeftInMonth()
    val safeDailySpendPaisa = if (daysLeftInMonth > 0) remainingPaisa / daysLeftInMonth else 0L

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.budget_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextInk,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.budget_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(Modifier.height(20.dp))

        // Hero Budget Card
        Hero3DCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(R.string.monthly_budget_goal_upper),
                    color = Color(0xFFC5DED4),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "रु ${monthlyLimitPaisa.formatPaisa()}",
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(stringResource(R.string.spent_so_far), color = Color(0xFFC5DED4), style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(4.dp))
                        Text("रु ${monthlyTotalPaisa.formatPaisa()}", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.remaining), color = Color(0xFFC5DED4), style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(4.dp))
                        Text("रु ${remainingPaisa.formatPaisa()}", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        PaisaButton(
            text = stringResource(R.string.edit_monthly_budget_goal),
            onClick = onEditBudgetClick,
            icon = Icons.Default.Edit,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        // Progress Details Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = ForestPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.budget_usage_status),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextInk,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))

                PaisaBudgetProgressBar(
                    spentPaisa = monthlyTotalPaisa,
                    budgetPaisa = monthlyLimitPaisa
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Safe Daily Pace Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MintSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = ForestPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.safe_daily_pace),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.recommended_daily_max, daysLeftInMonth),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = "रु ${safeDailySpendPaisa.formatPaisa()}${stringResource(R.string.per_day)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Financial Protection Info Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MintSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = ForestPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.smart_budget_guard),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.budget_guard_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun rememberDaysLeftInMonth(): Int {
    val cal = Calendar.getInstance()
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentDay = cal.get(Calendar.DAY_OF_MONTH)
    return (maxDays - currentDay + 1).coerceAtLeast(1)
}
