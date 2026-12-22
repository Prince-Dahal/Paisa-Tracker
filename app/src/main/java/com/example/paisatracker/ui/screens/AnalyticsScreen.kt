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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paisatracker.R
import com.example.paisatracker.formatPaisa
import com.example.paisatracker.ui.components.CategoryBadge
import com.example.paisatracker.ui.components.CategorySpendItem
import com.example.paisatracker.ui.components.GlassCard
import com.example.paisatracker.ui.components.PaisaCategoryDonutChart
import com.example.paisatracker.ui.components.PaisaEmptyState
import com.example.paisatracker.ui.components.PaisaMonthlyTrendChart
import com.example.paisatracker.ui.components.localizedCategoryName
import com.example.paisatracker.ui.theme.CanvasBackground
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.PaisaTrackerTheme
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted

@Composable
fun AnalyticsScreen(
    categoryBreakdown: List<CategorySpendItem>,
    monthlyTotalPaisa: Long,
    monthlyTrendPoints: List<Float>,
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

        Text(
            text = stringResource(R.string.analytics_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextInk,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.analytics_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(Modifier.height(20.dp))

        if (monthlyTotalPaisa <= 0 || categoryBreakdown.isEmpty()) {
            PaisaEmptyState(
                title = stringResource(R.string.no_analytics_title),
                description = stringResource(R.string.no_analytics_description),
                icon = Icons.Default.PieChart
            )
        } else {
            // Category Donut Breakdown Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = ForestPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.category_breakdown),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextInk,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    PaisaCategoryDonutChart(
                        items = categoryBreakdown,
                        totalPaisa = monthlyTotalPaisa
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Monthly Trend Chart Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = ForestPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.spending_trend),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextInk,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    PaisaMonthlyTrendChart(
                        dataPoints = monthlyTrendPoints,
                        labels = listOf(
                            stringResource(R.string.days_ago_7),
                            stringResource(R.string.days_ago_6),
                            stringResource(R.string.days_ago_5),
                            stringResource(R.string.days_ago_4),
                            stringResource(R.string.days_ago_3),
                            stringResource(R.string.days_ago_2),
                            stringResource(R.string.today)
                        )
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Smart Insights Card
            val topCategory = categoryBreakdown.firstOrNull()
            if (topCategory != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MintSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = ForestPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.highest_spending_category),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${localizedCategoryName(topCategory.categoryName)} (रु ${topCategory.amountPaisa.formatPaisa()})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Top Categories Breakdown List
            Text(
                text = stringResource(R.string.categories_breakdown),
                style = MaterialTheme.typography.titleLarge,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                categoryBreakdown.forEach { item ->
                    val percentage = if (monthlyTotalPaisa > 0) {
                        (item.amountPaisa * 100f / monthlyTotalPaisa).toInt()
                    } else 0

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = Color.White
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryBadge(category = item.categoryName)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = localizedCategoryName(item.categoryName),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextInk,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stringResource(R.string.percent_monthly_budget, percentage),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = "रु ${item.amountPaisa.formatPaisa()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextInk,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEAF0EC))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(percentage / 100f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(item.color)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Preview(showBackground = true, name = "Analytics Screen Preview")
@Composable
fun AnalyticsScreenPreview() {
    PaisaTrackerTheme {
        AnalyticsScreen(
            categoryBreakdown = listOf(
                CategorySpendItem("Food & Dining", 1250000L, Color(0xFF4CAF50)),
                CategorySpendItem("Shopping", 850000L, Color(0xFF2196F3)),
                CategorySpendItem("Bills & Utilities", 500000L, Color(0xFF9C27B0)),
                CategorySpendItem("Entertainment", 400000L, Color(0xFFFF9800))
            ),
            monthlyTotalPaisa = 3000000L,
            monthlyTrendPoints = listOf(1500f, 2200f, 1800f, 3400f, 2900f, 4100f, 3800f)
        )
    }
}

@Preview(showBackground = true, name = "Analytics Screen Empty Preview")
@Composable
fun AnalyticsScreenEmptyPreview() {
    PaisaTrackerTheme {
        AnalyticsScreen(
            categoryBreakdown = emptyList(),
            monthlyTotalPaisa = 0L,
            monthlyTrendPoints = emptyList()
        )
    }
}

