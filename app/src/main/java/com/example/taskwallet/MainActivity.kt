package com.example.taskwallet

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.taskwallet.ui.dashboard.DashboardScreen
import com.example.taskwallet.ui.expenses.CategorizationUtils
import com.example.taskwallet.ui.expenses.ExpensesScreen
import com.example.taskwallet.ui.expenses.ExpensesViewModel
import com.example.taskwallet.ui.expenses.SplitBillScreen
import com.example.taskwallet.ui.hub.BalancesScreen
import com.example.taskwallet.ui.hub.BillsScreen
import com.example.taskwallet.ui.hub.BudgetScreen
import com.example.taskwallet.ui.insights.InsightsScreen
import com.example.taskwallet.ui.scanner.CameraScannerScreen
import com.example.taskwallet.ui.settings.SettingsScreen
import com.example.taskwallet.ui.shopping.ShoppingScreen
import com.example.taskwallet.ui.shopping.ShoppingViewModel
import com.example.taskwallet.ui.tasks.TasksScreen
import com.example.taskwallet.ui.theme.TaskwalletTheme
import com.example.taskwallet.ui.theme.taskwalletTransitionSpec
import com.example.taskwallet.ui.glassmorphism.VibrantBackground
import com.example.taskwallet.util.SecurityManager
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

@Serializable
sealed interface NavKey {
    @Serializable
    data object Dashboard : NavKey
    @Serializable
    data object Expenses : NavKey
    @Serializable
    data object Balances : NavKey
    @Serializable
    data object Bills : NavKey
    @Serializable
    data object Budget : NavKey
    @Serializable
    data object Tasks : NavKey
    @Serializable
    data object Shopping : NavKey
    @Serializable
    data object Settings : NavKey
    @Serializable
    data object CameraScanner : NavKey
    @Serializable
    data object SplitBill : NavKey
}

data class DrawerItem(
    val label: String,
    val icon: ImageVector,
    val key: NavKey
)

val drawerItems = listOf(
    DrawerItem("Home", Icons.Rounded.Home, NavKey.Dashboard),
    DrawerItem("Balances", Icons.Rounded.AccountBalanceWallet, NavKey.Balances),
    DrawerItem("Bills", Icons.AutoMirrored.Rounded.ReceiptLong, NavKey.Bills),
    DrawerItem("Budget", Icons.Rounded.PieChart, NavKey.Budget),
    DrawerItem("Thinking", Icons.Rounded.Lightbulb, NavKey.Tasks),
    DrawerItem("Shopping List", Icons.Rounded.ShoppingCart, NavKey.Shopping),
    DrawerItem("Settings", Icons.Rounded.Settings, NavKey.Settings)
)

