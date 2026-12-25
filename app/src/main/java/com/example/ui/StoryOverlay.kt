package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.DialogueNode
import com.example.game.GameLanguage
import com.example.game.GameSettings
import com.example.game.Localization
import com.example.game.PortraitExpression
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAsh
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirRust
import com.example.ui.theme.NoirSlate

@Composable
fun TitleBootScreen(
  hasSavedGame: Boolean,
  settings: GameSettings,
  displayRefreshHz: Int,
  onNewGame: () -> Unit,
  onContinue: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenInfo: () -> Unit,
  onSelectLanguage: (GameLanguage) -> Unit,
) {
  val lang = settings.language
  val inspection = LocalInspectionMode.current
  val rainAnim = rememberInfiniteTransition(label = "titleRain")
  val rainProgress by rainAnim.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
    label = "rainShift",
  )
  val flicker by rainAnim.animateFloat(
    initialValue = 0.8f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
    label = "titleFlicker",
  )

  Box(modifier = Modifier.fillMaxSize().background(NoirCarbon)) {
    AsyncImage(
      model = R.drawable.img_hero_alley,
      contentDescription = stringResource(R.string.cd_hero_alley),
      placeholder = if (inspection) painterResource(R.drawable.img_hero_alley) else null,
      error = if (inspection) painterResource(R.drawable.img_hero_alley) else null,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )

    // Atmospheric rain + horizontal cinema scrim (keeps alley artwork glowing on the right!)
    Canvas(modifier = Modifier.fillMaxSize()) {
      for (i in 0 until 48) {
        val x = ((i * 89f) - rainProgress * 180f).mod(size.width)
        val y = ((i * 137f) + rainProgress * size.height).mod(size.height)
        drawLine(
          color = Color(0xFF7D93B0).copy(alpha = 0.25f),
          start = Offset(x, y),
          end = Offset(x - 10f, y + 30f),
          strokeWidth = 1.6f,
        )
      }
      drawRect(
        brush = Brush.horizontalGradient(
          colors = listOf(
            NoirCarbon.copy(alpha = 0.94f),
            NoirCarbon.copy(alpha = 0.72f),
            NoirCarbon.copy(alpha = 0.22f),
          ),
        ),
      )
    }

    // Top-right quick language strip + settings button
    Row(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .safeDrawingPadding()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      GameLanguage.entries.forEach { gl ->
        val selected = lang == gl
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) NoirAmber else NoirCarbon.copy(alpha = 0.65f))
            .clickable { onSelectLanguage(gl) }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("title_lang_${gl.code}"),
        ) {
          Text(
            text = gl.code,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) NoirCarbon else NoirAsh,
          )
        }
      }
      IconButton(
        onClick = onOpenInfo,
        modifier = Modifier.testTag("title_info_button"),
      ) {
        Icon(Icons.Outlined.Info, contentDescription = Localization.ui(lang, "info"), tint = NoirParchment)
      }
      IconButton(
        onClick = onOpenSettings,
        modifier = Modifier.testTag("title_settings_button"),
      ) {
        Icon(Icons.Filled.Settings, contentDescription = Localization.ui(lang, "settings"), tint = NoirAmber)
      }
    }

    // Horizontal left-aligned cinematic hero column
    Column(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .safeDrawingPadding()
        .padding(horizontal = 36.dp, vertical = 24.dp)
        .widthIn(max = 430.dp),
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = Localization.ui(lang, "subtitle_case"),
        style = MaterialTheme.typography.labelSmall,
        color = NoirAmber.copy(alpha = flicker),
        letterSpacing = 2.6.sp,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.app_name).uppercase(),
        style = MaterialTheme.typography.displayLarge.copy(
          color = NoirParchment.copy(alpha = flicker),
          fontSize = 42.sp,
        ),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = Localization.ui(lang, "tagline"),
        style = MaterialTheme.typography.bodyMedium,
        color = NoirAsh,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "${settings.resolution.label} · ${settings.fpsTarget.label} (${displayRefreshHz}Hz) · KBM / PAD / TOUCH",
        style = MaterialTheme.typography.labelSmall,
        color = NoirRift,
      )
      Spacer(modifier = Modifier.height(20.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = onNewGame,
          shape = RoundedCornerShape(4.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirCarbon),
          modifier = Modifier.height(48.dp).testTag("start_new_game_button"),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(Localization.ui(lang, "play"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        if (hasSavedGame) {
          OutlinedButton(
            onClick = onContinue,
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NoirParchment),
            modifier = Modifier.height(48.dp).testTag("continue_checkpoint_button"),
          ) {
            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(Localization.ui(lang, "continue"), style = MaterialTheme.typography.labelLarge)
          }
        }
        OutlinedButton(
          onClick = onOpenInfo,
          shape = RoundedCornerShape(4.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = NoirAmber),
          modifier = Modifier.height(48.dp).testTag("menu_info_button"),
        ) {
          Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(Localization.ui(lang, "info"), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
fun DialogueStoryOverlay(
  node: DialogueNode,
  lang: GameLanguage,
  isIntro: Boolean,
  onAdvance: () -> Unit,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val inspection = LocalInspectionMode.current
  val portraitRes = when (node.expression) {
    PortraitExpression.JOHN_NEUTRAL,
    PortraitExpression.JOHN_SMOKE,
    PortraitExpression.JOHN_TENSE,
    PortraitExpression.JOHN_VEIL,
    -> R.drawable.img_portrait_john
    PortraitExpression.MATEO_WORRIED -> R.drawable.img_portrait_mateo
    PortraitExpression.ELENA_PLEADING,
    PortraitExpression.ELENA_VEIL,
    -> R.drawable.img_portrait_elena
  }
  val portraitCd = when (node.expression) {
    PortraitExpression.MATEO_WORRIED -> stringResource(R.string.cd_portrait_mateo)
    PortraitExpression.ELENA_PLEADING,
    PortraitExpression.ELENA_VEIL,
    -> stringResource(R.string.cd_portrait_elena)
    else -> stringResource(R.string.cd_portrait_john)
  }
  val accent = if (node.veil) NoirRift else NoirAmber
  val infinite = rememberInfiniteTransition(label = "veilGlitch")
  val glitchShift by infinite.animateFloat(
    initialValue = -2.2f,
    targetValue = 2.2f,
    animationSpec = infiniteRepeatable(tween(130, easing = LinearEasing), RepeatMode.Reverse),
    label = "glitch",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(NoirCarbon.copy(alpha = 0.78f))
      .clickable { onAdvance() }
      .testTag("dialogue_advance_surface"),
  ) {
    if (isIntro) {
      AsyncImage(
        model = R.drawable.img_hero_alley,
        contentDescription = null,
        placeholder = if (inspection) painterResource(R.drawable.img_hero_alley) else null,
        modifier = Modifier.fillMaxSize().alpha(0.32f),
        contentScale = ContentScale.Crop,
      )
      TextButton(
        onClick = onSkip,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .safeDrawingPadding()
          .padding(12.dp)
          .testTag("skip_story_button"),
      ) {
        Text(Localization.ui(lang, "skip"), color = NoirAsh, style = MaterialTheme.typography.labelLarge)
      }
    }

    // Horizontal cinematic VN layout: Portrait left, crisp Dialogue panel right
    Row(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .safeDrawingPadding()
        .padding(horizontal = 24.dp, vertical = 14.dp)
        .widthIn(max = 880.dp)
        .fillMaxWidth(),
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(width = 176.dp, height = 210.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(NoirCarbon)
          .border(2.dp, accent.copy(alpha = 0.9f), RoundedCornerShape(6.dp)),
      ) {
        if (node.veil) {
          AsyncImage(
            model = portraitRes,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().offset(x = glitchShift.dp).alpha(0.45f),
            contentScale = ContentScale.Crop,
          )
        }
        AsyncImage(
          model = portraitRes,
          contentDescription = portraitCd,
          placeholder = if (inspection) painterResource(portraitRes) else null,
          error = if (inspection) painterResource(portraitRes) else null,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        if (node.veil) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(NoirRift.copy(alpha = 0.22f), Color.Transparent, NoirRust.copy(alpha = 0.22f)))),
          )
          Text(
            text = Localization.ui(lang, "other_side"),
            style = MaterialTheme.typography.labelSmall,
            color = NoirRift,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(6.dp)
              .background(NoirCarbon.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
              .padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .background(NoirSlate.copy(alpha = 0.96f), RoundedCornerShape(6.dp))
          .border(2.dp, accent, RoundedCornerShape(6.dp))
          .padding(horizontal = 18.dp, vertical = 14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${node.speaker.displayName}  ·  ${node.speaker.code}",
            style = MaterialTheme.typography.titleMedium,
            color = accent,
          )
          Text(
            text = Localization.ui(lang, "tap_continue"),
            style = MaterialTheme.typography.labelSmall,
            color = NoirAsh,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = Localization.dialogueText(lang, node.id, node.text),
          style = MaterialTheme.typography.bodyLarge,
          color = NoirParchment,
        )
      }
    }
  }
}
