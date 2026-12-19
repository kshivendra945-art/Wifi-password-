package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.WifiQrParseResult
import com.example.domain.WifiQrParser
import com.example.model.AppLanguage
import com.example.model.CameraStatus
import com.example.model.InputTab
import com.example.model.ScanSource
import com.example.model.WifiNetworkInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WifiFinderUiState(
  val language: AppLanguage = AppLanguage.HI,
  val selectedTab: InputTab = InputTab.CAMERA,
  val qrTextInput: String = "",
  val textInputInvalid: Boolean = false,
  val isCameraActive: Boolean = false,
  val isFlashEnabled: Boolean = false,
  val cameraStatus: CameraStatus = CameraStatus.Idle,
  val decodedWifi: WifiNetworkInfo? = null,
  val recentScans: List<WifiNetworkInfo> = emptyList(),
  val isPasswordVisible: Boolean = true,
)

class WifiFinderViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(WifiFinderUiState())
  val uiState: StateFlow<WifiFinderUiState> = _uiState.asStateFlow()

  fun toggleLanguage() {
    _uiState.update { state ->
      state.copy(language = if (state.language == AppLanguage.HI) AppLanguage.EN else AppLanguage.HI)
    }
  }

  fun selectTab(tab: InputTab) {
    _uiState.update { state ->
      state.copy(
        selectedTab = tab,
        isCameraActive = if (tab == InputTab.TEXT) false else state.isCameraActive,
        isFlashEnabled = if (tab == InputTab.TEXT) false else state.isFlashEnabled,
        cameraStatus =
          if (tab == InputTab.TEXT && state.cameraStatus == CameraStatus.Scanning) {
            CameraStatus.Idle
          } else {
            state.cameraStatus
          },
      )
    }
  }

  fun onQrTextChanged(value: String) {
    _uiState.update { it.copy(qrTextInput = value, textInputInvalid = false) }
  }

  fun pasteQrText(clipboardText: String) {
    _uiState.update { it.copy(qrTextInput = clipboardText, textInputInvalid = false) }
  }

  fun clearQrText() {
    _uiState.update { it.copy(qrTextInput = "", textInputInvalid = false) }
  }

  fun decodeTextInput() {
    val input = _uiState.value.qrTextInput
    when (val result = WifiQrParser.parse(input, ScanSource.TEXT)) {
      is WifiQrParseResult.Success -> {
        applyDecodedNetwork(result.network, fromCamera = false)
      }
      WifiQrParseResult.NotWifiFormat,
      WifiQrParseResult.MissingSsid -> {
        _uiState.update { it.copy(textInputInvalid = true) }
      }
    }
  }

  fun onCameraStartRequested() {
    _uiState.update {
      it.copy(
        selectedTab = InputTab.CAMERA,
        isCameraActive = true,
        isFlashEnabled = false,
        cameraStatus = CameraStatus.Scanning,
      )
    }
  }

  fun onCameraStopped() {
    _uiState.update {
      it.copy(
        isCameraActive = false,
        isFlashEnabled = false,
        cameraStatus =
          if (it.cameraStatus == CameraStatus.Scanning) CameraStatus.Idle else it.cameraStatus,
      )
    }
  }

  fun onCameraPermissionDenied() {
    _uiState.update {
      it.copy(
        isCameraActive = false,
        isFlashEnabled = false,
        cameraStatus = CameraStatus.PermissionDenied,
      )
    }
  }

  fun onCameraError() {
    _uiState.update {
      it.copy(
        isCameraActive = false,
        isFlashEnabled = false,
        cameraStatus = CameraStatus.Error,
      )
    }
  }

  fun toggleFlash() {
    _uiState.update { it.copy(isFlashEnabled = !it.isFlashEnabled) }
  }

  fun onCameraQrDetected(rawPayload: String) {
    when (val result = WifiQrParser.parse(rawPayload, ScanSource.CAMERA)) {
      is WifiQrParseResult.Success -> {
        applyDecodedNetwork(result.network, fromCamera = true)
      }
      WifiQrParseResult.NotWifiFormat,
      WifiQrParseResult.MissingSsid -> {
        _uiState.update { it.copy(cameraStatus = CameraStatus.NonWifiQr) }
      }
    }
  }

  fun onGalleryQrResults(rawPayloads: List<String>) {
    val validNetwork =
      rawPayloads.firstNotNullOfOrNull { payload ->
        (WifiQrParser.parse(payload, ScanSource.PHOTO) as? WifiQrParseResult.Success)?.network
      }
    if (validNetwork != null) {
      applyDecodedNetwork(validNetwork, fromCamera = false, markScanComplete = true)
    } else {
      _uiState.update {
        it.copy(
          cameraStatus =
            if (rawPayloads.isEmpty()) CameraStatus.GalleryNoQr else CameraStatus.NonWifiQr
        )
      }
    }
  }

  fun selectRecentScan(network: WifiNetworkInfo) {
    _uiState.update { it.copy(decodedWifi = network, isPasswordVisible = true) }
  }

  fun togglePasswordVisibility() {
    _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
  }

  private fun applyDecodedNetwork(
    network: WifiNetworkInfo,
    fromCamera: Boolean,
    markScanComplete: Boolean = fromCamera,
  ) {
    _uiState.update { state ->
      val updatedHistory =
        listOf(network) +
          state.recentScans.filterNot {
            it.ssid == network.ssid && it.password == network.password
          }
      state.copy(
        decodedWifi = network,
        textInputInvalid = false,
        isCameraActive = if (fromCamera) false else state.isCameraActive,
        isFlashEnabled = if (fromCamera) false else state.isFlashEnabled,
        cameraStatus = if (markScanComplete) CameraStatus.ScanComplete else state.cameraStatus,
        recentScans = updatedHistory.take(8),
        isPasswordVisible = true,
      )
    }
  }
}
