package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.game.HotbarItem
import com.example.game.InputDeviceType
import com.example.game.Localization
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAsh
import com.example.ui.theme.NoirBloodBright
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirStaminaSage
import com.example.ui.theme.NoirSteel
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TopHudBar(
  state: GameUiState,
  onPause: () -> Unit,
  onToggleMute: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val lang = state.settings.language
  val deviceBadge = when (state.activeInputDevice) {
    InputDeviceType.KEYBOARD_MOUSE -> "KBM"
    InputDeviceType.GAMEPAD -> "PAD"
    InputDeviceType.TOUCH -> "TOUCH"
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(NoirCarbon.copy(alpha = 0.78f))
      .padding(horizontal = 12.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        Text(
          text = state.roomId.code,
          style = MaterialTheme.typography.labelSmall,
          color = if (state.veilActive) NoirRift else NoirAmber,
        )
        Text(
          text = Localization.roomTitle(lang, state.roomId),
          style = MaterialTheme.typography.labelSmall,
          color = NoirParchment,
          maxLines = 1,
        )
      }

      Row(
        modifier = Modifier.width(230.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CompactStatBar("HP", state.hp / 100f, NoirBloodBright, Modifier.weight(1f))
        CompactStatBar("COR", state.sanity / 100f, NoirRift, Modifier.weight(1f))
        CompactStatBar("AL", state.stamina / 100f, NoirStaminaSage, Modifier.weight(1f))
      }

      if (state.settings.showFpsCounter) {
        Box(
          modifier = Modifier
            .background(NoirSlate.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
            .border(1.dp, NoirSteel, RoundedCornerShape(3.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
          Text(
            text = "${state.currentFps} FPS · ${state.settings.resolution.label} · $deviceBadge",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = NoirAmber,
          )
        }
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mute_button")) {
        Icon(
          imageVector = if (state.settings.muted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
          contentDescription = stringResource(R.string.cd_mute),
          tint = NoirAsh,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("hud_settings_button")) {
        Icon(
          imageVector = Icons.Filled.Settings,
          contentDescription = Localization.ui(lang, "settings"),
          tint = NoirParchment,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onPause, modifier = Modifier.testTag("pause_button")) {
        Icon(
          imageVector = Icons.Filled.Pause,
          contentDescription = stringResource(R.string.cd_pause),
          tint = NoirAmber,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun CompactStatBar(
  label: String,
  fraction: Float,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = "$label ${(fraction * 100).roundToInt()}",
      fontSize = 9.sp,
      lineHeight = 10.sp,
      color = NoirAsh,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .background(Color(0xFF1A1E24), RoundedCornerShape(1.dp))
        .border(1.dp, NoirSteel.copy(alpha = 0.6f), RoundedCornerShape(1.dp)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(fraction.coerceIn(0f, 1f))
          .height(6.dp)
          .background(color, RoundedCornerShape(1.dp)),
      )
    }
  }
}

@Composable
fun HotbarRow(
  state: GameUiState,
  onSelectSlot: (HotbarItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    HotbarItem.entries.forEachIndexed { idx, item ->
      val selected = state.activeSlot == item
      val badgeText = when (item) {
        HotbarItem.LIGHTER -> "${state.lighterFuel.roundToInt()}%"
        HotbarItem.CHALK -> "${state.saltCharges}/${state.saltMax}"
        HotbarItem.ROSARY -> if (state.hasRosary) "ON" else "--"
        HotbarItem.RECORDER -> if (state.hasRecorder) "REC" else "--"
      }
      val enabled = when (item) {
        HotbarItem.ROSARY -> state.hasRosary
        HotbarItem.RECORDER -> state.hasRecorder
        else -> true
      }
      val borderCol = when {
        selected -> NoirAmber
        enabled -> NoirSteel
        else -> NoirSteel.copy(alpha = 0.35f)
      }
      Surface(
        onClick = { onSelectSlot(item) },
        shape = RoundedCornerShape(4.dp),
        color = if (selected) NoirSlate.copy(alpha = 0.92f) else NoirCarbon.copy(alpha = 0.72f),
        modifier = Modifier
          .width(74.dp)
          .height(48.dp)
          .border(if (selected) 2.dp else 1.dp, borderCol, RoundedCornerShape(4.dp))
          .testTag("hotbar_slot_${idx + 1}"),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "${idx + 1}. ${item.shortCode}",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) NoirAmber else if (enabled) NoirParchment else NoirAsh.copy(alpha = 0.45f),
          )
          Text(
            text = badgeText,
            fontSize = 9.sp,
            color = if (enabled) NoirAsh else NoirAsh.copy(alpha = 0.35f),
          )
        }
      }
    }
  }
}

@Composable
fun VirtualThumbstick(
  onMoveVector: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var knob by remember { mutableStateOf(Offset.Zero) }
  val maxRadius = 42f

  Box(
    modifier = modifier
      .size(112.dp)
      .clip(CircleShape)
      .background(NoirSlate.copy(alpha = 0.56f))
      .border(2.dp, NoirSteel.copy(alpha = 0.85f), CircleShape)
      .pointerInput(Unit) {
        detectDragGestures(
          onDragStart = { start ->
            val center = Offset(size.width / 2f, size.height / 2f)
            val delta = start - center
            val d = hypot(delta.x, delta.y)
            val clamped = if (d > maxRadius) delta * (maxRadius / d) else delta
            knob = clamped
            onMoveVector(clamped.x / maxRadius, clamped.y / maxRadius)
          },
          onDrag = { change, _ ->
            change.consume()
            val center = Offset(size.width / 2f, size.height / 2f)
            val delta = change.position - center
            val d = hypot(delta.x, delta.y)
            val clamped = if (d > maxRadius) delta * (maxRadius / d) else delta
            knob = clamped
            onMoveVector(clamped.x / maxRadius, clamped.y / maxRadius)
          },
          onDragEnd = {
            knob = Offset.Zero
            onMoveVector(0f, 0f)
          },
          onDragCancel = {
            knob = Offset.Zero
            onMoveVector(0f, 0f)
          },
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
        .size(44.dp)
        .clip(CircleShape)
        .background(NoirAmber.copy(alpha = 0.25f))
        .border(2.dp, NoirAmber.copy(alpha = 0.85f), CircleShape),
    )
  }
}

@Composable
fun ActionCircleButton(
  label: String,
  icon: ImageVector,
  active: Boolean,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  sizeDp: Int = 52,
) {
  val haptic = LocalHapticFeedback.current
  Surface(
    onClick = {
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      onClick()
    },
    shape = CircleShape,
    color = if (active) accent.copy(alpha = 0.35f) else NoirSlate.copy(alpha = 0.65f),
    modifier = Modifier
      .size(sizeDp.dp)
      .border(2.dp, if (active) accent else NoirSteel, CircleShape)
      .testTag(testTag),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (active) accent else NoirParchment,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        fontSize = 8.sp,
        fontWeight = FontWeight.Bold,
        color = if (active) accent else NoirAsh,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun SprintHoldButton(
  label: String,
  active: Boolean,
  onSprintChanged: (Boolean) -> Unit,
) {
  Box(
    modifier = Modifier
      .size(52.dp)
      .clip(CircleShape)
      .background(if (active) NoirStaminaSage.copy(alpha = 0.35f) else NoirSlate.copy(alpha = 0.65f))
      .border(2.dp, if (active) NoirStaminaSage else NoirSteel, CircleShape)
      .pointerInput(Unit) {
        detectTapGestures(
          onPress = {
            onSprintChanged(true)
            tryAwaitRelease()
            onSprintChanged(false)
          },
        )
      }
      .testTag("btn_sprint"),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Filled.Bolt,
        contentDescription = label,
        tint = if (active) NoirStaminaSage else NoirParchment,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        fontSize = 8.sp,
        fontWeight = FontWeight.Bold,
        color = if (active) NoirStaminaSage else NoirAsh,
      )
    }
  }
}
