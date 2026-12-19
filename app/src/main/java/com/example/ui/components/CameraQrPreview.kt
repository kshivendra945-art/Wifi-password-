package com.example.ui.components

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.scanner.WifiQrImageAnalyzer
import java.util.concurrent.Executors

@Composable
fun CameraQrPreview(
  isFlashEnabled: Boolean,
  onToggleFlash: () -> Unit,
  onCloseCamera: () -> Unit,
  onQrDetected: (String) -> Unit,
  onCameraError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val latestOnQrDetected by rememberUpdatedState(onQrDetected)
  val latestOnCameraError by rememberUpdatedState(onCameraError)

  var boundCamera by remember { mutableStateOf<Camera?>(null) }
  val previewView = remember {
    PreviewView(context).apply {
      scaleType = PreviewView.ScaleType.FILL_CENTER
      implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    }
  }
  val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

  LaunchedEffect(boundCamera, isFlashEnabled) {
    val camera = boundCamera ?: return@LaunchedEffect
    if (camera.cameraInfo.hasFlashUnit()) {
      camera.cameraControl.enableTorch(isFlashEnabled)
    }
  }

  DisposableEffect(lifecycleOwner) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    val analyzer =
      WifiQrImageAnalyzer(
        onQrDetected = { raw -> latestOnQrDetected(raw) },
        onError = { /* Non-fatal frame error */ },
      )

    val listener = Runnable {
      try {
        val cameraProvider = cameraProviderFuture.get()
        val preview =
          Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
        val imageAnalysis =
          ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(analysisExecutor, analyzer) }

        cameraProvider.unbindAll()
        boundCamera =
          cameraProvider.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            imageAnalysis,
          )
      } catch (_: Exception) {
        latestOnCameraError()
      }
    }

    cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))

    onDispose {
      boundCamera = null
      runCatching { cameraProviderFuture.get().unbindAll() }
      analyzer.close()
      analysisExecutor.shutdown()
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "qr_scan_beam")
  val beamProgress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1900, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "beam_progress",
    )

  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(270.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color.Black)
        .testTag("camera_preview_box")
  ) {
    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

    // Viewfinder reticle + animated scanning laser
    Canvas(modifier = Modifier.fillMaxSize()) {
      val boxSize = size.minDimension * 0.68f
      val left = (size.width - boxSize) / 2f
      val top = (size.height - boxSize) / 2f
      val right = left + boxSize
      val bottom = top + boxSize
      val cornerLen = boxSize * 0.18f
      val strokePx = 4.dp.toPx()

      // Subtle dark scrim around reticle
      drawRect(color = Color.Black.copy(alpha = 0.34f))

      // Clear inner window with subtle border
      drawRect(
        color = Color.Transparent,
        topLeft = Offset(left, top),
        size = androidx.compose.ui.geometry.Size(boxSize, boxSize),
      )

      val corners =
        listOf(
          // Top-left
          Offset(left, top) to Offset(left + cornerLen, top),
          Offset(left, top) to Offset(left, top + cornerLen),
          // Top-right
          Offset(right, top) to Offset(right - cornerLen, top),
          Offset(right, top) to Offset(right, top + cornerLen),
          // Bottom-left
          Offset(left, bottom) to Offset(left + cornerLen, bottom),
          Offset(left, bottom) to Offset(left, bottom - cornerLen),
          // Bottom-right
          Offset(right, bottom) to Offset(right - cornerLen, bottom),
          Offset(right, bottom) to Offset(right, bottom - cornerLen),
        )

      corners.forEach { (start, end) ->
        drawLine(
          color = primaryColor,
          start = start,
          end = end,
          strokeWidth = strokePx,
          cap = StrokeCap.Round,
        )
      }

      val beamY = top + (boxSize * beamProgress)
      drawLine(
        brush =
          Brush.horizontalGradient(
            colors = listOf(Color.Transparent, secondaryColor, primaryColor, Color.Transparent),
            startX = left,
            endX = right,
          ),
        start = Offset(left + 8.dp.toPx(), beamY),
        end = Offset(right - 8.dp.toPx(), beamY),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Overlay top-right controls (Flash + Close), keeping >= 48dp touch targets
    Row(
      modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        color = Color.Black.copy(alpha = 0.55f),
        shape = CircleShape,
      ) {
        IconButton(
          onClick = onToggleFlash,
          modifier = Modifier.testTag("toggle_flash_button"),
        ) {
          Icon(
            imageVector = if (isFlashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
            contentDescription = stringResource(R.string.cd_toggle_flash),
            tint = if (isFlashEnabled) secondaryColor else Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Surface(
        color = Color.Black.copy(alpha = 0.55f),
        shape = CircleShape,
      ) {
        IconButton(
          onClick = onCloseCamera,
          modifier = Modifier.testTag("close_camera_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close_camera),
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}
