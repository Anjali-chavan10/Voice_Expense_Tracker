package com.example.voice_expence_tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.voice_expence_tracker.ui.components.AppHeader
import com.example.voice_expence_tracker.ui.components.PulsingMicButton
import com.example.voice_expence_tracker.ui.viewmodel.ExpenseViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: ExpenseViewModel = viewModel()
) {
    // Observe expenses from ViewModel (loaded from MongoDB)
    val expenses by viewModel.expenses.collectAsState()

    // Compute real balance values from loaded data
    val totalSpent = expenses.sumOf { it.amount }

    Scaffold(
        topBar = {
            AppHeader(
                title = "Voice Expense Tracker",
                onNotificationClick = {}
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Balance card — now uses real data from MongoDB
            BalanceCard(
                balance = (50000.0f - totalSpent.toFloat()).coerceAtLeast(0f),
                income = 50000.0f, // You can make this configurable later
                expenses = totalSpent.toFloat()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ✅ Voice button — FULLY CONNECTED to mic + API
            PulsingMicButton(viewModel = viewModel)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "— or —",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Manual button
            Button(
                onClick = { navController.navigate("add_expense") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "✍️ Add Manually")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recent count summary
            if (expenses.isNotEmpty()) {
                Text(
                    text = "${expenses.size} expense${if (expenses.size > 1) "s" else ""} recorded",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}


@Composable
fun BalanceCard(balance: Float, income: Float, expenses: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(contentColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFF6A11CB),
                            Color(0xFF2575FC)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Total Balance",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp
                )
                Text(
                    text = "₹${"%.2f".format(balance)}",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Income",
                            tint = Color(0xFF81C784)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text("Income", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Text(
                                "₹${"%.0f".format(income)}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Expenses",
                            tint = Color(0xFFEF9A9A)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text("Expenses", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Text(
                                "₹${"%.0f".format(expenses)}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
