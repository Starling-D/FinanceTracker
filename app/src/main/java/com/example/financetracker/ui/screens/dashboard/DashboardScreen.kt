package com.example.financetracker.ui.screens.dashboard

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.financetracker.data.local.entity.TransactionType
import com.example.financetracker.notifications.NotificationHelper
import com.example.financetracker.ui.components.availableIcons
import com.example.financetracker.viewmodel.FinanceViewModel
import java.text.NumberFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    onEditTransaction: (Long) -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Permission launcher for notifications (API 33+)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val msg = "You've spent ${formatCurrency(dashboardState.totalExpense)} so far."
            NotificationHelper.showSummaryNotification(context, msg)
        }
    }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val recentTransactions = remember(transactions) { transactions.take(5) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            val msg = "You've spent ${formatCurrency(dashboardState.totalExpense)} so far."
                            NotificationHelper.showSummaryNotification(context, msg)
                        }
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Send Summary")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Animated Totals Row
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Balance", style = MaterialTheme.typography.titleMedium)

                        // Animated Float as State
                        val animatedBalance by animateFloatAsState(
                            targetValue = dashboardState.balance.toFloat(),
                            animationSpec = tween(durationMillis = 1000),
                            label = "balance"
                        )
                        Text(
                            text = formatCurrency(animatedBalance.toDouble()),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (animatedBalance >= 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Income", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = formatCurrency(dashboardState.totalIncome),
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Expense", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = formatCurrency(dashboardState.totalExpense),
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Canvas Pie Chart
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Spending Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (dashboardState.categoryBreakdown.isEmpty()) {
                            Text("No expenses yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // FIX: Extract the surface color before the Canvas block
                                val surfaceColor = MaterialTheme.colorScheme.surface

                                // Pie Chart
                                val animatedProgress by animateFloatAsState(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = 1000),
                                    label = "pie"
                                )

                                Canvas(modifier = Modifier.size(120.dp)) {
                                    var startAngle = -90f
                                    val total = dashboardState.categoryBreakdown.values.sum().toFloat()

                                    dashboardState.categoryBreakdown.forEach { (category, amount) ->
                                        val sweepAngle = (amount.toFloat() / total) * 360f * animatedProgress
                                        drawArc(
                                            color = Color(category.color),
                                            startAngle = startAngle,
                                            sweepAngle = sweepAngle,
                                            useCenter = true,
                                            size = Size(size.width, size.height)
                                        )
                                        startAngle += sweepAngle
                                    }

                                    // Inner hole for Donut effect
                                    drawCircle(
                                        color = surfaceColor,
                                        radius = size.minDimension / 4f,
                                        center = center
                                    )
                                }

                                Spacer(modifier = Modifier.width(24.dp))

                                // Legend
                                Column {
                                    dashboardState.categoryBreakdown.entries.take(4).forEach { (category, amount) ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(category.color)))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(category.name, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    if (dashboardState.categoryBreakdown.size > 4) {
                                        Text("+ more", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Recent Transactions
            item {
                Text(
                    "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(recentTransactions, key = { it.id }) { tx ->
                val category = categoryMap[tx.categoryId]
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onEditTransaction(tx.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(category?.color ?: 0xFF78909C.toInt())),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = availableIcons[category?.icon] ?: Icons.Default.Category,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(category?.name ?: "Unknown", fontWeight = FontWeight.Bold)
                            Text(tx.note.ifBlank { "No note" }, style = MaterialTheme.typography.bodySmall)
                        }
                        val isExpense = tx.type == TransactionType.EXPENSE
                        Text(
                            text = (if (isExpense) "-$" else "+$") + String.format("%,.2f", tx.amount),
                            color = if (isExpense) MaterialTheme.colorScheme.error else Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Helper for formatting money
fun formatCurrency(amount: Double): String {
    return NumberFormat.getCurrencyInstance().format(amount)
}