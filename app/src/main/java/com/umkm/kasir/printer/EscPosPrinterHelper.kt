package com.umkm.kasir.printer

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
import java.io.OutputStream
import java.util.UUID

object EscPosPrinterHelper {

    // Standard SPP UUID for Bluetooth Serial Printers
    private val PRINTER_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // ESC/POS Commands
    private val CMD_INIT = byteArrayOf(0x1B, 0x40)
    private val CMD_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val CMD_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val CMD_ALIGN_RIGHT = byteArrayOf(0x1B, 0x61, 0x02)
    private val CMD_BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val CMD_BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    private val CMD_TEXT_DOUBLE_SIZE = byteArrayOf(0x1D, 0x21, 0x11)
    private val CMD_TEXT_NORMAL_SIZE = byteArrayOf(0x1D, 0x21, 0x00)
    private val CMD_FEED_CUT = byteArrayOf(0x1D, 0x56, 0x41, 0x00)

    @SuppressLint("MissingPermission")
    fun getPairedBluetoothDevices(): List<BluetoothDevice> {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return emptyList()
        return try {
            adapter.bondedDevices?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getConnectedUsbDevices(context: Context): List<UsbDevice> {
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

    @SuppressLint("MissingPermission")
    fun printReceiptBluetooth(
        device: BluetoothDevice,
        detail: TransactionDetail,
        cashierName: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        Thread {
            var socket: BluetoothSocket? = null
            try {
                socket = device.createRfcommSocketToServiceRecord(PRINTER_UUID)
                socket.connect()
                val outputStream = socket.outputStream

                generateReceiptBytes(outputStream, detail, cashierName)

                outputStream.flush()
                Thread.sleep(500)
                socket.close()
                onResult(true, "Struk berhasil dicetak ke ${device.name}")
            } catch (e: Exception) {
                e.printStackTrace()
                try { socket?.close() } catch (_: Exception) {}
                onResult(false, "Gagal mencetak Bluetooth: ${e.localizedMessage}")
            }
        }.start()
    }

    fun printReceiptUsb(
        context: Context,
        usbDevice: UsbDevice,
        detail: TransactionDetail,
        cashierName: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        Thread {
            try {
                val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
                    ?: throw Exception("USB Manager tidak tersedia")

                val usbInterface = (0 until usbDevice.interfaceCount)
                    .map { usbDevice.getInterface(it) }
                    .firstOrNull { it.interfaceClass == UsbConstants.USB_CLASS_PRINTER }
                    ?: usbDevice.getInterface(0)

                val endpoint = (0 until usbInterface.endpointCount)
                    .map { usbInterface.getEndpoint(it) }
                    .firstOrNull { it.direction == UsbConstants.USB_DIR_OUT }
                    ?: throw Exception("Endpoint USB OUT tidak ditemukan")

                val connection = usbManager.openDevice(usbDevice)
                    ?: throw Exception("Izin USB ditolak atau perangkat disconnect")

                connection.claimInterface(usbInterface, true)

                val bytes = generateReceiptByteArray(detail, cashierName)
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
                onResult(false, "Gagal mencetak USB: ${e.localizedMessage}")
            }
        }.start()
    }

    private fun generateReceiptBytes(out: OutputStream, detail: TransactionDetail, cashierName: String) {
        val tx = detail.transaction
        val userIdTag = "#${if (tx.userId > 0L) tx.userId else 1}"

        out.write(CMD_INIT)
        out.write(CMD_ALIGN_CENTER)
        out.write(CMD_TEXT_DOUBLE_SIZE)
        out.write(CMD_BOLD_ON)
        out.write("KASIR UMKM\n".toByteArray(Charsets.UTF_8))
        out.write(CMD_TEXT_NORMAL_SIZE)
        out.write(CMD_BOLD_OFF)
        out.write("--------------------------------\n".toByteArray(Charsets.UTF_8))

        out.write(CMD_ALIGN_LEFT)
        out.write("Invoice : ${tx.invoiceNumber}\n".toByteArray(Charsets.UTF_8))
        out.write("Waktu   : ${tx.formattedDate}\n".toByteArray(Charsets.UTF_8))
        out.write("Metode  : ${tx.paymentMethod}\n".toByteArray(Charsets.UTF_8))
        out.write("Kasir   : ${if (cashierName.isNotBlank()) cashierName else "Kasir Utama"} ($userIdTag)\n".toByteArray(Charsets.UTF_8))
        out.write("--------------------------------\n".toByteArray(Charsets.UTF_8))

        detail.items.forEach { item ->
            out.write("${item.productName}\n".toByteArray(Charsets.UTF_8))
            val lineRight = "${item.quantity}x ${item.pricePerUnit.toRupiah()} = ${item.subtotal.toRupiah()}\n"
            out.write(lineRight.padStart(32).toByteArray(Charsets.UTF_8))
        }

        out.write("--------------------------------\n".toByteArray(Charsets.UTF_8))

        if (tx.taxAmount > 0.0) {
            out.write("Subtotal : ${tx.subtotalAmount.toRupiah()}\n".toByteArray(Charsets.UTF_8))
            out.write("PPN (11%): +${tx.taxAmount.toRupiah()}\n".toByteArray(Charsets.UTF_8))
        }

        out.write(CMD_BOLD_ON)
        out.write("TOTAL    : ${tx.totalAmount.toRupiah()}\n".toByteArray(Charsets.UTF_8))
        out.write(CMD_BOLD_OFF)
        out.write("Dibayar  : ${tx.paidAmount.toRupiah()}\n".toByteArray(Charsets.UTF_8))
        out.write("Kembali  : ${tx.changeAmount.toRupiah()}\n".toByteArray(Charsets.UTF_8))

        if (tx.notes.isNotBlank()) {
            out.write("Catatan  : ${tx.notes}\n".toByteArray(Charsets.UTF_8))
        }

        out.write("--------------------------------\n".toByteArray(Charsets.UTF_8))
        out.write(CMD_ALIGN_CENTER)
        out.write("--- Terima Kasih ---\n\n\n\n".toByteArray(Charsets.UTF_8))
        out.write(CMD_FEED_CUT)
    }

    private fun generateReceiptByteArray(detail: TransactionDetail, cashierName: String): ByteArray {
        val bos = java.io.ByteArrayOutputStream()
        generateReceiptBytes(bos, detail, cashierName)
        return bos.toByteArray()
    }
}
