package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.WifiNetworkInfo
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WifiResultCard(
  network: WifiNetworkInfo?,
  language: AppLanguage,
  isPasswordVisible: Boolean,
  onTogglePasswordVisibility: () -> Unit,
  onCopySsid: (String) -> Unit,
  onCopyPassword: (String) -> Unit,
  onOpenWifiSettings: () -> Unit,
  onShareNetwork: (WifiNetworkInfo) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isHi = language == AppLanguage.HI

  Surface(
    modifier = modifier.fillMaxWidth().testTag("wifi_result_card"),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (network != null) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
      ),
    tonalElevation = 4.dp,
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color =
              if (network != null) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = if (network != null) Icons.Rounded.Wifi else Icons.Rounded.WifiFind,
              contentDescription = null,
              tint =
                if (network != null) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(10.dp).size(22.dp),
            )
          }
          Text(
            text =
              stringResource(
                if (isHi) R.string.result_card_title_hi else R.string.result_card_title_en
              ),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        if (network != null) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = if (isHi) network.security.labelHi else network.security.labelEn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      AnimatedContent(
        targetState = network,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "wifi_result_content",
      ) { decoded ->
        if (decoded == null) {
          EmptyWifiDetails(isHi = isHi)
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // SSID Field
            CredentialFieldBox(
              label = stringResource(if (isHi) R.string.label_ssid_hi else R.string.label_ssid_en),
              value = decoded.ssid,
              valueColor = MaterialTheme.colorScheme.secondary,
              useMono = false,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Wifi,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              },
              trailingActions = {
                IconButton(
                  onClick = { onCopySsid(decoded.ssid) },
                  modifier = Modifier.testTag("copy_ssid_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_ssid),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              },
            )

            // Password Field
            val passwordText =
              when {
                decoded.password == null ->
                  stringResource(
                    if (isHi) R.string.value_no_password_hi else R.string.value_no_password_en
                  )
                isPasswordVisible -> decoded.password
                else -> "•".repeat(decoded.password.length.coerceIn(6, 16))
              }

            CredentialFieldBox(
              label =
                stringResource(if (isHi) R.string.label_password_hi else R.string.label_password_en),
              value = passwordText,
              valueColor =
                if (decoded.password != null) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              useMono = decoded.password != null,
              leadingIcon = {
                Icon(
                  imageVector =
                    if (decoded.password != null) Icons.Rounded.Key else Icons.Rounded.LockOpen,
                  contentDescription = null,
                  tint =
                    if (decoded.password != null) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              },
              trailingActions = {
                if (decoded.password != null) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = onTogglePasswordVisibility,
                      modifier = Modifier.testTag("toggle_password_visibility_button"),
                    ) {
                      Icon(
                        imageVector =
                          if (isPasswordVisible) Icons.Rounded.VisibilityOff
                          else Icons.Rounded.Visibility,
                        contentDescription = stringResource(R.string.cd_toggle_password_visibility),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                    IconButton(
                      onClick = { onCopyPassword(decoded.password) },
                      modifier = Modifier.testTag("copy_password_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_password),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              },
            )

            if (decoded.isHidden) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text =
                      "${stringResource(if (isHi) R.string.label_hidden_hi else R.string.label_hidden_en)}: " +
                        stringResource(
                          if (isHi) R.string.value_hidden_yes_hi else R.string.value_hidden_yes_en
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            HorizontalDivider(
              modifier = Modifier.padding(vertical = 2.dp),
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            )

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              if (decoded.password != null) {
                Button(
                  onClick = { onCopyPassword(decoded.password) },
                  modifier = Modifier.weight(1f, fill = false).testTag("primary_copy_password_btn"),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.secondary,
                      contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text =
                      stringResource(
                        if (isHi) R.string.action_copy_password_hi
                        else R.string.action_copy_password_en
                      ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              FilledTonalButton(
                onClick = onOpenWifiSettings,
                modifier = Modifier.testTag("open_wifi_settings_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    stringResource(
                      if (isHi) R.string.action_wifi_settings_hi
                      else R.string.action_wifi_settings_en
                    ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              OutlinedButton(
                onClick = { onShareNetwork(decoded) },
                modifier = Modifier.testTag("share_wifi_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Share,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    stringResource(
                      if (isHi) R.string.action_share_hi else R.string.action_share_en
                    ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyWifiDetails(isHi: Boolean) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text =
            "${stringResource(if (isHi) R.string.label_ssid_hi else R.string.label_ssid_en)}: " +
              stringResource(R.string.value_empty_placeholder),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text =
            "${stringResource(if (isHi) R.string.label_password_hi else R.string.label_password_en)}: " +
              stringResource(R.string.value_empty_placeholder),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Text(
      text = stringResource(if (isHi) R.string.empty_result_tip_hi else R.string.empty_result_tip_en),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun CredentialFieldBox(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color,
  useMono: Boolean,
  leadingIcon: @Composable () -> Unit,
  trailingActions: @Composable () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      leadingIcon()
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = value,
          style =
            if (useMono) {
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
              )
            } else {
              MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            },
          color = valueColor,
        )
      }
      trailingActions()
    }
  }
}
