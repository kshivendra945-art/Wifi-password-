package com.example.domain

import com.example.model.ScanSource
import com.example.model.WifiNetworkInfo
import com.example.model.WifiSecurity

sealed interface WifiQrParseResult {
  data class Success(val network: WifiNetworkInfo) : WifiQrParseResult

  data object NotWifiFormat : WifiQrParseResult

  data object MissingSsid : WifiQrParseResult
}

object WifiQrParser {
  private val fieldRegex = Regex("""(?:^|;)([STPH]):((?:\\.|[^;])*)""", RegexOption.IGNORE_CASE)
  private val unescapeRegex = Regex("""\\([\\;,:"])""")

  fun parse(rawText: String, source: ScanSource = ScanSource.TEXT): WifiQrParseResult {
    val trimmed = rawText.trim()
    if (!trimmed.startsWith("WIFI:", ignoreCase = true)) {
      return WifiQrParseResult.NotWifiFormat
    }

    val payload = trimmed.substring(5)
    val fields = mutableMapOf<String, String>()
    for (match in fieldRegex.findAll(payload)) {
      val key = match.groupValues[1].uppercase()
      val rawValue = match.groupValues[2]
      fields[key] = unescape(rawValue)
    }

    val ssid = fields["S"]
    if (ssid.isNullOrEmpty()) {
      return WifiQrParseResult.MissingSsid
    }

    val rawPassword = fields["P"]
    val password = if (rawPassword.isNullOrEmpty()) null else rawPassword

    val securityType = fields["T"]?.trim()?.uppercase().orEmpty()
    val security =
      when {
        securityType == "NOPASS" || (securityType.isEmpty() && password == null) -> WifiSecurity.OPEN
        securityType == "WEP" -> WifiSecurity.WEP
        securityType == "SAE" || securityType == "WPA3" -> WifiSecurity.WPA3
        securityType.startsWith("WPA") -> WifiSecurity.WPA
        password != null -> WifiSecurity.WPA
        else -> WifiSecurity.UNKNOWN
      }

    val isHidden = fields["H"]?.trim()?.equals("true", ignoreCase = true) == true

    return WifiQrParseResult.Success(
      WifiNetworkInfo(
        ssid = ssid,
        password = password,
        security = security,
        isHidden = isHidden,
        rawPayload = trimmed,
        source = source,
      )
    )
  }

  private fun unescape(value: String): String =
    unescapeRegex.replace(value) { matchResult -> matchResult.groupValues[1] }
}
