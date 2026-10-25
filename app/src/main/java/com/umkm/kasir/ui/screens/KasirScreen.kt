package com.umkm.kasir.ui.screens

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.umkm.kasir.data.model.CartItem
import com.umkm.kasir.data.model.Product
import com.umkm.kasir.data.model.toRupiah
import com.umkm.kasir.ui.components.BarcodeScannerDialog
import com.umkm.kasir.ui.components.EmptyState
import com.umkm.kasir.ui.components.ProductThumbnail
import com.umkm.kasir.ui.components.ProofThumbnail
import com.umkm.kasir.ui.components.ReceiptDialog
import com.umkm.kasir.ui.components.StockBadge
import com.umkm.kasir.ui.viewmodel.KasirViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    viewModel: KasirViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val products by viewModel.filteredProducts.collectAsState()
    val allProducts by viewModel.products.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val cartTotal by viewModel.cartTotal.collectAsState()
    val taxAmount by viewModel.taxAmount.collectAsState()
    val grandTotal by viewModel.grandTotal.collectAsState()
    val cartCount by viewModel.cartItemCount.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val lastTxDetail by viewModel.lastTransactionDetail.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var showCartSheet by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var unknownScannedBarcode by remember { mutableStateOf<String?>(null) }
    var showAddProductWithBarcode by remember { mutableStateOf(false) }

    // Categories list
    val categories = remember(allProducts) {
        listOf("Semua") + allProducts.map { it.category }.distinct().filter { it.isNotBlank() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header: Branding Logo & Quick Scan Barcode Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            Icons.Default.PointOfSale,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Kasir UMKM",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Pilih barang atau scan barcode transaksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Big Scan Barcode Button
                Button(
                    onClick = { showBarcodeScanner = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scan",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan", fontWeight = FontWeight.Bold)
                }
            }

            // Search Bar & Filter Categories
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Ketik nama barang / barcode...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Categories Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { viewModel.setSelectedCategory(category) },
                            label = { Text(category) }
                        )
                    }
                }
            }

            // Products Catalog - Adaptive Grid for compact presentation
            if (products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        message = "Barang tidak ditemukan",
                        subMessage = if (searchQuery.isNotBlank()) "Coba kata kunci lain atau scan barcode barang" else "Tambahkan produk di menu Stok Barang"
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductKasirCard(
                            product = product,
                            onAddToCart = { viewModel.addToCart(product) }
                        )
                    }
                    // Bottom space so floating cart bar doesn't cover items
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
        }

        // Floating Cart Summary Bar
        if (cartCount > 0) {
            Surface(
                shadowElevation = 10.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = "$cartCount",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (taxAmount > 0.0) "Total Tagihan (+PPN)" else "Total Belanja",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = grandTotal.toRupiah(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Button(
                        onClick = { showCartSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Keranjang / Bayar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet untuk Keranjang Belanja
    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CartSheetContent(
                cart = cart,
                subtotal = cartTotal,
                taxAmount = taxAmount,
                total = grandTotal,
                onIncrease = { viewModel.addToCart(it.product) },
                onDecrease = { viewModel.decreaseQuantity(it.product.id) },
                onRemove = { viewModel.removeFromCart(it.product.id) },
                onClearAll = { viewModel.clearCart() },
                onCheckout = {
                    showCartSheet = false
                    showCheckoutDialog = true
                }
            )
        }
    }

    // Barcode Scanner Dialog
    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { barcode ->
                showBarcodeScanner = false
                viewModel.handleBarcodeScan(
                    barcode = barcode,
                    onProductFound = { p ->
                        Toast.makeText(context, "Ditambahkan: ${p.name}", Toast.LENGTH_SHORT).show()
                    },
                    onProductNotFound = { code ->
                        unknownScannedBarcode = code
                    }
                )
            }
        )
    }

    // Dialog Tambah Produk Baru jika Barcode Tidak Ditemukan
    if (unknownScannedBarcode != null) {
        AlertDialog(
            onDismissRequest = { unknownScannedBarcode = null },
            title = { Text("Barcode Tidak Terdaftar") },
            text = { Text("Barcode '$unknownScannedBarcode' belum terdaftar di database. Ingin menambahkannya sebagai produk baru sekarang?") },
            confirmButton = {
                Button(
                    onClick = {
                        unknownScannedBarcode = null
                        showAddProductWithBarcode = true
                    }
                ) {
                    Text("Tambah Produk")
                }
            },
            dismissButton = {
                TextButton(onClick = { unknownScannedBarcode = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Form Tambah Produk Langsung dari Barcode Scan
    if (showAddProductWithBarcode && unknownScannedBarcode != null) {
        ProductFormDialog(
            product = Product(name = "", barcode = unknownScannedBarcode ?: "", costPrice = 0.0, sellingPrice = 0.0, stock = 10),
            isOwner = currentUser?.role == com.umkm.kasir.data.model.UserRole.OWNER,
            onDismiss = { showAddProductWithBarcode = false },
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
                        showAddProductWithBarcode = false
                    }
                )
            }
        )
    }

    // Checkout Dialog
    if (showCheckoutDialog) {
        CheckoutDialog(
            subtotal = cartTotal,
            taxAmount = taxAmount,
            totalAmount = grandTotal,
            onDismiss = { showCheckoutDialog = false },
            onConfirm = { paid, method, notes, proofImage ->
                viewModel.processCheckout(
                    paidAmount = paid,
                    paymentMethod = method,
                    notes = notes,
                    proofImagePath = proofImage,
                    onSuccess = {
                        showCheckoutDialog = false
                    },
                    onError = {
                        // Handled via ViewModel toast
                    }
                )
            }
        )
    }

    // Receipt Dialog (Struk Transaksi)
    if (lastTxDetail != null) {
        ReceiptDialog(
            detail = lastTxDetail!!,
            cashierName = currentUser?.name ?: "Kasir Utama",
            onDismiss = { viewModel.dismissLastTransaction() }
        )
    }
}

@Composable
fun ProductKasirCard(
    product: Product,
    onAddToCart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            ProductThumbnail(
                imagePath = product.imagePath,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (product.barcode.isNotBlank()) {
                    Text(
                        text = "Barcode: ${product.barcode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.sellingPrice.toRupiah(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = " / ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                StockBadge(stock = product.stock, minAlert = product.minStockAlert, unit = product.unit)
            }

            Button(
                onClick = onAddToCart,
                enabled = product.stock > 0,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Beli", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Beli", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CartSheetContent(
    cart: List<CartItem>,
    subtotal: Double,
    taxAmount: Double,
    total: Double,
    onIncrease: (CartItem) -> Unit,
    onDecrease: (CartItem) -> Unit,
    onRemove: (CartItem) -> Unit,
    onClearAll: () -> Unit,
    onCheckout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Keranjang Belanja",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onClearAll) {
                Text("Kosongkan", color = MaterialTheme.colorScheme.error)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (cart.isEmpty()) {
            EmptyState(
                message = "Keranjang masih kosong",
                subMessage = "Pilih produk dari daftar untuk ditambahkan ke keranjang"
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
            ) {
                items(cart, key = { it.product.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${item.product.sellingPrice.toRupiah()} x ${item.quantity} = ${item.subtotal.toRupiah()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilledTonalIconButton(
                                    onClick = { onDecrease(item) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurang", modifier = Modifier.size(16.dp))
                                }

                                Text(
                                    text = "${item.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                )

                                FilledTonalIconButton(
                                    onClick = { onIncrease(item) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(16.dp))
                                }

                                IconButton(onClick = { onRemove(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            if (taxAmount > 0.0) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                    Text(subtotal.toRupiah(), fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Pajak PPN (11%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("+${taxAmount.toRupiah()}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Total Tagihan", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = total.toRupiah(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onCheckout,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text("Lanjut ke Pembayaran", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutDialog(
    subtotal: Double,
    taxAmount: Double,
    totalAmount: Double,
    onDismiss: () -> Unit,
    onConfirm: (paidAmount: Double, paymentMethod: String, notes: String, proofImagePath: String) -> Unit
) {
    val context = LocalContext.current
    var paidAmountText by remember { mutableStateOf(totalAmount.toLong().toString()) }
    var selectedMethod by remember { mutableStateOf("Tunai") }
    var notes by remember { mutableStateOf("") }
    var proofImagePath by remember { mutableStateOf("") }

    val paidAmount = paidAmountText.toDoubleOrNull() ?: 0.0
    val changeAmount = paidAmount - totalAmount
    val isValid = paidAmount >= totalAmount || selectedMethod != "Tunai"

    // Camera and Gallery Launchers
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraFile != null && tempCameraFile!!.exists()) {
            proofImagePath = tempCameraFile!!.absolutePath
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val proofsDir = File(context.filesDir, "proofs").apply { mkdirs() }
                val targetFile = File(proofsDir, "proof_${System.currentTimeMillis()}.jpg")
                targetFile.outputStream().use { out ->
                    inputStream?.copyTo(out)
                }
                proofImagePath = targetFile.absolutePath
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pembayaran Penjualan") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Subtotal Barang", style = MaterialTheme.typography.bodySmall)
                            Text(subtotal.toRupiah(), fontWeight = FontWeight.SemiBold)
                        }
                        if (taxAmount > 0.0) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Pajak PPN (11%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+${taxAmount.toRupiah()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Total Tagihan", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = totalAmount.toRupiah(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Metode Pembayaran:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tunai", "QRIS", "Transfer").forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = {
                                selectedMethod = method
                                if (method != "Tunai") paidAmountText = totalAmount.toLong().toString()
                            },
                            label = { Text(method) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (selectedMethod == "Tunai") {
                    OutlinedTextField(
                        value = paidAmountText,
                        onValueChange = { paidAmountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Uang Dibayarkan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tombol Uang Pas / Nominal Cepat
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { paidAmountText = totalAmount.toLong().toString() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Uang Pas", fontSize = 11.sp)
                        }

                        val rounded1 = (Math.ceil(totalAmount / 10000.0) * 10000).toLong()
                        if (rounded1 > totalAmount) {
                            FilledTonalButton(
                                onClick = { paidAmountText = rounded1.toString() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(rounded1.toDouble().toRupiah(), fontSize = 11.sp)
                            }
                        }

                        val rounded2 = (Math.ceil(totalAmount / 50000.0) * 50000).toLong()
                        if (rounded2 > totalAmount && rounded2 != rounded1) {
                            FilledTonalButton(
                                onClick = { paidAmountText = rounded2.toString() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(rounded2.toDouble().toRupiah(), fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (changeAmount >= 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color(0xFFFFEBEE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text("Kembalian", fontWeight = FontWeight.Bold)
                            Text(
                                text = if (changeAmount >= 0) changeAmount.toRupiah() else "Uang Kurang!",
                                fontWeight = FontWeight.Bold,
                                color = if (changeAmount >= 0) MaterialTheme.colorScheme.primary else Color(0xFFC62828)
                            )
                        }
                    }
                } else {
                    // Upload / Ambil Foto Bukti Transfer / QRIS
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Foto Bukti Pembayaran ($selectedMethod):", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))

                    if (proofImagePath.isNotBlank()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            ProofThumbnail(
                                imagePath = proofImagePath,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            )
                        }
                        TextButton(
                            onClick = { proofImagePath = "" },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Hapus Foto", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val proofsDir = File(context.filesDir, "proofs").apply { mkdirs() }
                                        val targetFile = File(proofsDir, "proof_${System.currentTimeMillis()}.jpg")
                                        tempCameraFile = targetFile
                                        val uri = FileProvider.getUriForFile(context, "com.umkm.kasir.fileprovider", targetFile)
                                        cameraLauncher.launch(uri)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        Toast.makeText(context, "Gagal membuka kamera", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kamera", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Galeri", fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Transaksi (Opsional)") },
                    placeholder = { Text("Contoh: Nama pembeli, meja 4, dll.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(paidAmount, selectedMethod, notes, proofImagePath) },
                enabled = isValid
            ) {
                Text("Selesaikan Pembayaran")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
