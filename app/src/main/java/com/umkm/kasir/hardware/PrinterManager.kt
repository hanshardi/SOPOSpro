package com.umkm.kasir.hardware

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.umkm.kasir.data.model.TransactionDetail
import com.umkm.kasir.data.model.toRupiah
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.UUID

/**
 * Modul Pengaturan & Pengelola Printer Thermal (Bluetooth & USB)
 * Mendukung standar perintah ESC/POS, format teks responsif (58mm/80mm),
 * Potong Kertas (Cut Paper), serta Buka Laci Kasir (Kick Cash Drawer).
 */
object PrinterManager {

    // SPP UUID Standar untuk Serial Bluetooth Printer
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // Pilihan Ukuran Lebar Kertas Struk
    enum class PaperWidth(val charsPerLine: Int, val widthMm: Int, val label: String) {
        WIDTH_58MM(32, 58, "58 mm (Standard 32 Chars)"),
        WIDTH_80MM(48, 80, "80 mm (Wide 48 Chars)")
    }

    // Perintah Utama ESC/POS (Byte Commands)
    private val CMD_INIT = byteArrayOf(0x1B, 0x40)
    private val CMD_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val CMD_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val CMD_ALIGN_RIGHT = byteArrayOf(0x1B, 0x61, 0x02)
    private val CMD_BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val CMD_BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    private val CMD_TEXT_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)
    private val CMD_TEXT_DOUBLE_SIZE = byteArrayOf(0x1D, 0x21, 0x11)
    private val CMD_TEXT_DOUBLE_HEIGHT = byteArrayOf(0x1D, 0x21, 0x01)
    private val CMD_CUT_PAPER = byteArrayOf(0x1D, 0x56, 0x41, 0x00) // Full/Partial Cut
    private val CMD_KICK_CASH_DRAWER = byteArrayOf(0x1B, 0x70, 0x00, 0x19, 0xFA.toByte()) // Pulsa 24V Kick Drawer

    /**
     * Mendapatkan daftar perangkat Bluetooth printer yang sudah terpasang/paired.
     */
    @SuppressLint("MissingPermission")
    fun getPairedBluetoothPrinters(): List<BluetoothDevice> {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return emptyList()
        return try {
            adapter.bondedDevices?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Mendapatkan daftar perangkat USB Printer yang sedang terhubung ke perangkat.
     */
    fun getConnectedUsbPrinters(context: Context): List<UsbDevice> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager ?: return emptyList()
        return try {
            usbManager.deviceList.values.filter { device ->
                (0 until device.interfaceCount).any { i ->
                    device.getInterface(i).interfaceClass == UsbConstants.USB_CLASS_PRINTER
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Mencetak Struk Penjualan melalui Bluetooth secara Asynchronous
     */
    @SuppressLint("MissingPermission")
    fun printReceiptBluetooth(
        device: BluetoothDevice,
        detail: TransactionDetail,
        cashierName: String = "",
        storeName: String = "KASIR UMKM",
        storeAddress: String = "",
        paperWidth: PaperWidth = PaperWidth.WIDTH_58MM,
        kickDrawer: Boolean = true,
        cutPaper: Boolean = true,
        onResult: (Boolean, String) -> Unit
    ) {
        Thread {
            var socket: BluetoothSocket? = null
            try {
                socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                socket.connect()
                val outStream = socket.outputStream

                generateReceiptBytes(
                    out = outStream,
                    detail = detail,
                    cashierName = cashierName,
                    storeName = storeName,
                    storeAddress = storeAddress,
                    paperWidth = paperWidth,
                    kickDrawer = kickDrawer,
                    cutPaper = cutPaper
                )

                outStream.flush()
                Thread.sleep(500)
                socket.close()
                onResult(true, "Struk berhasil dicetak ke ${device.name}")
            } catch (e: Exception) {
                e.printStackTrace()
                try { socket?.close() } catch (_: Exception) {}
                onResult(false, "Gagal cetak Bluetooth: ${e.localizedMessage}")
            }
        }.start()
    }

    /**
     * Mencetak Struk Penjualan melalui USB secara Asynchronous
     */
    fun printReceiptUsb(
        context: Context,
        usbDevice: UsbDevice,
        detail: TransactionDetail,
        cashierName: String = "",
        storeName: String = "KASIR UMKM",
        storeAddress: String = "",
        paperWidth: PaperWidth = PaperWidth.WIDTH_58MM,
        kickDrawer: Boolean = true,
        cutPaper: Boolean = true,
        onResult: (Boolean, String) -> Unit
    ) {
        Thread {
            try {
                val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
                    ?: throw Exception("Layanan USB Manager tidak tersedia")

                val usbInterface = (0 until usbDevice.interfaceCount)
                    .map { usbDevice.getInterface(it) }
                    .firstOrNull { it.interfaceClass == UsbConstants.USB_CLASS_PRINTER }
                    ?: usbDevice.getInterface(0)

                val endpoint = (0 until usbInterface.endpointCount)
                    .map { usbInterface.getEndpoint(it) }
                    .firstOrNull { it.direction == UsbConstants.USB_DIR_OUT }
                    ?: throw Exception("USB Endpoint OUT tidak ditemukan")

                val connection = usbManager.openDevice(usbDevice)
                    ?: throw Exception("Akses USB ditolak. Izinkan koneksi USB Printer di HP/Tablet.")

                connection.claimInterface(usbInterface, true)

                val bos = ByteArrayOutputStream()
                generateReceiptBytes(
                    out = bos,
                    detail = detail,
                    cashierName = cashierName,
                    storeName = storeName,
                    storeAddress = storeAddress,
                    paperWidth = paperWidth,
                    kickDrawer = kickDrawer,
                    cutPaper = cutPaper
                )
                val bytes = bos.toByteArray()

                val status = connection.bulkTransfer(endpoint, bytes, bytes.size, 5000)

                connection.releaseInterface(usbInterface)
                connection.close()

                if (status >= 0) {
                    onResult(true, "Struk berhasil dicetak via USB!")
                } else {
                    onResult(false, "Gagal mengirim data ke USB Printer")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false, "Gagal cetak USB: ${e.localizedMessage}")
            }
        }.start()
    }

    /**
     * Membuat buffer byte instruksi cetak struk ESC/POS seragam sesuai spesifikasi lebar kertas
     */
    fun generateReceiptBytes(
        out: OutputStream,
        detail: TransactionDetail,
        cashierName: String = "",
        storeName: String = "KASIR UMKM",
        storeAddress: String = "",
        paperWidth: PaperWidth = PaperWidth.WIDTH_58MM,
        kickDrawer: Boolean = true,
        cutPaper: Boolean = true
    ) {
        val maxChars = paperWidth.charsPerLine
        val dividerLine = "-".repeat(maxChars) + "\n"
        val tx = detail.transaction
        val userIdTag = "#${if (tx.userId > 0L) tx.userId else 1}"

        out.write(CMD_INIT)

        // 1. Kick Cash Drawer jika diaktifkan
        if (kickDrawer) {
            out.write(CMD_KICK_CASH_DRAWER)
        }

        // 2. Header Toko
        out.write(CMD_ALIGN_CENTER)
        out.write(CMD_TEXT_DOUBLE_SIZE)
        out.write(CMD_BOLD_ON)
        out.write("${storeName.ifBlank { "KASIR UMKM" }}\n".toByteArray(Charsets.UTF_8))
        out.write(CMD_TEXT_NORMAL)
        out.write(CMD_BOLD_OFF)

        if (storeAddress.isNotBlank()) {
            out.write("${storeAddress}\n".toByteArray(Charsets.UTF_8))
        }
        out.write(dividerLine.toByteArray(Charsets.UTF_8))

        // 3. Info Transaksi
        out.write(CMD_ALIGN_LEFT)
        out.write(formatTwoColumns("Invoice", tx.invoiceNumber, maxChars).toByteArray(Charsets.UTF_8))
        out.write(formatTwoColumns("Waktu", tx.formattedDate, maxChars).toByteArray(Charsets.UTF_8))
        out.write(formatTwoColumns("Metode", tx.paymentMethod, maxChars).toByteArray(Charsets.UTF_8))
        val kasirLabel = if (cashierName.isNotBlank()) cashierName else "Kasir Utama"
        out.write(formatTwoColumns("Kasir", "$kasirLabel ($userIdTag)", maxChars).toByteArray(Charsets.UTF_8))
        out.write(dividerLine.toByteArray(Charsets.UTF_8))

        // 4. Daftar Produk
        detail.items.forEach { item ->
            out.write("${item.productName}\n".toByteArray(Charsets.UTF_8))
            val leftDetail = "  ${item.quantity}x ${item.pricePerUnit.toRupiah()}"
            val rightDetail = item.subtotal.toRupiah()
            out.write(formatTwoColumns(leftDetail, rightDetail, maxChars).toByteArray(Charsets.UTF_8))
        }

        out.write(dividerLine.toByteArray(Charsets.UTF_8))

        // 5. Total & Pembayaran
        if (tx.taxAmount > 0.0) {
            out.write(formatTwoColumns("Subtotal", tx.subtotalAmount.toRupiah(), maxChars).toByteArray(Charsets.UTF_8))
            out.write(formatTwoColumns("PPN (11%)", "+${tx.taxAmount.toRupiah()}", maxChars).toByteArray(Charsets.UTF_8))
        }

        out.write(CMD_BOLD_ON)
        out.write(formatTwoColumns("TOTAL", tx.totalAmount.toRupiah(), maxChars).toByteArray(Charsets.UTF_8))
        out.write(CMD_BOLD_OFF)

        out.write(formatTwoColumns("Dibayar", tx.paidAmount.toRupiah(), maxChars).toByteArray(Charsets.UTF_8))
        out.write(formatTwoColumns("Kembali", tx.changeAmount.toRupiah(), maxChars).toByteArray(Charsets.UTF_8))

        if (tx.notes.isNotBlank()) {
            out.write(formatTwoColumns("Catatan", tx.notes, maxChars).toByteArray(Charsets.UTF_8))
        }

        // 6. Footer
        out.write(dividerLine.toByteArray(Charsets.UTF_8))
        out.write(CMD_ALIGN_CENTER)
        out.write("--- Terima Kasih ---\n".toByteArray(Charsets.UTF_8))
        out.write("Simpan struk ini sebagai bukti transaksi\n\n\n\n".toByteArray(Charsets.UTF_8))

        // 7. Cut Paper jika didukung printer
        if (cutPaper) {
            out.write(CMD_CUT_PAPER)
        }
    }

    /**
     * Formatting dua kolom kiri dan kanan sejajar rapi sesuai batas karakter lebar kertas
     */
    private fun formatTwoColumns(leftText: String, rightText: String, maxChars: Int): String {
        val totalLength = leftText.length + rightText.length
        return if (totalLength <= maxChars) {
            val spaceCount = maxChars - totalLength
            leftText + " ".repeat(spaceCount) + rightText + "\n"
        } else {
            val availableForLeft = maxChars - rightText.length - 1
            if (availableForLeft > 5) {
                val truncatedLeft = leftText.take(availableForLeft)
                val spaceCount = maxChars - (truncatedLeft.length + rightText.length)
                truncatedLeft + " ".repeat(spaceCount) + rightText + "\n"
            } else {
                "$leftText\n" + rightText.padStart(maxChars) + "\n"
            }
        }
    }
}
