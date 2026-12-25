package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.ControlsVisibilityMode
import com.example.game.FpsTarget
import com.example.game.GameLanguage
import com.example.game.GameSettings
import com.example.game.Localization
import com.example.game.RenderResolution
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAsh
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSteel

@Composable
fun SettingsOverlay(
  settings: GameSettings,
  displayRefreshHz: Int,
  onUpdate: ((GameSettings) -> GameSettings) -> Unit,
  onClose: () -> Unit,
) {
  val lang = settings.language
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(NoirCarbon.copy(alpha = 0.92f))
      .safeDrawingPadding()
      .padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxWidth()
        .background(NoirSlate, RoundedCornerShape(6.dp))
        .border(2.dp, NoirAmber, RoundedCornerShape(6.dp))
        .verticalScroll(rememberScrollState())
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = Localization.ui(lang, "settings"),
          style = MaterialTheme.typography.headlineMedium,
          color = NoirAmber,
        )
        Text(
          text = "DISPLAY ${displayRefreshHz}Hz",
          style = MaterialTheme.typography.labelSmall,
          color = NoirRift,
        )
      }

      HorizontalDivider(color = NoirSteel)

      // Language selector (6 languages)
      Text(Localization.ui(lang, "language"), style = MaterialTheme.typography.labelLarge, color = NoirParchment)
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        GameLanguage.entries.forEach { gl ->
          FilterChip(
            selected = settings.language == gl,
            onClick = { onUpdate { it.copy(language = gl) } },
            label = { Text("${gl.code} · ${gl.nativeName}") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NoirAmber,
              selectedLabelColor = NoirCarbon,
            ),
            modifier = Modifier.testTag("lang_${gl.code}"),
          )
        }
      }

      // Internal resolution selector (144p -> 4K)
      Text(
        "${Localization.ui(lang, "resolution")}: ${settings.resolution.description}",
        style = MaterialTheme.typography.labelLarge,
        color = NoirParchment,
      )
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        RenderResolution.entries.forEach { res ->
          FilterChip(
            selected = settings.resolution == res,
            onClick = { onUpdate { it.copy(resolution = res) } },
            label = { Text(res.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NoirAmber,
              selectedLabelColor = NoirCarbon,
            ),
            modifier = Modifier.testTag("res_${res.label}"),
          )
        }
      }

      // FPS Limit selector (60 -> 240 / MAX Native)
      Text(Localization.ui(lang, "fps_limit"), style = MaterialTheme.typography.labelLarge, color = NoirParchment)
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FpsTarget.entries.forEach { fps ->
          FilterChip(
            selected = settings.fpsTarget == fps,
            onClick = { onUpdate { it.copy(fpsTarget = fps) } },
            label = { Text(fps.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NoirRift,
              selectedLabelColor = NoirCarbon,
            ),
            modifier = Modifier.testTag("fps_${fps.name}"),
          )
        }
      }

      // Touch controls visibility (Auto / Always / Hide for PC+Gamepad)
      Text(Localization.ui(lang, "touch_controls"), style = MaterialTheme.typography.labelLarge, color = NoirParchment)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ControlsVisibilityMode.entries.forEach { cm ->
          FilterChip(
            selected = settings.controlsMode == cm,
            onClick = { onUpdate { it.copy(controlsMode = cm) } },
            label = { Text(Localization.ui(lang, cm.labelKey)) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NoirAmber,
              selectedLabelColor = NoirCarbon,
            ),
            modifier = Modifier.testTag("ctrl_${cm.name}"),
          )
        }
      }

      // Switches
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(Localization.ui(lang, "show_fps"), style = MaterialTheme.typography.bodyMedium, color = NoirParchment)
        Switch(
          checked = settings.showFpsCounter,
          onCheckedChange = { v -> onUpdate { it.copy(showFpsCounter = v) } },
          colors = SwitchDefaults.colors(checkedThumbColor = NoirCarbon, checkedTrackColor = NoirAmber),
          modifier = Modifier.testTag("switch_fps_counter"),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(Localization.ui(lang, "pixel_filter"), style = MaterialTheme.typography.bodyMedium, color = NoirParchment)
        Switch(
          checked = settings.crispPixelFilter,
          onCheckedChange = { v -> onUpdate { it.copy(crispPixelFilter = v) } },
          colors = SwitchDefaults.colors(checkedThumbColor = NoirCarbon, checkedTrackColor = NoirAmber),
          modifier = Modifier.testTag("switch_pixel_filter"),
        )
      }

      // Audio Mix sliders
      Text(
        "${Localization.ui(lang, "music_vol")} (${(settings.musicVolume * 100).toInt()}%)",
        style = MaterialTheme.typography.bodyMedium,
        color = NoirAsh,
      )
      Slider(
        value = settings.musicVolume,
        onValueChange = { v -> onUpdate { it.copy(musicVolume = v) } },
        colors = SliderDefaults.colors(thumbColor = NoirAmber, activeTrackColor = NoirAmber),
      )

      Text(
        "${Localization.ui(lang, "sfx_vol")} (${(settings.sfxVolume * 100).toInt()}%)",
        style = MaterialTheme.typography.bodyMedium,
        color = NoirAsh,
      )
      Slider(
        value = settings.sfxVolume,
        onValueChange = { v -> onUpdate { it.copy(sfxVolume = v) } },
        colors = SliderDefaults.colors(thumbColor = NoirRift, activeTrackColor = NoirRift),
      )

      HorizontalDivider(color = NoirSteel)

      Text(
        text = Localization.ui(lang, "controls_summary"),
        style = MaterialTheme.typography.bodyMedium,
        color = NoirAsh,
      )

      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = onClose,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirCarbon),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("close_settings_button"),
      ) {
        Text(Localization.ui(lang, "close"), fontWeight = FontWeight.Bold)
      }
    }
  }
}
