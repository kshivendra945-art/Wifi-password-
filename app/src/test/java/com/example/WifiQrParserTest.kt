package com.example

import com.example.domain.WifiQrParseResult
import com.example.domain.WifiQrParser
import com.example.model.AppLanguage
import com.example.model.WifiSecurity
import com.example.ui.WifiFinderViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WifiQrParserTest {

  @Test
  fun `parses standard WPA QR payload`() {
    val result = WifiQrParser.parse("WIFI:T:WPA;S:HomeFiber_5G;P:Pass@2026;;")
    assertTrue(result is WifiQrParseResult.Success)
    val network = (result as WifiQrParseResult.Success).network
    assertEquals("HomeFiber_5G", network.ssid)
    assertEquals("Pass@2026", network.password)
    assertEquals(WifiSecurity.WPA, network.security)
    assertFalse(network.isHidden)
  }

  @Test
  fun `unescapes special characters in ssid and password`() {
    val result = WifiQrParser.parse("""WIFI:T:WPA2;S:Cafe\;Lounge\:1;P:A\\B\"C\,D;;""")
    assertTrue(result is WifiQrParseResult.Success)
    val network = (result as WifiQrParseResult.Success).network
    assertEquals("Cafe;Lounge:1", network.ssid)
    assertEquals("""A\B"C,D""", network.password)
  }

  @Test
  fun `handles open network without password`() {
    val result = WifiQrParser.parse("WIFI:T:nopass;S:PublicLibrary;H:true;;")
    assertTrue(result is WifiQrParseResult.Success)
    val network = (result as WifiQrParseResult.Success).network
    assertEquals("PublicLibrary", network.ssid)
    assertNull(network.password)
    assertEquals(WifiSecurity.OPEN, network.security)
    assertTrue(network.isHidden)
  }

  @Test
  fun `rejects non wifi qr payload`() {
    val result = WifiQrParser.parse("https://example.com/wifi")
    assertEquals(WifiQrParseResult.NotWifiFormat, result)
  }

  @Test
  fun `rejects wifi payload missing ssid`() {
    val result = WifiQrParser.parse("WIFI:T:WPA;P:secret;;")
    assertEquals(WifiQrParseResult.MissingSsid, result)
  }

  @Test
  fun `viewModel decodes text toggles language and tracks recent scans`() {
    val vm = WifiFinderViewModel()
    assertEquals(AppLanguage.HI, vm.uiState.value.language)

    vm.toggleLanguage()
    assertEquals(AppLanguage.EN, vm.uiState.value.language)

    vm.onQrTextChanged("invalid")
    vm.decodeTextInput()
    assertTrue(vm.uiState.value.textInputInvalid)

    vm.onQrTextChanged("WIFI:T:WPA;S:StudioNet;P:Alpha99;;")
    vm.decodeTextInput()
    assertFalse(vm.uiState.value.textInputInvalid)
    assertEquals("StudioNet", vm.uiState.value.decodedWifi?.ssid)
    assertEquals("Alpha99", vm.uiState.value.decodedWifi?.password)
    assertEquals(1, vm.uiState.value.recentScans.size)
  }
}
