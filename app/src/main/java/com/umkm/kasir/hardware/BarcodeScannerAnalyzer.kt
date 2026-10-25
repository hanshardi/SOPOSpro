package com.umkm.kasir.hardware

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

/**
 * ImageAnalysis.Analyzer untuk CameraX dan Google ML Kit Barcode Scanning.
 * Membaca barcode produk (EAN-13, EAN-8, Code 128, QR Code, UPC) via kamera HP/Tablet
 * dengan mekanisme pemicu terkontrol (throttling) agar tidak terjadi double-scan berlebihan.
 */
class BarcodeScannerAnalyzer(
    private val onBarcodeScanned: (String) -> Unit,
    private val scanThrottleMs: Long = 1000L
) : ImageAnalysis.Analyzer {

    private val scanner: BarcodeScanner = BarcodeScanning.getClient()
    private var lastScannedTimestamp: Long = 0L

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        val now = System.currentTimeMillis()

        if (mediaImage != null && (now - lastScannedTimestamp >= scanThrottleMs)) {
            val inputImage = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            scanner.process(inputImage)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        val rawValue = barcode.rawValue
                        if (!rawValue.isNullOrBlank() && (now - lastScannedTimestamp >= scanThrottleMs)) {
                            lastScannedTimestamp = now
                            onBarcodeScanned(rawValue)
                            break
                        }
                    }
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
