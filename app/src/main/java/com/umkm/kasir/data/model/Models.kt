package com.umkm.kasir.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Product(
    val id: Long = 0L,
    val name: String,
    val barcode: String = "",
    val category: String = "Umum",
    val costPrice: Double,       // Harga Modal / Beli
    val sellingPrice: Double,    // Harga Jual
    val stock: Int,              // Jumlah Stok Tersedia
    val minStockAlert: Int = 5,  // Batas Peringatan Stok Menipis
    val unit: String = "pcs",    // Satuan (pcs, kg, porsi, bungkus, botol)
    val imagePath: String = ""   // Path file foto barang di HP
) {
    val isLowStock: Boolean
        get() = stock <= minStockAlert

    val isOutOfStock: Boolean
        get() = stock <= 0
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val subtotal: Double
        get() = product.sellingPrice * quantity

    val totalCost: Double
        get() = product.costPrice * quantity
}

data class Transaction(
    val id: Long = 0L,
    val invoiceNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val totalCost: Double,
    val paidAmount: Double,
    val changeAmount: Double,
    val paymentMethod: String = "Tunai", // Tunai, QRIS, Transfer
    val notes: String = "",
    val status: String = "SELESAI", // SELESAI, BATAL
    val proofImagePath: String = "", // Path foto bukti transfer/QRIS di HP
    val userId: Long = 0L,
    val taxAmount: Double = 0.0
) {
    val isCancelled: Boolean
        get() = status.equals("BATAL", ignoreCase = true)

    val subtotalAmount: Double
        get() = totalAmount - taxAmount

    val formattedDate: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
}

data class TransactionDetail(
    val transaction: Transaction,
    val items: List<TransactionItem>
)

data class TransactionItem(
    val id: Long = 0L,
    val transactionId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val pricePerUnit: Double,
    val costPerUnit: Double,
    val subtotal: Double
)

data class Expense(
    val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String, // Operasional, Kulakan, Listrik & Air, Sewa, Gaji, Lain-lain
    val amount: Double,
    val notes: String = "",
    val userId: Long = 0L
) {
    val formattedDate: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(timestamp))
}

data class CategoryItem(
    val id: Long = 0L,
    val name: String
)

data class StockLog(
    val id: Long = 0L,
    val productId: Long,
    val productName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val changeType: String, // PENJUALAN, KULAKAN_MASUK, PENYESUAIAN, RUSAK_HILANG
    val quantityChanged: Int,
    val stockAfter: Int,
    val notes: String = ""
) {
    val formattedDate: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(timestamp))
}

data class FinancialSummary(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalCostOfGoods: Double = 0.0,
    val transactionCount: Int = 0,
    val expenseCount: Int = 0
) {
    val grossProfit: Double
        get() = totalIncome - totalCostOfGoods

    val netProfit: Double
        get() = grossProfit - totalExpense
}

enum class UserRole(val displayName: String) {
    OWNER("Pemilik Toko (Owner)"),
    KASIR("Kasir"),
    INVENTORY("Petugas Gudang / Stok")
}

data class User(
    val id: Long = 0L,
    val name: String,
    val pin: String,
    val role: UserRole = UserRole.KASIR,
    val address: String = "",
    val phoneNumber: String = "",
    val profileImagePath: String = ""
)

// Utility Format Rupiah
fun Double.toRupiah(): String {
    val localeId = Locale("id", "ID")
    val formatter = NumberFormat.getCurrencyInstance(localeId)
    formatter.maximumFractionDigits = 0
    return formatter.format(this).replace("Rp", "Rp ")
}
