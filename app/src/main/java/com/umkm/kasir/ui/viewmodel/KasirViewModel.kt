package com.umkm.kasir.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.umkm.kasir.data.preferences.UserPreferences
import com.umkm.kasir.data.repository.DateSortOrder
import com.umkm.kasir.data.repository.KasirRepository
import com.umkm.kasir.data.repository.PeriodFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class KasirViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KasirRepository(application)
    private val prefs = UserPreferences(application)

    // User Session & Role
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    private val _customDbFolder = MutableStateFlow(prefs.customDbFolder)
    val customDbFolder: StateFlow<String> = _customDbFolder.asStateFlow()

    // Categories
    private val _categoriesList = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categoriesList: StateFlow<List<CategoryItem>> = _categoriesList.asStateFlow()

    // Products
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Filtered products for Kasir catalog
    val filteredProducts = combine(_products, _searchQuery, _selectedCategory) { list, query, cat ->
        list.filter { p ->
            val matchQuery = p.name.contains(query, ignoreCase = true) || p.barcode.contains(query, ignoreCase = true)
            val matchCat = (cat == "Semua") || p.category.equals(cat, ignoreCase = true)
            matchQuery && matchCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    val cartTotal: StateFlow<Double> = _cart.map { items ->
        items.sumOf { it.subtotal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartItemCount: StateFlow<Int> = _cart.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Tax PPN Configuration
    private val _isTaxEnabled = MutableStateFlow(prefs.isTaxEnabled)
    val isTaxEnabled: StateFlow<Boolean> = _isTaxEnabled.asStateFlow()

    private val _taxPercentage = MutableStateFlow(prefs.taxPercentage)
    val taxPercentage: StateFlow<Double> = _taxPercentage.asStateFlow()

    val taxAmount: StateFlow<Double> = combine(_cart, _isTaxEnabled, _taxPercentage) { items, enabled, rate ->
        if (enabled) {
            val subtotal = items.sumOf { it.subtotal }
            subtotal * rate / 100.0
        } else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val grandTotal: StateFlow<Double> = combine(cartTotal, taxAmount) { subtotal, tax ->
        subtotal + tax
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setTaxConfig(enabled: Boolean, rate: Double) {
        prefs.isTaxEnabled = enabled
        prefs.taxPercentage = rate
        _isTaxEnabled.value = enabled
        _taxPercentage.value = rate
        _toastMessage.value = if (enabled) "Pajak PPN ${rate.toInt()}% diaktifkan" else "Pajak PPN dinonaktifkan"
    }

    // Transactions & Details
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _lastTransactionDetail = MutableStateFlow<TransactionDetail?>(null)
    val lastTransactionDetail: StateFlow<TransactionDetail?> = _lastTransactionDetail.asStateFlow()

    // Expenses
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    // Stock Logs
    private val _stockLogs = MutableStateFlow<List<StockLog>>(emptyList())
    val stockLogs: StateFlow<List<StockLog>> = _stockLogs.asStateFlow()

    // Summary, Period, Custom Date Range & Sort Order
    private val _selectedPeriod = MutableStateFlow(PeriodFilter.TODAY)
    val selectedPeriod: StateFlow<PeriodFilter> = _selectedPeriod.asStateFlow()

    private val _customDateRange = MutableStateFlow<Pair<Long, Long>?>(null)
    val customDateRange: StateFlow<Pair<Long, Long>?> = _customDateRange.asStateFlow()

    private val _selectedSortOrder = MutableStateFlow(DateSortOrder.NEWEST)
    val selectedSortOrder: StateFlow<DateSortOrder> = _selectedSortOrder.asStateFlow()

    private val _summary = MutableStateFlow(FinancialSummary())
    val summary: StateFlow<FinancialSummary> = _summary.asStateFlow()

    // Export status message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        loadUserSession()
        refreshAll()
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setPeriod(period: PeriodFilter) {
        _customDateRange.value = null
        _selectedPeriod.value = period
        loadSummary()
        loadTransactions()
    }

    fun setCustomDateRange(startMs: Long, endMs: Long) {
        _customDateRange.value = Pair(startMs, endMs)
        loadSummary()
        loadTransactions()
    }

    fun resetDateFilter() {
        _customDateRange.value = null
        _selectedPeriod.value = PeriodFilter.TODAY
        loadSummary()
        loadTransactions()
    }

    fun setSortOrder(order: DateSortOrder) {
        _selectedSortOrder.value = order
        loadTransactions()
    }

    fun refreshAll() {
        loadUsers()
        loadCategories()
        loadProducts()
        loadTransactions()
        loadExpenses()
        loadStockLogs()
        loadSummary()
    }

    // ================= USER SESSION, AUTH & TIMEOUT =================
    fun setSelectedTabIndex(index: Int) {
        _selectedTabIndex.value = index
        updateLastActiveTimestamp()
    }

    fun checkSessionTimeout(): Boolean {
        val activeId = prefs.activeUserId
        val lastActive = prefs.lastActiveTimestamp
        val now = System.currentTimeMillis()
        val timeoutMillis = 30 * 60 * 1000L // 30 Menit Timeout

        if (activeId != -1L && lastActive > 0 && (now - lastActive) > timeoutMillis) {
            logout()
            _toastMessage.value = "Sesi telah berakhir (>30 menit tidak aktif). Silakan login kembali."
            return true
        }
        return false
    }

    fun updateLastActiveTimestamp() {
        if (_currentUser.value != null) {
            prefs.lastActiveTimestamp = System.currentTimeMillis()
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            val users = repository.getAllUsers()
            _allUsers.value = users

            if (checkSessionTimeout()) {
                return@launch
            }

            val activeId = _currentUser.value?.id ?: prefs.activeUserId
            if (activeId != -1L) {
                val updatedActiveUser = users.firstOrNull { it.id == activeId }
                if (updatedActiveUser != null) {
                    _currentUser.value = updatedActiveUser
                    updateLastActiveTimestamp()
                }
            }
        }
    }

    fun loadUserSession() {
        loadUsers()
    }

    fun loginWithPin(pin: String): Boolean {
        val user = _allUsers.value.firstOrNull { it.pin == pin }
        if (user != null) {
            loginUser(user)
            return true
        }
        return false
    }

    fun loginUser(user: User) {
        _currentUser.value = user
        prefs.activeUserId = user.id
        updateLastActiveTimestamp()
        _selectedTabIndex.value = 0 // Reset ke menu Kasir saat login baru!
        _toastMessage.value = "Selamat datang, ${user.name} (${user.role.displayName})"
    }

    fun logout() {
        _currentUser.value = null
        prefs.clearSession()
        _selectedTabIndex.value = 0
        _toastMessage.value = "Berhasil logout"
    }

    fun saveUser(
        id: Long = 0L,
        name: String,
        pin: String,
        role: UserRole,
        address: String = "",
        phoneNumber: String = "",
        profileImagePath: String = "",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (name.isBlank() || pin.length < 4) {
                onError("Nama dan PIN (min 4 angka) wajib diisi!")
                return@launch
            }
            val user = User(
                id = id,
                name = name,
                pin = pin,
                role = role,
                address = address,
                phoneNumber = phoneNumber,
                profileImagePath = profileImagePath
            )
            if (id == 0L) {
                repository.addUser(user)
                _toastMessage.value = "Pengguna $name berhasil ditambahkan!"
            } else {
                repository.updateUser(user)
                _toastMessage.value = "Identitas $name berhasil diperbarui!"
            }
            loadUsers()
            onSuccess()
        }
    }

    fun deleteUser(id: Long) {
        viewModelScope.launch {
            repository.deleteUser(id)
            _toastMessage.value = "Pengguna telah dihapus"
            loadUsers()
        }
    }

    // ================= CATEGORIES MANAGEMENT (OWNER ONLY) =================
    fun loadCategories() {
        viewModelScope.launch {
            _categoriesList.value = repository.getCategories()
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.addCategory(name)
                _toastMessage.value = "Kategori '$name' berhasil ditambahkan"
                loadCategories()
            }
        }
    }

    fun updateCategory(id: Long, newName: String) {
        viewModelScope.launch {
            if (newName.isNotBlank()) {
                repository.updateCategory(id, newName)
                _toastMessage.value = "Kategori diperbarui"
                loadCategories()
            }
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            repository.deleteCategory(id)
            _toastMessage.value = "Kategori dihapus"
            loadCategories()
        }
    }

    // ================= DATABASE STORAGE FOLDER =================
    fun exportDatabaseToFolder(
        folderPath: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val targetDir = File(folderPath)
            val result = repository.exportDatabaseToFolder(targetDir)
            result.onSuccess { path ->
                prefs.customDbFolder = folderPath
                _customDbFolder.value = folderPath
                _toastMessage.value = "Database tersimpan ke folder $path"
                onSuccess(path)
            }.onFailure { err ->
                val msg = err.message ?: "Gagal menyimpan database"
                _toastMessage.value = msg
                onError(msg)
            }
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            _products.value = repository.getProducts()
        }
    }

    fun loadTransactions() {
        viewModelScope.launch {
            val range = _customDateRange.value
            val list = if (range != null) {
                repository.getTransactionsCustom(range.first, range.second)
            } else {
                repository.getTransactions(_selectedPeriod.value)
            }
            _transactions.value = if (_selectedSortOrder.value == DateSortOrder.NEWEST) {
                list.sortedByDescending { it.timestamp }
            } else {
                list.sortedBy { it.timestamp }
            }
        }
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _expenses.value = repository.getExpenses()
        }
    }

    fun loadStockLogs() {
        viewModelScope.launch {
            _stockLogs.value = repository.getStockLogs()
        }
    }

    fun loadSummary() {
        viewModelScope.launch {
            val range = _customDateRange.value
            _summary.value = if (range != null) {
                repository.getSummaryCustom(range.first, range.second)
            } else {
                repository.getSummary(_selectedPeriod.value)
            }
        }
    }

    // ================= CART OPERATIONS =================
    fun addToCart(product: Product) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val existing = current[index]
            if (existing.quantity < product.stock) {
                current[index] = existing.copy(quantity = existing.quantity + 1)
                _cart.value = current
            } else {
                _toastMessage.value = "Stok ${product.name} tidak mencukupi (sisa ${product.stock})"
            }
        } else {
            if (product.stock > 0) {
                current.add(CartItem(product, 1))
                _cart.value = current
            } else {
                _toastMessage.value = "Stok ${product.name} habis!"
            }
        }
    }

    fun decreaseQuantity(productId: Long) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val existing = current[index]
            if (existing.quantity > 1) {
                current[index] = existing.copy(quantity = existing.quantity - 1)
                _cart.value = current
            } else {
                current.removeAt(index)
                _cart.value = current
            }
        }
    }

    fun removeFromCart(productId: Long) {
        _cart.value = _cart.value.filter { it.product.id != productId }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    // ================= CHECKOUT =================
    fun processCheckout(
        paidAmount: Double,
        paymentMethod: String,
        notes: String,
        proofImagePath: String = "",
        onSuccess: (TransactionDetail) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userId = _currentUser.value?.id ?: 1L
            val currentTax = taxAmount.value
            val result = repository.processCheckout(_cart.value, paidAmount, paymentMethod, notes, proofImagePath, userId, currentTax)
            result.onSuccess { detail ->
                _lastTransactionDetail.value = detail
                clearCart()
                refreshAll()
                onSuccess(detail)
            }.onFailure { err ->
                onError(err.message ?: "Terjadi kesalahan saat transaksi")
            }
        }
    }

    fun dismissLastTransaction() {
        _lastTransactionDetail.value = null
    }

    suspend fun getTransactionDetail(txId: Long): TransactionDetail? {
        return repository.getTransactionDetail(txId)
    }

    // ================= CANCEL / VOID TRANSACTION =================
    fun cancelTransaction(
        txId: Long,
        reason: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.cancelTransaction(txId, reason)
            result.onSuccess {
                _toastMessage.value = "Transaksi berhasil dibatalkan & stok barang dikembalikan!"
                refreshAll()
                onSuccess()
            }.onFailure { err ->
                val msg = err.message ?: "Gagal membatalkan transaksi"
                _toastMessage.value = msg
                onError(msg)
            }
        }
    }

    // ================= SCAN BARCODE =================
    fun handleBarcodeScan(
        barcode: String,
        onProductFound: (Product) -> Unit,
        onProductNotFound: (String) -> Unit
    ) {
        val trimmed = barcode.trim()
        val foundProduct = _products.value.firstOrNull { 
            it.barcode.equals(trimmed, ignoreCase = true) 
        }

        if (foundProduct != null) {
            addToCart(foundProduct)
            onProductFound(foundProduct)
        } else {
            onProductNotFound(trimmed)
        }
    }

    // ================= PRODUCT CRUD =================
    fun saveProduct(
        id: Long = 0,
        name: String,
        barcode: String,
        category: String,
        costPrice: Double,
        sellingPrice: Double,
        stock: Int,
        minStockAlert: Int,
        unit: String,
        imagePath: String = "",
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val product = Product(
                id = id,
                name = name,
                barcode = barcode,
                category = category,
                costPrice = costPrice,
                sellingPrice = sellingPrice,
                stock = stock,
                minStockAlert = minStockAlert,
                unit = unit,
                imagePath = imagePath
            )
            if (id == 0L) {
                repository.addProduct(product)
                _toastMessage.value = "Produk berhasil ditambahkan"
            } else {
                repository.updateProduct(product)
                _toastMessage.value = "Produk berhasil diperbarui"
            }
            loadProducts()
            onComplete()
        }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch {
            repository.deleteProduct(id)
            _toastMessage.value = "Produk telah dihapus"
            loadProducts()
        }
    }

    // ================= STOCK ADJUSTMENT / RESTOCK =================
    fun adjustStock(
        productId: Long,
        qty: Int,
        type: String,
        notes: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.adjustStock(productId, qty, type, notes)
            if (success) {
                _toastMessage.value = "Stok berhasil disesuaikan"
                loadProducts()
                loadStockLogs()
                onSuccess()
            } else {
                onError("Gagal menyesuaikan stok. Periksa kembali jumlah!")
            }
        }
    }

    // ================= EXPENSES =================
    fun addExpense(
        category: String,
        amount: Double,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val userId = _currentUser.value?.id ?: 0L
            repository.addExpense(
                Expense(
                    category = category,
                    amount = amount,
                    notes = notes,
                    userId = userId
                )
            )
            _toastMessage.value = "Pengeluaran berhasil dicatat"
            loadExpenses()
            loadSummary()
            onSuccess()
        }
    }

    fun updateExpense(
        id: Long,
        category: String,
        amount: Double,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateExpense(
                Expense(
                    id = id,
                    category = category,
                    amount = amount,
                    notes = notes
                )
            )
            _toastMessage.value = "Pengeluaran berhasil diperbarui"
            loadExpenses()
            loadSummary()
            onSuccess()
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            _toastMessage.value = "Pengeluaran dihapus"
            loadExpenses()
            loadSummary()
        }
    }

    // ================= EXPORT =================
    fun exportFinancialReport() {
        viewModelScope.launch {
            try {
                val range = _customDateRange.value
                val path = if (range != null) {
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale("id", "ID"))
                    val periodTitle = "${sdf.format(java.util.Date(range.first))} - ${sdf.format(java.util.Date(range.second))}"
                    repository.exportFinancialReportCustom(range.first, range.second, periodTitle, _selectedSortOrder.value)
                } else {
                    repository.exportFinancialReport(_selectedPeriod.value, _selectedSortOrder.value)
                }
                _toastMessage.value = "Laporan berhasil dibuat! Membuka menu bagikan..."
                repository.shareReportFile(path)
            } catch (e: Exception) {
                _toastMessage.value = "Gagal ekspor: ${e.message}"
            }
        }
    }

    fun exportStockReport() {
        viewModelScope.launch {
            try {
                val path = repository.exportStockReport()
                _toastMessage.value = "Data stok berhasil dibuat! Membuka menu bagikan..."
                repository.shareReportFile(path)
            } catch (e: Exception) {
                _toastMessage.value = "Gagal ekspor: ${e.message}"
            }
        }
    }
}
