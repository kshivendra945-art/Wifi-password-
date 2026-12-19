package com.example.model

enum class AppLanguage {
  HI,
  EN,
}

enum class InputTab {
  CAMERA,
  TEXT,
}

enum class ScanSource {
  CAMERA,
  PHOTO,
  TEXT,
}

enum class WifiSecurity(val labelHi: String, val labelEn: String) {
  WPA("WPA / WPA2", "WPA / WPA2"),
  WPA3("WPA3 (SAE)", "WPA3 (SAE)"),
  WEP("WEP", "WEP"),
  OPEN("खुला नेटवर्क (Open)", "Open Network"),
  UNKNOWN("मानक", "Standard"),
}

data class WifiNetworkInfo(
  val ssid: String,
  val password: String?,
  val security: WifiSecurity,
  val isHidden: Boolean,
  val rawPayload: String,
  val source: ScanSource,
  val timestampMillis: Long = System.currentTimeMillis(),
)

sealed interface CameraStatus {
  data object Idle : CameraStatus

  data object Scanning : CameraStatus

  data object ScanComplete : CameraStatus

  data object PermissionDenied : CameraStatus

  data object Error : CameraStatus

  data object NonWifiQr : CameraStatus

  data object GalleryNoQr : CameraStatus
}
