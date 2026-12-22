package com.example.paisatracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paisatracker.ExpenseEntity
import com.example.paisatracker.formatPaisa
import com.example.paisatracker.R
import com.example.paisatracker.ui.components.CategoryBadge
import com.example.paisatracker.ui.components.GlassCard
import com.example.paisatracker.ui.components.PaisaEmptyState
import com.example.paisatracker.ui.components.PaisaFilterChip
import com.example.paisatracker.ui.components.PaisaTextField
import com.example.paisatracker.ui.components.localizedCategoryName
import com.example.paisatracker.ui.theme.CanvasBackground
import com.example.paisatracker.ui.theme.ExpenseRed
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionsScreen(
    expenses: List<ExpenseEntity>,
    searchQuery: String,
    selectedCategory: String?,
    selectedSourceApp: String?,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onSourceAppSelect: (String?) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddExpenseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expenseToDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.transaction_history),
            style = MaterialTheme.typography.headlineMedium,
            color = TextInk,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.transaction_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(Modifier.height(16.dp))

        // Search Input
        Box(modifier = Modifier.fillMaxWidth()) {
            PaisaTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = stringResource(R.string.search_transactions),
                leadingIcon = Icons.Default.Search,
                placeholder = stringResource(R.string.search_hint)
            )
            if (searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.clear),
                    tint = TextMuted,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp)
                        .clip(CircleShape)
                        .clickable { onSearchQueryChange("") }
                        .padding(4.dp)
                        .size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Source App Filters Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(null to R.string.all, "Manual" to R.string.manual, "eSewa" to null, "Khalti" to null).forEach { (source, labelRes) ->
                val isSelected = (selectedSourceApp == null && source == null) || selectedSourceApp == source
                PaisaFilterChip(
                    text = labelRes?.let { stringResource(it) } ?: source.orEmpty(),
                    selected = isSelected,
                    onClick = { onSourceAppSelect(source) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Category Filters Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                null to R.string.all,
                "Personal" to R.string.category_personal,
                "Food" to R.string.category_food,
                "Shopping" to R.string.category_shopping,
                "Bills" to R.string.category_bills,
                "Transport" to R.string.category_transport,
                "Entertainment" to R.string.category_entertainment,
                "Health" to R.string.category_health,
                "Payment" to R.string.category_payment
            ).forEach { (category, labelRes) ->
                val isSelected = (selectedCategory == null && category == null) || selectedCategory == category
                PaisaFilterChip(
                    text = stringResource(labelRes),
                    selected = isSelected,
                    onClick = { onCategorySelect(category) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (expenses.isEmpty()) {
            PaisaEmptyState(
                title = stringResource(R.string.no_transactions_title),
                description = stringResource(
                    if (searchQuery.isNotEmpty() || selectedCategory != null || selectedSourceApp != null) {
                        R.string.no_matching_transactions
                    } else {
                        R.string.no_transactions_yet
                    }
                ),
                icon = Icons.Default.ReceiptLong,
                actionText = stringResource(R.string.add_expense),
                onActionClick = onAddExpenseClick
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(expenses, key = { it.id }) { expense ->
                    TransactionItemRow(
                        expense = expense,
                        onDeleteClick = { expenseToDelete = expense }
                    )
                }

                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }

    if (expenseToDelete != null) {
        val expense = expenseToDelete!!
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text(stringResource(R.string.delete_expense_title), color = TextInk, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    stringResource(R.string.delete_expense_message, expense.title, expense.amountPaisa.formatPaisa()),
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExpense(expense)
                        expenseToDelete = null
                    }
                ) { Text(stringResource(R.string.delete), color = ExpenseRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text(stringResource(R.string.cancel), color = TextMuted)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun TransactionItemRow(
    expense: ExpenseEntity,
    onDeleteClick: () -> Unit
) {
    val localeTag = LocalConfiguration.current.locales[0].toLanguageTag()
    val dateStr = remember(expense.timeMillis, localeTag) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.forLanguageTag(localeTag)).format(Date(expense.timeMillis))
    }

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
                        text = "${localizedCategoryName(expense.category)} • $dateStr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MintSoft)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (expense.sourceApp == "Manual") stringResource(R.string.manual) else expense.sourceApp,
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "− रु ${expense.amountPaisa.formatPaisa()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextInk,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = TextMuted.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDeleteClick)
                )
            }
        }
    }
}
