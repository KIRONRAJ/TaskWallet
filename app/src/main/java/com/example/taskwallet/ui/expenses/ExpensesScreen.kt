package com.example.taskwallet.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskwallet.data.Expense
import com.example.taskwallet.ui.components.TaskwalletCard
import com.example.taskwallet.ui.glassmorphism.GlassCard
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpensesScreen(
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory),
    onEditExpense: (Expense) -> Unit = {}
) {
    val expenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    
    val totalSpent = expenses.sumOf { it.amount }
    val purchaseCount = expenses.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HistoryHeader(totalSpent, purchaseCount)
        }
        item {
            Text(
                text = "Recent Purchases",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        if (expenses.isEmpty()) {
            item {
                Text(
                    "No purchases for this period",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        } else {
            items(expenses) { expense ->
                HistoryRow(expense, onClick = { onEditExpense(expense) })
            }
        }
    }
}

@Composable
fun HistoryHeader(totalSpent: Double, purchaseCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        HeaderStat(purchaseCount.toString(), "Purchases")
        HeaderStat("Rp ${String.format(Locale.US, "%.2f", totalSpent)}", "Spent")
        HeaderStat("1d 5h 22m", "Life Burned", color = Color(0xFFFF9500))
    }
}

@Composable
fun HeaderStat(value: String, label: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun HistoryRow(expense: Expense, onClick: () -> Unit) {
    val sdf = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    val dateString = sdf.format(Date(expense.date))

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    getCategoryIcon(expense.category),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (expense.note.isEmpty()) expense.category else expense.note,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF34C759),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Rp ${String.format(Locale.US, "%.2f", expense.amount)} • ${expense.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White.copy(alpha = 0.3f)
            )
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "food" -> Icons.Rounded.Restaurant
        "drinks" -> Icons.Rounded.LocalDrink
        "electronics" -> Icons.Rounded.Computer
        "transport" -> Icons.Rounded.DirectionsCar
        "housing" -> Icons.Rounded.Home
        "entertainment" -> Icons.Rounded.Movie
        else -> Icons.Rounded.MoreHoriz
    }
}
