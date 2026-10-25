package com.umkm.kasir.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umkm.kasir.data.model.Product
import com.umkm.kasir.data.model.StockLog
import com.umkm.kasir.data.model.UserRole
import com.umkm.kasir.data.model.toRupiah
import com.umkm.kasir.ui.components.BarcodeScannerDialog
import com.umkm.kasir.ui.components.EmptyState
import com.umkm.kasir.ui.components.ProductThumbnail
import com.umkm.kasir.ui.components.StockBadge
import com.umkm.kasir.ui.viewmodel.KasirViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    viewModel: KasirViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()
    val stockLogs by viewModel.stockLogs.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isOwner = currentUser?.role == UserRole.OWNER

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var filterLowStockOnly by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var showScanToFind by remember { mutableStateOf(false) }

    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToAdjustStock by remember { mutableStateOf<Product?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    val categories = remember(products) {
        val preset = listOf("Semua", "Makanan", "Minuman", "Sembako", "Elektronik", "Pakaian", "Lain-lain")
        val fromProducts = products.map { it.category }.filter { it.isNotBlank() }
        (preset + fromProducts).distinct()
    }

    val displayedProducts = remember(products, searchQuery, filterLowStockOnly, selectedCategoryFilter) {
        products.filter { p ->
            val matchQuery = p.name.contains(searchQuery, ignoreCase = true) || 
                             p.category.contains(searchQuery, ignoreCase = true) ||
                             p.barcode.contains(searchQuery, ignoreCase = true)
            val matchLow = !filterLowStockOnly || p.isLowStock
            val matchCat = (selectedCategoryFilter == "Semua") || p.category.equals(selectedCategoryFilter, ignoreCase = true)
            matchQuery && matchLow && matchCat
        }
    }

    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header with Export Button
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column {
                    Text(
                        text = "Stok & Barang",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Total ${products.size} macam barang terdaftar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.exportStockReport() },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ekspor / Bagikan", fontSize = 12.sp)
                }
            }

            // Tabs: Katalog Stok vs Riwayat Mutasi
            PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Katalog Barang") },
                    icon = { Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Riwayat Mutasi") },
                    icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            if (selectedTabIndex == 0) {
                // Filter & Search with Barcode Scanner
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari barang / barcode...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )

                        // Scan Barcode Button to Find Product
                        Button(
                            onClick = { showScanToFind = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick filter: Stok Normal vs Menipis
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !filterLowStockOnly,
                            onClick = { filterLowStockOnly = false },
                            label = { Text("Semua (${products.size})") }
                        )
                        val lowCount = products.count { it.isLowStock }
                        FilterChip(
                            selected = filterLowStockOnly,
                            onClick = { filterLowStockOnly = true },
                            label = { Text("Stok Menipis ($lowCount)") },
                            leadingIcon = if (lowCount > 0) {
                                { Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFE65100)) }
                            } else null
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Kategori Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategoryFilter == cat,
                                onClick = { selectedCategoryFilter = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                if (displayedProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            message = if (filterLowStockOnly) "Semua stok barang aman!" else "Barang tidak ditemukan",
                            subMessage = if (filterLowStockOnly) "Tidak ada barang di bawah batas minimum" else "Tekan tombol + di pojok kanan bawah untuk menambah produk baru"
                        )
                    }
                } else {
                    if (isWideScreen) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 340.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(displayedProducts, key = { it.id }) { product ->
                                StockProductItemCard(
                                    product = product,
                                    onAdjustStock = { productToAdjustStock = product },
                                    onEdit = { productToEdit = product },
                                    onDelete = { productToDelete = product }
                                )
                            }
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Spacer(modifier = Modifier.height(80.dp))
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(displayedProducts, key = { it.id }) { product ->
                                StockProductItemCard(
                                    product = product,
                                    onAdjustStock = { productToAdjustStock = product },
                                    onEdit = { productToEdit = product },
                                    onDelete = { productToDelete = product }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(80.dp)) }
                        }
                    }
                }
            } else {
                // Riwayat Mutasi Stok
                if (stockLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(message = "Belum ada riwayat mutasi stok")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        items(stockLogs, key = { it.id }) { log ->
                            StockLogCard(log = log)
                        }
                    }
                }
            }
        }

        // FAB Add Product
        if (selectedTabIndex == 0) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
            }
        }
    }

    // Barcode Scanner Dialog for search
    if (showScanToFind) {
        BarcodeScannerDialog(
            onDismiss = { showScanToFind = false },
            onBarcodeScanned = { scannedCode ->
                showScanToFind = false
                searchQuery = scannedCode
            }
        )
    }

    // Add / Edit Product Dialog (Dengan Upload & Foto Barang & Filter Kategori Terbatas)
    if (showAddDialog || productToEdit != null) {
        val editing = productToEdit
        ProductFormDialog(
            product = editing,
            isOwner = isOwner,
            onDismiss = {
                showAddDialog = false
                productToEdit = null
            },
            onSave = { id, name, barcode, cat, cost, sell, stock, minAlert, unit, imagePath ->
                viewModel.saveProduct(
                    id = id,
                    name = name,
                    barcode = barcode,
                    category = cat,
                    costPrice = cost,
                    sellingPrice = sell,
                    stock = stock,
                    minStockAlert = minAlert,
                    unit = unit,
                    imagePath = imagePath,
                    onComplete = {
                        showAddDialog = false
                        productToEdit = null
                    }
                )
            }
        )
    }

    // Adjust Stock / Stock Checking Dialog
    if (productToAdjustStock != null) {
        StockAdjustmentDialog(
            product = productToAdjustStock!!,
            onDismiss = { productToAdjustStock = null },
            onConfirm = { qty, type, notes ->
                viewModel.adjustStock(
                    productId = productToAdjustStock!!.id,
                    qty = qty,
                    type = type,
                    notes = notes,
                    onSuccess = { productToAdjustStock = null },
                    onError = { /* handled by VM toast */ }
                )
            }
        )
    }

    // Delete Confirmation Dialog
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Hapus Produk") },
            text = { Text("Yakin ingin menghapus produk '${productToDelete?.name}'? Riwayat transaksi lama tetap tersimpan.") },
            confirmButton = {
                Button(
                    onClick = {
                        productToDelete?.let { viewModel.deleteProduct(it.id) }
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun StockProductItemCard(
    product: Product,
    onAdjustStock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Tampilan Foto Barang
                ProductThumbnail(
                    imagePath = product.imagePath,
                    modifier = Modifier.size(68.dp),
                    placeholderIconSize = 32
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        StockBadge(stock = product.stock, minAlert = product.minStockAlert, unit = product.unit)
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kategori: ${product.category}${if (product.barcode.isNotBlank()) " • Barcode: ${product.barcode}" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            // Pricing Info
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Harga Modal (HPP)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(product.costPrice.toRupiah(), fontWeight = FontWeight.SemiBold)
                }
                Column {
                    Text("Harga Jual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(product.sellingPrice.toRupiah(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                    val margin = product.sellingPrice - product.costPrice
                    Text("Margin Untung", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(margin.toRupiah(), fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onAdjustStock,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cek / Ubah Stok", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun StockLogCard(log: StockLog) {
    val (typeColor, typeText) = when (log.changeType) {
        "PENJUALAN" -> Pair(Color(0xFFC62828), "Penjualan Kasir")
        "KULAKAN_MASUK" -> Pair(Color(0xFF2E7D32), "Kulakan / Restock")
        "RETUR_BATAL" -> Pair(Color(0xFF00897B), "Retur / Batal Transaksi (+)")
        "PENYESUAIAN" -> Pair(Color(0xFF1565C0), "Koreksi Fisik (Opname)")
        "RUSAK_HILANG" -> Pair(Color(0xFFD84315), "Barang Rusak/Expired")
        else -> Pair(Color(0xFF455A64), log.changeType)
    }

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = typeText,
                        color = typeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = " • ${log.formattedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = log.productName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                if (log.notes.isNotBlank()) {
                    Text(
                        text = "Catatan: ${log.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val qtyStr = if (log.quantityChanged > 0) "+${log.quantityChanged}" else log.quantityChanged.toString()
                Text(
                    text = qtyStr,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (log.quantityChanged > 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Text(
                    text = "Sisa: ${log.stockAfter}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ProductFormDialog(
    product: Product?,
    isOwner: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (id: Long, name: String, barcode: String, cat: String, cost: Double, sell: Double, stock: Int, minAlert: Int, unit: String, imagePath: String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(product?.name ?: "") }
    var barcode by remember { mutableStateOf(product?.barcode ?: "") }
    val standardCategories = listOf("Makanan", "Minuman", "Sembako", "Elektronik", "Pakaian", "Lain-lain")
    var category by remember { mutableStateOf(product?.category ?: standardCategories[0]) }
    var costPrice by remember { mutableStateOf(product?.costPrice?.toInt()?.toString() ?: "") }
    var sellingPrice by remember { mutableStateOf(product?.sellingPrice?.toInt()?.toString() ?: "") }
    var stock by remember { mutableStateOf(product?.stock?.toString() ?: "0") }
    var minStock by remember { mutableStateOf(product?.minStockAlert?.toString() ?: "5") }
    var unit by remember { mutableStateOf(product?.unit ?: "pcs") }
    var imagePath by remember { mutableStateOf(product?.imagePath ?: "") }
    var showScanBarcode by remember { mutableStateOf(false) }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val imagesDir = File(context.filesDir, "product_images").apply { mkdirs() }
                val targetFile = File(imagesDir, "prod_${System.currentTimeMillis()}.jpg")
                targetFile.outputStream().use { out ->
                    inputStream?.copyTo(out)
                }
                imagePath = targetFile.absolutePath
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val isFormValid = name.isNotBlank() && (sellingPrice.toDoubleOrNull() ?: 0.0) > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Tambah Barang Baru" else "Edit Barang") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Section 1: Upload Foto Barang
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { imagePickerLauncher.launch("image/*") }
                            .padding(vertical = 4.dp)
                    ) {
                        ProductThumbnail(
                            imagePath = imagePath,
                            modifier = Modifier.size(76.dp),
                            placeholderIconSize = 36
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (imagePath.isBlank()) "Pilih Foto Barang" else "Ganti Foto", fontSize = 13.sp)
                            }
                            if (imagePath.isNotBlank()) {
                                TextButton(
                                    onClick = { imagePath = "" },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Hapus Foto", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Barang *") },
                        placeholder = { Text("Contoh: Minyak Goreng Bimoli 1L") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Barcode input with Instant Scan Camera Button
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text("Kode / Barcode Kemasan") },
                            placeholder = { Text("Ketik atau scan barcode") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { showScanBarcode = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode")
                        }
                    }
                }

                // Selection Limit for Categories
                item {
                    Column {
                        Text("Pilih Kategori Barang *", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(standardCategories) { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        if (isOwner) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = category,
                                onValueChange = { category = it },
                                label = { Text("Kategori Kustom (Owner)") },
                                placeholder = { Text("Ketik kategori baru") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Satuan Barang") },
                        placeholder = { Text("pcs, botol, kg, bungkus") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costPrice,
                            onValueChange = { costPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Harga Modal (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sellingPrice,
                            onValueChange = { sellingPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Harga Jual (Rp) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (product == null) {
                    item {
                        OutlinedTextField(
                            value = stock,
                            onValueChange = { stock = it.filter { c -> c.isDigit() } },
                            label = { Text("Jumlah Stok Awal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it.filter { c -> c.isDigit() } },
                        label = { Text("Batas Peringatan Stok Menipis") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        product?.id ?: 0L,
                        name,
                        barcode,
                        category,
                        costPrice.toDoubleOrNull() ?: 0.0,
                        sellingPrice.toDoubleOrNull() ?: 0.0,
                        stock.toIntOrNull() ?: 0,
                        minStock.toIntOrNull() ?: 5,
                        unit.ifBlank { "pcs" },
                        imagePath
                    )
                },
                enabled = isFormValid
            ) {
                Text("Simpan Produk")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )

    if (showScanBarcode) {
        BarcodeScannerDialog(
            onDismiss = { showScanBarcode = false },
            onBarcodeScanned = { code ->
                barcode = code
                showScanBarcode = false
            }
        )
    }
}

@Composable
fun StockAdjustmentDialog(
    product: Product,
    onDismiss: () -> Unit,
    onConfirm: (qty: Int, type: String, notes: String) -> Unit
) {
    var qtyText by remember { mutableStateOf("") }
    val types = listOf(
        "KULAKAN_MASUK" to "Kulakan / Restock (+)",
        "PENYESUAIAN" to "Koreksi Stok (Ganti Nilai)",
        "RUSAK_HILANG" to "Barang Rusak / Expired (-)"
    )
    var selectedType by remember { mutableStateOf(types[0].first) }
    var notes by remember { mutableStateOf("") }

    val qty = qtyText.toIntOrNull() ?: 0
    val isValid = qty > 0 || selectedType == "PENYESUAIAN"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kelola Stok: ${product.name}") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text("Stok Saat Ini saat ini:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${product.stock} ${product.unit}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Pilih Jenis Perubahan:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.forEach { (typeKey, typeLabel) ->
                        FilterChip(
                            selected = selectedType == typeKey,
                            onClick = { selectedType = typeKey },
                            label = { Text(typeLabel) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { c -> c.isDigit() } },
                    label = { Text(if (selectedType == "PENYESUAIAN") "Nilai Stok Baru Fisik" else "Jumlah Barang (${product.unit}) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan / Alasan (Opsional)") },
                    placeholder = { Text("Contoh: Beli dari supplier A, pecah, dll.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(qty, selectedType, notes) },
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
