package com.example.taskwallet.ui.hub

import androidx.compose.foundation.background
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
import com.example.taskwallet.ui.glassmorphism.GlassCard

data class Bill(
    val title: String,
    val amount: String,
    val date: String,
    val status: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

val dummyBills = mapOf(
    "MAR 1 - MAR 7" to listOf(
        Bill("Gas & Electricity", "$1,211.99", "Tue, Mar 3", "PAID", Color(0xFF673AB7), Icons.Rounded.ElectricBolt),
        Bill("Rent Bill", "$1,200", "Fri, Mar 6", "Due", Color(0xFFE91E63), Icons.Rounded.Home),
        Bill("Cellphone", "$73.45", "Fri, Mar 6", "Due", Color(0xFF007AFF), Icons.Rounded.PhoneAndroid)
    ),
    "MAR 8 - MAR 14" to listOf(
        Bill("Netflix", "$13.99", "Tue, Mar 10", "Due", Color(0xFFFF1744), Icons.Rounded.PlayCircle)
    )
)

@Composable
fun BillsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Bills",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(Modifier.height(16.dp))
        
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MARCH", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Row {
                        IconButton(onClick = {}) { Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = Color.White) }
                        IconButton(onClick = {}) { Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White) }
                    }
                }
                
                // Simplified Calendar Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..7).forEach { day ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(day.toString(), color = Color.White)
                            if (day == 3) {
                                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color(0xFF34C759)))
                            }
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
            dummyBills.forEach { (week, bills) ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(week, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f))
                        Text(
                            "$${bills.sumOf { it.amount.replace("$", "").replace(",", "").toDoubleOrNull() ?: 0.0 }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
                items(bills) { bill ->
                    BillItem(bill)
                }
            }
        }
    }
}

@Composable
fun BillItem(bill: Bill) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bill.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(bill.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(bill.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(bill.date, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(bill.amount, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (bill.status == "PAID") Color(0xFF34C759).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        bill.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (bill.status == "PAID") Color(0xFF34C759) else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
