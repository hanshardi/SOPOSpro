package com.umkm.kasir.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umkm.kasir.data.model.Expense
import com.umkm.kasir.data.model.toRupiah
import com.umkm.kasir.theme.KasirUMKMTheme
import com.umkm.kasir.ui.components.EmptyState
import com.umkm.kasir.ui.components.MetricCard
import com.umkm.kasir.ui.viewmodel.KasirViewModel

@Composable
fun ExpenseScreen(
    viewModel: KasirViewModel,
    modifier: Modifier = Modifier
) {
    val expenses by viewModel.expenses.collectAsState()

    ExpenseScreenContent(
        expenses = expenses,
        onAddExpense = { category, amount, notes, onSuccess ->
            viewModel.addExpense(category, amount, notes, onSuccess)
        },
        onUpdateExpense = { id, category, amount, notes, onSuccess ->
            viewModel.updateExpense(id, category, amount, notes, onSuccess)
        },
        onDeleteExpense = { id ->
            viewModel.deleteExpense(id)
        },
        modifier = modifier
    )
}

@Composable
fun ExpenseScreenContent(
    expenses: List<Expense>,
    onAddExpense: (category: String, amount: Double, notes: String, onSuccess: () -> Unit) -> Unit,
    onUpdateExpense: (id: Long, category: String, amount: Double, notes: String, onSuccess: () -> Unit) -> Unit = { _, _, _, _, _ -> },
    onDeleteExpense: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var expenseToEdit by remember { mutableStateOf<Expense?>(null) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }

    val totalExpense = remember(expenses) {
        expenses.sumOf { it.amount }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Buku Pengeluaran",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                MetricCard(
                    title = "Total Pengeluaran Tercatat",
                    value = totalExpense.toRupiah(),
                    subtitle = "${expenses.size} transaksi pengeluaran",
                    valueColor = Color(0xFFC62828),
                    icon = Icons.Default.MoneyOff,
                    containerColor = Color(0xFFFFEBEE)
                )
            }

            if (expenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        message = "Belum ada catatan pengeluaran",
                        subMessage = "Catat pengeluaran operasional toko Anda di sini"
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(expenses, key = { it.id }) { expense ->
                        ExpenseItemCard(
                            expense = expense,
                            onEdit = { expenseToEdit = expense },
                            onDelete = { expenseToDelete = expense }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Pengeluaran")
        }
    }

    // Add Expense Dialog
    if (showAddDialog) {
        AddExpenseDialog(
            onDismiss = { showAddDialog = false },
            onSave = { category, amount, notes ->
                onAddExpense(category, amount, notes) {
                    showAddDialog = false
                }
            }
        )
    }

    // Edit Expense Dialog
    expenseToEdit?.let { expense ->
        EditExpenseDialog(
            expense = expense,
            onDismiss = { expenseToEdit = null },
            onSave = { category, amount, notes ->
                onUpdateExpense(expense.id, category, amount, notes) {
                    expenseToEdit = null
                }
            }
        )
    }

    // Delete Confirmation
    if (expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text("Hapus Catatan Pengeluaran") },
            text = { Text("Hapus pengeluaran ${expenseToDelete?.category} senilai ${expenseToDelete?.amount?.toRupiah()}?") },
            confirmButton = {
                Button(
                    onClick = {
                        expenseToDelete?.let { onDeleteExpense(it.id) }
                        expenseToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun ExpenseItemCard(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.category,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = expense.formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (expense.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = expense.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "-${expense.amount.toRupiah()}",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC62828),
                fontSize = 15.sp,
                modifier = Modifier.padding(end = 4.dp)
            )

            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (category: String, amount: Double, notes: String) -> Unit
) {
    val categories = listOf("Operasional", "Bahan Baku / Kulakan", "Listrik & Air", "Sewa Toko", "Gaji Karyawan", "Lain-lain")
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val isValid = amount > 0.0

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Catat Pengeluaran Baru") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Kategori Pengeluaran:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                    label = { Text("Nominal Pengeluaran (Rp) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Keterangan / Catatan") },
                    placeholder = { Text("Contoh: Bayar token listrik toko") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedCategory, amount, notes) },
                enabled = isValid
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun EditExpenseDialog(
    expense: Expense,
    onDismiss: () -> Unit,
    onSave: (category: String, amount: Double, notes: String) -> Unit
) {
    val categories = listOf("Operasional", "Bahan Baku / Kulakan", "Listrik & Air", "Sewa Toko", "Gaji Karyawan", "Lain-lain")
    var selectedCategory by remember { mutableStateOf(if (expense.category in categories) expense.category else categories[0]) }
    var amountText by remember { mutableStateOf(expense.amount.toLong().toString()) }
    var notes by remember { mutableStateOf(expense.notes) }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val isValid = amount > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Catatan Pengeluaran") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Kategori Pengeluaran:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                    label = { Text("Nominal Pengeluaran (Rp) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Keterangan / Catatan") },
                    placeholder = { Text("Contoh: Bayar token listrik toko") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedCategory, amount, notes) },
                enabled = isValid
            ) {
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ExpenseScreenPreview() {
    val sampleExpenses = listOf(
        Expense(id = 1L, category = "Listrik & Air", amount = 150000.0, notes = "Token listrik toko bulan ini"),
        Expense(id = 2L, category = "Bahan Baku / Kulakan", amount = 500000.0, notes = "Beli stok kopi dan gula"),
        Expense(id = 3L, category = "Operasional", amount = 25000.0, notes = "Beli plastik dan kantong")
    )
    KasirUMKMTheme {
        ExpenseScreenContent(
            expenses = sampleExpenses,
            onAddExpense = { _, _, _, _ -> },
            onUpdateExpense = { _, _, _, _, _ -> },
            onDeleteExpense = {}
        )
    }
}
