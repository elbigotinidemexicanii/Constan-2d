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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameLanguage
import com.example.game.Localization
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAsh
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSteel

@Composable
fun InfoOverlay(
  lang: GameLanguage,
  onClose: () -> Unit,
) {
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
        .widthIn(max = 640.dp)
        .fillMaxWidth()
        .background(NoirSlate, RoundedCornerShape(6.dp))
        .border(2.dp, NoirAmber, RoundedCornerShape(6.dp))
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = Localization.ui(lang, "info_title"),
          style = MaterialTheme.typography.headlineMedium,
          color = NoirAmber,
        )
        Text(
          text = "CONSTAN-2D",
          style = MaterialTheme.typography.labelSmall,
          color = NoirRift,
        )
      }

      HorizontalDivider(color = NoirSteel)

      // Film inspiration section
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(NoirCarbon.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
          .border(1.dp, NoirSteel, RoundedCornerShape(4.dp))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Movie,
            contentDescription = null,
            tint = NoirAmber,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = Localization.ui(lang, "info_film_heading"),
            style = MaterialTheme.typography.titleMedium,
            color = NoirAmber,
          )
        }
        Text(
          text = Localization.ui(lang, "info_film_body"),
          style = MaterialTheme.typography.bodyLarge,
          color = NoirParchment,
        )
      }

      // Thank you section
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(NoirCarbon.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
          .border(1.dp, NoirRift.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = NoirRift,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = Localization.ui(lang, "info_thanks_heading"),
            style = MaterialTheme.typography.titleMedium,
            color = NoirRift,
          )
        }
        Text(
          text = Localization.ui(lang, "info_thanks_body"),
          style = MaterialTheme.typography.bodyLarge,
          color = NoirParchment,
        )
      }

      Text(
        text = Localization.ui(lang, "info_disclaimer"),
        style = MaterialTheme.typography.bodyMedium,
        color = NoirAsh,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(2.dp))
      Button(
        onClick = onClose,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirCarbon),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("close_info_button"),
      ) {
        Text(Localization.ui(lang, "close"), fontWeight = FontWeight.Bold)
      }
    }
  }
}
