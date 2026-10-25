package com.umkm.kasir.ui.main

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.umkm.kasir.data.model.UserRole
import com.umkm.kasir.ui.screens.ExpenseScreen
import com.umkm.kasir.ui.screens.KasirScreen
import com.umkm.kasir.ui.screens.LoginScreen
import com.umkm.kasir.ui.screens.ProfileScreen
import com.umkm.kasir.ui.screens.ReportScreen
import com.umkm.kasir.ui.screens.StockScreen
import com.umkm.kasir.ui.viewmodel.KasirViewModel

sealed class Screen(val title: String, val icon: ImageVector) {
    data object Kasir : Screen("Kasir", Icons.Default.PointOfSale)
    data object Stok : Screen("Stok Barang", Icons.Default.Inventory)
    data object Pengeluaran : Screen("Catat Kas", Icons.Default.MoneyOff)
    data object Laporan : Screen("Laba/Rugi", Icons.Default.Assessment)
    data object Profil : Screen("Profil", Icons.Default.Person)
}

@Composable
fun MainScreen(
    viewModel: KasirViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val selectedIndex by viewModel.selectedTabIndex.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val toastMessage by viewModel.toastMessage.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Session Timeout Monitor (30 Minutes Inactivity)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.updateLastActiveTimestamp()
            } else if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkSessionTimeout()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    // Displays Login Screen if no active user session
    val activeUser = currentUser
    if (activeUser == null) {
        LoginScreen(viewModel = viewModel)
        return
    }

    // Role-based filtering of screens in bottom bar
    val availableScreens = remember(activeUser) {
        when (activeUser.role) {
            UserRole.OWNER -> listOf(Screen.Kasir, Screen.Stok, Screen.Pengeluaran, Screen.Laporan, Screen.Profil)
            UserRole.KASIR -> listOf(Screen.Kasir, Screen.Pengeluaran, Screen.Profil)
            UserRole.INVENTORY -> listOf(Screen.Stok, Screen.Pengeluaran, Screen.Profil)
        }
    }

    val currentScreen = availableScreens.getOrNull(selectedIndex) ?: availableScreens.first()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                availableScreens.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = selectedIndex == index,
                        onClick = { viewModel.setSelectedTabIndex(index) },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                is Screen.Kasir -> KasirScreen(viewModel = viewModel)
                is Screen.Stok -> StockScreen(viewModel = viewModel)
                is Screen.Pengeluaran -> ExpenseScreen(viewModel = viewModel)
                is Screen.Laporan -> ReportScreen(viewModel = viewModel)
                is Screen.Profil -> ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