class MainActivity : FragmentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        var isUnlocked by mutableStateOf(!SecurityManager.isBiometricAvailable(this))
        
        if (!isUnlocked) {
            SecurityManager.authenticate(this, 
                onSuccess = { isUnlocked = true },
                onError = { /* Keep locked or show error */ }
            )
        }

        setContent {
            TaskwalletTheme {
                if (isUnlocked) {
                    val backStack = remember { mutableStateListOf<NavKey>(NavKey.Dashboard) }
                    val currentKey = if (backStack.isNotEmpty()) backStack.last() else NavKey.Dashboard
                    
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    var showSmartEntry by remember { mutableStateOf(false) }
                    var editingExpense by remember { mutableStateOf<com.example.taskwallet.data.Expense?>(null) }
                    var editingIncome by remember { mutableStateOf<com.example.taskwallet.data.Income?>(null) }

                    val expensesViewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory)
                    val shoppingViewModel: ShoppingViewModel = viewModel(factory = ShoppingViewModel.Factory)
                    
                    val expiringItems by shoppingViewModel.expiringItems.collectAsStateWithLifecycle()
                    var showExpiryDialog by remember { mutableStateOf(false) }
                    var dialogShownThisSession by remember { mutableStateOf(false) }
                    
                    LaunchedEffect(expiringItems) {
                        if (expiringItems.isNotEmpty() && !dialogShownThisSession) {
                            showExpiryDialog = true
                            dialogShownThisSession = true
                        }
                    }

                    if (showExpiryDialog) {
                        ExpiryAlertDialog(
                            items = expiringItems,
                            onDismiss = { showExpiryDialog = false }
                        )
                    }

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                modifier = Modifier.width(300.dp),
                                drawerContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            ) {
                                Spacer(Modifier.height(48.dp))
                                Text(
                                    "Taskwallet",
                                    modifier = Modifier.padding(horizontal = 28.dp),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(24.dp))
                                drawerItems.forEach { item ->
                                    NavigationDrawerItem(
                                        label = { Text(item.label) },
                                        selected = currentKey == item.key,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            if (currentKey != item.key) {
                                                backStack.clear()
                                                backStack.add(item.key)
                                            }
                                        },
                                        icon = { Icon(item.icon, contentDescription = null) },
                                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                    )
                                }
                            }
                        }
                    ) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            topBar = {
                                if (currentKey != NavKey.CameraScanner && currentKey != NavKey.SplitBill) {
                                    CenterAlignedTopAppBar(
                                        title = { Text("Taskwallet", fontWeight = FontWeight.Bold) },
                                        navigationIcon = {
                                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                                            }
                                        },
                                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                                        )
                                    )
                                }
                            },
                            floatingActionButton = {
                                if (currentKey == NavKey.Dashboard || currentKey == NavKey.Expenses || currentKey == NavKey.Balances || currentKey == NavKey.Budget) {
                                    FloatingActionButton(
                                        onClick = { showSmartEntry = true },
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        shape = MaterialTheme.shapes.large
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add")
                                    }
                                }
                            }
                        ) { innerPadding ->
                            VibrantBackground {
                                NavDisplay(
                                    backStack = backStack,
                                    modifier = Modifier.padding(innerPadding),
                                    onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) else finish() },
                                    transitionSpec = taskwalletTransitionSpec()
                                ) { key ->
                                    when (key) {
                                    NavKey.Dashboard -> NavEntry(key) { 
                                        DashboardScreen(onEditIncome = { editingIncome = it }) 
                                    }
                                    NavKey.Expenses -> NavEntry(key) { 
                                        ExpensesScreen(onEditExpense = { editingExpense = it }) 
                                    }
                                    NavKey.Balances -> NavEntry(key) { BalancesScreen() }
                                        NavKey.Bills -> NavEntry(key) { BillsScreen() }
                                        NavKey.Budget -> NavEntry(key) { BudgetScreen() }
                                        NavKey.Tasks -> NavEntry(key) { TasksScreen() }
                                        NavKey.Shopping -> NavEntry(key) { ShoppingScreen() }
                                        NavKey.Settings -> NavEntry(key) { SettingsScreen() }
                                        NavKey.CameraScanner -> NavEntry(key) { 
                                            CameraScannerScreen(onBack = { backStack.removeAt(backStack.lastIndex) }) 
                                        }
                                        NavKey.SplitBill -> NavEntry(key) {
                                            SplitBillScreen(onBack = { backStack.removeAt(backStack.lastIndex) })
                                        }
                                    }
                                }
                            }

                            if (showSmartEntry) {
                                SmartEntryBottomSheet(
                                    onDismiss = { showSmartEntry = false },
                                    onScanRequest = {
                                        showSmartEntry = false
                                        backStack.add(NavKey.CameraScanner)
                                    },
                                    onManualEntry = { name, amount, quantity, isRecurring, frequency, nextDate ->
                                        showSmartEntry = false
                                        if (isRecurring) {
                                            expensesViewModel.addRecurringPayment(name, amount, CategorizationUtils.categorize(name), frequency, nextDate)
                                        } else {
                                            val category = CategorizationUtils.categorize(name)
                                            expensesViewModel.addExpense(amount, category, System.currentTimeMillis(), name, quantity)
                                        }
                                    },
                                    onAddIncome = { source, amount ->
                                        showSmartEntry = false
                                        expensesViewModel.addIncome(source, amount, System.currentTimeMillis())
                                    },
                                    onSplitRequest = {
                                        showSmartEntry = false
                                        backStack.add(NavKey.SplitBill)
                                    }
                                )
                            }

                            editingExpense?.let { expense ->
                                EditExpenseBottomSheet(
                                    expense = expense,
                                    onDismiss = { editingExpense = null },
                                    onSave = { updated ->
                                        expensesViewModel.updateExpense(updated)
                                        editingExpense = null
                                    },
                                    onDelete = {
                                        expensesViewModel.deleteExpense(expense)
                                        editingExpense = null
                                    }
                                )
                            }

                            editingIncome?.let { income ->
                                EditIncomeBottomSheet(
                                    income = income,
                                    onDismiss = { editingIncome = null },
                                    onSave = { updated ->
                                        expensesViewModel.updateIncome(updated)
                                        editingIncome = null
                                    },
                                    onDelete = {
                                        expensesViewModel.deleteIncome(income)
                                        editingIncome = null
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(16.dp))
                            Text("App Locked", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Button(onClick = {
                                SecurityManager.authenticate(this@MainActivity, 
                                    onSuccess = { isUnlocked = true },
                                    onError = { /* Keep locked */ }
                                )
                            }, modifier = Modifier.padding(top = 16.dp)) {
                                Text("Unlock")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartEntryBottomSheet(
    onDismiss: () -> Unit,
    onScanRequest: () -> Unit,
    onManualEntry: (String, Double, Int, Boolean, String, Long) -> Unit,
    onAddIncome: (String, Double) -> Unit,
    onSplitRequest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var mode by remember { mutableStateOf("Main") } // "Main", "Manual", "Income"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        when (mode) {
            "Main" -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Smart Entry",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EntryOptionCard(
                            title = "Scan Bill",
                            icon = Icons.Default.CameraAlt,
                            onClick = onScanRequest,
                            modifier = Modifier.weight(1f)
                        )
                        EntryOptionCard(
                            title = "Manual",
                            icon = Icons.Default.Edit,
                            onClick = { mode = "Manual" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EntryOptionCard(
                            title = "Income",
                            icon = Icons.Default.AddCard,
                            onClick = { mode = "Income" },
                            modifier = Modifier.weight(1f)
                        )
                        EntryOptionCard(
                            title = "Split Bill",
                            icon = Icons.Default.Groups,
                            onClick = onSplitRequest,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            "Manual" -> {
                ManualEntryForm(
                    onBack = { mode = "Main" },
                    onConfirm = onManualEntry
                )
            }
            "Income" -> {
                IncomeEntryForm(
                    onBack = { mode = "Main" },
                    onConfirm = onAddIncome
                )
            }
        }
    }
}

@Composable
fun EntryOptionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.aspectRatio(1.2f),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(8.dp))
                Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntryForm(
    onBack: () -> Unit,
    onConfirm: (String, Double, Int, Boolean, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf(1) }
    var isRecurring by remember { mutableStateOf(false) }
    var frequency by remember { mutableStateOf("Monthly") }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Manual Entry",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Item Name") },
            placeholder = { Text("e.g. Apple") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = amount,
            onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) amount = it },
            label = { Text("Amount") },
            placeholder = { Text("0.00") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Quantity: ", style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = { if (quantity > 1) quantity-- }) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease")
            }
            Text(text = quantity.toString(), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { quantity++ }) {
                Icon(Icons.Default.Add, contentDescription = "Increase")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isRecurring, onCheckedChange = { isRecurring = it })
            Text("Set as Recurring Payment")
        }

        if (isRecurring) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val frequencies = listOf("Weekly", "Monthly", "Yearly")
                var expanded by remember { mutableStateOf(false) }
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = frequency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Frequency") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        frequencies.forEach { freq ->
                            DropdownMenuItem(
                                text = { Text(freq) },
                                onClick = {
                                    frequency = freq
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = MaterialTheme.shapes.extraSmall // Align with text field
                ) {
                    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
                    Text(text = "Next: ${sdf.format(Date(datePickerState.selectedDateMillis ?: System.currentTimeMillis()))}")
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(
                onClick = { 
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && amt > 0) {
                        onConfirm(name, amt, quantity, isRecurring, frequency, datePickerState.selectedDateMillis ?: System.currentTimeMillis())
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun IncomeEntryForm(
    onBack: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    var source by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add Income",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        OutlinedTextField(
            value = source,
            onValueChange = { source = it },
            label = { Text("Source") },
            placeholder = { Text("e.g. Salary") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = amount,
            onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) amount = it },
            label = { Text("Amount") },
            placeholder = { Text("0.00") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(
                onClick = { 
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (source.isNotBlank() && amt > 0) {
                        onConfirm(source, amt)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseBottomSheet(
    expense: com.example.taskwallet.data.Expense,
    onDismiss: () -> Unit,
    onSave: (com.example.taskwallet.data.Expense) -> Unit,
    onDelete: () -> Unit
) {
    var amount by remember { mutableStateOf(expense.amount.toString()) }
    var note by remember { mutableStateOf(expense.note) }
    var category by remember { mutableStateOf(expense.category) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Edit Expense", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = onDelete, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.weight(1f)) {
                    Text("Delete")
                }
                Button(onClick = { 
                    onSave(expense.copy(amount = amount.toDoubleOrNull() ?: expense.amount, note = note, category = category))
                }, modifier = Modifier.weight(1f)) {
                    Text("Save")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditIncomeBottomSheet(
    income: com.example.taskwallet.data.Income,
    onDismiss: () -> Unit,
    onSave: (com.example.taskwallet.data.Income) -> Unit,
    onDelete: () -> Unit
) {
    var amount by remember { mutableStateOf(income.amount.toString()) }
    var source by remember { mutableStateOf(income.source) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Edit Income", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source") }, modifier = Modifier.fillMaxWidth())
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = onDelete, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.weight(1f)) {
                    Text("Delete")
                }
                Button(onClick = { 
                    onSave(income.copy(amount = amount.toDoubleOrNull() ?: income.amount, source = source))
                }, modifier = Modifier.weight(1f)) {
                    Text("Save")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun ExpiryAlertDialog(
    items: List<com.example.taskwallet.data.PantryItem>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(8.dp))
                Text("Pantry Expiry Alert")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("The following items are expiring soon or already expired:")
                items.forEach { item ->
                    Text("• ${item.name} (${item.quantity} units)", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Understood")
            }
        }
    )
}
