package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.GameUiState
import com.example.game.InputDeviceType
import com.example.game.InteractableKind
import com.example.game.Localization
import com.example.game.PixelSprites
import com.example.game.RoomId
import com.example.game.RoomTextures
import com.example.game.ShadowState
import com.example.game.WorldData
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirBlood
import com.example.ui.theme.NoirBloodBright
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirRust
import com.example.ui.theme.NoirSteel
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GameCanvas(
  state: GameUiState,
  onAimAtWorld: (Float, Float) -> Unit,
  onPrimaryClick: () -> Unit,
  onSecondaryClick: () -> Unit,
  onScrollHotbar: (Int) -> Unit,
  onReportDevice: (InputDeviceType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rainDrops = remember {
    val rng = Random(42)
    List(72) {
      Triple(rng.nextFloat() * WorldData.WORLD_W, rng.nextFloat() * WorldData.WORLD_H, 0.7f + rng.nextFloat() * 0.85f)
    }
  }
  val dustMotes = remember {
    val rng = Random(99)
    List(28) {
      Triple(rng.nextFloat() * WorldData.WORLD_W, rng.nextFloat() * WorldData.WORLD_H, 1.5f + rng.nextFloat() * 2.5f)
    }
  }
  val fq = if (state.settings.crispPixelFilter) FilterQuality.None else FilterQuality.Medium

  BoxWithConstraints(
    modifier = modifier.background(Color(0xFF060709)),
  ) {
    val roomTex: ImageBitmap = remember(state.roomId) { RoomTextures.getRoomBackdrop(state.roomId) }

    Canvas(
      modifier = Modifier
        .fillMaxSize()
        // Mouse hover aiming, left-click interact, right-click Veil toggle, wheel hotbar cycle
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull() ?: continue
              when (event.type) {
                PointerEventType.Move -> {
                  onReportDevice(InputDeviceType.KEYBOARD_MOUSE)
                  val w = screenToWorld(change.position, size.width.toFloat(), size.height.toFloat())
                  onAimAtWorld(w.x, w.y)
                }
                PointerEventType.Press -> {
                  val w = screenToWorld(change.position, size.width.toFloat(), size.height.toFloat())
                  onAimAtWorld(w.x, w.y)
                  if (event.buttons.isSecondaryPressed) {
                    onReportDevice(InputDeviceType.KEYBOARD_MOUSE)
                    onSecondaryClick()
                  } else if (change.type.toString().contains("Mouse", ignoreCase = true)) {
                    onReportDevice(InputDeviceType.KEYBOARD_MOUSE)
                    onPrimaryClick()
                  }
                }
                PointerEventType.Scroll -> {
                  onReportDevice(InputDeviceType.KEYBOARD_MOUSE)
                  val deltaY = change.scrollDelta.y
                  if (deltaY > 0f) onScrollHotbar(1) else if (deltaY < 0f) onScrollHotbar(-1)
                }
                else -> Unit
              }
            }
          }
        }
        // Touch drag aiming on screen
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            val world = screenToWorld(change.position, size.width.toFloat(), size.height.toFloat())
            onAimAtWorld(world.x, world.y)
          }
        },
    ) {
      val scaleX = size.width / WorldData.WORLD_W
      val scaleY = size.height / WorldData.WORLD_H
      val scale = minOf(scaleX, scaleY)
      val offsetX = (size.width - WorldData.WORLD_W * scale) * 0.5f
      val offsetY = (size.height - WorldData.WORLD_H * scale) * 0.5f

      val shakeX = if (state.screenShake > 0f) sin(state.animTime * 90f) * state.screenShake else 0f
      val shakeY = if (state.screenShake > 0f) cos(state.animTime * 74f) * state.screenShake * 0.7f else 0f

      withTransform({
        translate(left = offsetX + shakeX * scale, top = offsetY + shakeY * scale)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
      }) {
        // 1. High-detail cached room texture (brickwork, oak floorboards, cracked tiles, linoleum)
        drawImage(
          image = roomTex,
          srcOffset = IntOffset.Zero,
          srcSize = IntSize(roomTex.width, roomTex.height),
          dstOffset = IntOffset.Zero,
          dstSize = IntSize(WorldData.WORLD_W.toInt(), WorldData.WORLD_H.toInt()),
          filterQuality = fq,
        )

        // 2. Dynamic room props, mirror reflections, puddles & ritual triangle
        drawDynamicRoomDetails(state)

        // 3. Veil-only ash footsteps & wall cracks
        if (state.veilActive) {
          drawVeilDetails(state)
        }

        // 4. Localized doors & lock seals
        drawDoors(state)

        // 5. Drawn chalk/salt containment seals
        drawSaltSeals(state)

        // 6. Interactable pickups & world highlight glow
        drawInteractables(state, fq)

        // 7. Characters (Elena, Mateo, Sombra del Yeso, John)
        drawCharacters(state, fq)

        // 8. Rain streaks, puddle ripples & ambient floating dust/ash motes
        if (state.roomId == RoomId.LOC_01) {
          drawRainAndRipples(rainDrops, state.animTime)
        } else {
          drawDustMotes(dustMotes, state.animTime, state.veilActive)
          if (state.roomId == RoomId.LOC_04 && !state.windowClosed) {
            drawWindowDraft(state.animTime)
          }
        }

        // 9. Atmospheric lighting, flickering corridor lamp, brass lighter glow & flashlight cone
        drawLightingLayer(state)

        // 10. Real-time lo-fi pixel scanline mask for 144p / 240p retro feel
        val resW = state.settings.resolution.width
        if (resW in 1..480) {
          val step = if (resW <= 256) 6 else 4
          for (y in 0 until WorldData.WORLD_H.toInt() step step) {
            drawLine(
              color = Color.Black.copy(alpha = if (resW <= 256) 0.24f else 0.12f),
              start = Offset(0f, y.toFloat()),
              end = Offset(WorldData.WORLD_W, y.toFloat()),
              strokeWidth = if (resW <= 256) 2f else 1f,
            )
          }
        }

        // 11. Veil scanlines / spectral wash
        if (state.veilActive || state.veilTransitionFlash > 0.05f) {
          drawVeilOverlay(state)
        }

        // 12. Heartbeat / Jumpscare vignette
        drawThreatVignette(state)

        // 13. Subtle crisp frame border around logical playfield
        drawRect(
          color = if (state.veilActive) NoirRift.copy(alpha = 0.6f) else NoirSteel.copy(alpha = 0.4f),
          size = Size(WorldData.WORLD_W, WorldData.WORLD_H),
          style = Stroke(width = 3f),
        )
      }
    }
  }
}

