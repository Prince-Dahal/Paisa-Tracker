package com.example.paisatracker.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paisatracker.formatPaisa
import com.example.paisatracker.ui.theme.CategoryBills
import com.example.paisatracker.ui.theme.CategoryEntertainment
import com.example.paisatracker.ui.theme.CategoryFood
import com.example.paisatracker.ui.theme.CategoryHealth
import com.example.paisatracker.ui.theme.CategoryOther
import com.example.paisatracker.ui.theme.CategorySalary
import com.example.paisatracker.ui.theme.CategoryShopping
import com.example.paisatracker.ui.theme.CategoryTransport
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.MintAccent
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted
import com.example.paisatracker.ui.theme.TextSubtle

/**
 * Premium Button with Gradient & Scale micro-interaction.
 */
@Composable
fun PaisaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Default.Add,
    enabled: Boolean = true,
    containerColor: Color = ForestPrimary,
    contentColor: Color = Color.White
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(54.dp)
            .bounceClick(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Modern Custom Input Field with glass background.
 */
@Composable
fun PaisaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    isError: Boolean = false,
    textStyle: TextStyle = TextStyle(color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Medium)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Black) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = TextSubtle) },
        leadingIcon = if (leadingIcon != null) {
            { Icon(leadingIcon, contentDescription = null, tint = ForestPrimary, modifier = Modifier.size(20.dp)) }
        } else null,
        singleLine = singleLine,
        isError = isError,
        textStyle = textStyle,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color(0xFFFAFBF9),
            focusedBorderColor = ForestPrimary,
            unfocusedBorderColor = Color(0xFFE2E8F0),
            focusedLabelColor = Color.Black,
            unfocusedLabelColor = Color.Black,
            cursorColor = Color.Black
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Animated Currency Amount with rolling slide animation.
 */
@Composable
fun AnimatedAmountText(
    amountPaisa: Long,
    modifier: Modifier = Modifier,
    prefix: String = "रु ",
    textStyle: TextStyle = MaterialTheme.typography.displayMedium.copy(color = TextInk, fontWeight = FontWeight.Bold)
) {
    AnimatedContent(
        targetState = amountPaisa,
        transitionSpec = {
            if (targetState > initialState) {
                (slideInVertically { height -> height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> -height } + fadeOut())
            } else {
                (slideInVertically { height -> -height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> height } + fadeOut())
            }.using(SizeTransform(clip = false))
        },
        label = "AmountAnimation"
    ) { targetAmount ->
        Text(
            text = "$prefix${targetAmount.formatPaisa()}",
            style = textStyle,
            modifier = modifier
        )
    }
}

/**
 * Category Icon & Color Resolver.
 */
fun getCategoryDetails(category: String): Pair<ImageVector, Color> {
    return when (category.lowercase()) {
        "food", "groceries", "restaurant", "dining" -> Pair(Icons.Default.Restaurant, CategoryFood)
        "shopping", "clothing" -> Pair(Icons.Default.ShoppingCart, CategoryShopping)
        "bills", "utilities", "recharge", "electricity" -> Pair(Icons.Default.Receipt, CategoryBills)
        "transport", "ride", "fuel", "travel" -> Pair(Icons.Default.DirectionsCar, CategoryTransport)
        "entertainment", "movies", "games" -> Pair(Icons.Default.Movie, CategoryEntertainment)
        "salary", "income", "freelance" -> Pair(Icons.Default.Work, CategorySalary)
        "health", "medical", "pharmacy" -> Pair(Icons.Default.MedicalServices, CategoryHealth)
        "payment", "wallet", "transfer" -> Pair(Icons.Default.Payments, MintAccent)
        else -> Pair(Icons.Default.Category, CategoryOther)
    }
}

/**
 * Category Badge Icon Pill.
 */
@Composable
fun CategoryBadge(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val (icon, color) = getCategoryDetails(category)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = localizedCategoryName(category),
            tint = color,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/**
 * Filter Chip.
 */
@Composable
fun PaisaFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) ForestPrimary else Color.White
    val textColor = if (selected) Color.White else TextMuted
    val borderColor = if (selected) ForestPrimary else Color(0xFFE2E8F0)

    Box(
        modifier = modifier
            .bounceClick(onClick = onClick)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
