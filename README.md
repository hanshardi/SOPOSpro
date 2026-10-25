# Kasir UMKM (Aplikasi POS, Stok & Buku Kas Offline)

Aplikasi kasir (Point of Sale), manajemen stok barang (stock checking), dan pembukuan arus kas (pemasukan & pengeluaran) yang dirancang khusus untuk UMKM.

Aplikasi ini berjalan **100% secara offline** dan menyimpan seluruh data transaksi, produk, mutasi stok, serta laporan keuangan langsung di **memori internal HP** menggunakan **SQLite Database**.

---

## 🚀 Fitur Utama

### 1. Menu Kasir (Point of Sale / POS)
* **Katalog Produk Cepat**: Menampilkan barang dengan filter kategori (*Sembako, Makanan, Minuman, dll*) dan pencarian nama/barcode.
* **Keranjang Belanja Real-Time**: Perhitungan subtotal otomatis, tambah/kurang jumlah barang, dan hapus item.
* **Proses Pembayaran (Checkout)**:
  * Dukungan metode: **Tunai**, **QRIS**, dan **Transfer Bank**.
  * Input nominal tunai dilengkapi tombol cepat (*Uang Pas, Rp 20.000, Rp 50.000, Rp 100.000, dll*).
  * Perhitungan kembalian otomatis secara instan.
* **Simulasi Struk Belanja**:
  * Menampilkan nomor invoice (*INV-xxxx*), tanggal & jam, daftar rincian barang, total bayar, dan kembalian.
* **Otomatisasi Stok**: Stok barang langsung berkurang otomatis begitu transaksi kasir selesai.

### 2. Stock Checking & Manajemen Barang
* **Daftar & Katalog Barang**:
  * Informasi lengkap: Nama barang, Kategori, Barcode/SKU, Harga Modal (HPP), Harga Jual, dan Margin Keuntungan.
  * Indikator Status Stok: **AMAN**, **MENIPIS (Low Stock)**, atau **HABIS**.
* **Fitur Stock Checking (Opname & Restock)**:
  * **Kulakan / Tambah Stok (+)**: Menambah kuantitas barang saat berbelanja stok baru.
  * **Stock Opname (Hitung Fisik)**: Menyesuaikan jumlah sistem dengan stok nyata di rak toko.
  * **Barang Rusak / Kadaluarsa (-)**: Mencatat pengurangan akibat barang cacat/expired.
* **Riwayat Mutasi Stok**:
  * Mencatat setiap perubahan stok (Penjualan, Kulakan, Penyesuaian, Rusak) lengkap dengan tanggal, jumlah mutasi, sisa stok akhir, dan catatan.
* **Ekspor Stok ke CSV**: Simpan rekap stok barang ke file CSV di memori HP untuk dibuka di Microsoft Excel.

### 3. Buku Kas & Pengeluaran Operasional
* **Pencatatan Pengeluaran**:
  * Kategori: *Operasional, Belanja Bahan Baku, Listrik & Air, Sewa Toko, Gaji Karyawan, Lain-lain*.
  * Input nominal dan catatan pengeluaran.
* **Rekap Pengeluaran**: Melihat riwayat pengeluaran dan total beban biaya usaha.

### 4. Laporan Keuangan & Laba/Rugi
* **Filter Periode**: *Hari Ini*, *7 Hari Terakhir*, *Bulan Ini*, dan *Semua Waktu*.
* **Kalkulasi Otomatis**:
  * **Total Pemasukan**: Terhitung otomatis dari transaksi kasir.
  * **Total Modal (HPP)**: Biaya modal barang yang terjual.
  * **Laba Kotor (Gross Profit)**: Pemasukan dikurangi HPP.
  * **Total Pengeluaran**: Biaya operasional toko.
  * **Laba Bersih (Net Profit)**: Laba kotor dikurangi biaya operasional (highlight hijau jika untung, merah jika rugi).
* **Ekspor Laporan Keuangan**: Fitur satu klik untuk mengekspor rekap keuangan ke file CSV di penyimpanan lokal HP.

---

## 📂 Struktur Proyek

```
app/src/main/java/com/umkm/kasir/
├── data/
│   ├── db/
│   │   └── KasirDbHelper.kt        # SQLiteOpenHelper lokal bawaan Android
│   ├── model/
│   │   └── Models.kt               # Data class (Product, CartItem, Transaction, Expense, StockLog)
│   └── repository/
│       └── KasirRepository.kt     # Logika CRUD, mutasi stok, filter periode & ekspor CSV
├── theme/
│   ├── Color.kt                    # Palet warna modern UMKM (Emerald & Teal)
│   ├── Theme.kt                    # Tema Material 3
│   └── Type.kt                     # Tipografi
└── ui/
    ├── components/
    │   └── CommonComponents.kt    # Kartu statistik (MetricCard), StockBadge, EmptyState
    ├── main/
    │   └── MainScreen.kt          # Bottom Navigation (Kasir, Stok, Pengeluaran, Laporan)
    ├── screens/
    │   ├── KasirScreen.kt         # Tampilan POS, Keranjang, Dialog Bayar & Struk
    │   ├── StockScreen.kt         # Tampilan Katalog Stok, Dialog Tambah/Edit & Stock Check
    │   ├── ExpenseScreen.kt       # Tampilan Catatan Pengeluaran
    │   └── ReportScreen.kt        # Tampilan Laporan Keuangan & Laba/Rugi
    └── viewmodel/
        └── KasirViewModel.kt      # State management (StateFlow, Coroutines)
```

---

## 🛠️ Cara Membuka & Menjalankan di HP Android

### Cara 1: Menggunakan Android Studio (Paling Mudah)
1. Buka aplikasi **Android Studio**.
2. Pilih menu **File -> Open...**
3. Arahkan ke folder:
   `C:\Users\PMA\.gemini\antigravity\scratch\kasir-umkm`
4. Tunggu beberapa saat sampai Android Studio selesai melakukan sinkronisasi Gradle (otomatis mendownload JDK & SDK jika belum ada).
5. Hubungkan HP Android Anda via kabel USB (aktifkan *USB Debugging* di HP) atau jalankan Emulator.
6. Klik tombol **Run (Segitiga Hijau)** atau tekan tombol `Shift + F10`.
7. Aplikasi langsung terpasang dan siap digunakan!

### Cara 2: Build File APK Langsung
Di Android Studio:
* Pilih menu **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
* Setelah selesai, klik tautan **locate** untuk mendapatkan file `app-debug.apk`.
* Kirim file `.apk` tersebut ke HP Android Anda (lewat WhatsApp / kabel data / Google Drive), lalu instal langsung di HP.
