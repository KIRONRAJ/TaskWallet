package com.example.taskwallet.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.taskwallet.ui.analytics.ChartData
import com.example.taskwallet.ui.analytics.DonutChart
import com.example.taskwallet.ui.glassmorphism.GlassCard

data class BudgetCategory(
    val title: String,
    val spent: String,
    val left: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val subNote: String = ""
)

val dummyBudgets = listOf(
    BudgetCategory("Date Nights", "$368", "$132 left", Color(0xFF007AFF), Icons.Rounded.Restaurant, "Pizza Squared, Comedy Club, Movies..."),
    BudgetCategory("Home & Utilities", "$1,425", "$325 left", Color(0xFFFF9500), Icons.Rounded.Home, "Rent Check, Gas & Electricity..."),
    BudgetCategory("Shopping & Fun", "$685", "$185 left", Color(0xFFE91E63), Icons.Rounded.ShoppingBag, "Running Shoes, Decorations..."),
    BudgetCategory("Getting Around", "$352", "$148 left", Color(0xFF673AB7), Icons.Rounded.DirectionsBus, "Bus Fare, Gasoline, Parking...")
)

@Composable
fun BudgetScreen() {
    val chartData = dummyBudgets.map { ChartData(it.color, it.spent.replace("$", "").replace(",", "").toFloat()) }
    var selectedCategory by remember { mutableStateOf<BudgetCategory?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Budget",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(Modifier.height(16.dp))
        
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DonutChart(
                    data = chartData,
                    modifier = Modifier
                        .size(200.dp)
                        .clickable { /* Simulate drill down */ },
                    thickness = 32.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("We spent", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                        Text("$2,622", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("March", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("March", "Joint Account", "Spending").forEach { filter ->
                        Surface(
                            shape = CircleShape,
                            color = if (filter == "Joint Account") Color(0xFFFF1744) else Color.White.copy(alpha = 0.1f),
                            modifier = Modifier.clickable {}
                        ) {
                            Text(
                                filter,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            items(dummyBudgets) { budget ->
                BudgetItem(budget, onClick = { selectedCategory = budget })
            }
        }
    }

    if (selectedCategory != null) {
        AlertDialog(
            onDismissRequest = { selectedCategory = null },
            title = { Text("Drill-down: ${selectedCategory?.title}") },
            text = { Text("Showing transactions for ${selectedCategory?.title} in March.") },
            confirmButton = {
                Button(onClick = { selectedCategory = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun BudgetItem(budget: BudgetCategory, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(budget.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(budget.icon, contentDescription = null, tint = budget.color)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(budget.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                if (budget.subNote.isNotEmpty()) {
                    Text(budget.subNote, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f), maxLines = 1)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(budget.spent, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(budget.left, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
            }
        }
    }
}
