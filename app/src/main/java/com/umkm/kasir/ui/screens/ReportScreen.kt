package com.umkm.kasir.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umkm.kasir.data.model.Transaction
import com.umkm.kasir.data.model.TransactionDetail
import com.umkm.kasir.data.model.toRupiah
import com.umkm.kasir.data.repository.DateSortOrder
import com.umkm.kasir.data.repository.PeriodFilter
import com.umkm.kasir.ui.components.EmptyState
import com.umkm.kasir.ui.components.MetricCard
import com.umkm.kasir.ui.components.ProofThumbnail
import com.umkm.kasir.ui.components.ProofViewerDialog
import com.umkm.kasir.ui.components.ReceiptDialog
import com.umkm.kasir.ui.viewmodel.KasirViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: KasirViewModel,
    modifier: Modifier = Modifier
) {
    val summary by viewModel.summary.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val selectedSortOrder by viewModel.selectedSortOrder.collectAsState()
    val customDateRange by viewModel.customDateRange.collectAsState()
    val scope = rememberCoroutineScope()

    var transactionToCancel by remember { mutableStateOf<Transaction?>(null) }
    var proofTxToView by remember { mutableStateOf<Transaction?>(null) }
    var selectedTxDetail by remember { mutableStateOf<TransactionDetail?>(null) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = "Laporan & Buku Kas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Rekap Pemasukan, Pengeluaran & Laba",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = { viewModel.exportFinancialReport() },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ekspor / Bagikan", fontSize = 12.sp)
            }
        }

        // Period & Custom Date Range Filter Bar
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            if (customDateRange != null) {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val rangeText = "${sdf.format(Date(customDateRange!!.first))} - ${sdf.format(Date(customDateRange!!.second))}"

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = rangeText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                TextButton(
                    onClick = { viewModel.resetDateFilter() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Filter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    PeriodFilter.entries.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { viewModel.setPeriod(period) },
                            label = { Text(period.title) }
                        )
                    }
                }

                OutlinedIconButton(
                    onClick = { showDatePickerDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Pilih Kalender Tanggal",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Cards Laba Bersih & Ringkasan Keuangan
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (summary.netProfit >= 0) MaterialTheme.colorScheme.primaryContainer else Color(0xFFFFEBEE)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (summary.netProfit >= 0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (summary.netProfit >= 0) MaterialTheme.colorScheme.primary else Color(0xFFC62828),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Laba Bersih Toko (Net Profit)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (summary.netProfit >= 0) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFFC62828)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = summary.netProfit.toRupiah(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (summary.netProfit >= 0) MaterialTheme.colorScheme.primary else Color(0xFFC62828)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Pemasukan Penjualan Bersih", style = MaterialTheme.typography.bodyMedium)
                                Text(summary.totalIncome.toRupiah(), fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Total Modal (HPP Barang)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("-${summary.totalCostOfGoods.toRupiah()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Laba Kotor (Gross Profit)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(summary.grossProfit.toRupiah(), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Pengeluaran Operasional Toko", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFC62828))
                                Text("-${summary.totalExpense.toRupiah()}", color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "Pemasukan Kotor",
                        value = summary.totalIncome.toRupiah(),
                        subtitle = "${summary.transactionCount} transaksi selesai",
                        valueColor = MaterialTheme.colorScheme.primary,
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Pengeluaran Toko",
                        value = summary.totalExpense.toRupiah(),
                        subtitle = "${summary.expenseCount} biaya dicatat",
                        valueColor = Color(0xFFC62828),
                        icon = Icons.AutoMirrored.Filled.TrendingDown,
                        containerColor = Color(0xFFFFEBEE),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Riwayat Penjualan & Transaksi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${transactions.size} transaksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SortFilterDropdown(
                        selectedSortOrder = selectedSortOrder,
                        onSortOrderSelected = { viewModel.setSortOrder(it) }
                    )
                }
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyState(
                        message = "Belum ada transaksi di periode ini",
                        subMessage = "Transaksi kasir yang telah selesai akan muncul di sini"
                    )
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TransactionItemCard(
                        tx = tx,
                        onViewDetail = {
                            scope.launch {
                                val detail = viewModel.getTransactionDetail(tx.id)
                                if (detail != null) {
                                    selectedTxDetail = detail
                                }
                            }
                        },
                        onCancelClick = { transactionToCancel = tx },
                        onShowProof = { proofTxToView = tx }
                    )
                }
            }
        }
    }

    // View Receipt Detail Dialog
    if (selectedTxDetail != null) {
        val txUser = allUsers.firstOrNull { it.id == selectedTxDetail!!.transaction.userId }
        ReceiptDialog(
            detail = selectedTxDetail!!,
            cashierName = txUser?.name ?: "",
            onDismiss = { selectedTxDetail = null }
        )
    }

    // View Proof Image Dialog
    if (proofTxToView != null) {
        ProofViewerDialog(
            imagePath = proofTxToView!!.proofImagePath,
            title = "Bukti Pembayaran - ${proofTxToView!!.invoiceNumber}",
            onDismiss = { proofTxToView = null }
        )
    }

    // Confirm Void/Cancel Transaction Dialog
    if (transactionToCancel != null) {
        CancelTransactionDialog(
            transaction = transactionToCancel!!,
            onDismiss = { transactionToCancel = null },
            onConfirmCancel = { reason ->
                viewModel.cancelTransaction(
                    txId = transactionToCancel!!.id,
                    reason = reason,
                    onSuccess = { transactionToCancel = null }
                )
            }
        )
    }

    // Date Range Picker Dialog
    if (showDatePickerDialog) {
        val dateRangePickerState = rememberDateRangePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val startUtc = dateRangePickerState.selectedStartDateMillis
                        val endUtc = dateRangePickerState.selectedEndDateMillis ?: startUtc
                        if (startUtc != null) {
                            val startLocal = getStartOfDayMs(startUtc)
                            val endLocal = getEndOfDayMs(endUtc ?: startUtc)
                            viewModel.setCustomDateRange(startLocal, endLocal)
                            showDatePickerDialog = false
                        }
                    },
                    enabled = dateRangePickerState.selectedStartDateMillis != null
                ) {
                    Text("Terapkan Filter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Batal")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                title = {
                    Text(
                        text = "Pilih Rentang Tanggal Laba/Rugi",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                headline = {
                    Row(modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)) {
                        val startMs = dateRangePickerState.selectedStartDateMillis
                        val endMs = dateRangePickerState.selectedEndDateMillis
                        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        val text = if (startMs != null && endMs != null) {
                            "${sdf.format(Date(startMs))} - ${sdf.format(Date(endMs))}"
                        } else if (startMs != null) {
                            sdf.format(Date(startMs))
                        } else {
                            "Pilih tanggal mulai & akhir"
                        }
                        Text(text = text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                },
                showModeToggle = false,
                modifier = Modifier.fillMaxWidth().height(480.dp)
            )
        }
    }
}

