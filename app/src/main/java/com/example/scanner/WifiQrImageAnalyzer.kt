package com.example.scanner

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class WifiQrImageAnalyzer(
  private val onQrDetected: (String) -> Unit,
  private val onError: (Throwable) -> Unit = {},
) : ImageAnalysis.Analyzer {

  private val options =
    BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
  private val scanner: BarcodeScanner = BarcodeScanning.getClient(options)

  @Volatile private var isProcessing = false

  @OptIn(ExperimentalGetImage::class)
  override fun analyze(imageProxy: ImageProxy) {
    val mediaImage = imageProxy.image
    if (mediaImage == null || isProcessing) {
      imageProxy.close()
      return
    }

    isProcessing = true
    val inputImage =
      InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

    scanner
      .process(inputImage)
      .addOnSuccessListener { barcodes ->
        val rawValue = barcodes.firstNotNullOfOrNull { it.rawValue?.takeIf(String::isNotBlank) }
        if (rawValue != null) {
          onQrDetected(rawValue)
        }
      }
      .addOnFailureListener { throwable -> onError(throwable) }
      .addOnCompleteListener {
        isProcessing = false
        imageProxy.close()
      }
  }

  fun close() {
    scanner.close()
  }
}

suspend fun scanQrFromImageUri(context: Context, uri: Uri): List<String> =
  suspendCancellableCoroutine { continuation ->
    val inputImage =
      try {
        InputImage.fromFilePath(context, uri)
      } catch (_: Exception) {
        if (continuation.isActive) continuation.resume(emptyList())
        return@suspendCancellableCoroutine
      }

    val options =
      BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
    val scanner = BarcodeScanning.getClient(options)

    scanner
      .process(inputImage)
      .addOnSuccessListener { barcodes ->
        val results = barcodes.mapNotNull { it.rawValue?.takeIf(String::isNotBlank) }
        if (continuation.isActive) continuation.resume(results)
      }
      .addOnFailureListener {
        if (continuation.isActive) continuation.resume(emptyList())
      }
      .addOnCompleteListener { scanner.close() }
  }
