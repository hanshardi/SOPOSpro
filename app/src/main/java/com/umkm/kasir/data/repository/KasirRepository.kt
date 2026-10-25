package com.umkm.kasir.data.repository

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.umkm.kasir.data.db.KasirDbHelper
import com.umkm.kasir.data.model.CartItem
import com.umkm.kasir.data.model.CategoryItem
import com.umkm.kasir.data.model.Expense
import com.umkm.kasir.data.model.FinancialSummary
import com.umkm.kasir.data.model.Product
import com.umkm.kasir.data.model.StockLog
import com.umkm.kasir.data.model.Transaction
import com.umkm.kasir.data.model.TransactionDetail
import com.umkm.kasir.data.model.User
import com.umkm.kasir.data.model.UserRole
import com.umkm.kasir.data.model.toRupiah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class KasirRepository(private val context: Context) {
    private val dbHelper = KasirDbHelper(context)

    // ================= PRODUCT =================
    suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        dbHelper.getAllProducts()
    }

    suspend fun addProduct(product: Product): Long = withContext(Dispatchers.IO) {
        dbHelper.insertProduct(product)
    }

    suspend fun updateProduct(product: Product): Boolean = withContext(Dispatchers.IO) {
        dbHelper.updateProduct(product)
    }

    suspend fun deleteProduct(id: Long): Boolean = withContext(Dispatchers.IO) {
        dbHelper.deleteProduct(id)
    }

    // ================= STOCK =================
    suspend fun adjustStock(productId: Long, addedQty: Int, type: String, notes: String): Boolean = withContext(Dispatchers.IO) {
        dbHelper.adjustStock(productId, addedQty, type, notes)
    }

    suspend fun getStockLogs(): List<StockLog> = withContext(Dispatchers.IO) {
        dbHelper.getAllStockLogs()
    }

    // ================= TRANSACTIONS =================
    suspend fun processCheckout(
        cartItems: List<CartItem>,
        paidAmount: Double,
        paymentMethod: String,
        notes: String,
        proofImagePath: String = "",
        userId: Long = 0L,
        taxAmount: Double = 0.0
    ): Result<TransactionDetail> = withContext(Dispatchers.IO) {
        dbHelper.processCheckout(cartItems, paidAmount, paymentMethod, notes, proofImagePath, userId, taxAmount)
    }

    suspend fun getTransactions(period: PeriodFilter = PeriodFilter.ALL): List<Transaction> = withContext(Dispatchers.IO) {
        val (start, end) = getPeriodTimestamps(period)
        dbHelper.getAllTransactions(500).filter { it.timestamp in start..end }
    }

    suspend fun getTransactionDetail(txId: Long): TransactionDetail? = withContext(Dispatchers.IO) {
        dbHelper.getTransactionDetail(txId)
    }

    suspend fun cancelTransaction(txId: Long, reason: String): Result<Boolean> = withContext(Dispatchers.IO) {
        dbHelper.cancelTransaction(txId, reason)
    }

    // ================= EXPENSES =================
    suspend fun getExpenses(): List<Expense> = withContext(Dispatchers.IO) {
        dbHelper.getAllExpenses()
    }

    suspend fun addExpense(expense: Expense): Long = withContext(Dispatchers.IO) {
        dbHelper.insertExpense(expense)
    }

    suspend fun updateExpense(expense: Expense): Boolean = withContext(Dispatchers.IO) {
        dbHelper.updateExpense(expense)
    }

    suspend fun deleteExpense(id: Long): Boolean = withContext(Dispatchers.IO) {
        dbHelper.deleteExpense(id)
    }

    // ================= USERS & AUTH =================
    suspend fun getAllUsers(): List<User> = withContext(Dispatchers.IO) {
        dbHelper.getAllUsers()
    }

    suspend fun getUserByPin(pin: String): User? = withContext(Dispatchers.IO) {
        dbHelper.getUserByPin(pin)
    }

    suspend fun getUserById(id: Long): User? = withContext(Dispatchers.IO) {
        dbHelper.getUserById(id)
    }

    suspend fun addUser(user: User): Long = withContext(Dispatchers.IO) {
        dbHelper.insertUser(user)
    }

    suspend fun updateUser(user: User): Boolean = withContext(Dispatchers.IO) {
        dbHelper.updateUser(user)
    }

    suspend fun deleteUser(id: Long): Boolean = withContext(Dispatchers.IO) {
        dbHelper.deleteUser(id)
    }

    // ================= CATEGORIES =================
    suspend fun getCategories(): List<CategoryItem> = withContext(Dispatchers.IO) {
        dbHelper.getAllCategories()
    }

    suspend fun addCategory(name: String): Long = withContext(Dispatchers.IO) {
        dbHelper.insertCategory(name)
    }

    suspend fun updateCategory(id: Long, newName: String): Boolean = withContext(Dispatchers.IO) {
        dbHelper.updateCategory(id, newName)
    }

    suspend fun deleteCategory(id: Long): Boolean = withContext(Dispatchers.IO) {
        dbHelper.deleteCategory(id)
    }

    // ================= DATABASE STORAGE MANAGEMENT =================
    suspend fun exportDatabaseToFolder(targetDir: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            val currentDbFile = context.getDatabasePath(KasirDbHelper.DATABASE_NAME)
            if (!currentDbFile.exists()) {
                return@withContext Result.failure(Exception("Database belum tersedia"))
            }
            val destFile = File(targetDir, KasirDbHelper.DATABASE_NAME)
            FileInputStream(currentDbFile).use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            Result.success(destFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ================= REPORTS =================
    suspend fun getSummary(period: PeriodFilter): FinancialSummary = withContext(Dispatchers.IO) {
        val (start, end) = getPeriodTimestamps(period)
        dbHelper.getFinancialSummary(start, end)
    }

    suspend fun getSummaryCustom(startMs: Long, endMs: Long): FinancialSummary = withContext(Dispatchers.IO) {
        dbHelper.getFinancialSummary(startMs, endMs)
    }

    suspend fun getTransactionsCustom(startMs: Long, endMs: Long): List<Transaction> = withContext(Dispatchers.IO) {
        dbHelper.getAllTransactions(500).filter { it.timestamp in startMs..endMs }
    }

    private fun getPeriodTimestamps(period: PeriodFilter): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val end = calendar.timeInMillis

        return when (period) {
            PeriodFilter.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                Pair(calendar.timeInMillis, end)
            }
            PeriodFilter.LAST_7_DAYS -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                Pair(calendar.timeInMillis, end)
            }
            PeriodFilter.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                Pair(calendar.timeInMillis, end)
            }
            PeriodFilter.ALL -> {
                Pair(0L, Long.MAX_VALUE)
            }
        }
    }

    // ================= EXPORT DATA TO LOCAL STORAGE & SHARING =================

    /**
     * Ekspor Laporan Keuangan CSV dengan format tabel seragam dan UTF-8 BOM untuk kompatibilitas Excel
     */
    suspend fun exportFinancialReport(
        period: PeriodFilter,
        sortOrder: DateSortOrder = DateSortOrder.NEWEST
    ): String = withContext(Dispatchers.IO) {
        val summary = getSummary(period)
        val (start, end) = getPeriodTimestamps(period)

        val rawTransactions = dbHelper.getAllTransactions(500).filter { it.timestamp in start..end }
        val rawExpenses = dbHelper.getAllExpenses(500).filter { it.timestamp in start..end }

        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "Laporan_Keuangan_Kasirku_${period.name}_${sortOrder.name}_${sdf.format(Date())}.csv"
        val exportDir = context.getExternalFilesDir(null) ?: context.filesDir
        val file = File(exportDir, fileName)

        FileOutputStream(file).bufferedWriter(Charsets.UTF_8).use { writer ->
            // 1. Tulis UTF-8 BOM agar Excel mengenali encoding karakter
            writer.write("\uFEFF")

            // 2. Tulis Header Kolom Seragam (7 Kolom Standar)
            writer.write("No,Tanggal,Jenis Arus Kas,Keterangan/Invoice,Pemasukan (Rp),Pengeluaran (Rp),Laba Bersih (Rp)\n")

            // 3. Ringkasan Total
            writer.write("-,${period.title},REKAPITULASI,TOTAL SEMUA,${summary.totalIncome.toInt()},${summary.totalExpense.toInt()},${summary.netProfit.toInt()}\n")
            writer.write("-,${period.title},HPP MODAL,BIAYA MODAL BARANG,0,${summary.totalCostOfGoods.toInt()},0\n")

            var no = 1

            data class CsvRowItem(
                val timestamp: Long,
                val formattedDate: String,
                val type: String,
                val description: String,
                val income: Double,
                val expense: Double,
                val netProfit: Double
            )

            val items = mutableListOf<CsvRowItem>()

            for (tx in rawTransactions) {
                val cleanNotes = tx.notes.replace("\"", "\"\"")
                if (tx.isCancelled) {
                    items.add(
                        CsvRowItem(
                            timestamp = tx.timestamp,
                            formattedDate = tx.formattedDate,
                            type = "PENJUALAN (BATAL)",
                            description = "${tx.invoiceNumber} (${tx.paymentMethod})${if (cleanNotes.isNotBlank()) " - $cleanNotes" else ""}",
                            income = 0.0,
                            expense = 0.0,
                            netProfit = 0.0
                        )
                    )
                } else {
                    val untung = tx.totalAmount - tx.totalCost
                    items.add(
                        CsvRowItem(
                            timestamp = tx.timestamp,
                            formattedDate = tx.formattedDate,
                            type = "PENJUALAN",
                            description = "${tx.invoiceNumber} (${tx.paymentMethod})${if (cleanNotes.isNotBlank()) " - $cleanNotes" else ""}",
                            income = tx.totalAmount,
                            expense = 0.0,
                            netProfit = untung
                        )
                    )
                }
            }

            for (exp in rawExpenses) {
                val cleanNotes = exp.notes.replace("\"", "\"\"")
                items.add(
                    CsvRowItem(
                        timestamp = exp.timestamp,
                        formattedDate = exp.formattedDate,
                        type = "PENGELUARAN",
                        description = "${exp.category}${if (cleanNotes.isNotBlank()) " - $cleanNotes" else ""}",
                        income = 0.0,
                        expense = exp.amount,
                        netProfit = -exp.amount
                    )
                )
            }

            val sortedItems = if (sortOrder == DateSortOrder.NEWEST) {
                items.sortedByDescending { it.timestamp }
            } else {
                items.sortedBy { it.timestamp }
            }

            for (item in sortedItems) {
                writer.write("$no,\"${item.formattedDate}\",${item.type},\"${item.description}\",${item.income.toInt()},${item.expense.toInt()},${item.netProfit.toInt()}\n")
                no++
            }
        }

        val sortedTransactions = if (sortOrder == DateSortOrder.NEWEST) {
            rawTransactions.sortedByDescending { it.timestamp }
        } else {
            rawTransactions.sortedBy { it.timestamp }
        }

        val sortedExpenses = if (sortOrder == DateSortOrder.NEWEST) {
            rawExpenses.sortedByDescending { it.timestamp }
        } else {
            rawExpenses.sortedBy { it.timestamp }
        }

        // Generate juga file HTML Laporan Rapi Siap Cetak
        generateFinancialHtmlReport(period, summary, sortedTransactions, sortedExpenses, exportDir)

        file.absolutePath
    }

    /**
     * Ekspor Laporan Stok Barang CSV dengan kolom terstruktur rapi
     */
    suspend fun exportStockReport(): String = withContext(Dispatchers.IO) {
        val products = dbHelper.getAllProducts()
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "Laporan_Stok_Kasirku_${sdf.format(Date())}.csv"
        val exportDir = context.getExternalFilesDir(null) ?: context.filesDir
        val file = File(exportDir, fileName)

        FileOutputStream(file).bufferedWriter(Charsets.UTF_8).use { writer ->
            // UTF-8 BOM
            writer.write("\uFEFF")

            // Header Kolom Seragam
            writer.write("No,ID,Nama Barang,Kategori,Barcode,Harga Modal (Rp),Harga Jual (Rp),Margin Untung (Rp),Stok Sisa,Satuan,Batas Alert,Status Stok\n")

            var no = 1
            for (p in products) {
                val status = when {
                    p.isOutOfStock -> "HABIS"
                    p.isLowStock -> "MENIPIS"
                    else -> "AMAN"
                }
                val margin = (p.sellingPrice - p.costPrice).toInt()
                val cleanName = p.name.replace("\"", "\"\"")
                val cleanCat = p.category.replace("\"", "\"\"")
                writer.write("$no,${p.id},\"$cleanName\",\"$cleanCat\",\"${p.barcode}\",${p.costPrice.toInt()},${p.sellingPrice.toInt()},$margin,${p.stock},\"${p.unit}\",${p.minStockAlert},\"$status\"\n")
                no++
            }
        }

        // Generate juga format HTML Laporan Stok
        generateStockHtmlReport(products, exportDir)

        file.absolutePath
    }

    suspend fun exportFinancialReportCustom(
        startMs: Long,
        endMs: Long,
        periodTitle: String,
        sortOrder: DateSortOrder = DateSortOrder.NEWEST
    ): String = withContext(Dispatchers.IO) {
        val summary = dbHelper.getFinancialSummary(startMs, endMs)
        val rawTransactions = dbHelper.getAllTransactions(500).filter { it.timestamp in startMs..endMs }
        val rawExpenses = dbHelper.getAllExpenses(500).filter { it.timestamp in startMs..endMs }

        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "Laporan_Keuangan_Kasirku_Custom_${sdf.format(Date())}.csv"
        val exportDir = context.getExternalFilesDir(null) ?: context.filesDir
        val file = File(exportDir, fileName)

        FileOutputStream(file).bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write("\uFEFF")
            writer.write("No,Tanggal,Jenis Arus Kas,Keterangan/Invoice,Pemasukan (Rp),Pengeluaran (Rp),Laba Bersih (Rp)\n")
            writer.write("-,$periodTitle,REKAPITULASI,TOTAL SEMUA,${summary.totalIncome.toInt()},${summary.totalExpense.toInt()},${summary.netProfit.toInt()}\n")
            writer.write("-,$periodTitle,HPP MODAL,BIAYA MODAL BARANG,0,${summary.totalCostOfGoods.toInt()},0\n")

            var no = 1

            data class CsvRowItem(
                val timestamp: Long,
                val formattedDate: String,
                val type: String,
                val description: String,
                val income: Double,
                val expense: Double,
                val netProfit: Double
            )

            val items = mutableListOf<CsvRowItem>()

            for (tx in rawTransactions) {
                val cleanNotes = tx.notes.replace("\"", "\"\"")
                if (tx.isCancelled) {
                    items.add(
                        CsvRowItem(
                            timestamp = tx.timestamp,
                            formattedDate = tx.formattedDate,
                            type = "PENJUALAN (BATAL)",
                            description = "${tx.invoiceNumber} (${tx.paymentMethod})${if (cleanNotes.isNotBlank()) " - $cleanNotes" else ""}",
                            income = 0.0,
                            expense = 0.0,
                            netProfit = 0.0
                        )
                    )
                } else {
                    val untung = tx.totalAmount - tx.totalCost
                    items.add(
                        CsvRowItem(
                            timestamp = tx.timestamp,
                            formattedDate = tx.formattedDate,
                            type = "PENJUALAN",
                            description = "${tx.invoiceNumber} (${tx.paymentMethod})${if (cleanNotes.isNotBlank()) " - $cleanNotes" else ""}",
                            income = tx.totalAmount,
                            expense = 0.0,
                            netProfit = untung
                        )
                    )
                }
            }

            for (exp in rawExpenses) {
                val cleanNotes = exp.notes.replace("\"", "\"\"")
                items.add(
                    CsvRowItem(
                        timestamp = exp.timestamp,
                        formattedDate = exp.formattedDate,
                        type = "PENGELUARAN",
                        description = "${exp.category}${if (cleanNotes.isNotBlank()) " - $cleanNotes" else ""}",
                        income = 0.0,
                        expense = exp.amount,
                        netProfit = -exp.amount
                    )
                )
            }

            val sortedItems = if (sortOrder == DateSortOrder.NEWEST) {
                items.sortedByDescending { it.timestamp }
            } else {
                items.sortedBy { it.timestamp }
            }

            for (item in sortedItems) {
                writer.write("$no,\"${item.formattedDate}\",${item.type},\"${item.description}\",${item.income.toInt()},${item.expense.toInt()},${item.netProfit.toInt()}\n")
                no++
            }
        }

        val sortedTransactions = if (sortOrder == DateSortOrder.NEWEST) {
            rawTransactions.sortedByDescending { it.timestamp }
        } else {
            rawTransactions.sortedBy { it.timestamp }
        }

        val sortedExpenses = if (sortOrder == DateSortOrder.NEWEST) {
            rawExpenses.sortedByDescending { it.timestamp }
        } else {
            rawExpenses.sortedBy { it.timestamp }
        }

        generateFinancialHtmlReport(PeriodFilter.ALL, summary, sortedTransactions, sortedExpenses, exportDir)

        file.absolutePath
    }

    /**
     * Membuat Laporan HTML / Excel Visual yang rapi, bergaris, dan siap dicetak / kirim WA
     */
    private fun generateFinancialHtmlReport(
        period: PeriodFilter,
        summary: FinancialSummary,
        transactions: List<Transaction>,
        expenses: List<Expense>,
        dir: File
    ) {
        val file = File(dir, "Laporan_Keuangan_Kasirku_${period.name}.html")
        file.bufferedWriter(Charsets.UTF_8).use { w ->
            w.write("""
                <!DOCTYPE html>
                <html lang="id">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Laporan Keuangan - Kasirku</title>
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 20px; color: #333; background: #fafafa; }
                        .container { max-width: 900px; margin: auto; background: white; padding: 25px; border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
                        .header { border-bottom: 2px solid #00897B; padding-bottom: 12px; margin-bottom: 20px; }
                        .title { color: #00897B; font-size: 24px; font-weight: bold; margin: 0; }
                        .subtitle { color: #666; font-size: 14px; margin-top: 4px; }
                        .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 24px; }
                        .card { padding: 14px; border-radius: 8px; text-align: center; }
                        .card-green { background: #E8F5E9; color: #2E7D32; border: 1px solid #A5D6A7; }
                        .card-red { background: #FFEBEE; color: #C62828; border: 1px solid #EF9A9A; }
                        .card-blue { background: #E3F2FD; color: #1565C0; border: 1px solid #90CAF9; }
                        .card-val { font-size: 20px; font-weight: bold; margin-top: 6px; }
                        table { width: 100%; border-collapse: collapse; margin-top: 12px; margin-bottom: 24px; font-size: 13px; }
                        th { background: #00897B; color: white; padding: 10px; text-align: left; }
                        td { padding: 8px 10px; border-bottom: 1px solid #eee; }
                        tr:nth-child(even) { background: #f9f9f9; }
                        .btn-print { background: #00897B; color: white; border: none; padding: 10px 18px; border-radius: 6px; font-size: 14px; cursor: pointer; float: right; }
                        @media print { .btn-print { display: none; } body { background: white; } .container { box-shadow: none; padding: 0; } }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <button class="btn-print" onclick="window.print()">🖨️ Cetak / Simpan PDF</button>
                        <div class="header">
                            <h1 class="title">KASIRKU - LAPORAN KEUANGAN</h1>
                            <div class="subtitle">Periode: <strong>${period.title}</strong> • Tanggal Cetak: ${SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")).format(Date())}</div>
                        </div>

                        <div class="cards">
                            <div class="card card-green">
                                <div>Total Pemasukan</div>
                                <div class="card-val">${summary.totalIncome.toRupiah()}</div>
                            </div>
                            <div class="card card-red">
                                <div>Total Pengeluaran</div>
                                <div class="card-val">${summary.totalExpense.toRupiah()}</div>
                            </div>
                            <div class="card card-blue">
                                <div>HPP (Modal Barang)</div>
                                <div class="card-val">${summary.totalCostOfGoods.toRupiah()}</div>
                            </div>
                            <div class="card card-green" style="background: ${if (summary.netProfit >= 0) "#C8E6C9" else "#FFCDD2"}; color: ${if (summary.netProfit >= 0) "#1B5E20" else "#B71C1C"};">
                                <div>Laba Bersih</div>
                                <div class="card-val">${summary.netProfit.toRupiah()}</div>
                            </div>
                        </div>

                        <h3 style="color:#00897B; margin-bottom: 4px;">Riwayat Penjualan Kasir (${transactions.size} Transaksi)</h3>
                        <table>
                            <thead>
                                <tr>
                                    <th>No</th>
                                    <th>No Invoice</th>
                                    <th>Tanggal</th>
                                    <th>Metode</th>
                                    <th>Total Tagihan</th>
                                    <th>Modal (HPP)</th>
                                    <th>Laba Penjualan</th>
                                </tr>
                            </thead>
                            <tbody>
            """.trimIndent())

            var txNo = 1
            for (t in transactions) {
                val laba = t.totalAmount - t.totalCost
                w.write("""
                    <tr>
                        <td>$txNo</td>
                        <td><strong>${t.invoiceNumber}</strong></td>
                        <td>${t.formattedDate}</td>
                        <td>${t.paymentMethod}</td>
                        <td>${t.totalAmount.toRupiah()}</td>
                        <td>${t.totalCost.toRupiah()}</td>
                        <td style="color: #2E7D32; font-weight: bold;">+${laba.toRupiah()}</td>
                    </tr>
                """.trimIndent())
                txNo++
            }

            w.write("""
                            </tbody>
                        </table>

                        <h3 style="color:#C62828; margin-bottom: 4px;">Riwayat Pengeluaran Operasional (${expenses.size} Biaya)</h3>
                        <table>
                            <thead>
                                <tr>
                                    <th>No</th>
                                    <th>Tanggal</th>
                                    <th>Kategori</th>
                                    <th>Nominal</th>
                                    <th>Catatan / Keterangan</th>
                                </tr>
                            </thead>
                            <tbody>
            """.trimIndent())

            var expNo = 1
            for (e in expenses) {
                w.write("""
                    <tr>
                        <td>$expNo</td>
                        <td>${e.formattedDate}</td>
                        <td><strong>${e.category}</strong></td>
                        <td style="color: #C62828; font-weight: bold;">-${e.amount.toRupiah()}</td>
                        <td>${e.notes.ifBlank { "-" }}</td>
                    </tr>
                """.trimIndent())
                expNo++
            }

            w.write("""
                            </tbody>
                        </table>
                    </div>
                </body>
                </html>
            """.trimIndent())
        }
    }

    /**
     * Membuat Laporan HTML Stok Barang yang siap dibuka dan diprint
     */
    private fun generateStockHtmlReport(products: List<Product>, dir: File) {
        val file = File(dir, "Laporan_Stok_Kasirku.html")
        file.bufferedWriter(Charsets.UTF_8).use { w ->
            w.write("""
                <!DOCTYPE html>
                <html lang="id">
                <head>
                    <meta charset="UTF-8">
                    <title>Laporan Stok Barang - Kasirku</title>
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 20px; color: #333; background: #fafafa; }
                        .container { max-width: 900px; margin: auto; background: white; padding: 25px; border-radius: 12px; }
                        h1 { color: #00897B; margin: 0; }
                        table { width: 100%; border-collapse: collapse; margin-top: 16px; font-size: 13px; }
                        th { background: #00897B; color: white; padding: 10px; text-align: left; }
                        td { padding: 8px 10px; border-bottom: 1px solid #eee; }
                        tr:nth-child(even) { background: #f9f9f9; }
                        .badge { padding: 4px 8px; border-radius: 4px; font-size: 11px; font-weight: bold; }
                        .badge-aman { background: #E8F5E9; color: #2E7D32; }
                        .badge-tipis { background: #FFF3E0; color: #E65100; }
                        .badge-habis { background: #FFEBEE; color: #C62828; }
                        .btn-print { background: #00897B; color: white; border: none; padding: 8px 16px; border-radius: 6px; cursor: pointer; float: right; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <button class="btn-print" onclick="window.print()">🖨️ Cetak</button>
                        <h1>KASIRKU - LAPORAN STOK BARANG</h1>
                        <p style="color:#666;">Total: ${products.size} macam barang • Dicetak pada: ${SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")).format(Date())}</p>
                        <table>
                            <thead>
                                <tr>
                                    <th>No</th>
                                    <th>Nama Barang</th>
                                    <th>Kategori</th>
                                    <th>Barcode</th>
                                    <th>Harga Modal</th>
                                    <th>Harga Jual</th>
                                    <th>Untung/pcs</th>
                                    <th>Sisa Stok</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
            """.trimIndent())

            var no = 1
            for (p in products) {
                val (badgeClass, badgeText) = when {
                    p.isOutOfStock -> Pair("badge-habis", "HABIS")
                    p.isLowStock -> Pair("badge-tipis", "MENIPIS")
                    else -> Pair("badge-aman", "AMAN")
                }
                val margin = (p.sellingPrice - p.costPrice).toRupiah()
                w.write("""
                    <tr>
                        <td>$no</td>
                        <td><strong>${p.name}</strong></td>
                        <td>${p.category}</td>
                        <td>${p.barcode.ifBlank { "-" }}</td>
                        <td>${p.costPrice.toRupiah()}</td>
                        <td>${p.sellingPrice.toRupiah()}</td>
                        <td style="color:#2E7D32;">+$margin</td>
                        <td><strong>${p.stock}</strong> ${p.unit}</td>
                        <td><span class="badge $badgeClass">$badgeText</span></td>
                    </tr>
                """.trimIndent())
                no++
            }

            w.write("""
                            </tbody>
                        </table>
                    </div>
                </body>
                </html>
            """.trimIndent())
        }
    }

    /**
     * Membagikan file langsung ke WhatsApp, Excel, Gmail, atau aplikasi lain
     */
    fun shareReportFile(filePath: String) {
        val file = File(filePath)
        if (!file.exists()) return

        val uri = FileProvider.getUriForFile(context, "com.umkm.kasir.fileprovider", file)
        val mimeType = if (filePath.endsWith(".html")) "text/html" else "text/csv"

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Laporan Toko Kasirku - ${file.name}")
            putExtra(Intent.EXTRA_TEXT, "Berikut terlampir laporan dari aplikasi Kasirku.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(sendIntent, "Kirim / Buka Laporan").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}

enum class PeriodFilter(val title: String) {
    TODAY("Hari Ini"),
    LAST_7_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini"),
    ALL("Semua")
}

enum class DateSortOrder(val title: String) {
    NEWEST("Tanggal Terbaru"),
    OLDEST("Tanggal Terlama")
}
