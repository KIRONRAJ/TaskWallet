package com.example.taskwallet.ui.shopping

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskwallet.data.PantryItem
import com.example.taskwallet.data.ShoppingItem
import com.example.taskwallet.ui.components.TaskwalletCard
import com.example.taskwallet.ui.glassmorphism.GlassCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ShoppingScreen(
    viewModel: ShoppingViewModel = viewModel(factory = ShoppingViewModel.Factory)
) {
    val shoppingItems by viewModel.shoppingItems.collectAsStateWithLifecycle()
    val pantryItems by viewModel.pantryItems.collectAsStateWithLifecycle()
    val estimatedTotal by viewModel.estimatedTotal.collectAsStateWithLifecycle()
    
    var selectedTab by remember { mutableStateOf(0) } // 0: Shopping, 1: Pantry

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Shopping List",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = Color.White
                )
            },
            divider = {}
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Shopping") },
                icon = { Icon(Icons.Rounded.ShoppingCart, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Pantry") },
                icon = { Icon(Icons.Rounded.Kitchen, contentDescription = null) }
            )
        }

        Spacer(Modifier.height(16.dp))

        if (selectedTab == 0) {
            ShoppingListContent(
                items = shoppingItems,
                estimatedTotal = estimatedTotal,
                onAdd = { viewModel.addItem("New Item") },
                onToggle = { viewModel.toggleItemCheck(it) },
                onDelete = { viewModel.deleteItem(it) }
            )
        } else {
            PantryContent(
                items = pantryItems,
                onFinished = { viewModel.markAsFinished(it) },
                onDelete = { viewModel.deletePantryItem(it) },
                onAddPantryItem = { name, qty, expiry, loc, alert -> 
                    viewModel.addPantryItem(name, qty, expiry, loc, alert) 
                }
            )
        }
    }
}

@Composable
fun ShoppingListContent(
    items: List<ShoppingItem>,
    estimatedTotal: Double,
    onAdd: () -> Unit,
    onToggle: (ShoppingItem) -> Unit,
    onDelete: (ShoppingItem) -> Unit
) {
    val expiredItems = items.filter { it.isExpiredFromPantry }
    val regularItems = items.filter { !it.isExpiredFromPantry }

    Column {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Estimated Bill", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("Rp ${String.format(Locale.US, "%.2f", estimatedTotal)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD700))
            }
        }
        
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (expiredItems.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    Text(
                        "Expired from Pantry",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFFF453A),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(expiredItems) { item ->
                    ShoppingItemCard(
                        item = item,
                        onToggle = { onToggle(item) },
                        onDelete = { onDelete(item) }
                    )
                }
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.2f))
                }
            }

            item {
                QuickAddShoppingCard(onAdd = onAdd)
            }
            items(regularItems) { item ->
                ShoppingItemCard(
                    item = item,
                    onToggle = { onToggle(item) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}

@Composable
fun PantryContent(
    items: List<PantryItem>,
    onFinished: (PantryItem) -> Unit,
    onDelete: (PantryItem) -> Unit,
    onAddPantryItem: (String, Int, Long?, String, Int) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddPantryItemDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, qty, expiry, loc, alert ->
                onAddPantryItem(name, qty, expiry, loc, alert)
                showAddDialog = false
            }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            GlassCard(
                modifier = Modifier
                    .aspectRatio(1f)
                    .fillMaxWidth()
                    .clickable { showAddDialog = true }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Add to Pantry",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        items(items) { item ->
            PantryItemCard(
                item = item,
                onFinished = { onFinished(item) },
                onDelete = { onDelete(item) }
            )
        }
    }
}

@Composable
fun QuickAddShoppingCard(onAdd: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .clickable { onAdd() }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Quick Add",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ShoppingItemCard(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (item.isChecked) Color.White.copy(alpha = 0.3f) else Color(0xFFFFD700),
                    modifier = Modifier.size(16.dp)
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "Delete",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                color = if (item.isChecked) Color.White.copy(alpha = 0.4f) else Color.White
            )
            Text(
                text = "Qty: ${item.quantity}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (item.isExpiredFromPantry) "EXPIRED" else "SHOPPING",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isExpiredFromPantry) Color(0xFFFF453A) else Color.White.copy(alpha = 0.4f)
                )
                Text(
                    text = if (item.isChecked) "Purchased" else "Buy",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isChecked) Color.White.copy(alpha = 0.4f) else Color(0xFF34C759),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PantryItemCard(
    item: PantryItem,
    onFinished: () -> Unit,
    onDelete: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val expiryString = item.expiryDate?.let { sdf.format(Date(it)) } ?: "No date"
    val isExpiringSoon = item.expiryDate?.let { it <= System.currentTimeMillis() + (item.alertDaysBefore * 24 * 60 * 60 * 1000L) } ?: false
    val isExpired = item.expiryDate?.let { it <= System.currentTimeMillis() } ?: false

    GlassCard(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = {},
                    label = { Text(item.location, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = { Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(12.dp)) },
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = Color.White,
                        leadingIconContentColor = Color.White,
                        containerColor = Color.White.copy(alpha = 0.1f)
                    ),
                    border = null
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "Delete",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isExpired) Color(0xFFFF453A) else Color.White
            )
            Text(
                text = "Stock: ${item.quantity}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF34C759),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Exp: $expiryString",
                style = MaterialTheme.typography.labelSmall,
                color = if (isExpiringSoon) Color(0xFFFF453A) else Color.White.copy(alpha = 0.6f)
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onFinished,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(0.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isExpired) Color(0xFFFF453A).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                    contentColor = if (isExpired) Color(0xFFFF453A) else Color.White
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isExpired) "Restock" else "Finished", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPantryItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Long?, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var expiryDate by remember { mutableStateOf<Long?>(null) }
    var location by remember { mutableStateOf("Cupboard") }
    var alertDays by remember { mutableStateOf("3") }
    
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Pantry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { if (it.all { c -> c.isDigit() }) qty = it },
                        label = { Text("Qty") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = alertDays,
                        onValueChange = { if (it.all { c -> c.isDigit() }) alertDays = it },
                        label = { Text("Alert Days") },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Text("Location", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Fridge", "Freezer", "Cupboard").forEach { loc ->
                        FilterChip(
                            selected = location == loc,
                            onClick = { location = loc },
                            label = { Text(loc) }
                        )
                    }
                }
                
                Button(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
                    Text(expiryDate?.let { "Exp: ${sdf.format(Date(it))}" } ?: "Set Expiry Date")
                }
            }
        },
        confirmButton = {
            Button(onClick = { 
                if (name.isNotBlank()) {
                    onConfirm(name, qty.toIntOrNull() ?: 1, expiryDate, location, alertDays.toIntOrNull() ?: 3)
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    expiryDate = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
