package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiState
import com.example.game.Localization
import com.example.game.RoomId
import com.example.game.StoryData
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAsh
import com.example.ui.theme.NoirBloodBright
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSteel

@Composable
fun PauseDossierOverlay(
  state: GameUiState,
  onResume: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenInfo: () -> Unit,
  onRetryCheckpoint: () -> Unit,
  onRestartCase: () -> Unit,
) {
  val lang = state.settings.language
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(NoirCarbon.copy(alpha = 0.88f))
      .safeDrawingPadding()
      .padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = 780.dp)
        .fillMaxWidth()
        .background(NoirSlate, RoundedCornerShape(6.dp))
        .border(2.dp, NoirAmber, RoundedCornerShape(6.dp))
        .padding(18.dp),
      horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Left: Clues & Minimap Floorplan
      Column(
        modifier = Modifier.weight(1.2f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = Localization.ui(lang, "dossier"),
          style = MaterialTheme.typography.headlineMedium,
          color = NoirAmber,
        )
        Text(
          text = "${Localization.ui(lang, "clues")} (${state.cluesCollected.size}/4)",
          style = MaterialTheme.typography.titleMedium,
        )
        if (state.cluesCollected.isEmpty()) {
          Text(
            text = Localization.ui(lang, "no_clues"),
            style = MaterialTheme.typography.bodyMedium,
            color = NoirAsh,
          )
        } else {
          state.cluesCollected.forEach { clueId ->
            val clue = StoryData.clues[clueId] ?: return@forEach
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(NoirCarbon.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(8.dp),
            ) {
              Text(text = clue.title, style = MaterialTheme.typography.labelLarge, color = NoirAmber)
              Text(text = clue.text, style = MaterialTheme.typography.bodyMedium, color = NoirParchment)
            }
          }
        }
        HorizontalDivider(color = NoirSteel)
        Text(Localization.ui(lang, "map"), style = MaterialTheme.typography.titleMedium)
        FloorplanMinimap(currentRoom = state.roomId, studyUnlocked = state.studyUnlocked)
      }

      // Right: Controls & Action buttons
      Column(
        modifier = Modifier.weight(0.9f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = Localization.ui(lang, "controls_summary"),
          style = MaterialTheme.typography.bodyMedium,
          color = NoirAsh,
          fontSize = 11.sp,
          lineHeight = 16.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onResume,
          shape = RoundedCornerShape(4.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirCarbon),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_button"),
        ) {
          Text(Localization.ui(lang, "resume"), fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onOpenSettings,
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dossier_settings_button"),
        ) {
          Text(Localization.ui(lang, "settings"))
        }
        OutlinedButton(
          onClick = onOpenInfo,
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dossier_info_button"),
        ) {
          Text(Localization.ui(lang, "info"))
        }
        if (state.hasSavedGame) {
          OutlinedButton(
            onClick = onRetryCheckpoint,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dossier_checkpoint_button"),
          ) {
            Text(Localization.ui(lang, "retry_cp"))
          }
        }
        OutlinedButton(
          onClick = onRestartCase,
          shape = RoundedCornerShape(4.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = NoirBloodBright),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dossier_restart_button"),
        ) {
          Text(Localization.ui(lang, "restart_case"))
        }
      }
    }
  }
}

@Composable
private fun FloorplanMinimap(currentRoom: RoomId, studyUnlocked: Boolean) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(NoirCarbon.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
      .border(1.dp, NoirSteel, RoundedCornerShape(4.dp))
      .padding(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    MapNodeBox("LOC-05", currentRoom == RoomId.LOC_05, locked = !studyUnlocked, widthDp = 92)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MapNodeBox("LOC-03", currentRoom == RoomId.LOC_03, locked = false, widthDp = 76)
      MapNodeBox("LOC-02", currentRoom == RoomId.LOC_02, locked = false, widthDp = 76)
      MapNodeBox("LOC-04", currentRoom == RoomId.LOC_04, locked = false, widthDp = 76)
    }
    MapNodeBox("LOC-01", currentRoom == RoomId.LOC_01, locked = false, widthDp = 92)
  }
}

