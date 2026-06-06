package com.example.taskwallet.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.taskwallet.TaskwalletApplication
import com.example.taskwallet.data.Expense
import com.example.taskwallet.data.Income
import com.example.taskwallet.data.RecurringPayment
import com.example.taskwallet.data.TaskDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class ExpensesViewModel(private val taskDao: TaskDao) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _expenses = taskDao.getAllExpenses()
    val filteredExpenses: StateFlow<List<Expense>> = combine(_expenses, _selectedMonth, _selectedYear) { list, month, year ->
        list.filter { expense ->
            val cal = Calendar.getInstance().apply { timeInMillis = expense.date }
            cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _incomes = taskDao.getAllIncome()
    val filteredIncomes: StateFlow<List<Income>> = combine(_incomes, _selectedMonth, _selectedYear) { list, month, year ->
        list.filter { income ->
            val cal = Calendar.getInstance().apply { timeInMillis = income.date }
            cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recurringPayments: StateFlow<List<RecurringPayment>> = taskDao.getAllRecurringPayments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val weeklyTrends: StateFlow<List<Float>> = _expenses.map { list ->
        val cal = Calendar.getInstance()
        val result = FloatArray(7) { 0f }
        val now = System.currentTimeMillis()
        val sevenDaysAgo = now - (7 * 24 * 60 * 60 * 1000L)
        
        list.filter { it.date in sevenDaysAgo..now }.forEach { expense ->
            cal.timeInMillis = expense.date
            val dayIndex = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Align to Mon-Sun
            result[dayIndex] += expense.amount.toFloat()
        }
        result.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), List(7) { 0f })

    val monthlyTrends: StateFlow<List<Float>> = _expenses.map { list ->
        val cal = Calendar.getInstance()
        val result = FloatArray(12) { 0f }
        val currentYear = cal.get(Calendar.YEAR)
        
        list.filter { 
            cal.timeInMillis = it.date
            cal.get(Calendar.YEAR) == currentYear 
        }.forEach { expense ->
            cal.timeInMillis = expense.date
            result[cal.get(Calendar.MONTH)] += expense.amount.toFloat()
        }
        result.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), List(12) { 0f })

    fun selectMonth(month: Int) {
        _selectedMonth.value = month
    }

    fun selectYear(year: Int) {
        _selectedYear.value = year
    }

    fun addExpense(amount: Double, category: String, date: Long, note: String = "", quantity: Int = 1) {
        viewModelScope.launch {
            taskDao.insertExpense(Expense(amount = amount, category = category, date = date, note = note, quantity = quantity))
        }
    }

    fun addIncome(source: String, amount: Double, date: Long) {
        viewModelScope.launch {
            taskDao.insertIncome(Income(source = source, amount = amount, date = date))
        }
    }

    fun addRecurringPayment(title: String, amount: Double, category: String, frequency: String, nextPaymentDate: Long) {
        viewModelScope.launch {
            taskDao.insertRecurringPayment(
                RecurringPayment(title = title, amount = amount, category = category, frequency = frequency, nextPaymentDate = nextPaymentDate)
            )
        }
    }

    fun deleteRecurringPayment(payment: RecurringPayment) {
        viewModelScope.launch {
            taskDao.deleteRecurringPayment(payment)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            taskDao.updateExpense(expense)
        }
    }

    fun updateIncome(income: Income) {
        viewModelScope.launch {
            taskDao.updateIncome(income)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            taskDao.deleteExpense(expense)
        }
    }

    fun deleteIncome(income: Income) {
        viewModelScope.launch {
            taskDao.deleteIncome(income)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as TaskwalletApplication
                return ExpensesViewModel(application.database.taskDao()) as T
            }
        }
    }
}
