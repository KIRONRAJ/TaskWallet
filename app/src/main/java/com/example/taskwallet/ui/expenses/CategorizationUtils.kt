package com.example.taskwallet.ui.expenses

object CategorizationUtils {
    private val categoryMap = mapOf(
        "apple" to "Food",
        "banana" to "Food",
        "milk" to "Food",
        "bread" to "Food",
        "coffee" to "Drinks",
        "tea" to "Drinks",
        "soda" to "Drinks",
        "water" to "Drinks",
        "bus" to "Transport",
        "taxi" to "Transport",
        "uber" to "Transport",
        "fuel" to "Transport",
        "gas" to "Transport",
        "rent" to "Housing",
        "electricity" to "Housing",
        "internet" to "Housing",
        "cinema" to "Entertainment",
        "movie" to "Entertainment",
        "netflix" to "Entertainment",
        "game" to "Entertainment",
        "phone" to "Electronics",
        "laptop" to "Electronics",
        "camera" to "Electronics"
    )

    fun categorize(itemName: String): String {
        val lowerName = itemName.lowercase()
        for ((key, category) in categoryMap) {
            if (lowerName.contains(key)) {
                return category
            }
        }
        return "Other"
    }
}