private fun screenToWorld(pos: Offset, width: Float, height: Float): Offset {
  val scale = minOf(width / WorldData.WORLD_W, height / WorldData.WORLD_H).coerceAtLeast(0.01f)
  val ox = (width - WorldData.WORLD_W * scale) * 0.5f
  val oy = (height - WorldData.WORLD_H * scale) * 0.5f
  return Offset((pos.x - ox) / scale, (pos.y - oy) / scale)
}

private fun DrawScope.drawDynamicRoomDetails(state: GameUiState) {
  when (state.roomId) {
    RoomId.LOC_01 -> {
      drawOval(color = Color(0xFF28374F).copy(alpha = 0.55f), topLeft = Offset(220f, 390f), size = Size(190f, 44f))
      drawOval(color = NoirAmber.copy(alpha = 0.18f * state.lampFlicker), topLeft = Offset(425f, 195f), size = Size(110f, 68f))
      drawRoundRect(
        color = Color(0xFF0E1014),
        topLeft = Offset(420f, 40f),
        size = Size(120f, 42f),
        cornerRadius = CornerRadius(4f),
      )
      drawRoundRect(
        color = NoirAmber.copy(alpha = 0.8f * state.lampFlicker),
        topLeft = Offset(420f, 40f),
        size = Size(120f, 42f),
        cornerRadius = CornerRadius(4f),
        style = Stroke(width = 3f),
      )
      drawIntoCanvas { canvas ->
        val p = Paint().apply {
          color = NoirAmber.copy(alpha = 0.96f * state.lampFlicker).toArgb()
          textSize = 20f
          textAlign = Paint.Align.CENTER
          typeface = Typeface.MONOSPACE
          isFakeBoldText = true
          isAntiAlias = !state.settings.crispPixelFilter
        }
        canvas.nativeCanvas.drawText("DEPT 4B", 480f, 68f, p)
      }
    }
    RoomId.LOC_02 -> {
      val pulse = 0.82f + sin(state.animTime * 8f) * 0.18f
      drawCircle(color = NoirAmber.copy(alpha = 0.30f * pulse), radius = 44f, center = Offset(640f, 228f))
      drawRect(color = Color(0xFF6B5A45), topLeft = Offset(634f, 220f), size = Size(12f, 18f))
      drawCircle(color = NoirAmber, radius = 5f * pulse, center = Offset(640f, 214f))
    }
    RoomId.LOC_03 -> {
      drawRect(color = Color(0xFF2F3B47), topLeft = Offset(570f, 40f), size = Size(100f, 76f))
      drawRect(
        color = if (state.mirrorCovered) Color(0xFF1F2329) else Color(0xFF3E4E6E),
        topLeft = Offset(578f, 48f),
        size = Size(84f, 60f),
      )
      if (!state.mirrorCovered) {
        drawLine(NoirRift.copy(alpha = 0.8f), Offset(620f, 52f), Offset(598f, 96f), 2f)
        drawLine(NoirRift.copy(alpha = 0.8f), Offset(620f, 52f), Offset(645f, 88f), 2f)
        drawLine(NoirParchment.copy(alpha = 0.6f), Offset(608f, 70f), Offset(636f, 102f), 1.5f)
        val p = 0.2f + sin(state.animTime * 4f) * 0.1f
        drawCircle(color = NoirRift.copy(alpha = p), radius = 128f, center = Offset(620f, 196f))
      } else {
        drawLine(NoirParchment, Offset(584f, 54f), Offset(656f, 102f), 4f)
        drawLine(NoirParchment, Offset(656f, 54f), Offset(584f, 102f), 4f)
      }
    }
    RoomId.LOC_04 -> {
      drawRect(color = Color(0xFF2E221D), topLeft = Offset(426f, 32f), size = Size(108f, 86f))
      drawRect(
        color = if (state.windowClosed) Color(0xFF17202D) else Color(0xFF283A5E),
        topLeft = Offset(434f, 40f),
        size = Size(92f, 70f),
      )
      if (state.windowClosed) {
        drawLine(NoirSteel, Offset(480f, 40f), Offset(480f, 110f), 4f)
        drawLine(NoirSteel, Offset(434f, 75f), Offset(526f, 75f), 4f)
      } else {
        // Moonlight beam across kitchen floor
        val shaft = Path().apply {
          moveTo(434f, 110f)
          lineTo(526f, 110f)
          lineTo(590f, 250f)
          lineTo(380f, 250f)
          close()
        }
        drawPath(shaft, color = NoirRift.copy(alpha = 0.08f))
      }
    }
    RoomId.LOC_05 -> {
      val cx = 480f
      val cy = 292f
      val r = 92f
      val glow = if (state.hasMirrorShard) 0.9f else 0.38f
      val accent = if (state.hasMirrorShard) NoirAmber else NoirParchment.copy(alpha = 0.55f)
      drawCircle(color = accent.copy(alpha = glow * 0.16f), radius = r + 22f, center = Offset(cx, cy))
      drawCircle(color = accent.copy(alpha = glow * 0.78f), radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
      val tri = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.866f, cy + r * 0.5f)
        lineTo(cx - r * 0.866f, cy + r * 0.5f)
        close()
      }
      drawPath(path = tri, color = accent.copy(alpha = glow), style = Stroke(width = 3f))
      drawRect(color = Color(0xFF231D29), topLeft = Offset(432f, 20f), size = Size(96f, 84f))
      drawRect(color = NoirRift.copy(alpha = 0.38f), topLeft = Offset(440f, 28f), size = Size(80f, 68f))
    }
  }

  // Obstacles with depth shading & contact shadows
  WorldData.obstacles(state.roomId).forEach { rect ->
    drawRoundRect(
      color = Color(0xFF06070A).copy(alpha = 0.72f),
      topLeft = Offset(rect.x + 7f, rect.y + 9f),
      size = Size(rect.w, rect.h),
      cornerRadius = CornerRadius(4f),
    )
    drawRoundRect(
      color = when (state.roomId) {
        RoomId.LOC_03 -> Color(0xFF39444B)
        RoomId.LOC_04 -> Color(0xFF473022)
        RoomId.LOC_05 -> Color(0xFF36262C)
        else -> Color(0xFF262C37)
      },
      topLeft = Offset(rect.x, rect.y),
      size = Size(rect.w, rect.h),
      cornerRadius = CornerRadius(4f),
    )
    // Top rim highlight for 2.5D bevel quality
    drawRect(
      color = NoirParchment.copy(alpha = 0.08f),
      topLeft = Offset(rect.x + 3f, rect.y + 3f),
      size = Size(rect.w - 6f, 6f),
    )
    drawRoundRect(
      color = Color(0xFF0B0D10),
      topLeft = Offset(rect.x, rect.y),
      size = Size(rect.w, rect.h),
      cornerRadius = CornerRadius(4f),
      style = Stroke(width = 3f),
    )
  }
}

