package com.example.taskwallet.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskwallet.data.Expense
import com.example.taskwallet.data.Income
import com.example.taskwallet.data.RecurringPayment
import com.example.taskwallet.ui.analytics.ProgressRing
import com.example.taskwallet.ui.expenses.ExpensesViewModel
import com.example.taskwallet.ui.glassmorphism.GlassCard
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory),
    onEditIncome: (Income) -> Unit = {}
) {
    val expenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    val incomes by viewModel.filteredIncomes.collectAsStateWithLifecycle()
    val recurringPayments by viewModel.recurringPayments.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    
    val totalSpent = expenses.sumOf { it.amount }
    val totalIncome = incomes.sumOf { it.amount }
    val remainingBalance = totalIncome - totalSpent
    val balanceProgress = if (totalIncome > 0) (remainingBalance / totalIncome).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GreetingSection()
        }
        item {
            MonthYearSelector(
                month = selectedMonth,
                year = selectedYear,
                onMonthChange = { viewModel.selectMonth(it) },
                onYearChange = { viewModel.selectYear(it) }
            )
        }
        item {
            FinancialSummaryCard(totalIncome, totalSpent, remainingBalance, balanceProgress)
        }
        item {
            UpcomingPaymentsSection(recurringPayments)
        }
        
        if (incomes.isNotEmpty()) {
            item {
                IncomeSummarySection(incomes, onEditIncome)
            }
        }

        item {
            SpendingBreakdownSection(expenses)
        }
    }
}

@Composable
fun IncomeSummarySection(incomes: List<Income>, onEdit: (Income) -> Unit) {
    Column {
        Text(
            text = "Income Details",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                incomes.forEach { income ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEdit(income) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(income.source, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            val sdf = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }
                            Text(sdf.format(Date(income.date)), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                        }
                        Text("Rp ${String.format(Locale.US, "%.2f", income.amount)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color(0xFF34C759))
                    }
                    if (income != incomes.last()) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    }
                }
            }
        }
    }
}

@Composable
fun MonthYearSelector(
    month: Int,
    year: Int,
    onMonthChange: (Int) -> Unit,
    onYearChange: (Int) -> Unit
) {
    val monthNames = DateFormatSymbols().months
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = {
            if (month == 0) {
                onMonthChange(11)
                onYearChange(year - 1)
            } else {
                onMonthChange(month - 1)
            }
        }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = "Prev", modifier = Modifier.size(16.dp), tint = Color.White)
        }
        
        Text(
            text = "${monthNames[month]} $year",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        IconButton(onClick = {
            if (month == 11) {
                onMonthChange(0)
                onYearChange(year + 1)
            } else {
                onMonthChange(month + 1)
            }
        }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = "Next", modifier = Modifier.size(16.dp), tint = Color.White)
        }
    }
}

@Composable
fun GreetingSection() {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Schedule,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Good Afternoon",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Text(
            text = "Time is the one currency you cannot borrow.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun FinancialSummaryCard(income: Double, spent: Double, balance: Double, progress: Float) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Remaining Balance",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "Rp ${String.format(Locale.US, "%.2f", balance)}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (balance >= 0) Color.White else Color(0xFFFF453A)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Income: Rp ${String.format(Locale.US, "%.2f", income)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = "Spent: Rp ${String.format(Locale.US, "%.2f", spent)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
            
            ProgressRing(
                progress = progress,
                modifier = Modifier.size(80.dp),
                thickness = 8.dp,
                color = if (progress > 0.2f) Color(0xFF34C759) else Color(0xFFFF453A),
                trackColor = Color.White.copy(alpha = 0.1f),
                centerContent = {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            )
        }
    }
}

@Composable
fun UpcomingPaymentsSection(payments: List<RecurringPayment>) {
    if (payments.isEmpty()) return
    
    val now = System.currentTimeMillis()
    val upcoming = payments.filter { it.nextPaymentDate >= now }.sortedBy { it.nextPaymentDate }
    val sdf = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = Color(0xFFFF9500),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Upcoming Payments",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (upcoming.isEmpty()) {
                Text("No upcoming payments.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
            } else {
                upcoming.take(2).forEach { payment ->
                    GlassCard(
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(payment.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Rp ${payment.amount}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text(
                                "Next: ${sdf.format(Date(payment.nextPaymentDate))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFF9500)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpendingBreakdownSection(expenses: List<Expense>) {
    val categories = expenses.groupBy { it.category }
    val total = expenses.sumOf { it.amount }.coerceAtLeast(1.0)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.PieChart,
                    contentDescription = null,
                    tint = Color(0xFF34C759),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Spending Breakdown",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            TextButton(onClick = { }) {
                Text("See All", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (expenses.isEmpty()) {
                    Text(
                        "No data for this month",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                } else {
                    categories.forEach { (category, list) ->
                        val catTotal = list.sumOf { it.amount }
                        val percentage = (catTotal / total * 100).toInt()
                        SpendingItem(
                            category,
                            "Rp ${String.format(Locale.US, "%.2f", catTotal)}",
                            "$percentage%",
                            getCategoryColor(category)
                        )
                        if (category != categories.keys.last()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }
    }
}

fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "food" -> Color(0xFFFF2D55)
        "drinks" -> Color(0xFFFF2D55)
        "electronics" -> Color(0xFF5856D6)
        "transport" -> Color(0xFF34C759)
        "housing" -> Color(0xFFFF9500)
        "entertainment" -> Color(0xFFAF52DE)
        else -> Color(0xFF8E8E93)
    }
}

@Composable
fun SpendingItem(label: String, amount: String, percentage: String, dotColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, shape = CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            color = Color.White
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = percentage,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}