@Composable
fun TransactionItemCard(
    tx: Transaction,
    onViewDetail: () -> Unit,
    onCancelClick: () -> Unit,
    onShowProof: () -> Unit
) {
    val isCancelled = tx.isCancelled

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCancelled) Color(0xFFF5F5F5) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCancelled) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetail() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tx.invoiceNumber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (isCancelled) Color.Gray else MaterialTheme.colorScheme.onSurface
                        )
                        if (isCancelled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFFCDD2), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "DIBATALKAN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${tx.formattedDate} • ${tx.paymentMethod}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (tx.notes.isNotBlank()) {
                        Text(
                            text = "Catatan: ${tx.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCancelled) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = tx.totalAmount.toRupiah(),
                        fontWeight = FontWeight.Bold,
                        color = if (isCancelled) Color.Gray else Color(0xFF2E7D32),
                        fontSize = 15.sp,
                        textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (!isCancelled) {
                        val untung = tx.totalAmount - tx.totalCost
                        Text(
                            text = "Laba: +${untung.toRupiah()}",
                            fontSize = 11.sp,
                            color = Color(0xFF1565C0)
                        )
                    } else {
                        Text(
                            text = "Stok Dikembalikan",
                            fontSize = 11.sp,
                            color = Color(0xFFC62828)
                        )
                    }
                }
            }

            // Bottom Actions: Bukti Foto, Struk Detail & Batalkan Transaksi
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onViewDetail,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Detail Struk", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (tx.proofImagePath.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onShowProof() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            ProofThumbnail(
                                imagePath = tx.proofImagePath,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bukti Foto",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (!isCancelled) {
                    TextButton(
                        onClick = onCancelClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Batalkan", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CancelTransactionDialog(
    transaction: Transaction,
    onDismiss: () -> Unit,
    onConfirmCancel: (reason: String) -> Unit
) {
    var reasonText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Batalkan Transaksi Penjualan") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Membatalkan transaksi '${transaction.invoiceNumber}' senilai ${transaction.totalAmount.toRupiah()} akan memotong total pemasukan dan mengembalikan seluruh stok barang secara otomatis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = { Text("Alasan Pembatalan *") },
                    placeholder = { Text("Contoh: Salah ketik, pembeli batal, dll.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmCancel(reasonText.ifBlank { "Dibatalkan oleh Kasir/Owner" }) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Batalkan Transaksi Ini")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun SortFilterDropdown(
    selectedSortOrder: DateSortOrder,
    onSortOrderSelected: (DateSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = selectedSortOrder.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DateSortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (order == DateSortOrder.NEWEST) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (order == selectedSortOrder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = order.title,
                                fontWeight = if (order == selectedSortOrder) FontWeight.Bold else FontWeight.Normal,
                                color = if (order == selectedSortOrder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    onClick = {
                        onSortOrderSelected(order)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun getStartOfDayMs(utcMs: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMs }
    val localCal = Calendar.getInstance().apply {
        set(utcCal.get(Calendar.YEAR), utcCal.get(Calendar.MONTH), utcCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return localCal.timeInMillis
}

private fun getEndOfDayMs(utcMs: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMs }
    val localCal = Calendar.getInstance().apply {
        set(utcCal.get(Calendar.YEAR), utcCal.get(Calendar.MONTH), utcCal.get(Calendar.DAY_OF_MONTH), 23, 59, 59)
        set(Calendar.MILLISECOND, 999)
    }
    return localCal.timeInMillis
}