private fun DrawScope.drawVeilDetails(state: GameUiState) {
  val pulse = 0.55f + sin(state.animTime * 6f) * 0.25f
  drawLine(NoirRift.copy(alpha = pulse), Offset(180f, 80f), Offset(240f, 128f), 2.5f)
  drawLine(NoirRift.copy(alpha = pulse), Offset(240f, 128f), Offset(215f, 175f), 2f)
  drawLine(NoirRift.copy(alpha = pulse), Offset(760f, 70f), Offset(710f, 130f), 2.5f)

  WorldData.veilFootsteps(state).forEach { step ->
    withTransform({
      translate(left = step.x, top = step.y)
      rotate(degrees = Math.toDegrees(step.angle.toDouble()).toFloat(), pivot = Offset.Zero)
    }) {
      drawOval(color = NoirRift.copy(alpha = 0.7f * pulse), topLeft = Offset(-9f, -5f), size = Size(18f, 10f))
      drawOval(color = NoirParchment.copy(alpha = 0.35f), topLeft = Offset(-5f, -3f), size = Size(10f, 6f))
    }
  }
}

private fun DrawScope.drawDoors(state: GameUiState) {
  val lang = state.settings.language
  WorldData.doors(state.roomId).forEach { door ->
    val r = door.rect
    val locked = door.requiresLockCheck && !state.studyUnlocked
    val glowColor = when {
      locked -> NoirBlood.copy(alpha = 0.75f)
      state.veilActive -> NoirRift.copy(alpha = 0.75f)
      else -> NoirAmber.copy(alpha = 0.72f)
    }
    drawRoundRect(
      color = if (locked) Color(0xFF2B1316) else Color(0xFF221A15),
      topLeft = Offset(r.x, r.y),
      size = Size(r.w, r.h),
      cornerRadius = CornerRadius(4f),
    )
    drawRoundRect(
      color = glowColor,
      topLeft = Offset(r.x, r.y),
      size = Size(r.w, r.h),
      cornerRadius = CornerRadius(4f),
      style = Stroke(width = 3f),
    )
    drawIntoCanvas { canvas ->
      val paint = Paint().apply {
        color = if (locked) NoirBloodBright.toArgb() else if (state.veilActive) NoirRift.toArgb() else NoirAmber.toArgb()
        textSize = 15f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
        isAntiAlias = !state.settings.crispPixelFilter
      }
      val label = if (locked) Localization.ui(lang, "sealed") else Localization.doorLabel(lang, door.label)
      canvas.nativeCanvas.drawText(label, r.x + r.w * 0.5f, r.y + r.h * 0.5f + 5f, paint)
    }
  }
}

