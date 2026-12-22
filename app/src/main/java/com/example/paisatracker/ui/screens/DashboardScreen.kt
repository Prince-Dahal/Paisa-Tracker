package com.example.paisatracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Sensors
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
import com.example.paisatracker.ExpenseEntity
import com.example.paisatracker.R
import com.example.paisatracker.formatPaisa
import com.example.paisatracker.ui.components.AnimatedAmountText
import com.example.paisatracker.ui.components.CategoryBadge
import com.example.paisatracker.ui.components.GlassCard
import com.example.paisatracker.ui.components.Hero3DCard
import com.example.paisatracker.ui.components.PaisaBudgetProgressBar
import com.example.paisatracker.ui.components.PaisaButton
import com.example.paisatracker.ui.components.PaisaEmptyState
import com.example.paisatracker.ui.components.localizedCategoryName
import com.example.paisatracker.ui.components.bounceClick
import com.example.paisatracker.ui.theme.CanvasBackground
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.MintAccent
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted

@Composable
fun DashboardScreen(
    monthlyTotalPaisa: Long,
    monthlyLimitPaisa: Long,
    expenses: List<ExpenseEntity>,
    notificationAccessEnabled: Boolean,
    budgetNotificationsEnabled: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onRequestBudgetNotifications: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onEditBudgetClick: () -> Unit,
    onViewAllTransactionsClick: () -> Unit,
    onViewAnalyticsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // Top Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.namaste),
                style = MaterialTheme.typography.headlineMedium,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        // 3D Premium Hero Balance Card
        Hero3DCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.monthly_spending),
                        color = Color(0xFFC5DED4),
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.2.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.this_month),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                AnimatedAmountText(
                    amountPaisa = monthlyTotalPaisa,
                    textStyle = MaterialTheme.typography.displayLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(Modifier.height(20.dp))

                val remainingPaisa = (monthlyLimitPaisa - monthlyTotalPaisa).coerceAtLeast(0L)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.remaining_budget),
                            color = Color(0xFFC5DED4),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "रु ${remainingPaisa.formatPaisa()}",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.monthly_limit),
                            color = Color(0xFFC5DED4),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "रु ${monthlyLimitPaisa.formatPaisa()}",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Quick Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PaisaButton(
                text = stringResource(R.string.add_expense),
                onClick = onAddExpenseClick,
                icon = Icons.Default.Add,
                modifier = Modifier.weight(1f)
            )

            GlassCard(
                onClick = onViewAnalyticsClick,
                modifier = Modifier.size(54.dp),
                backgroundColor = Color.White
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = stringResource(R.string.analytics),
                        tint = ForestPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Budget Progress Overview Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.monthly_budget_goal),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onEditBudgetClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.monthly_budget_goal),
                            tint = ForestPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.edit_goal),
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                PaisaBudgetProgressBar(
                    spentPaisa = monthlyTotalPaisa,
                    budgetPaisa = monthlyLimitPaisa
                )
            }
        }

        // Notification Access Banners (If disabled)
        if (!notificationAccessEnabled) {
            Spacer(Modifier.height(16.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MintSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = ForestPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.auto_detect_payments),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.enable_listener_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .bounceClick(onClick = onOpenNotificationSettings)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ForestPrimary)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.enable),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (!budgetNotificationsEnabled) {
            Spacer(Modifier.height(16.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MintSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = ForestPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.budget_notifications),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.transaction_updates_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .bounceClick(onClick = onRequestBudgetNotifications)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ForestPrimary)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.allow),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Recent Activity Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.recent_activity),
                style = MaterialTheme.typography.headlineMedium,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
            if (expenses.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onViewAllTransactionsClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = stringResource(R.string.view_all),
                        tint = ForestPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (expenses.isEmpty()) {
            PaisaEmptyState(
                title = stringResource(R.string.no_expenses_yet),
                description = stringResource(R.string.no_expenses_description),
                actionText = stringResource(R.string.add_first_expense),
                onActionClick = onAddExpenseClick
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                expenses.take(5).forEach { expense ->
                    DashboardExpenseRow(expense)
                }
            }
        }

        Spacer(Modifier.height(100.dp)) // Clearance for bottom navigation bar
    }
}

@Composable
private fun DashboardExpenseRow(expense: ExpenseEntity) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryBadge(category = expense.category)

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextInk,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = localizedCategoryName(expense.category),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MintSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = expense.sourceApp,
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "− रु ${expense.amountPaisa.formatPaisa()}",
                style = MaterialTheme.typography.titleMedium,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