@Composable
private fun MapNodeBox(label: String, active: Boolean, locked: Boolean, widthDp: Int) {
  val border = when {
    active -> NoirAmber
    locked -> NoirBloodBright
    else -> NoirSteel
  }
  Box(
    modifier = Modifier
      .width(widthDp.dp)
      .height(26.dp)
      .background(if (active) NoirAmber.copy(alpha = 0.25f) else NoirSlate, RoundedCornerShape(3.dp))
      .border(if (active) 2.dp else 1.dp, border, RoundedCornerShape(3.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = if (locked) "$label 🔒" else label,
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      color = if (active) NoirAmber else NoirParchment,
    )
  }
}

@Composable
fun EndingChoiceOverlay(
  state: GameUiState,
  onChooseA: () -> Unit,
  onChooseB: () -> Unit,
) {
  val lang = state.settings.language
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(NoirCarbon.copy(alpha = 0.9f))
      .safeDrawingPadding()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxWidth()
        .background(NoirSlate, RoundedCornerShape(6.dp))
        .border(2.dp, NoirRift, RoundedCornerShape(6.dp))
        .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("ACTO IV · [SIGIL-ANCHOR]", style = MaterialTheme.typography.labelSmall, color = NoirRift)
      Text(Localization.ui(lang, "ending_choice_title"), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
      Text(Localization.ui(lang, "ending_choice_desc"), style = MaterialTheme.typography.bodyLarge, color = NoirAsh, textAlign = TextAlign.Center)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = onChooseA,
          shape = RoundedCornerShape(4.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirCarbon),
          modifier = Modifier.weight(1f).height(52.dp).testTag("ending_a_button"),
        ) {
          Text(Localization.ui(lang, "ending_a_btn"), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        OutlinedButton(
          onClick = onChooseB,
          shape = RoundedCornerShape(4.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = NoirRift),
          modifier = Modifier.weight(1f).height(52.dp).testTag("ending_b_button"),
        ) {
          Text(Localization.ui(lang, "ending_b_btn"), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
      }
    }
  }
}

@Composable
fun EndingScreen(
  isEndingA: Boolean,
  state: GameUiState,
  onRestart: () -> Unit,
) {
  val lang = state.settings.language
  val accent = if (isEndingA) NoirAmber else NoirRift
  val mins = (state.elapsedSeconds / 60f).toInt()
  val secs = (state.elapsedSeconds % 60f).toInt()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(NoirCarbon)
      .safeDrawingPadding()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .background(NoirSlate, RoundedCornerShape(6.dp))
        .border(2.dp, accent, RoundedCornerShape(6.dp))
        .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = Localization.ui(lang, if (isEndingA) "ending_a_title" else "ending_b_title"),
        style = MaterialTheme.typography.headlineMedium,
        color = accent,
        textAlign = TextAlign.Center,
      )
      Text(
        text = Localization.ui(lang, if (isEndingA) "ending_a_text" else "ending_b_text"),
        style = MaterialTheme.typography.bodyLarge,
        color = NoirParchment,
        textAlign = TextAlign.Center,
      )
      HorizontalDivider(color = NoirSteel)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        MetricBadge(Localization.ui(lang, "time_label"), String.format("%02d:%02d", mins, secs))
        MetricBadge(Localization.ui(lang, "clues_label"), "${state.cluesCollected.size}/4")
        MetricBadge(Localization.ui(lang, "seals_label"), "${state.sealsDrawnCount}")
      }
      Button(
        onClick = onRestart,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NoirCarbon),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ending_replay_button"),
      ) {
        Text(Localization.ui(lang, "restart_case"), fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun GameOverOverlay(
  state: GameUiState,
  onRetryCheckpoint: () -> Unit,
  onRestartCase: () -> Unit,
) {
  val lang = state.settings.language
  val reason = state.gameOverReason
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(NoirCarbon.copy(alpha = 0.94f))
      .safeDrawingPadding()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .background(NoirSlate, RoundedCornerShape(6.dp))
        .border(2.dp, NoirBloodBright, RoundedCornerShape(6.dp))
        .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(reason?.code ?: "GAME_OVER", style = MaterialTheme.typography.labelSmall, color = NoirBloodBright)
      Text(Localization.gameOverTitle(lang, reason), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
      Text(reason?.description ?: "", style = MaterialTheme.typography.bodyLarge, color = NoirAsh, textAlign = TextAlign.Center)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (state.hasSavedGame) {
          Button(
            onClick = onRetryCheckpoint,
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirCarbon),
            modifier = Modifier.weight(1f).height(48.dp).testTag("retry_checkpoint_button"),
          ) {
            Text(Localization.ui(lang, "retry_cp"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
          }
        }
        OutlinedButton(
          onClick = onRestartCase,
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("restart_case_button"),
        ) {
          Text(Localization.ui(lang, "restart_case"), fontSize = 11.sp)
        }
      }
    }
  }
}

@Composable
private fun MetricBadge(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = MaterialTheme.typography.titleMedium, color = NoirParchment)
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = NoirAsh)
  }
}
