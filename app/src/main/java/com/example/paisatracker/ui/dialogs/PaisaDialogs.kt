package com.example.paisatracker.ui.dialogs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paisatracker.PaymentNotificationParser
import com.example.paisatracker.R
import com.example.paisatracker.ui.components.PaisaButton
import com.example.paisatracker.ui.components.PaisaFilterChip
import com.example.paisatracker.ui.components.PaisaTextField
import com.example.paisatracker.ui.components.localizedCategoryName
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted

@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, amountPaisa: Long, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Personal") }

    val parsedPaisa = remember(amountText) {
        PaymentNotificationParser.rupeesToPaisa(amountText)
    }

    val categories = listOf("Personal", "Food", "Shopping", "Bills", "Transport", "Entertainment", "Health", "Payment")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.add_new_expense),
                style = MaterialTheme.typography.titleLarge,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PaisaTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = stringResource(R.string.expense_title),
                    placeholder = stringResource(R.string.expense_placeholder),
                    leadingIcon = Icons.Default.AddCard
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { char -> char.isDigit() || char == '.' } },
                    label = { Text(stringResource(R.string.amount_rupees)) },
                    leadingIcon = { Text("रु ", color = ForestPrimary, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    textStyle = TextStyle(color = TextInk, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFFAFBF9),
                        focusedBorderColor = ForestPrimary,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedLabelColor = ForestPrimary,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = ForestPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.category),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextInk,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        PaisaFilterChip(
                            text = localizedCategoryName(cat),
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }
        },
        confirmButton = {
            val canSave = title.isNotBlank() && parsedPaisa != null && parsedPaisa > 0L
            PaisaButton(
                text = stringResource(R.string.save_expense),
                onClick = {
                    if (canSave) {
                        onSave(title.trim(), parsedPaisa!!, selectedCategory)
                    }
                },
                enabled = canSave
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TextMuted, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(26.dp),
        containerColor = Color.White
    )
}

@Composable
fun MonthlyBudgetDialog(
    currentBudgetPaisa: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var amountText by remember(currentBudgetPaisa) {
        mutableStateOf(currentBudgetPaisa.toRupeesInput())
    }

    val parsedPaisa = remember(amountText) {
        PaymentNotificationParser.rupeesToPaisa(amountText)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.set_monthly_budget),
                style = MaterialTheme.typography.titleLarge,
                color = TextInk,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.budget_dialog_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { char -> char.isDigit() || char == '.' } },
                    label = { Text(stringResource(R.string.budget_rupees)) },
                    leadingIcon = { Text("रु ", color = ForestPrimary, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    textStyle = TextStyle(color = TextInk, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFFAFBF9),
                        focusedBorderColor = ForestPrimary,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedLabelColor = ForestPrimary,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = ForestPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val canSave = parsedPaisa != null && parsedPaisa > 0L
            PaisaButton(
                text = stringResource(R.string.save_goal),
                onClick = {
                    if (canSave) {
                        onSave(parsedPaisa!!)
                    }
                },
                enabled = canSave
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TextMuted, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(26.dp),
        containerColor = Color.White
    )
}

private fun Long.toRupeesInput(): String {
    val rupees = this / 100
    val paisa = this % 100
    return if (paisa == 0L) rupees.toString() else "$rupees.${paisa.toString().padStart(2, '0')}"
}