private fun DrawScope.drawSaltSeals(state: GameUiState) {
  state.seals.filter { it.roomId == state.roomId }.forEach { seal ->
    val alpha = (seal.lifeRemaining / 4f).coerceIn(0.25f, 1f)
    val r = 42f
    drawCircle(color = NoirAmber.copy(alpha = 0.16f * alpha), radius = r, center = Offset(seal.x, seal.y))
    drawCircle(
      color = NoirParchment.copy(alpha = 0.88f * alpha),
      radius = r,
      center = Offset(seal.x, seal.y),
      style = Stroke(width = 3f),
    )
    val tri = Path().apply {
      moveTo(seal.x, seal.y - r * 0.78f)
      lineTo(seal.x + r * 0.68f, seal.y + r * 0.45f)
      lineTo(seal.x - r * 0.68f, seal.y + r * 0.45f)
      close()
    }
    drawPath(tri, color = NoirAmber.copy(alpha = 0.78f * alpha), style = Stroke(width = 2f))
  }
}

private fun DrawScope.drawInteractables(state: GameUiState, fq: FilterQuality) {
  val bob = sin(state.animTime * 4.5f) * 3.5f
  WorldData.interactables(state).forEach { item ->
    val isActive = state.activeInteractId == item.id
    if (isActive) {
      drawCircle(
        color = NoirAmber.copy(alpha = 0.28f),
        radius = 36f + sin(state.animTime * 7f) * 3f,
        center = Offset(item.x, item.y + 8f),
      )
    }
    val bmp = when (item.kind) {
      InteractableKind.ROSARY_ITEM -> PixelSprites.itemRosary
      InteractableKind.SALT_PICKUP -> PixelSprites.itemSalt
      InteractableKind.CONTRACT_NOTE -> PixelSprites.itemContract
      InteractableKind.RECORDER_ITEM -> PixelSprites.itemRecorder
      InteractableKind.MIRROR_SHARD -> PixelSprites.itemShard
      else -> null
    }
    if (bmp != null) {
      drawImage(
        image = bmp,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bmp.width, bmp.height),
        dstOffset = IntOffset((item.x - 19f).toInt(), (item.y - 19f + bob).toInt()),
        dstSize = IntSize(38, 38),
        filterQuality = fq,
      )
    }
  }
}

