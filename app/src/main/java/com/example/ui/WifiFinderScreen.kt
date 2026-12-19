package com.example.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AppLanguage
import com.example.model.CameraStatus
import com.example.model.InputTab
import com.example.model.WifiNetworkInfo
import com.example.scanner.scanQrFromImageUri
import com.example.ui.components.CameraQrPreview
import com.example.ui.components.WifiResultCard
import kotlinx.coroutines.launch

@Composable
fun WifiFinderScreen(
  viewModel: WifiFinderViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val isHi = uiState.language == AppLanguage.HI

  val copiedSsidMsg =
    stringResource(if (isHi) R.string.toast_copied_ssid_hi else R.string.toast_copied_ssid_en)
  val copiedPassMsg =
    stringResource(if (isHi) R.string.toast_copied_pass_hi else R.string.toast_copied_pass_en)
  val clipboardEmptyMsg =
    stringResource(if (isHi) R.string.toast_clipboard_empty_hi else R.string.toast_clipboard_empty_en)

  val cameraPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        viewModel.onCameraStartRequested()
      } else {
        viewModel.onCameraPermissionDenied()
      }
    }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        coroutineScope.launch {
          val payloads = scanQrFromImageUri(context, uri)
          viewModel.onGalleryQrResults(payloads)
        }
      }
    }

  val primaryGlowColor = MaterialTheme.colorScheme.primary
  val secondaryGlowColor = MaterialTheme.colorScheme.secondary

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .drawBehind {
            // Subtle tactical radar concentric arcs behind header
            val center = Offset(size.width * 0.85f, 40.dp.toPx())
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(primaryGlowColor.copy(alpha = 0.16f), Color.Transparent),
                  center = center,
                  radius = 240.dp.toPx(),
                ),
              center = center,
              radius = 240.dp.toPx(),
            )
            listOf(90.dp, 150.dp, 210.dp).forEach { r ->
              drawCircle(
                color = primaryGlowColor.copy(alpha = 0.08f),
                radius = r.toPx(),
                center = center,
                style = Stroke(width = 1.2.dp.toPx()),
              )
            }
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(secondaryGlowColor.copy(alpha = 0.10f), Color.Transparent),
                  center = Offset(size.width * 0.15f, size.height * 0.72f),
                  radius = 220.dp.toPx(),
                ),
              center = Offset(size.width * 0.15f, size.height * 0.72f),
              radius = 220.dp.toPx(),
            )
          }
          .padding(innerPadding)
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        Column(
          modifier =
            Modifier.fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Column(modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()) {
            WifiFinderHeader(
              isHi = isHi,
              onToggleLanguage = viewModel::toggleLanguage,
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (isWide) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                  ModeSegmentedTabs(
                    selectedTab = uiState.selectedTab,
                    isHi = isHi,
                    onSelectTab = viewModel::selectTab,
                  )
                  ActiveInputCard(
                    uiState = uiState,
                    isHi = isHi,
                    onStartCamera = {
                      val granted =
                        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                          PackageManager.PERMISSION_GRANTED
                      if (granted) {
                        viewModel.onCameraStartRequested()
                      } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                      }
                    },
                    onStopCamera = viewModel::onCameraStopped,
                    onToggleFlash = viewModel::toggleFlash,
                    onQrDetected = viewModel::onCameraQrDetected,
                    onCameraError = viewModel::onCameraError,
                    onOpenAppSettings = { openAppSettings(context) },
                    onPickFromGallery = {
                      photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    },
                    onQrTextChanged = viewModel::onQrTextChanged,
                    onPasteFromClipboard = {
                      val text = readClipboardText(context)
                      if (text.isNullOrBlank()) {
                        coroutineScope.launch { snackbarHostState.showSnackbar(clipboardEmptyMsg) }
                      } else {
                        viewModel.pasteQrText(text)
                      }
                    },
                    onClearText = viewModel::clearQrText,
                    onDecodeText = {
                      focusManager.clearFocus()
                      viewModel.decodeTextInput()
                    },
                  )
                }

                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                  WifiResultCard(
                    network = uiState.decodedWifi,
                    language = uiState.language,
                    isPasswordVisible = uiState.isPasswordVisible,
                    onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
                    onCopySsid = { ssid ->
                      copyToClipboard(context, "Wi-Fi SSID", ssid)
                      coroutineScope.launch { snackbarHostState.showSnackbar(copiedSsidMsg) }
                    },
                    onCopyPassword = { password ->
                      copyToClipboard(context, "Wi-Fi Password", password)
                      coroutineScope.launch { snackbarHostState.showSnackbar(copiedPassMsg) }
                    },
                    onOpenWifiSettings = { openWifiSettings(context) },
                    onShareNetwork = { net -> shareNetworkInfo(context, net, isHi) },
                  )

                  if (uiState.recentScans.isNotEmpty()) {
                    RecentScansSection(
                      recentScans = uiState.recentScans,
                      selectedNetwork = uiState.decodedWifi,
                      isHi = isHi,
                      onSelectScan = viewModel::selectRecentScan,
                    )
                  }
                }
              }
            } else {
              Column(
                modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth().align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                ModeSegmentedTabs(
                  selectedTab = uiState.selectedTab,
                  isHi = isHi,
                  onSelectTab = viewModel::selectTab,
                )

                ActiveInputCard(
                  uiState = uiState,
                  isHi = isHi,
                  onStartCamera = {
                    val granted =
                      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                    if (granted) {
                      viewModel.onCameraStartRequested()
                    } else {
                      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                  },
                  onStopCamera = viewModel::onCameraStopped,
                  onToggleFlash = viewModel::toggleFlash,
                  onQrDetected = viewModel::onCameraQrDetected,
                  onCameraError = viewModel::onCameraError,
                  onOpenAppSettings = { openAppSettings(context) },
                  onPickFromGallery = {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  onQrTextChanged = viewModel::onQrTextChanged,
                  onPasteFromClipboard = {
                    val text = readClipboardText(context)
                    if (text.isNullOrBlank()) {
                      coroutineScope.launch { snackbarHostState.showSnackbar(clipboardEmptyMsg) }
                    } else {
                      viewModel.pasteQrText(text)
                    }
                  },
                  onClearText = viewModel::clearQrText,
                  onDecodeText = {
                    focusManager.clearFocus()
                    viewModel.decodeTextInput()
                  },
                )

                WifiResultCard(
                  network = uiState.decodedWifi,
                  language = uiState.language,
                  isPasswordVisible = uiState.isPasswordVisible,
                  onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
                  onCopySsid = { ssid ->
                    copyToClipboard(context, "Wi-Fi SSID", ssid)
                    coroutineScope.launch { snackbarHostState.showSnackbar(copiedSsidMsg) }
                  },
                  onCopyPassword = { password ->
                    copyToClipboard(context, "Wi-Fi Password", password)
                    coroutineScope.launch { snackbarHostState.showSnackbar(copiedPassMsg) }
                  },
                  onOpenWifiSettings = { openWifiSettings(context) },
                  onShareNetwork = { net -> shareNetworkInfo(context, net, isHi) },
                )

                if (uiState.recentScans.isNotEmpty()) {
                  RecentScansSection(
                    recentScans = uiState.recentScans,
                    selectedNetwork = uiState.decodedWifi,
                    isHi = isHi,
                    onSelectScan = viewModel::selectRecentScan,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun WifiFinderHeader(
  isHi: Boolean,
  onToggleLanguage: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
      ) {
        Icon(
          imageVector = Icons.Rounded.Wifi,
          contentDescription = stringResource(R.string.cd_wifi_logo),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(12.dp).size(26.dp),
        )
      }

      Column {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stringResource(if (isHi) R.string.subtitle_hi else R.string.subtitle_en),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    OutlinedButton(
      onClick = onToggleLanguage,
      modifier = Modifier.testTag("language_toggle_button"),
      shape = RoundedCornerShape(999.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Icon(
        imageVector = Icons.Rounded.Translate,
        contentDescription = stringResource(R.string.cd_toggle_language),
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(if (isHi) R.string.lang_toggle_hi else R.string.lang_toggle_en),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@Composable
private fun ModeSegmentedTabs(
  selectedTab: InputTab,
  isHi: Boolean,
  onSelectTab: (InputTab) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(4.dp).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      ModeTabItem(
        selected = selectedTab == InputTab.CAMERA,
        label = stringResource(if (isHi) R.string.tab_camera_hi else R.string.tab_camera_en),
        icon = Icons.Rounded.QrCodeScanner,
        onClick = { onSelectTab(InputTab.CAMERA) },
        modifier = Modifier.weight(1f).testTag("tab_camera"),
      )
      ModeTabItem(
        selected = selectedTab == InputTab.TEXT,
        label = stringResource(if (isHi) R.string.tab_text_hi else R.string.tab_text_en),
        icon = Icons.Rounded.QrCode2,
        onClick = { onSelectTab(InputTab.TEXT) },
        modifier = Modifier.weight(1f).testTag("tab_text"),
      )
    }
  }
}

@Composable
private fun ModeTabItem(
  selected: Boolean,
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
  val contentColor =
    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

  Row(
    modifier =
      modifier
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(containerColor)
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ActiveInputCard(
  uiState: WifiFinderUiState,
  isHi: Boolean,
  onStartCamera: () -> Unit,
  onStopCamera: () -> Unit,
  onToggleFlash: () -> Unit,
  onQrDetected: (String) -> Unit,
  onCameraError: () -> Unit,
  onOpenAppSettings: () -> Unit,
  onPickFromGallery: () -> Unit,
  onQrTextChanged: (String) -> Unit,
  onPasteFromClipboard: () -> Unit,
  onClearText: () -> Unit,
  onDecodeText: () -> Unit,
) {
  if (uiState.selectedTab == InputTab.CAMERA) {
    CameraScanCard(
      isCameraActive = uiState.isCameraActive,
      isFlashEnabled = uiState.isFlashEnabled,
      cameraStatus = uiState.cameraStatus,
      isHi = isHi,
      onStartCamera = onStartCamera,
      onStopCamera = onStopCamera,
      onToggleFlash = onToggleFlash,
      onQrDetected = onQrDetected,
      onCameraError = onCameraError,
      onOpenAppSettings = onOpenAppSettings,
      onPickFromGallery = onPickFromGallery,
    )
  } else {
    QrTextInputCard(
      qrText = uiState.qrTextInput,
      isError = uiState.textInputInvalid,
      isHi = isHi,
      onQrTextChanged = onQrTextChanged,
      onPasteFromClipboard = onPasteFromClipboard,
      onClearText = onClearText,
      onDecodeText = onDecodeText,
    )
  }
}

@Composable
private fun CameraScanCard(
  isCameraActive: Boolean,
  isFlashEnabled: Boolean,
  cameraStatus: CameraStatus,
  isHi: Boolean,
  onStartCamera: () -> Unit,
  onStopCamera: () -> Unit,
  onToggleFlash: () -> Unit,
  onQrDetected: (String) -> Unit,
  onCameraError: () -> Unit,
  onOpenAppSettings: () -> Unit,
  onPickFromGallery: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    tonalElevation = 3.dp,
    modifier = Modifier.fillMaxWidth().testTag("camera_scan_card"),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.QrCodeScanner,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text =
            stringResource(
              if (isHi) R.string.scan_card_title_hi else R.string.scan_card_title_en
            ),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      AnimatedVisibility(visible = isCameraActive) {
        CameraQrPreview(
          isFlashEnabled = isFlashEnabled,
          onToggleFlash = onToggleFlash,
          onCloseCamera = onStopCamera,
          onQrDetected = onQrDetected,
          onCameraError = onCameraError,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = if (isCameraActive) onStopCamera else onStartCamera,
          modifier = Modifier.weight(1f).height(48.dp).testTag("camera_toggle_button"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (isCameraActive) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primary,
              contentColor =
                if (isCameraActive) MaterialTheme.colorScheme.onErrorContainer
                else MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              stringResource(
                when {
                  isCameraActive && isHi -> R.string.btn_stop_camera_hi
                  isCameraActive -> R.string.btn_stop_camera_en
                  isHi -> R.string.btn_start_camera_hi
                  else -> R.string.btn_start_camera_en
                }
              ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        FilledTonalButton(
          onClick = onPickFromGallery,
          modifier = Modifier.weight(1f).height(48.dp).testTag("pick_gallery_qr_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              stringResource(
                if (isHi) R.string.btn_pick_gallery_hi else R.string.btn_pick_gallery_en
              ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      val (statusText, isErrorStatus, isSuccessStatus) =
        when (cameraStatus) {
          CameraStatus.Idle ->
            Triple(
              stringResource(
                if (isHi) R.string.status_camera_idle_hi else R.string.status_camera_idle_en
              ),
              false,
              false,
            )
          CameraStatus.Scanning ->
            Triple(
              stringResource(
                if (isHi) R.string.status_camera_scanning_hi else R.string.status_camera_scanning_en
              ),
              false,
              false,
            )
          CameraStatus.ScanComplete ->
            Triple(
              stringResource(
                if (isHi) R.string.status_scan_complete_hi else R.string.status_scan_complete_en
              ),
              false,
              true,
            )
          CameraStatus.PermissionDenied ->
            Triple(
              stringResource(
                if (isHi) R.string.status_camera_denied_hi else R.string.status_camera_denied_en
              ),
              true,
              false,
            )
          CameraStatus.Error ->
            Triple(
              stringResource(
                if (isHi) R.string.status_camera_error_hi else R.string.status_camera_error_en
              ),
              true,
              false,
            )
          CameraStatus.NonWifiQr ->
            Triple(
              stringResource(
                if (isHi) R.string.status_non_wifi_qr_hi else R.string.status_non_wifi_qr_en
              ),
              true,
              false,
            )
          CameraStatus.GalleryNoQr ->
            Triple(
              stringResource(
                if (isHi) R.string.status_gallery_no_qr_hi else R.string.status_gallery_no_qr_en
              ),
              true,
              false,
            )
        }

      Surface(
        color =
          when {
            isErrorStatus -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
            isSuccessStatus -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.surfaceVariant
          },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (isErrorStatus || isSuccessStatus) {
            Icon(
              imageVector =
                if (isSuccessStatus) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint =
                if (isSuccessStatus) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color =
              when {
                isErrorStatus -> MaterialTheme.colorScheme.onErrorContainer
                isSuccessStatus -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              },
            modifier = Modifier.weight(1f),
          )
        }
      }

      if (cameraStatus == CameraStatus.PermissionDenied) {
        OutlinedButton(
          onClick = onOpenAppSettings,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_app_settings_button"),
        ) {
          Text(
            text =
              stringResource(
                if (isHi) R.string.btn_open_settings_hi else R.string.btn_open_settings_en
              )
          )
        }
      }
    }
  }
}

@Composable
private fun QrTextInputCard(
  qrText: String,
  isError: Boolean,
  isHi: Boolean,
  onQrTextChanged: (String) -> Unit,
  onPasteFromClipboard: () -> Unit,
  onClearText: () -> Unit,
  onDecodeText: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    tonalElevation = 3.dp,
    modifier = Modifier.fillMaxWidth().testTag("qr_text_input_card"),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.QrCode2,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text =
              stringResource(
                if (isHi) R.string.text_card_title_hi else R.string.text_card_title_en
              ),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        FilledTonalButton(
          onClick = onPasteFromClipboard,
          modifier = Modifier.height(48.dp).testTag("paste_qr_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentPaste,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(if (isHi) R.string.btn_paste_hi else R.string.btn_paste_en),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      OutlinedTextField(
        value = qrText,
        onValueChange = onQrTextChanged,
        modifier = Modifier.fillMaxWidth().testTag("qr_text_field"),
        placeholder = {
          Text(
            text =
              stringResource(
                if (isHi) R.string.qr_input_placeholder_hi else R.string.qr_input_placeholder_en
              ),
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        isError = isError,
        supportingText =
          if (isError) {
            {
              Text(
                text =
                  stringResource(
                    if (isHi) R.string.error_invalid_qr_hi else R.string.error_invalid_qr_en
                  ),
                color = MaterialTheme.colorScheme.error,
              )
            }
          } else {
            null
          },
        trailingIcon =
          if (qrText.isNotEmpty()) {
            {
              IconButton(
                onClick = onClearText,
                modifier = Modifier.testTag("clear_qr_text_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Clear,
                  contentDescription =
                    stringResource(if (isHi) R.string.btn_clear_hi else R.string.btn_clear_en),
                )
              }
            }
          } else {
            null
          },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDecodeText() }),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          ),
      )

      Button(
        onClick = onDecodeText,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("decode_qr_button"),
      ) {
        Text(
          text =
            stringResource(if (isHi) R.string.btn_decode_qr_hi else R.string.btn_decode_qr_en),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
      }
    }
  }
}

@Composable
private fun RecentScansSection(
  recentScans: List<WifiNetworkInfo>,
  selectedNetwork: WifiNetworkInfo?,
  isHi: Boolean,
  onSelectScan: (WifiNetworkInfo) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.History,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text =
          stringResource(
            if (isHi) R.string.recent_scans_title_hi else R.string.recent_scans_title_en
          ),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      recentScans.forEachIndexed { index, scan ->
        val isSelected =
          selectedNetwork?.ssid == scan.ssid && selectedNetwork.password == scan.password
        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              1.dp,
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            ),
          modifier =
            Modifier.height(48.dp)
              .clip(RoundedCornerShape(999.dp))
              .clickable { onSelectScan(scan) }
              .testTag("recent_scan_chip_$index"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(
                    if (isSelected) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                  )
            )
            Text(
              text = scan.ssid,
              style = MaterialTheme.typography.labelLarge,
              color =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun readClipboardText(context: Context): String? {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  val item = clipboard?.primaryClip?.getItemAt(0) ?: return null
  return item.coerceToText(context)?.toString()?.trim()
}

private fun openWifiSettings(context: Context) {
  val intent =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      Intent(Settings.Panel.ACTION_WIFI)
    } else {
      Intent(Settings.ACTION_WIFI_SETTINGS)
    }
  runCatching { context.startActivity(intent) }
    .onFailure {
      runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
    }
}

private fun openAppSettings(context: Context) {
  val intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
      data = Uri.fromParts("package", context.packageName, null)
    }
  runCatching { context.startActivity(intent) }
}

private fun shareNetworkInfo(context: Context, network: WifiNetworkInfo, isHi: Boolean) {
  val body =
    if (isHi) {
      buildString {
        appendLine("Wi-Fi नाम: ${network.ssid}")
        appendLine("पासवर्ड: ${network.password ?: "कोई पासवर्ड नहीं"}")
        append("सुरक्षा: ${network.security.labelHi}")
      }
    } else {
      buildString {
        appendLine("Wi-Fi Name: ${network.ssid}")
        appendLine("Password: ${network.password ?: "No password"}")
        append("Security: ${network.security.labelEn}")
      }
    }
  val shareIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, body)
    }
  runCatching {
    context.startActivity(
      Intent.createChooser(shareIntent, if (isHi) "Wi-Fi जानकारी साझा करें" else "Share Wi-Fi Details")
    )
  }
}
