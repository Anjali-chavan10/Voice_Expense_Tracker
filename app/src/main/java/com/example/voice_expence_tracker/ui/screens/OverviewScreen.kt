package com.example.voice_expence_tracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.voice_expence_tracker.data.remote.ExpenseDto
import com.example.voice_expence_tracker.ui.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

// ---------- Category visual mapping (shared look across the app) ----------

data class CategoryStyle(val emoji: String, val color: Color)

fun categoryStyle(category: String): CategoryStyle = when (category.lowercase()) {
    "food" -> CategoryStyle("🍔", Color(0xFFFF7043))
    "transport" -> CategoryStyle("🚕", Color(0xFF26A69A))
    "shopping" -> CategoryStyle("🛍", Color(0xFFAB47BC))
    "health" -> CategoryStyle("🏥", Color(0xFFEF5350))
    "education" -> CategoryStyle("📚", Color(0xFF5C6BC0))
    "bills" -> CategoryStyle("💡", Color(0xFFFFB300))
    "groceries" -> CategoryStyle("🛒", Color(0xFF26C6DA))
    "travel" -> CategoryStyle("✈️", Color(0xFF42A5F5))
    else -> CategoryStyle("📦", Color(0xFF8D6E63))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(viewModel: ExpenseViewModel = viewModel()) {
    val expenses by viewModel.expenses.collectAsState()
    val isLoading by viewModel.isLoadingList.collectAsState()

    val today = LocalDate.now()

    // ---- Derived totals (today / week / month) ----
    val todayTotal = remember(expenses) {
        expenses.filter { parseDate(it.date) == today }.sumOf { it.amount }
    }
    val weekTotal = remember(expenses) {
        val weekStart = today.minusDays(6)
        expenses.filter { d -> parseDate(d.date)?.let { it >= weekStart && it <= today } == true }
            .sumOf { it.amount }
    }
    val monthTotal = remember(expenses) {
        expenses.filter { d ->
            parseDate(d.date)?.let { it.month == today.month && it.year == today.year } == true
        }.sumOf { it.amount }
    }

    // ---- Category breakdown for pie chart ----
    val categoryTotals = remember(expenses) {
        expenses.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    // ---- Monthly totals for bar chart (last 6 months) ----
    val monthlyTotals = remember(expenses) {
        val months = (5 downTo 0).map { YearMonth.from(today).minusMonths(it.toLong()) }
        months.map { ym ->
            val label = ym.month.getDisplayName(JTextStyle.SHORT, Locale.getDefault())
            val total = expenses.filter { d ->
                parseDate(d.date)?.let { YearMonth.from(it) == ym } == true
            }.sumOf { it.amount }
            label to total
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("📊 Overview") }) },
        containerColor = Color(0xFFF6F5FA)
    ) { padding ->
        if (isLoading && expenses.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (expenses.isEmpty()) {
            EmptyOverviewState(modifier = Modifier.padding(padding).fillMaxSize())
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ---------- Expense Summary ----------
            item {
                Text("Expense Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryPill(
                        modifier = Modifier.weight(1f),
                        label = "Today",
                        amount = todayTotal,
                        gradient = listOf(Color(0xFF6A11CB), Color(0xFF8E54E9))
                    )
                    SummaryPill(
                        modifier = Modifier.weight(1f),
                        label = "This Week",
                        amount = weekTotal,
                        gradient = listOf(Color(0xFF2575FC), Color(0xFF6A11CB))
                    )
                    SummaryPill(
                        modifier = Modifier.weight(1f),
                        label = "This Month",
                        amount = monthTotal,
                        gradient = listOf(Color(0xFF11998E), Color(0xFF38EF7D))
                    )
                }
            }

            // ---------- Pie Chart: Categories ----------
            if (categoryTotals.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("Spending by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryPieChart(
                                    data = categoryTotals,
                                    modifier = Modifier.size(140.dp)
                                )
                                Spacer(modifier = Modifier.width(20.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val total = categoryTotals.sumOf { it.second }
                                    categoryTotals.take(5).forEach { (cat, amt) ->
                                        val style = categoryStyle(cat)
                                        val pct = if (total > 0) (amt / total * 100) else 0.0
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .background(style.color, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "${style.emoji} $cat",
                                                fontSize = 13.sp,
                                                modifier = Modifier.width(110.dp)
                                            )
                                            Text(
                                                "${"%.0f".format(pct)}%",
                                                fontSize = 12.sp,
                                                color = Color.Gray,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ---------- Bar Chart: Monthly expenses ----------
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Monthly Expenses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        MonthlyBarChart(
                            data = monthlyTotals,
                            modifier = Modifier.fillMaxWidth().height(160.dp)
                        )
                    }
                }
            }

            // ---------- Recent Transactions ----------
            item {
                Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(expenses.sortedByDescending { it.date }.take(20)) { expense ->
                ExpenseItem(expense)
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun EmptyOverviewState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🧾", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No expenses yet", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            Text("Add one via voice or manually!", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

// ---------- Summary pill card (Today / Week / Month) ----------

@Composable
private fun SummaryPill(
    modifier: Modifier = Modifier,
    label: String,
    amount: Double,
    gradient: List<Color>
) {
    Card(
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(contentColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradient))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "₹${"%,.0f".format(amount)}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ---------- Pie / donut chart drawn with Canvas ----------

@Composable
private fun CategoryPieChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val total = data.sumOf { it.second }
    val strokeWidthDp = 22.dp

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidthDp.toPx()
            val diameter = size.minDimension - strokePx
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            var startAngle = -90f

            data.forEach { (cat, amount) ->
                val sweep = if (total > 0) (amount / total * 360.0).toFloat() else 0f
                drawArc(
                    color = categoryStyle(cat).color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "₹${"%,.0f".format(total)}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text("Total", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

// ---------- Bar chart drawn with Box heights (simple + reliable) ----------

@Composable
private fun MonthlyBarChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 0.0).coerceAtLeast(1.0)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEachIndexed { index, (label, value) ->
            val isCurrent = index == data.lastIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    val heightFraction = (value / maxVal).toFloat().coerceIn(0.04f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(heightFraction)
                            .width(22.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    if (isCurrent)
                                        listOf(Color(0xFF6A11CB), Color(0xFF2575FC))
                                    else
                                        listOf(Color(0xFFD8D2EE), Color(0xFFE9E6F5))
                                ),
                                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    label,
                    fontSize = 11.sp,
                    color = if (isCurrent) Color(0xFF6A11CB) else Color.Gray,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

// ---------- Transaction row (used by both Overview and elsewhere) ----------

@Composable
fun ExpenseItem(expense: ExpenseDto) {
    val style = categoryStyle(expense.category)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(style.color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(style.emoji, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(expense.category, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                if (!expense.description.isNullOrBlank()) {
                    Text(expense.description, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
                }
                Text(expense.date, color = Color.Gray, fontSize = 11.sp)
            }

            Text(
                "₹${"%.0f".format(expense.amount)}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF6A11CB)
            )
        }
    }
}

// ---------- Date parsing helper (handles "yyyy-MM-dd" and "d/M/yyyy") ----------

fun parseDate(raw: String): LocalDate? {
    return try {
        LocalDate.parse(raw, DateTimeFormatter.ISO_DATE)
    } catch (e: Exception) {
        try {
            LocalDate.parse(raw, DateTimeFormatter.ofPattern("d/M/yyyy"))
        } catch (e2: Exception) {
            null
        }
    }
}
