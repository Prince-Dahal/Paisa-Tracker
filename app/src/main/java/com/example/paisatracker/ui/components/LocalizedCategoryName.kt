package com.example.paisatracker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.paisatracker.R

@Composable
fun localizedCategoryName(categoryName: String): String {
    val resourceId = when (categoryName.trim().lowercase()) {
        "personal" -> R.string.category_personal
        "food", "dining", "restaurant" -> R.string.category_food
        "food & dining" -> R.string.category_food_dining
        "groceries" -> R.string.category_groceries
        "shopping" -> R.string.category_shopping
        "clothing" -> R.string.category_clothing
        "bills" -> R.string.category_bills
        "bills & utilities" -> R.string.category_bills_utilities
        "utilities" -> R.string.category_utilities
        "recharge" -> R.string.category_recharge
        "electricity" -> R.string.category_electricity
        "transport" -> R.string.category_transport
        "ride" -> R.string.category_ride
        "fuel" -> R.string.category_fuel
        "travel" -> R.string.category_travel
        "entertainment" -> R.string.category_entertainment
        "movies" -> R.string.category_movies
        "games" -> R.string.category_games
        "health" -> R.string.category_health
        "medical" -> R.string.category_medical
        "pharmacy" -> R.string.category_pharmacy
        "salary" -> R.string.category_salary
        "income" -> R.string.category_income
        "freelance" -> R.string.category_freelance
        "payment" -> R.string.category_payment
        "wallet" -> R.string.category_wallet
        "transfer" -> R.string.category_transfer
        else -> null
    }
    return resourceId?.let { stringResource(it) } ?: categoryName
}
