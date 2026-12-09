package com.example.financetracker.ui.screens.addedit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.financetracker.data.local.entity.CategoryEntity
import com.example.financetracker.data.local.entity.TransactionEntity
import com.example.financetracker.data.local.entity.TransactionType
import com.example.financetracker.viewmodel.FinanceViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.financetracker.ui.components.availableIcons
import androidx.compose.material.icons.filled.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: FinanceViewModel,
    transactionId: Long? = null, // If null, we are adding. If provided, we are editing.
    onNavigateBack: () -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Form State
    var amountStr by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(TransactionType.EXPENSE) }
    var date by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    // Edit Mode: Load transaction data
    LaunchedEffect(transactionId) {
        if (transactionId != null) {
            val tx = viewModel.getTransaction(transactionId)
            if (tx != null) {
                amountStr = tx.amount.toString()
                note = tx.note
                type = tx.type
                date = tx.date
                selectedCategory = categories.find { it.id == tx.categoryId }
            }
        }
    }

    // Validation
    val amountDouble = amountStr.toDoubleOrNull()
    val isValid = amountDouble != null && amountDouble > 0 && selectedCategory != null

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (transactionId == null) "Add Transaction" else "Edit Transaction") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Back") // Placeholder, you can use Icons.AutoMirrored.Filled.ArrowBack
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Type Selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = type == TransactionType.EXPENSE,
                    onClick = { type = TransactionType.EXPENSE },
                    label = { Text("Expense") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = type == TransactionType.INCOME,
                    onClick = { type = TransactionType.INCOME },
                    label = { Text("Income") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Amount Field
            OutlinedTextField(
                value = amountStr,
                onValueChange = { input ->
                    // Only allow valid numbers
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amountStr = input
                    }
                },
                label = { Text("Amount") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = amountStr.isNotEmpty() && amountDouble == null,
                modifier = Modifier.fillMaxWidth()
            )

            // Category Dropdown
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Select Category",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    leadingIcon = {
                        if (selectedCategory != null) {
                            Icon(
                                imageVector = availableIcons[selectedCategory!!.icon] ?: androidx.compose.material.icons.Icons.Default.Category,
                                contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color(selectedCategory!!.color)
                            )
                        }
                    }
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                selectedCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Date Picker
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = date)
            var showDatePicker by remember { mutableStateOf(false) }

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(date)))
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let { date = it }
                            showDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            // Note Field
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    if (isValid) {
                        val newTx = TransactionEntity(
                            id = transactionId ?: 0,
                            amount = amountDouble!!,
                            categoryId = selectedCategory!!.id,
                            date = date,
                            note = note,
                            type = type
                        )
                        if (transactionId == null) {
                            viewModel.addTransaction(newTx)
                        } else {
                            viewModel.updateTransaction(newTx)
                        }
                        onNavigateBack()
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please enter a valid amount and category.")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = isValid
            ) {
                Text("Save Transaction", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}