private fun DrawScope.drawCharacters(state: GameUiState, fq: FilterQuality) {
  if (state.roomId == RoomId.LOC_05) {
    val elena = PixelSprites.elenaSpirit
    drawImage(
      image = elena,
      srcOffset = IntOffset.Zero,
      srcSize = IntSize(elena.width, elena.height),
      dstOffset = IntOffset(454, 30 + (sin(state.animTime * 3.5f) * 3f).toInt()),
      dstSize = IntSize(52, 58),
      alpha = if (state.veilActive || state.hasMirrorShard) 0.95f else 0.55f,
      filterQuality = fq,
    )
  }

  if (state.roomId == RoomId.LOC_01) {
    drawOval(color = Color.Black.copy(alpha = 0.45f), topLeft = Offset(262f, 376f), size = Size(56f, 16f))
    val mateo = PixelSprites.mateoIdle
    drawImage(
      image = mateo,
      srcOffset = IntOffset.Zero,
      srcSize = IntSize(mateo.width, mateo.height),
      dstOffset = IntOffset(258, 308),
      dstSize = IntSize(64, 76),
      filterQuality = fq,
    )
  }

  if (state.shadowVisibleAlpha > 0.02f && state.shadowRoom == state.roomId) {
    val sBmp = if (state.shadowState == ShadowState.HUNTING) PixelSprites.shadowHunt else PixelSprites.shadowStalk
    val sBob = sin(state.animTime * if (state.shadowState == ShadowState.HUNTING) 14f else 5f) * 5f
    drawOval(
      color = if (state.shadowState == ShadowState.HUNTING) NoirBlood.copy(alpha = 0.38f) else NoirRift.copy(alpha = 0.3f),
      topLeft = Offset(state.shadowX - 38f, state.shadowY + 26f),
      size = Size(76f, 20f),
    )
    drawImage(
      image = sBmp,
      srcOffset = IntOffset.Zero,
      srcSize = IntSize(sBmp.width, sBmp.height),
      dstOffset = IntOffset((state.shadowX - 42f).toInt(), (state.shadowY - 56f + sBob).toInt()),
      dstSize = IntSize(84, 96),
      alpha = state.shadowVisibleAlpha,
      filterQuality = fq,
    )
  }

  val walkFrame = ((state.animTime * if (state.isSprinting) 12f else 8f).toInt()) % 2
  val idleFrame = ((state.animTime * 4f).toInt()) % 2
  val johnBmp = when {
    state.castTimer > 0f -> PixelSprites.johnCast
    state.isMoving -> if (walkFrame == 0) PixelSprites.johnWalk0 else PixelSprites.johnWalk1
    else -> if (idleFrame == 0) PixelSprites.johnIdle0 else PixelSprites.johnIdle1
  }
  drawOval(
    color = Color.Black.copy(alpha = 0.58f),
    topLeft = Offset(state.playerX - 24f, state.playerY + 12f),
    size = Size(48f, 14f),
  )
  val hurtAlpha = if (state.hurtTimer > 0f && ((state.animTime * 18f).toInt() % 2 == 0)) 0.4f else 1f
  withTransform({
    translate(left = state.playerX, top = state.playerY - 18f)
    if (!state.facingRight) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
  }) {
    drawImage(
      image = johnBmp,
      srcOffset = IntOffset.Zero,
      srcSize = IntSize(johnBmp.width, johnBmp.height),
      dstOffset = IntOffset(-34, -41),
      dstSize = IntSize(68, 82),
      alpha = hurtAlpha,
      filterQuality = fq,
    )
  }

  if (state.recorderPlayingTimer > 0f) {
    val r = ((state.animTime * 120f) % 140f) + 28f
    drawCircle(
      color = NoirAmber.copy(alpha = (1f - r / 170f).coerceIn(0f, 0.58f)),
      radius = r,
      center = Offset(state.playerX, state.playerY),
      style = Stroke(width = 2.5f),
    )
  }
}

