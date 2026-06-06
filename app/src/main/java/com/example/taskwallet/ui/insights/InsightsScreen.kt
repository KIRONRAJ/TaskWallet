package com.example.taskwallet.ui.insights

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskwallet.ui.analytics.ChartData
import com.example.taskwallet.ui.analytics.DonutChart
import com.example.taskwallet.ui.analytics.ProgressRing
import com.example.taskwallet.ui.analytics.TrendChart
import com.example.taskwallet.ui.dashboard.getCategoryColor
import com.example.taskwallet.ui.expenses.ExpensesViewModel
import com.example.taskwallet.ui.glassmorphism.GlassCard
import java.util.*

@Composable
fun InsightsScreen(
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory)
) {
    val expenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    val incomes by viewModel.filteredIncomes.collectAsStateWithLifecycle()
    val weeklyTrends by viewModel.weeklyTrends.collectAsStateWithLifecycle()
    val monthlyTrends by viewModel.monthlyTrends.collectAsStateWithLifecycle()
    
    val totalSpent = expenses.sumOf { it.amount }
    val totalIncome = incomes.sumOf { it.amount }
    
    val categories = expenses.groupBy { it.category }
    val chartData = categories.map { (category, list) ->
        ChartData(getCategoryColor(category), list.sumOf { it.amount }.toFloat())
    }

    var selectedTrendTab by remember { mutableStateOf(0) } // 0: Weekly, 1: Monthly

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Financial Trends",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row {
                            TextButton(
                                onClick = { selectedTrendTab = 0 },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (selectedTrendTab == 0) Color.White else Color.White.copy(alpha = 0.4f)
                                )
                            ) {
                                Text("Weekly", fontWeight = if (selectedTrendTab == 0) FontWeight.Bold else FontWeight.Normal)
                            }
                            TextButton(
                                onClick = { selectedTrendTab = 1 },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (selectedTrendTab == 1) Color.White else Color.White.copy(alpha = 0.4f)
                                )
                            ) {
                                Text("Monthly", fontWeight = if (selectedTrendTab == 1) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(16.dp))
                    
                    if (selectedTrendTab == 0) {
                        TrendChart(
                            data = weeklyTrends,
                            labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                            modifier = Modifier.fillMaxWidth(),
                            lineColor = Color(0xFF34C759)
                        )
                    } else {
                        TrendChart(
                            data = monthlyTrends,
                            labels = listOf("Jan", "Mar", "May", "Jul", "Sep", "Nov"),
                            modifier = Modifier.fillMaxWidth(),
                            lineColor = Color(0xFFFF9500)
                        )
                    }
                }
            }
        }

        if (expenses.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Expense Categories",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(24.dp))
                        DonutChart(
                            data = chartData,
                            modifier = Modifier.size(200.dp),
                            thickness = 32.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Overall",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "Rp ${String.format(Locale.US, "%.2f", totalSpent)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Budget Tracking",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BudgetCard(
                    category = "Overall Budget",
                    spent = totalSpent,
                    budget = totalIncome.coerceAtLeast(totalSpent).coerceAtLeast(1.0),
                    color = Color(0xFF34C759),
                    modifier = Modifier.fillMaxWidth()
                )
                
                if (categories.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        categories.entries.take(2).forEach { (category, list) ->
                            val catTotal = list.sumOf { it.amount }
                            BudgetCard(
                                category = category,
                                spent = catTotal,
                                budget = (totalIncome / categories.size).coerceAtLeast(catTotal).coerceAtLeast(1.0),
                                color = getCategoryColor(category),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetCard(
    category: String,
    spent: Double,
    budget: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (budget > 0) (spent / budget).toFloat().coerceIn(0f, 1f) else 0f
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = category,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(16.dp))
            ProgressRing(
                progress = progress,
                color = color,
                trackColor = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.size(80.dp),
                thickness = 8.dp
            ) {
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Rp ${spent.toInt()} / Rp ${budget.toInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
