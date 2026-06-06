package com.example.taskwallet.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.taskwallet.TaskwalletApplication
import com.example.taskwallet.data.PantryItem
import com.example.taskwallet.data.ShoppingItem
import com.example.taskwallet.data.TaskDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ShoppingViewModel(private val taskDao: TaskDao) : ViewModel() {

    val shoppingItems: StateFlow<List<ShoppingItem>> = taskDao.getAllShoppingItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val pantryItems: StateFlow<List<PantryItem>> = taskDao.getAllPantryItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val expiringItems: StateFlow<List<PantryItem>> = pantryItems.map { list ->
        val currentTime = System.currentTimeMillis()
        list.filter { item ->
            val expiry = item.expiryDate ?: return@filter false
            val alertTime = item.alertDaysBefore * 24 * 60 * 60 * 1000L
            expiry <= currentTime + alertTime
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val allExpenses = taskDao.getAllExpenses()

    val estimatedTotal: StateFlow<Double> = combine(shoppingItems, allExpenses) { items, expenses ->
        val unpurchased = items.filter { !it.isChecked }
        unpurchased.sumOf { item ->
            // Calculate average price from expenses matching the name (case insensitive)
            val matchingExpenses = expenses.filter { it.note.equals(item.name, ignoreCase = true) || it.category.equals(item.name, ignoreCase = true) }
            if (matchingExpenses.isNotEmpty()) {
                (matchingExpenses.sumOf { it.amount } / matchingExpenses.sumOf { it.quantity }) * item.quantity
            } else {
                (item.price ?: 0.0) * item.quantity
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addItem(name: String, quantity: Int = 1) {
        viewModelScope.launch {
            taskDao.insertShoppingItem(ShoppingItem(name = name, quantity = quantity))
        }
    }

    fun addPantryItem(name: String, quantity: Int, expiryDate: Long?, location: String, alertDays: Int) {
        viewModelScope.launch {
            taskDao.insertPantryItem(
                PantryItem(
                    name = name, 
                    quantity = quantity, 
                    expiryDate = expiryDate, 
                    location = location, 
                    alertDaysBefore = alertDays
                )
            )
        }
    }

    fun toggleItemCheck(item: ShoppingItem) {
        viewModelScope.launch {
            val newItem = item.copy(isChecked = !item.isChecked)
            taskDao.updateShoppingItem(newItem)
            
            if (newItem.isChecked) {
                // Move to pantry (defaulting to Cupboard if bought from list)
                val existingPantryItem = taskDao.getPantryItemByName(newItem.name)
                if (existingPantryItem != null) {
                    taskDao.updatePantryItem(existingPantryItem.copy(quantity = existingPantryItem.quantity + newItem.quantity))
                } else {
                    taskDao.insertPantryItem(PantryItem(name = newItem.name, quantity = newItem.quantity))
                }
            }
        }
    }

    fun markAsFinished(pantryItem: PantryItem) {
        viewModelScope.launch {
            // Move back to shopping list
            taskDao.insertShoppingItem(ShoppingItem(name = pantryItem.name, quantity = 1, isChecked = false))
            taskDao.deletePantryItem(pantryItem)
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            taskDao.deleteShoppingItem(item)
        }
    }

    fun deletePantryItem(item: PantryItem) {
        viewModelScope.launch {
            taskDao.deletePantryItem(item)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as TaskwalletApplication
                return ShoppingViewModel(application.database.taskDao()) as T
            }
        }
    }
}