private fun DrawScope.drawRainAndRipples(drops: List<Triple<Float, Float, Float>>, time: Float) {
  drops.forEach { (sx, sy, speed) ->
    val x = (sx - time * 150f * speed).mod(WorldData.WORLD_W)
    val y = (sy + time * 430f * speed).mod(WorldData.WORLD_H)
    drawLine(
      color = Color(0xFF7B95B8).copy(alpha = 0.28f),
      start = Offset(x, y),
      end = Offset(x - 10f, y + 26f),
      strokeWidth = 1.6f,
    )
  }
  // Puddle ripple rings
  val r1 = ((time * 28f) % 24f) + 4f
  drawOval(
    color = NoirParchment.copy(alpha = (1f - r1 / 28f) * 0.26f),
    topLeft = Offset(300f - r1, 412f - r1 * 0.35f),
    size = Size(r1 * 2f, r1 * 0.7f),
    style = Stroke(width = 1.2f),
  )
}

private fun DrawScope.drawDustMotes(motes: List<Triple<Float, Float, Float>>, time: Float, veil: Boolean) {
  motes.forEachIndexed { idx, (bx, by, r) ->
    val x = (bx + sin(time * 0.7f + idx) * 28f).mod(WorldData.WORLD_W)
    val y = (by - time * 14f).mod(WorldData.WORLD_H)
    drawCircle(
      color = if (veil) NoirRift.copy(alpha = 0.28f) else NoirParchment.copy(alpha = 0.14f),
      radius = r,
      center = Offset(x, y),
    )
  }
}

