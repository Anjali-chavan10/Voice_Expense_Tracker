package com.example.voice_expence_tracker.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    var categories by remember { mutableStateOf(listOf("Shopping", "Food", "Health", "Transport")) }
    var confirmationEnabled by remember { mutableStateOf(true) }
    var sensitivity by remember { mutableStateOf(15f) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            /** Expense Categories **/
            item {
                Text("Expense Categories", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Button(
                            onClick = { /* Add category logic */ },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Add New Category")
                        }
                        Spacer(Modifier.height(12.dp))

                        categories.forEach { category ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Checkroom, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(category, style = MaterialTheme.typography.bodyLarge)
                                }
                                Row {
                                    IconButton(onClick = { /* Edit */ }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = {
                                        categories = categories - category
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            /** Voice Settings **/
            item {
                Text("Voice Settings 🎙️", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Input Language", style = MaterialTheme.typography.bodyLarge)
                            Icon(Icons.Default.ArrowForward, contentDescription = null)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Confirmation Before Saving", style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = confirmationEnabled,
                                onCheckedChange = { confirmationEnabled = it }
                            )
                        }

                        Column {
                            Text("Sensitivity", style = MaterialTheme.typography.bodyLarge)
                            Slider(
                                value = sensitivity,
                                onValueChange = { sensitivity = it },
                                valueRange = 5f..30f,
                                steps = 5
                            )
                            Text("${sensitivity.toInt()}s", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            /** Appearance & Theme **/
            item {
                Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = false, // You can hook this to your theme state
                            onCheckedChange = { /* Toggle dark mode */ }
                        )
                    }
                }
            }
        }
    }
}
