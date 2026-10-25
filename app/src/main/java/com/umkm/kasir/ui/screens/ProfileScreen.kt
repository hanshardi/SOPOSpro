package com.umkm.kasir.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umkm.kasir.data.model.UserRole
import com.umkm.kasir.ui.components.CategoryManagementDialog
import com.umkm.kasir.ui.components.DatabaseSettingsDialog
import com.umkm.kasir.ui.components.ProfileAvatar
import com.umkm.kasir.ui.components.ProofGalleryDialog
import com.umkm.kasir.ui.components.TaxSettingsDialog
import com.umkm.kasir.ui.components.UserFormDialog
import com.umkm.kasir.ui.components.UserManagementDialog
import com.umkm.kasir.ui.viewmodel.KasirViewModel

@Composable
fun ProfileScreen(
    viewModel: KasirViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val categoriesList by viewModel.categoriesList.collectAsState()
    val customDbFolder by viewModel.customDbFolder.collectAsState()
    val isTaxEnabled by viewModel.isTaxEnabled.collectAsState()
    val taxPercentage by viewModel.taxPercentage.collectAsState()

    var showEditMyProfileDialog by remember { mutableStateOf(false) }
    var showUserManagementDialog by remember { mutableStateOf(false) }
    var showCategoryManagementDialog by remember { mutableStateOf(false) }
    var showDbSettingsDialog by remember { mutableStateOf(false) }
    var showTaxSettingsDialog by remember { mutableStateOf(false) }
    var showProofGalleryDialog by remember { mutableStateOf(false) }

    val user = currentUser ?: return

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 340.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Top Header Row with Title & Top-Right Logout Button
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column {
                    Text(
                        text = "Profil User & Pengaturan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Identitas pengguna aktif & konfigurasi sistem",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Logout Button in Top-Right Corner of Profile Screen
                IconButton(onClick = { viewModel.logout() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Section 1: User Profile Header Card (Large & Centered)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp)
                ) {
                    ProfileAvatar(
                        imagePath = user.profileImagePath,
                        modifier = Modifier.size(92.dp),
                        iconSize = 52
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pengguna Terverifikasi & Aktif",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Text(
                                text = user.role.displayName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }

                        // Button Edit Profile Saya
                        OutlinedButton(
                            onClick = { showEditMyProfileDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profil", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profil", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Section 2: Card Informasi User Lengkap
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Detail Informasi User",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { showEditMyProfileDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profil", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("ID User System:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("ID: #${user.id}", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Nama Lengkap:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(user.name, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Nomor HP / WhatsApp:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(user.phoneNumber.ifBlank { "Belum diisi" }, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Alamat Lengkap:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(user.address.ifBlank { "Belum diisi" }, fontWeight = FontWeight.Normal)
                        }
                    }
                }
            }
        }

        // Section 3: Fitur Pengaturan Pengelola (Owner Only)
        if (user.role == UserRole.OWNER) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Pengaturan Pengelola (Owner)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Managed Staff Button
                        OutlinedButton(
                            onClick = { showUserManagementDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.GroupAdd, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Manajemen Akun Staf (${allUsers.size} Akun)")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Proof Gallery Button
                        OutlinedButton(
                            onClick = { showProofGalleryDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Collections, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            val proofCount = transactions.count { it.proofImagePath.isNotBlank() }
                            Text("Galeri Bukti Transfer & QRIS ($proofCount Foto)")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Tax PPN Button
                        OutlinedButton(
                            onClick = { showTaxSettingsDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(if (isTaxEnabled) "Pajak PPN Aktif (${taxPercentage.toInt()}%)" else "Pajak PPN Nonaktif")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Category Management Button
                        OutlinedButton(
                            onClick = { showCategoryManagementDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Category, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Kelola Kategori Produk (${categoriesList.size} Kategori)")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Database Folder Storage Button
                        OutlinedButton(
                            onClick = { showDbSettingsDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.SdCard, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Penyimpanan Database SD Card")
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Dialog Edit Identitas Saya
    if (showEditMyProfileDialog) {
        UserFormDialog(
            user = user,
            onDismiss = { showEditMyProfileDialog = false },
            onSave = { id, name, pin, role, address, phoneNumber, profileImage ->
                viewModel.saveUser(
                    id = id,
                    name = name,
                    pin = pin,
                    role = role,
                    address = address,
                    phoneNumber = phoneNumber,
                    profileImagePath = profileImage,
                    onSuccess = {
                        showEditMyProfileDialog = false
                    },
                    onError = {}
                )
            }
        )
    }

    if (showUserManagementDialog) {
        UserManagementDialog(
            users = allUsers,
            onDismiss = { showUserManagementDialog = false },
            onSaveUser = { id, name, pin, role, address, phoneNumber, profileImage ->
                viewModel.saveUser(
                    id = id,
                    name = name,
                    pin = pin,
                    role = role,
                    address = address,
                    phoneNumber = phoneNumber,
                    profileImagePath = profileImage,
                    onSuccess = {},
                    onError = {}
                )
            },
            onDeleteUser = { id ->
                viewModel.deleteUser(id)
            }
        )
    }

    if (showProofGalleryDialog) {
        ProofGalleryDialog(
            transactions = transactions,
            onDismiss = { showProofGalleryDialog = false }
        )
    }

    if (showTaxSettingsDialog) {
        TaxSettingsDialog(
            initialEnabled = isTaxEnabled,
            initialRate = taxPercentage,
            onDismiss = { showTaxSettingsDialog = false },
            onSave = { enabled, rate ->
                viewModel.setTaxConfig(enabled, rate)
                showTaxSettingsDialog = false
            }
        )
    }

    if (showCategoryManagementDialog) {
        CategoryManagementDialog(
            categories = categoriesList,
            onDismiss = { showCategoryManagementDialog = false },
            onAddCategory = { name -> viewModel.addCategory(name) },
            onUpdateCategory = { id, name -> viewModel.updateCategory(id, name) },
            onDeleteCategory = { id -> viewModel.deleteCategory(id) }
        )
    }

    if (showDbSettingsDialog) {
        DatabaseSettingsDialog(
            currentFolder = customDbFolder,
            onDismiss = { showDbSettingsDialog = false },
            onSaveToFolder = { folderPath ->
                viewModel.exportDatabaseToFolder(
                    folderPath = folderPath,
                    onSuccess = { showDbSettingsDialog = false },
                    onError = { }
                )
            }
        )
    }
}