private fun DrawScope.drawWindowDraft(time: Float) {
  for (i in 0..8) {
    val y = ((time * 95f + i * 52f) % 240f) + 120f
    val x = 445f + sin(time * 2.5f + i) * 32f + (i % 3) * 18f
    drawLine(NoirRift.copy(alpha = 0.24f), Offset(x, y), Offset(x + 12f, y + 28f), 2f)
  }
}

private fun DrawScope.drawLightingLayer(state: GameUiState) {
  val ambientDark = if (state.roomId == RoomId.LOC_02) {
    (0.42f + (1f - state.lampFlicker) * 0.34f).coerceIn(0.28f, 0.68f)
  } else if (state.roomId == RoomId.LOC_01) {
    0.22f
  } else {
    0.38f
  }
  drawRect(color = NoirCarbon.copy(alpha = ambientDark), size = Size(WorldData.WORLD_W, WorldData.WORLD_H))

  if (state.lighterOn && state.lighterFuel > 0f) {
    val flicker = 0.92f + sin(state.animTime * 19f) * 0.08f
    val radius = 158f * flicker
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(NoirAmber.copy(alpha = 0.30f), NoirRust.copy(alpha = 0.08f), Color.Transparent),
        center = Offset(state.playerX, state.playerY - 6f),
        radius = radius,
      ),
      radius = radius,
      center = Offset(state.playerX, state.playerY - 6f),
    )
  }

  if (state.flashlightOn) {
    val coneLen = 290f
    val halfSpread = Math.toRadians(21.0).toFloat()
    val a1 = state.aimAngleRad - halfSpread
    val a2 = state.aimAngleRad + halfSpread
    val origin = Offset(state.playerX, state.playerY - 12f)
    val conePath = Path().apply {
      moveTo(origin.x, origin.y)
      lineTo(origin.x + cos(a1) * coneLen, origin.y + sin(a1) * coneLen)
      lineTo(origin.x + cos(a2) * coneLen, origin.y + sin(a2) * coneLen)
      close()
    }
    drawPath(
      path = conePath,
      brush = Brush.radialGradient(
        colors = listOf(NoirParchment.copy(alpha = 0.36f), NoirAmber.copy(alpha = 0.14f), Color.Transparent),
        center = origin,
        radius = coneLen,
      ),
    )
  }
}

private fun DrawScope.drawVeilOverlay(state: GameUiState) {
  drawRect(
    color = NoirRift.copy(alpha = 0.14f + state.veilTransitionFlash * 0.30f),
    size = Size(WorldData.WORLD_W, WorldData.WORLD_H),
  )
  val offset = ((state.animTime * 90f) % 16f).toInt()
  for (y in offset until WorldData.WORLD_H.toInt() step 16) {
    drawLine(NoirRift.copy(alpha = 0.09f), Offset(0f, y.toFloat()), Offset(WorldData.WORLD_W, y.toFloat()), 1.5f)
  }
}

private fun DrawScope.drawThreatVignette(state: GameUiState) {
  val pulse = if (state.heartbeatIntensity > 0.2f) {
    ((sin(state.animTime * (5f + state.heartbeatIntensity * 7f)) + 1f) * 0.5f) * state.heartbeatIntensity
  } else {
    0f
  }
  val redAlpha = (pulse * 0.26f + state.jumpscareFlash * 0.45f).coerceIn(0f, 0.72f)
  if (redAlpha > 0.02f) {
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(Color.Transparent, NoirBloodBright.copy(alpha = redAlpha)),
        center = Offset(WorldData.WORLD_W / 2f, WorldData.WORLD_H / 2f),
        radius = 560f,
      ),
      size = Size(WorldData.WORLD_W, WorldData.WORLD_H),
    )
  }
}
