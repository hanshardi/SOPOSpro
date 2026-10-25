package com.umkm.kasir.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import com.umkm.kasir.data.model.CartItem
import com.umkm.kasir.data.model.CategoryItem
import com.umkm.kasir.data.model.Expense
import com.umkm.kasir.data.model.FinancialSummary
import com.umkm.kasir.data.model.Product
import com.umkm.kasir.data.model.StockLog
import com.umkm.kasir.data.model.Transaction
import com.umkm.kasir.data.model.TransactionDetail
import com.umkm.kasir.data.model.TransactionItem
import com.umkm.kasir.data.model.User
import com.umkm.kasir.data.model.UserRole
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KasirDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "kasir_umkm.db"
        const val DATABASE_VERSION = 8

        // Table Products
        const val TABLE_PRODUCTS = "products"
        const val COL_PROD_ID = "id"
        const val COL_PROD_NAME = "name"
        const val COL_PROD_BARCODE = "barcode"
        const val COL_PROD_CATEGORY = "category"
        const val COL_PROD_COST_PRICE = "cost_price"
        const val COL_PROD_SELLING_PRICE = "selling_price"
        const val COL_PROD_STOCK = "stock"
        const val COL_PROD_MIN_STOCK = "min_stock_alert"
        const val COL_PROD_UNIT = "unit"
        const val COL_PROD_IMAGE = "image_path"

        // Table Transactions
        const val TABLE_TRANSACTIONS = "transactions"
        const val COL_TX_ID = "id"
        const val COL_TX_INVOICE = "invoice_number"
        const val COL_TX_TIMESTAMP = "timestamp"
        const val COL_TX_TOTAL_AMOUNT = "total_amount"
        const val COL_TX_TOTAL_COST = "total_cost"
        const val COL_TX_PAID_AMOUNT = "paid_amount"
        const val COL_TX_CHANGE_AMOUNT = "change_amount"
        const val COL_TX_PAYMENT_METHOD = "payment_method"
        const val COL_TX_NOTES = "notes"
        const val COL_TX_STATUS = "status" // SELESAI, BATAL
        const val COL_TX_PROOF_IMAGE = "proof_image_path"
        const val COL_TX_USER_ID = "user_id"
        const val COL_TX_TAX_AMOUNT = "tax_amount"

        // Table Transaction Items
        const val TABLE_TX_ITEMS = "transaction_items"
        const val COL_ITEM_ID = "id"
        const val COL_ITEM_TX_ID = "transaction_id"
        const val COL_ITEM_PRODUCT_ID = "product_id"
        const val COL_ITEM_PRODUCT_NAME = "product_name"
        const val COL_ITEM_QTY = "quantity"
        const val COL_ITEM_PRICE = "price_per_unit"
        const val COL_ITEM_COST = "cost_per_unit"
        const val COL_ITEM_SUBTOTAL = "subtotal"

        // Table Expenses
        const val TABLE_EXPENSES = "expenses"
        const val COL_EXP_ID = "id"
        const val COL_EXP_TIMESTAMP = "timestamp"
        const val COL_EXP_CATEGORY = "category"
        const val COL_EXP_AMOUNT = "amount"
        const val COL_EXP_NOTES = "notes"
        const val COL_EXP_USER_ID = "user_id"

        // Table Stock Logs
        const val TABLE_STOCK_LOGS = "stock_logs"
        const val COL_LOG_ID = "id"
        const val COL_LOG_PRODUCT_ID = "product_id"
        const val COL_LOG_PRODUCT_NAME = "product_name"
        const val COL_LOG_TIMESTAMP = "timestamp"
        const val COL_LOG_CHANGE_TYPE = "change_type"
        const val COL_LOG_QTY = "quantity_changed"
        const val COL_LOG_STOCK_AFTER = "stock_after"
        const val COL_LOG_NOTES = "notes"

        // Table Users
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USER_NAME = "name"
        const val COL_USER_PIN = "pin"
        const val COL_USER_ROLE = "role"
        const val COL_USER_ADDRESS = "address"
        const val COL_USER_PHONE = "phone_number"
        const val COL_USER_IMAGE = "profile_image_path"

        // Table Categories
        const val TABLE_CATEGORIES = "categories"
        const val COL_CAT_ID = "id"
        const val COL_CAT_NAME = "name"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createProducts = """
            CREATE TABLE $TABLE_PRODUCTS (
                $COL_PROD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PROD_NAME TEXT NOT NULL,
                $COL_PROD_BARCODE TEXT,
                $COL_PROD_CATEGORY TEXT NOT NULL DEFAULT 'Umum',
                $COL_PROD_COST_PRICE REAL NOT NULL,
                $COL_PROD_SELLING_PRICE REAL NOT NULL,
                $COL_PROD_STOCK INTEGER NOT NULL DEFAULT 0,
                $COL_PROD_MIN_STOCK INTEGER NOT NULL DEFAULT 5,
                $COL_PROD_UNIT TEXT NOT NULL DEFAULT 'pcs',
                $COL_PROD_IMAGE TEXT DEFAULT ''
            )
        """.trimIndent()

        val createTransactions = """
            CREATE TABLE IF NOT EXISTS $TABLE_TRANSACTIONS (
                $COL_TX_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TX_INVOICE TEXT NOT NULL UNIQUE,
                $COL_TX_TIMESTAMP INTEGER NOT NULL,
                $COL_TX_TOTAL_AMOUNT REAL NOT NULL,
                $COL_TX_TOTAL_COST REAL NOT NULL,
                $COL_TX_PAID_AMOUNT REAL NOT NULL,
                $COL_TX_CHANGE_AMOUNT REAL NOT NULL,
                $COL_TX_PAYMENT_METHOD TEXT NOT NULL DEFAULT 'Tunai',
                $COL_TX_NOTES TEXT,
                $COL_TX_STATUS TEXT NOT NULL DEFAULT 'SELESAI',
                $COL_TX_PROOF_IMAGE TEXT DEFAULT '',
                $COL_TX_USER_ID INTEGER DEFAULT 0
            )
        """.trimIndent()

        val createTxItems = """
            CREATE TABLE IF NOT EXISTS $TABLE_TX_ITEMS (
                $COL_ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ITEM_TX_ID INTEGER NOT NULL,
                $COL_ITEM_PRODUCT_ID INTEGER NOT NULL,
                $COL_ITEM_PRODUCT_NAME TEXT NOT NULL,
                $COL_ITEM_QTY INTEGER NOT NULL,
                $COL_ITEM_PRICE REAL NOT NULL,
                $COL_ITEM_COST REAL NOT NULL,
                $COL_ITEM_SUBTOTAL REAL NOT NULL
            )
        """.trimIndent()

        val createExpenses = """
            CREATE TABLE IF NOT EXISTS $TABLE_EXPENSES (
                $COL_EXP_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_EXP_TIMESTAMP INTEGER NOT NULL,
                $COL_EXP_CATEGORY TEXT NOT NULL,
                $COL_EXP_AMOUNT REAL NOT NULL,
                $COL_EXP_NOTES TEXT,
                $COL_EXP_USER_ID INTEGER DEFAULT 0
            )
        """.trimIndent()

        val createStockLogs = """
            CREATE TABLE IF NOT EXISTS $TABLE_STOCK_LOGS (
                $COL_LOG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LOG_PRODUCT_ID INTEGER NOT NULL,
                $COL_LOG_PRODUCT_NAME TEXT NOT NULL,
                $COL_LOG_TIMESTAMP INTEGER NOT NULL,
                $COL_LOG_CHANGE_TYPE TEXT NOT NULL,
                $COL_LOG_QTY INTEGER NOT NULL,
                $COL_LOG_STOCK_AFTER INTEGER NOT NULL,
                $COL_LOG_NOTES TEXT
            )
        """.trimIndent()

        val createUsers = """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_NAME TEXT NOT NULL,
                $COL_USER_PIN TEXT NOT NULL UNIQUE,
                $COL_USER_ROLE TEXT NOT NULL DEFAULT 'KASIR',
                $COL_USER_ADDRESS TEXT DEFAULT '',
                $COL_USER_PHONE TEXT DEFAULT '',
                $COL_USER_IMAGE TEXT DEFAULT ''
            )
        """.trimIndent()

        val createCategories = """
            CREATE TABLE IF NOT EXISTS $TABLE_CATEGORIES (
                $COL_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CAT_NAME TEXT NOT NULL UNIQUE
            )
        """.trimIndent()

        db.execSQL(createProducts)
        db.execSQL(createTransactions)
        db.execSQL(createTxItems)
        db.execSQL(createExpenses)
        db.execSQL(createStockLogs)
        db.execSQL(createUsers)
        db.execSQL(createCategories)

        seedUsersData(db)
        seedCategoriesData(db)
        seedSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try { db.execSQL("ALTER TABLE $TABLE_PRODUCTS ADD COLUMN $COL_PROD_IMAGE TEXT DEFAULT ''") } catch (_: Exception) { }
            try { db.execSQL("ALTER TABLE $TABLE_TRANSACTIONS ADD COLUMN $COL_TX_STATUS TEXT DEFAULT 'SELESAI'") } catch (_: Exception) { }
        }
        if (oldVersion < 3) {
            try { db.execSQL("ALTER TABLE $TABLE_TRANSACTIONS ADD COLUMN $COL_TX_PROOF_IMAGE TEXT DEFAULT ''") } catch (_: Exception) { }
        }
        if (oldVersion < 4) {
            try {
                val createUsers = """
                    CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                        $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                        $COL_USER_NAME TEXT NOT NULL,
                        $COL_USER_PIN TEXT NOT NULL UNIQUE,
                        $COL_USER_ROLE TEXT NOT NULL DEFAULT 'KASIR',
                        $COL_USER_ADDRESS TEXT DEFAULT '',
                        $COL_USER_PHONE TEXT DEFAULT '',
                        $COL_USER_IMAGE TEXT DEFAULT ''
                    )
                """.trimIndent()
                db.execSQL(createUsers)
                seedUsersData(db)
            } catch (_: Exception) { }
        }
        if (oldVersion < 5) {
            try { db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COL_USER_ADDRESS TEXT DEFAULT ''") } catch (_: Exception) { }
            try { db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COL_USER_IMAGE TEXT DEFAULT ''") } catch (_: Exception) { }
        }
        if (oldVersion < 6) {
            try { db.execSQL("ALTER TABLE $TABLE_TRANSACTIONS ADD COLUMN $COL_TX_USER_ID INTEGER DEFAULT 0") } catch (_: Exception) { }
            try { db.execSQL("ALTER TABLE $TABLE_EXPENSES ADD COLUMN $COL_EXP_USER_ID INTEGER DEFAULT 0") } catch (_: Exception) { }
            try {
                val createCategories = """
                    CREATE TABLE IF NOT EXISTS $TABLE_CATEGORIES (
                        $COL_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                        $COL_CAT_NAME TEXT NOT NULL UNIQUE
                    )
                """.trimIndent()
                db.execSQL(createCategories)
                seedCategoriesData(db)
            } catch (_: Exception) { }
        }
        if (oldVersion < 7) {
            try { db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COL_USER_PHONE TEXT DEFAULT ''") } catch (_: Exception) { }
        }
        if (oldVersion < 8) {
            try { db.execSQL("ALTER TABLE $TABLE_TRANSACTIONS ADD COLUMN $COL_TX_TAX_AMOUNT REAL DEFAULT 0.0") } catch (_: Exception) { }
        }
        // Always ensure tables exist even if onUpgrade migration ran previously
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_USERS ($COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COL_USER_NAME TEXT NOT NULL, $COL_USER_PIN TEXT NOT NULL UNIQUE, $COL_USER_ROLE TEXT NOT NULL DEFAULT 'KASIR', $COL_USER_ADDRESS TEXT DEFAULT '', $COL_USER_PHONE TEXT DEFAULT '', $COL_USER_IMAGE TEXT DEFAULT '')")
            db.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_CATEGORIES ($COL_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COL_CAT_NAME TEXT NOT NULL UNIQUE)")
        } catch (_: Exception) { }
    }

    private fun seedCategoriesData(db: SQLiteDatabase) {
        val defaultCats = listOf("Makanan", "Minuman", "Sembako", "Elektronik", "Pakaian", "Lain-lain")
        for (cat in defaultCats) {
            val cv = ContentValues().apply {
                put(COL_CAT_NAME, cat)
            }
            db.insertWithOnConflict(TABLE_CATEGORIES, null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    private fun seedUsersData(db: SQLiteDatabase) {
        val defaultUsers = listOf(
            User(name = "Owner Toko", pin = "1234", role = UserRole.OWNER),
            User(name = "Kasir Utama", pin = "1111", role = UserRole.KASIR),
            User(name = "Petugas Gudang", pin = "2222", role = UserRole.INVENTORY)
        )
        for (u in defaultUsers) {
            val cv = ContentValues().apply {
                put(COL_USER_NAME, u.name)
                put(COL_USER_PIN, u.pin)
                put(COL_USER_ROLE, u.role.name)
            }
            db.insert(TABLE_USERS, null, cv)
        }
    }

    private fun seedSampleData(db: SQLiteDatabase) {
        val initialProducts = listOf(
            Triple("Beras Premium 5kg", "Sembako", Triple(65000.0, 75000.0, 15)),
            Triple("Minyak Goreng 2L", "Sembako", Triple(30000.0, 36000.0, 20)),
            Triple("Gula Pasir 1kg", "Sembako", Triple(14000.0, 17500.0, 25)),
            Triple("Kopi Kapal Api 65g", "Minuman", Triple(6500.0, 8000.0, 30)),
            Triple("Teh Celup Sosro Box", "Minuman", Triple(7000.0, 9500.0, 18)),
            Triple("Mie Instan Goreng", "Makanan", Triple(2800.0, 3500.0, 50)),
            Triple("Air Mineral 600ml", "Minuman", Triple(2500.0, 4000.0, 3)),
            Triple("Telur Ayam 1kg", "Sembako", Triple(26000.0, 30000.0, 12)),
        )

        for ((name, category, priceStock) in initialProducts) {
            val cv = ContentValues().apply {
                put(COL_PROD_NAME, name)
                put(COL_PROD_CATEGORY, category)
                put(COL_PROD_COST_PRICE, priceStock.first)
                put(COL_PROD_SELLING_PRICE, priceStock.second)
                put(COL_PROD_STOCK, priceStock.third)
                put(COL_PROD_MIN_STOCK, 5)
                put(COL_PROD_UNIT, "pcs")
                put(COL_PROD_IMAGE, "")
            }
            val id = db.insert(TABLE_PRODUCTS, null, cv)
            // Initial log
            val logCv = ContentValues().apply {
                put(COL_LOG_PRODUCT_ID, id)
                put(COL_LOG_PRODUCT_NAME, name)
                put(COL_LOG_TIMESTAMP, System.currentTimeMillis())
                put(COL_LOG_CHANGE_TYPE, "STOK_AWAL")
                put(COL_LOG_QTY, priceStock.third)
                put(COL_LOG_STOCK_AFTER, priceStock.third)
                put(COL_LOG_NOTES, "Inisialisasi stok awal")
            }
            db.insert(TABLE_STOCK_LOGS, null, logCv)
        }
    }

    // ==========================================
    // PRODUCT CRUD
    // ==========================================
    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS ORDER BY $COL_PROD_NAME ASC", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(cursorToProduct(c))
            }
        }
        return list
    }

    fun getProductById(id: Long): Product? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS WHERE $COL_PROD_ID = ?", arrayOf(id.toString()))
        cursor.use { c ->
            if (c.moveToNext()) {
                return cursorToProduct(c)
            }
        }
        return null
    }

    fun insertProduct(product: Product): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_PROD_NAME, product.name)
            put(COL_PROD_BARCODE, product.barcode)
            put(COL_PROD_CATEGORY, product.category)
            put(COL_PROD_COST_PRICE, product.costPrice)
            put(COL_PROD_SELLING_PRICE, product.sellingPrice)
            put(COL_PROD_STOCK, product.stock)
            put(COL_PROD_MIN_STOCK, product.minStockAlert)
            put(COL_PROD_UNIT, product.unit)
            put(COL_PROD_IMAGE, product.imagePath)
        }
        val id = db.insert(TABLE_PRODUCTS, null, cv)
        if (id != -1L) {
            insertStockLogInternal(db, id, product.name, "PRODUK_BARU", product.stock, product.stock, "Input produk pertama kali")
        }
        return id
    }

    fun updateProduct(product: Product): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_PROD_NAME, product.name)
            put(COL_PROD_BARCODE, product.barcode)
            put(COL_PROD_CATEGORY, product.category)
            put(COL_PROD_COST_PRICE, product.costPrice)
            put(COL_PROD_SELLING_PRICE, product.sellingPrice)
            put(COL_PROD_MIN_STOCK, product.minStockAlert)
            put(COL_PROD_UNIT, product.unit)
            put(COL_PROD_IMAGE, product.imagePath)
        }
        val rows = db.update(TABLE_PRODUCTS, cv, "$COL_PROD_ID = ?", arrayOf(product.id.toString()))
        return rows > 0
    }

    fun deleteProduct(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_PRODUCTS, "$COL_PROD_ID = ?", arrayOf(id.toString()))
        return rows > 0
    }

    // ==========================================
    // STOCK MANAGEMENT & ADJUSTMENT
    // ==========================================
    fun adjustStock(
        productId: Long,
        addedQty: Int,
        type: String,
        notes: String,
    ): Boolean {
        val db = writableDatabase
        return try {
            db.transaction {
                val product = getProductById(productId) ?: return@transaction false
                val newStock = product.stock + addedQty
                if (newStock < 0) return@transaction false

                val cv = ContentValues().apply {
                    put(COL_PROD_STOCK, newStock)
                }
                db.update(TABLE_PRODUCTS, cv, "$COL_PROD_ID = ?", arrayOf(productId.toString()))

                insertStockLogInternal(db, productId, product.name, type, addedQty, newStock, notes)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getAllStockLogs(): List<StockLog> {
        val list = mutableListOf<StockLog>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_STOCK_LOGS ORDER BY $COL_LOG_TIMESTAMP DESC LIMIT 200", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    StockLog(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_LOG_ID)),
                        productId = c.getLong(c.getColumnIndexOrThrow(COL_LOG_PRODUCT_ID)),
                        productName = c.getString(c.getColumnIndexOrThrow(COL_LOG_PRODUCT_NAME)),
                        timestamp = c.getLong(c.getColumnIndexOrThrow(COL_LOG_TIMESTAMP)),
                        changeType = c.getString(c.getColumnIndexOrThrow(COL_LOG_CHANGE_TYPE)),
                        quantityChanged = c.getInt(c.getColumnIndexOrThrow(COL_LOG_QTY)),
                        stockAfter = c.getInt(c.getColumnIndexOrThrow(COL_LOG_STOCK_AFTER)),
                        notes = c.getString(c.getColumnIndexOrThrow(COL_LOG_NOTES)) ?: "",
                    ),
                )
            }
        }
        return list
    }

    private fun insertStockLogInternal(
        db: SQLiteDatabase,
        productId: Long,
        productName: String,
        type: String,
        qtyChanged: Int,
        stockAfter: Int,
        notes: String,
    ) {
        val cv = ContentValues().apply {
            put(COL_LOG_PRODUCT_ID, productId)
            put(COL_LOG_PRODUCT_NAME, productName)
            put(COL_LOG_TIMESTAMP, System.currentTimeMillis())
            put(COL_LOG_CHANGE_TYPE, type)
            put(COL_LOG_QTY, qtyChanged)
            put(COL_LOG_STOCK_AFTER, stockAfter)
            put(COL_LOG_NOTES, notes)
        }
        db.insert(TABLE_STOCK_LOGS, null, cv)
    }

    // ==========================================
    // TRANSACTIONS (CASHIER / POS)
    // ==========================================
    fun processCheckout(
        cartItems: List<CartItem>,
        paidAmount: Double,
        paymentMethod: String,
        notes: String,
        proofImagePath: String = "",
        userId: Long = 0L,
        taxAmount: Double = 0.0
    ): Result<TransactionDetail> {
        if (cartItems.isEmpty()) return Result.failure(Exception("Keranjang belanja kosong"))

        val db = writableDatabase
        return try {
            db.transaction {
                val subtotal = cartItems.sumOf { it.subtotal }
                val totalAmount = subtotal + taxAmount
                val totalCost = cartItems.sumOf { it.totalCost }

                if ((paidAmount < totalAmount) && (paymentMethod == "Tunai")) {
                    return@transaction Result.failure(Exception("Uang pembayaran kurang dari total tagihan"))
                }

                val changeAmount = if (paymentMethod == "Tunai") paidAmount - totalAmount else 0.0
                val sdf = SimpleDateFormat("yyMMddHHmmss", Locale.getDefault())
                val invoiceNumber = "INV-${sdf.format(Date())}"
                val txTime = System.currentTimeMillis()

                // 1. Insert Transaction with status SELESAI
                val txCv = ContentValues().apply {
                    put(COL_TX_INVOICE, invoiceNumber)
                    put(COL_TX_TIMESTAMP, txTime)
                    put(COL_TX_TOTAL_AMOUNT, totalAmount)
                    put(COL_TX_TOTAL_COST, totalCost)
                    put(COL_TX_PAID_AMOUNT, paidAmount)
                    put(COL_TX_CHANGE_AMOUNT, changeAmount)
                    put(COL_TX_PAYMENT_METHOD, paymentMethod)
                    put(COL_TX_NOTES, notes)
                    put(COL_TX_STATUS, "SELESAI")
                    put(COL_TX_PROOF_IMAGE, proofImagePath)
                    put(COL_TX_USER_ID, userId)
                    put(COL_TX_TAX_AMOUNT, taxAmount)
                }
                val txId = db.insert(TABLE_TRANSACTIONS, null, txCv)
                if (txId == -1L) return@transaction Result.failure(Exception("Gagal menyimpan transaksi"))

                val savedItems = mutableListOf<TransactionItem>()

                // 2. Insert items and decrement stock
                for (item in cartItems) {
                    val itemCv = ContentValues().apply {
                        put(COL_ITEM_TX_ID, txId)
                        put(COL_ITEM_PRODUCT_ID, item.product.id)
                        put(COL_ITEM_PRODUCT_NAME, item.product.name)
                        put(COL_ITEM_QTY, item.quantity)
                        put(COL_ITEM_PRICE, item.product.sellingPrice)
                        put(COL_ITEM_COST, item.product.costPrice)
                        put(COL_ITEM_SUBTOTAL, item.subtotal)
                    }
                    val itemId = db.insert(TABLE_TX_ITEMS, null, itemCv)

                    savedItems.add(
                        TransactionItem(
                            id = itemId,
                            transactionId = txId,
                            productId = item.product.id,
                            productName = item.product.name,
                            quantity = item.quantity,
                            pricePerUnit = item.product.sellingPrice,
                            costPerUnit = item.product.costPrice,
                            subtotal = item.subtotal,
                        ),
                    )

                    // Decrement stock
                    val currentProduct = getProductById(item.product.id)
                    val newStock = (currentProduct?.stock ?: item.product.stock) - item.quantity

                    val prodUpdateCv = ContentValues().apply {
                        put(COL_PROD_STOCK, newStock)
                    }
                    db.update(TABLE_PRODUCTS, prodUpdateCv, "$COL_PROD_ID = ?", arrayOf(item.product.id.toString()))

                    // Add stock log
                    insertStockLogInternal(
                        db,
                        item.product.id,
                        item.product.name,
                        "PENJUALAN",
                        -item.quantity,
                        newStock,
                        "Transaksi $invoiceNumber",
                    )
                }

                val transaction = Transaction(
                    id = txId,
                    invoiceNumber = invoiceNumber,
                    timestamp = txTime,
                    totalAmount = totalAmount,
                    totalCost = totalCost,
                    paidAmount = paidAmount,
                    changeAmount = changeAmount,
                    paymentMethod = paymentMethod,
                    notes = notes,
                    status = "SELESAI",
                    proofImagePath = proofImagePath,
                    userId = userId,
                    taxAmount = taxAmount
                )
                Result.success(TransactionDetail(transaction, savedItems))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // CANCEL / VOID TRANSACTION
    // ==========================================
    fun cancelTransaction(txId: Long, reason: String): Result<Boolean> {
        val db = writableDatabase
        return try {
            db.transaction {
                val detail = getTransactionDetail(txId)
                    ?: return@transaction Result.failure(Exception("Transaksi tidak ditemukan"))

                if (detail.transaction.isCancelled) {
                    return@transaction Result.failure(Exception("Transaksi ini sudah dibatalkan sebelumnya"))
                }

                // 1. Kembalikan semua stok barang ke database (Restock)
                for (item in detail.items) {
                    val product = getProductById(item.productId)
                    val currentStock = product?.stock ?: 0
                    val restoredStock = currentStock + item.quantity

                    val prodCv = ContentValues().apply {
                        put(COL_PROD_STOCK, restoredStock)
                    }
                    db.update(TABLE_PRODUCTS, prodCv, "$COL_PROD_ID = ?", arrayOf(item.productId.toString()))

                    // Catat riwayat mutasi pengembalian barang
                    insertStockLogInternal(
                        db,
                        item.productId,
                        item.productName,
                        "RETUR_BATAL",
                        item.quantity,
                        restoredStock,
                        "Batal Transaksi ${detail.transaction.invoiceNumber}: $reason",
                    )
                }

                // 2. Tandai status transaksi menjadi BATAL
                val updatedNotes = if (detail.transaction.notes.isBlank()) {
                    "BATAL: $reason"
                } else {
                    "${detail.transaction.notes} | BATAL: $reason"
                }

                val txCv = ContentValues().apply {
                    put(COL_TX_STATUS, "BATAL")
                    put(COL_TX_NOTES, updatedNotes)
                }
                db.update(TABLE_TRANSACTIONS, txCv, "$COL_TX_ID = ?", arrayOf(txId.toString()))

                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllTransactions(limit: Int = 100): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TRANSACTIONS ORDER BY $COL_TX_TIMESTAMP DESC LIMIT ?", arrayOf(limit.toString()))
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(cursorToTransaction(c))
            }
        }
        return list
    }

    fun getTransactionDetail(txId: Long): TransactionDetail? {
        val db = readableDatabase
        var tx: Transaction? = null
        val txCursor = db.rawQuery("SELECT * FROM $TABLE_TRANSACTIONS WHERE $COL_TX_ID = ?", arrayOf(txId.toString()))
        txCursor.use { c ->
            if (c.moveToNext()) {
                tx = cursorToTransaction(c)
            }
        }
        if (tx == null) return null

        val items = mutableListOf<TransactionItem>()
        val itemCursor = db.rawQuery("SELECT * FROM $TABLE_TX_ITEMS WHERE $COL_ITEM_TX_ID = ?", arrayOf(txId.toString()))
        itemCursor.use { c ->
            while (c.moveToNext()) {
                items.add(
                    TransactionItem(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_ITEM_ID)),
                        transactionId = c.getLong(c.getColumnIndexOrThrow(COL_ITEM_TX_ID)),
                        productId = c.getLong(c.getColumnIndexOrThrow(COL_ITEM_PRODUCT_ID)),
                        productName = c.getString(c.getColumnIndexOrThrow(COL_ITEM_PRODUCT_NAME)),
                        quantity = c.getInt(c.getColumnIndexOrThrow(COL_ITEM_QTY)),
                        pricePerUnit = c.getDouble(c.getColumnIndexOrThrow(COL_ITEM_PRICE)),
                        costPerUnit = c.getDouble(c.getColumnIndexOrThrow(COL_ITEM_COST)),
                        subtotal = c.getDouble(c.getColumnIndexOrThrow(COL_ITEM_SUBTOTAL)),
                    ),
                )
            }
        }
        return TransactionDetail(tx, items)
    }

    // ==========================================
    // EXPENSES (PENGELUARAN OPERASIONAL)
    // ==========================================
    fun insertExpense(expense: Expense): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_EXP_TIMESTAMP, expense.timestamp)
            put(COL_EXP_CATEGORY, expense.category)
            put(COL_EXP_AMOUNT, expense.amount)
            put(COL_EXP_NOTES, expense.notes)
        }
        return db.insert(TABLE_EXPENSES, null, cv)
    }

    fun getAllExpenses(limit: Int = 100): List<Expense> {
        val list = mutableListOf<Expense>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_EXPENSES ORDER BY $COL_EXP_TIMESTAMP DESC LIMIT ?", arrayOf(limit.toString()))
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    Expense(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_EXP_ID)),
                        timestamp = c.getLong(c.getColumnIndexOrThrow(COL_EXP_TIMESTAMP)),
                        category = c.getString(c.getColumnIndexOrThrow(COL_EXP_CATEGORY)),
                        amount = c.getDouble(c.getColumnIndexOrThrow(COL_EXP_AMOUNT)),
                        notes = c.getString(c.getColumnIndexOrThrow(COL_EXP_NOTES)) ?: "",
                    ),
                )
            }
        }
        return list
    }

    fun deleteExpense(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_EXPENSES, "$COL_EXP_ID = ?", arrayOf(id.toString()))
        return rows > 0
    }

    fun updateExpense(expense: Expense): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_EXP_CATEGORY, expense.category)
            put(COL_EXP_AMOUNT, expense.amount)
            put(COL_EXP_NOTES, expense.notes)
        }
        val rows = db.update(TABLE_EXPENSES, cv, "$COL_EXP_ID = ?", arrayOf(expense.id.toString()))
        return rows > 0
    }

    // ==========================================
    // USERS & ROLE MANAGEMENT
    // ==========================================
    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS ORDER BY $COL_USER_ID ASC", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(cursorToUser(c))
            }
        }
        return list
    }

    fun getUserById(id: Long): User? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $COL_USER_ID = ?", arrayOf(id.toString()))
        cursor.use { c ->
            if (c.moveToNext()) {
                return cursorToUser(c)
            }
        }
        return null
    }

    fun getUserByPin(pin: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $COL_USER_PIN = ?", arrayOf(pin))
        cursor.use { c ->
            if (c.moveToNext()) {
                return cursorToUser(c)
            }
        }
        return null
    }

    // ==========================================
    // CATEGORIES MANAGEMENT (OWNER ONLY)
    // ==========================================
    fun getAllCategories(): List<CategoryItem> {
        val list = mutableListOf<CategoryItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CATEGORIES ORDER BY $COL_CAT_NAME ASC", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    CategoryItem(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_CAT_ID)),
                        name = c.getString(c.getColumnIndexOrThrow(COL_CAT_NAME))
                    )
                )
            }
        }
        return list
    }

    fun insertCategory(name: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_CAT_NAME, name.trim())
        }
        return db.insertWithOnConflict(TABLE_CATEGORIES, null, cv, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun updateCategory(id: Long, newName: String): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_CAT_NAME, newName.trim())
        }
        val rows = db.update(TABLE_CATEGORIES, cv, "$COL_CAT_ID = ?", arrayOf(id.toString()))
        return rows > 0
    }

    fun deleteCategory(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_CATEGORIES, "$COL_CAT_ID = ?", arrayOf(id.toString()))
        return rows > 0
    }

    fun insertUser(user: User): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_USER_NAME, user.name)
            put(COL_USER_PIN, user.pin)
            put(COL_USER_ROLE, user.role.name)
            put(COL_USER_ADDRESS, user.address)
            put(COL_USER_PHONE, user.phoneNumber)
            put(COL_USER_IMAGE, user.profileImagePath)
        }
        return db.insert(TABLE_USERS, null, cv)
    }

    fun updateUser(user: User): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_USER_NAME, user.name)
            put(COL_USER_PIN, user.pin)
            put(COL_USER_ROLE, user.role.name)
            put(COL_USER_ADDRESS, user.address)
            put(COL_USER_PHONE, user.phoneNumber)
            put(COL_USER_IMAGE, user.profileImagePath)
        }
        val rows = db.update(TABLE_USERS, cv, "$COL_USER_ID = ?", arrayOf(user.id.toString()))
        return rows > 0
    }

    fun deleteUser(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_USERS, "$COL_USER_ID = ?", arrayOf(id.toString()))
        return rows > 0
    }

    private fun cursorToUser(c: Cursor): User {
        val roleStr = c.getString(c.getColumnIndexOrThrow(COL_USER_ROLE)) ?: "KASIR"
        val role = try {
            UserRole.valueOf(roleStr)
        } catch (_: Exception) {
            UserRole.KASIR
        }
        val addrIdx = c.getColumnIndex(COL_USER_ADDRESS)
        val address = if (addrIdx != -1) c.getString(addrIdx) ?: "" else ""
        val phoneIdx = c.getColumnIndex(COL_USER_PHONE)
        val phone = if (phoneIdx != -1) c.getString(phoneIdx) ?: "" else ""
        val imgIdx = c.getColumnIndex(COL_USER_IMAGE)
        val img = if (imgIdx != -1) c.getString(imgIdx) ?: "" else ""

        return User(
            id = c.getLong(c.getColumnIndexOrThrow(COL_USER_ID)),
            name = c.getString(c.getColumnIndexOrThrow(COL_USER_NAME)),
            pin = c.getString(c.getColumnIndexOrThrow(COL_USER_PIN)),
            role = role,
            address = address,
            phoneNumber = phone,
            profileImagePath = img
        )
    }

    // ==========================================
    // FINANCIAL SUMMARY & REPORTS (Hanya menghitung transaksi SELESAI, abaikan BATAL)
    // ==========================================
    fun getFinancialSummary(startTime: Long = 0, endTime: Long = Long.MAX_VALUE): FinancialSummary {
        val db = readableDatabase

        var totalIncome = 0.0
        var totalCost = 0.0
        var txCount = 0

        // Transaksi berstatus BATAL otomatis diabaikan agar tidak masuk ke pemasukan dan laba
        val txCursor = db.rawQuery(
            """
            SELECT COUNT(*), COALESCE(SUM($COL_TX_TOTAL_AMOUNT), 0), COALESCE(SUM($COL_TX_TOTAL_COST), 0)
            FROM $TABLE_TRANSACTIONS
            WHERE $COL_TX_TIMESTAMP >= ? AND $COL_TX_TIMESTAMP <= ? AND $COL_TX_STATUS != 'BATAL'
            """.trimIndent(),
            arrayOf(startTime.toString(), endTime.toString()),
        )
        txCursor.use { c ->
            if (c.moveToNext()) {
                txCount = c.getInt(0)
                totalIncome = c.getDouble(1)
                totalCost = c.getDouble(2)
            }
        }

        var totalExpense = 0.0
        var expCount = 0
        val expCursor = db.rawQuery(
            """
            SELECT COUNT(*), COALESCE(SUM($COL_EXP_AMOUNT), 0)
            FROM $TABLE_EXPENSES
            WHERE $COL_EXP_TIMESTAMP >= ? AND $COL_EXP_TIMESTAMP <= ?
            """.trimIndent(),
            arrayOf(startTime.toString(), endTime.toString()),
        )
        expCursor.use { c ->
            if (c.moveToNext()) {
                expCount = c.getInt(0)
                totalExpense = c.getDouble(1)
            }
        }

        return FinancialSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalCostOfGoods = totalCost,
            transactionCount = txCount,
            expenseCount = expCount,
        )
    }

    // Helper Cursor Mappers
    private fun cursorToProduct(c: Cursor): Product {
        val imgIdx = c.getColumnIndex(COL_PROD_IMAGE)
        val imagePath = if (imgIdx != -1) c.getString(imgIdx) ?: "" else ""

        return Product(
            id = c.getLong(c.getColumnIndexOrThrow(COL_PROD_ID)),
            name = c.getString(c.getColumnIndexOrThrow(COL_PROD_NAME)),
            barcode = c.getString(c.getColumnIndexOrThrow(COL_PROD_BARCODE)) ?: "",
            category = c.getString(c.getColumnIndexOrThrow(COL_PROD_CATEGORY)) ?: "Umum",
            costPrice = c.getDouble(c.getColumnIndexOrThrow(COL_PROD_COST_PRICE)),
            sellingPrice = c.getDouble(c.getColumnIndexOrThrow(COL_PROD_SELLING_PRICE)),
            stock = c.getInt(c.getColumnIndexOrThrow(COL_PROD_STOCK)),
            minStockAlert = c.getInt(c.getColumnIndexOrThrow(COL_PROD_MIN_STOCK)),
            unit = c.getString(c.getColumnIndexOrThrow(COL_PROD_UNIT)) ?: "pcs",
            imagePath = imagePath,
        )
    }

    private fun cursorToTransaction(c: Cursor): Transaction {
        val statusIdx = c.getColumnIndex(COL_TX_STATUS)
        val status = if (statusIdx != -1) c.getString(statusIdx) ?: "SELESAI" else "SELESAI"

        val proofIdx = c.getColumnIndex(COL_TX_PROOF_IMAGE)
        val proofImagePath = if (proofIdx != -1) c.getString(proofIdx) ?: "" else ""

        val userIdx = c.getColumnIndex(COL_TX_USER_ID)
        val userId = if (userIdx != -1) c.getLong(userIdx) else 0L

        val taxIdx = c.getColumnIndex(COL_TX_TAX_AMOUNT)
        val taxAmount = if (taxIdx != -1) c.getDouble(taxIdx) else 0.0

        return Transaction(
            id = c.getLong(c.getColumnIndexOrThrow(COL_TX_ID)),
            invoiceNumber = c.getString(c.getColumnIndexOrThrow(COL_TX_INVOICE)),
            timestamp = c.getLong(c.getColumnIndexOrThrow(COL_TX_TIMESTAMP)),
            totalAmount = c.getDouble(c.getColumnIndexOrThrow(COL_TX_TOTAL_AMOUNT)),
            totalCost = c.getDouble(c.getColumnIndexOrThrow(COL_TX_TOTAL_COST)),
            paidAmount = c.getDouble(c.getColumnIndexOrThrow(COL_TX_PAID_AMOUNT)),
            changeAmount = c.getDouble(c.getColumnIndexOrThrow(COL_TX_CHANGE_AMOUNT)),
            paymentMethod = c.getString(c.getColumnIndexOrThrow(COL_TX_PAYMENT_METHOD)),
            notes = c.getString(c.getColumnIndexOrThrow(COL_TX_NOTES)) ?: "",
            status = status,
            proofImagePath = proofImagePath,
            userId = userId,
            taxAmount = taxAmount
        )
    }
}
