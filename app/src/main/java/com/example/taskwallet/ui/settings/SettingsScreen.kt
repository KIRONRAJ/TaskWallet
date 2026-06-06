package com.example.taskwallet.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskwallet.data.RecurringPayment
import com.example.taskwallet.ui.components.TaskwalletCard
import com.example.taskwallet.ui.expenses.ExpensesViewModel
import com.example.taskwallet.ui.glassmorphism.GlassCard
import com.example.taskwallet.util.ExportUtils
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SettingsScreen(
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory)
) {
    val recurringPayments by viewModel.recurringPayments.collectAsStateWithLifecycle()
    val expenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    val incomes by viewModel.filteredIncomes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
                color = Color.White
            )
        }
        
        item {
            SectionHeader("Management")
        }
        
        item {
            Text(
                "Recurring Payments",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF34C759),
                fontWeight = FontWeight.Bold
            )
        }

        if (recurringPayments.isEmpty()) {
            item {
                Text("No recurring payments configured.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
            }
        } else {
            items(recurringPayments) { payment ->
                RecurringPaymentItem(payment, onDelete = { viewModel.deleteRecurringPayment(payment) })
            }
        }

        item {
            SectionHeader("Data & General")
        }

        item { SettingItem("Export to CSV", onClick = { ExportUtils.exportToCSV(context, expenses, incomes) }) }
        item { SettingItem("Export to PDF", onClick = { ExportUtils.exportToPDF(context, expenses, incomes) }) }
        item { SettingItem("Profile") }
        item { SettingItem("Notifications") }
        item { SettingItem("Appearance") }
        item { SettingItem("Help & Support") }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = Color.White.copy(alpha = 0.5f),
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun RecurringPaymentItem(payment: RecurringPayment, onDelete: () -> Unit) {
    val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val dateString = sdf.format(Date(payment.nextPaymentDate))

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(payment.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "Rp ${payment.amount} • ${payment.frequency} • Next: $dateString",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF453A))
            }
        }
    }
}

@Composable
fun SettingItem(label: String, onClick: () -> Unit = {}) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
    }
}
