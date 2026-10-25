package com.umkm.kasir.hardware

import android.view.KeyEvent

/**
 * Handler masukan Pemindai Barcode Fisik (USB / Bluetooth HID Keyboard).
 * Barcode scanner fisik mengirimkan karakter tombol secara sangat cepat (< 50ms)
 * diakhiri dengan tombol Enter (KEYCODE_ENTER) atau Tab (KEYCODE_TAB).
 */
class PhysicalBarcodeScannerHandler(
    private val onBarcodeScanned: (String) -> Unit,
    private val maxKeyIntervalMs: Long = 60L
) {
    private val buffer = StringBuilder()
    private var lastKeyTime: Long = 0L

    /**
     * Panggil metode ini pada Activity.dispatchKeyEvent(event: KeyEvent)
     * @return true jika event berhasil ditangkap sebagai bagian dari barcode fisik
     */
    fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) return false

        val currentTime = System.currentTimeMillis()

        // Jika jeda antar karakter terlalu lama, reset buffer untuk mencegah ketikan manual biasa
        if (currentTime - lastKeyTime > maxKeyIntervalMs && buffer.isNotEmpty()) {
            buffer.clear()
        }
        lastKeyTime = currentTime

        return when (event.keyCode) {
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_TAB -> {
                if (buffer.isNotBlank()) {
                    val barcode = buffer.toString().trim()
                    buffer.clear()
                    onBarcodeScanned(barcode)
                    true
                } else {
                    false
                }
            }
            else -> {
                val unicodeChar = event.keyCharacterMap.get(event.keyCode, event.metaState)
                if (unicodeChar > 0 && unicodeChar.toChar().isLetterOrDigit() || unicodeChar.toChar() in "-_.") {
                    buffer.append(unicodeChar.toChar())
                    true
                } else {
                    false
                }
            }
        }
    }

    fun clearBuffer() {
        buffer.clear()
    }
}
