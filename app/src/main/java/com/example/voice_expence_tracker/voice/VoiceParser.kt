package com.example.voice_expence_tracker.voice
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.text.SimpleDateFormat
import java.util.Date

data class ParsedExpense(
    val amount: Double,
    val category: String,
    val description: String,
    val date: String
)

fun parseExpenseInput(input: String): ParsedExpense {
    val text = input.lowercase()

    // find first numeric token (supports 200, 200.5)
    val amountRegex = Regex("(\\d+[,.]?\\d*)")
    val amountMatch = amountRegex.find(text)
    val amount = amountMatch?.value?.replace(",", ".")?.toDoubleOrNull() ?: 0.0

    val categories = listOf("food", "shopping", "health", "transport", "rent", "travel", "bills", "groceries")
    var category = "Other"
    for (c in categories) {
        if (text.contains(c)) {
            category = c.replaceFirstChar { it.uppercase() }
            break
        }
    }

    val date = try {
        LocalDate.now().format(DateTimeFormatter.ISO_DATE)
    } catch (e: Exception) {
        SimpleDateFormat("yyyy-MM-dd").format(Date())
    }

    return ParsedExpense(amount = amount, category = category, description = input, date = date)
}