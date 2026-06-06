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
import androidx.compose.ui.unit.sp
import com.example.taskwallet.ui.glassmorphism.GlassCard

data class Account(
    val name: String,
    val bank: String,
    val balance: String,
    val user: String,
    val color: Color
)

val dummyAccounts = mapOf(
    "CASH & CHECKING" to listOf(
        Account("Jenn's Checking", "Citi", "$3,277", "Jenn", Color(0xFF007AFF)),
        Account("Steve's Checking", "PNC", "$2,459", "Steve", Color(0xFFFF9500))
    ),
    "CARDS" to listOf(
        Account("Joint Credit Card", "Bank of America", "-$928", "Joint", Color(0xFFE91E63))
    ),
    "SAVINGS & INVESTMENTS" to listOf(
        Account("Home Savings", "Chase", "$42,045", "Joint", Color(0xFF34C759)),
        Account("Jenn's Savings", "PNC", "$8,425", "Jenn", Color(0xFF007AFF))
    )
)

@Composable
fun BalancesScreen() {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("Individual", "All", "Joint")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Balances",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(Modifier.height(16.dp))
        
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    filters.forEach { filter ->
                        TextButton(
                            onClick = { selectedFilter = filter },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (selectedFilter == filter) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.6f)
                            )
                        ) {
                            Text(filter, fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar("J", Color(0xFFFF9500))
                    Spacer(Modifier.width(16.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("All", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("12 Accounts", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(Modifier.width(16.dp))
                    UserAvatar("S", Color(0xFF007AFF))
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            dummyAccounts.forEach { (category, accounts) ->
                item {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(accounts) { account ->
                    AccountItem(account)
                }
            }
        }
    }
}

@Composable
fun UserAvatar(initial: String, color: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(initial, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AccountItem(account: Account) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(account.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = account.color)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(account.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(account.bank, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    account.balance,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (account.balance.startsWith("-")) MaterialTheme.colorScheme.error else Color.White
                )
                Text(account.user, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
            }
        }
    }
}
