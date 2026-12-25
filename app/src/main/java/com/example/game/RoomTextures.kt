package com.example.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.random.Random

/**
 * Generates high-detail weathered noir room base textures once and caches them
 * as 960x540 bitmaps so every frame stays razor-sharp and ultra-fast up to 240 FPS
 * and scales cleanly from 144p to 4K.
 */
object RoomTextures {
  private val cache = mutableMapOf<RoomId, ImageBitmap>()

  fun getRoomBackdrop(room: RoomId): ImageBitmap = cache.getOrPut(room) {
    val bmp = Bitmap.createBitmap(WorldData.WORLD_W.toInt(), WorldData.WORLD_H.toInt(), Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val rng = Random(room.ordinal * 1337 + 42)
    when (room) {
      RoomId.LOC_01 -> drawAlleyTexture(c, rng)
      RoomId.LOC_02 -> drawHallwayTexture(c, rng)
      RoomId.LOC_03 -> drawBathroomTexture(c, rng)
      RoomId.LOC_04 -> drawKitchenTexture(c, rng)
      RoomId.LOC_05 -> drawStudyTexture(c, rng)
    }
    bmp.asImageBitmap()
  }

  private fun drawAlleyTexture(c: Canvas, rng: Random) {
    val bounds = WorldData.playableBounds(RoomId.LOC_01)
    val p = Paint().apply { isAntiAlias = false }

    // Damp aged brick upper wall
    p.color = 0xFF1A1619.toInt()
    c.drawRect(0f, 0f, WorldData.WORLD_W, WorldData.WORLD_H, p)
    val brickH = 14
    val brickW = 34
    for (row in 0..9) {
      val y = row * brickH
      val stagger = if (row % 2 == 0) 0 else brickW / 2
      for (x in -stagger..WorldData.WORLD_W.toInt() step brickW) {
        val tone = 24 + rng.nextInt(16)
        val red = (tone + 12 + rng.nextInt(12)).coerceAtMost(70)
        p.color = (0xFF shl 24) or (red shl 16) or ((tone + 4) shl 8) or (tone + 7)
        c.drawRect(x + 1f, y + 1f, (x + brickW - 1).toFloat(), (y + brickH - 1).toFloat(), p)
      }
    }

    // Drainpipes with rust streaks along walls
    p.color = 0xFF131820.toInt()
    c.drawRect(98f, 0f, 114f, bounds.y + 8f, p)
    c.drawRect(842f, 0f, 858f, bounds.y + 8f, p)
    p.color = 0xFF47241C.toInt()
    c.drawRect(102f, 0f, 106f, bounds.y + 8f, p)

    // Wet cobblestone pavement
    p.color = 0xFF101318.toInt()
    c.drawRect(bounds.x, bounds.y, bounds.x + bounds.w, bounds.y + bounds.h, p)
    val cobbleW = 32
    val cobbleH = 22
    for (row in 0..(bounds.h / cobbleH).toInt()) {
      val y = bounds.y + row * cobbleH
      val offset = if (row % 2 == 0) 0f else cobbleW / 2f
      var x = bounds.x - offset
      while (x < bounds.x + bounds.w) {
        val shade = 20 + rng.nextInt(16)
        val blue = shade + 6 + rng.nextInt(8)
        p.color = (0xFF shl 24) or (shade shl 16) or ((shade + 3) shl 8) or blue
        val left = x.coerceAtLeast(bounds.x) + 1.5f
        val right = (x + cobbleW).coerceAtMost(bounds.x + bounds.w) - 1.5f
        if (right > left) {
          c.drawRoundRect(RectF(left, y + 1.5f, right, y + cobbleH - 1.5f), 4f, 4f, p)
          // Subtle wet sheen highlight
          if (rng.nextFloat() > 0.65f) {
            p.color = 0x334E6687
            c.drawRect(left + 3f, y + 3f, right - 6f, y + 5f, p)
          }
        }
        x += cobbleW
      }
    }

    // Cracked threshold steps before door 4B
    p.color = 0xFF282D36.toInt()
    c.drawRect(408f, bounds.y - 6f, 552f, bounds.y + 20f, p)
    p.color = 0xFF0E1014.toInt()
    c.drawRect(408f, bounds.y + 6f, 552f, bounds.y + 9f, p)
    addGrimeNoise(c, rng, 280)
  }

  private fun drawHallwayTexture(c: Canvas, rng: Random) {
    val bounds = WorldData.playableBounds(RoomId.LOC_02)
    val p = Paint().apply { isAntiAlias = false }

    // Peeling plaster wallpaper upper walls
    p.color = 0xFF1F222A.toInt()
    c.drawRect(0f, 0f, WorldData.WORLD_W, WorldData.WORLD_H, p)
    for (x in 0..WorldData.WORLD_W.toInt() step 24) {
      p.color = if ((x / 24) % 2 == 0) 0xFF232730.toInt() else 0xFF1B1F27.toInt()
      c.drawRect(x.toFloat(), 0f, (x + 24).toFloat(), bounds.y, p)
      // Vertical damp water stains
      if (rng.nextFloat() > 0.62f) {
        p.color = 0x44101318
        c.drawRect(x + 4f, 0f, x + 12f, rng.nextInt(bounds.y.toInt()).toFloat(), p)
      }
    }
    // Baseboard molding trim
    p.color = 0xFF2C221C.toInt()
    c.drawRect(0f, bounds.y - 16f, WorldData.WORLD_W, bounds.y, p)
    p.color = 0xFF0D0F12.toInt()
    c.drawRect(0f, bounds.y - 16f, WorldData.WORLD_W, bounds.y - 13f, p)

    // Aged dark oak wooden floorboards
    val plankH = 22
    for (row in 0..(bounds.h / plankH).toInt()) {
      val y = bounds.y + row * plankH
      val plankW = 110 + rng.nextInt(55)
      val offset = (row * 47) % plankW
      var x = bounds.x - offset
      while (x < bounds.x + bounds.w) {
        val r = 28 + rng.nextInt(14)
        val g = 23 + rng.nextInt(10)
        val b = 21 + rng.nextInt(8)
        p.color = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        val left = x.coerceAtLeast(bounds.x) + 1f
        val right = (x + plankW).coerceAtMost(bounds.x + bounds.w) - 1f
        if (right > left) {
          c.drawRect(left, y + 1f, right, y + plankH - 1f, p)
          // Subtle wood grain line
          p.color = 0x220A0C0F
          c.drawRect(left + 4f, y + plankH * 0.45f, right - 6f, y + plankH * 0.55f, p)
          // Brass nail heads
          p.color = 0x555E4B32
          c.drawCircle(left + 5f, y + 5f, 1.5f, p)
          c.drawCircle(left + 5f, y + plankH - 5f, 1.5f, p)
        }
        x += plankW
      }
    }

    // Ornate worn crimson runner carpet with gold geometric border
    p.color = 0xFF3E1C1A.toInt()
    c.drawRect(426f, bounds.y + 4f, 534f, bounds.y + bounds.h - 4f, p)
    p.color = 0xFF562522.toInt()
    c.drawRect(436f, bounds.y + 10f, 524f, bounds.y + bounds.h - 10f, p)
    p.color = 0xAA9C6B25.toInt()
    p.style = Paint.Style.STROKE
    p.strokeWidth = 2f
    c.drawRect(442f, bounds.y + 14f, 518f, bounds.y + bounds.h - 14f, p)
    // Inner diamond motifs
    var cy = bounds.y + 44f
    while (cy < bounds.y + bounds.h - 32f) {
      val path = Path().apply {
        moveTo(480f, cy - 18f)
        lineTo(500f, cy)
        lineTo(480f, cy + 18f)
        lineTo(460f, cy)
        close()
      }
      c.drawPath(path, p)
      cy += 64f
    }
    p.style = Paint.Style.FILL
    addGrimeNoise(c, rng, 260)
  }

  private fun drawBathroomTexture(c: Canvas, rng: Random) {
    val bounds = WorldData.playableBounds(RoomId.LOC_03)
    val p = Paint().apply { isAntiAlias = false }
    p.color = 0xFF141B20.toInt()
    c.drawRect(0f, 0f, WorldData.WORLD_W, WorldData.WORLD_H, p)

    // Subway wall tiles
    for (row in 0..9) {
      val y = row * 14f
      val shift = if (row % 2 == 0) 0 else 18
      for (x in -shift..WorldData.WORLD_W.toInt() step 36) {
        val g = 34 + rng.nextInt(14)
        p.color = (0xFF shl 24) or ((g - 10) shl 16) or (g shl 8) or (g + 8)
        c.drawRect(x + 1f, y + 1f, x + 35f, y + 13f, p)
      }
    }

    // Cracked slate ceramic floor tiles
    val s = 32
    for (tx in bounds.x.toInt() until (bounds.x + bounds.w).toInt() step s) {
      for (ty in bounds.y.toInt() until (bounds.y + bounds.h).toInt() step s) {
        val checker = ((tx / s) + (ty / s)) % 2 == 0
        val v = if (checker) 26 + rng.nextInt(8) else 19 + rng.nextInt(7)
        p.color = (0xFF shl 24) or ((v - 4) shl 16) or (v shl 8) or (v + 7)
        c.drawRect(tx + 1f, ty + 1f, (tx + s - 1).toFloat(), (ty + s - 1).toFloat(), p)
        // Occasional hairline crack
        if (rng.nextFloat() > 0.85f) {
          p.color = 0x880B0D10.toInt()
          c.drawLine(tx + 4f, ty + 4f, tx + s - 6f, ty + s - 10f, p)
        }
      }
    }

    // Rust drain grate in center-left floor
    p.color = 0xFF28201E.toInt()
    c.drawCircle(380f, 320f, 16f, p)
    p.color = 0xFF0A0C0F.toInt()
    for (dy in -8..8 step 4) {
      c.drawRect(370f, 320f + dy, 390f, 322f + dy, p)
    }
    addGrimeNoise(c, rng, 200)
  }

  private fun drawKitchenTexture(c: Canvas, rng: Random) {
    val bounds = WorldData.playableBounds(RoomId.LOC_04)
    val p = Paint().apply { isAntiAlias = false }
    p.color = 0xFF211A16.toInt()
    c.drawRect(0f, 0f, WorldData.WORLD_W, WorldData.WORLD_H, p)

    // Warm peeling ochre/brown plaster wall
    for (x in 0..WorldData.WORLD_W.toInt() step 48) {
      p.color = if ((x / 48) % 2 == 0) 0xFF2A211C.toInt() else 0xFF241C18.toInt()
      c.drawRect(x.toFloat(), 0f, x + 48f, bounds.y, p)
    }
    p.color = 0xFF3E2B20.toInt()
    c.drawRect(0f, bounds.y - 18f, WorldData.WORLD_W, bounds.y, p)

    // Weathered checkered linoleum floor
    val s = 36
    for (tx in bounds.x.toInt() until (bounds.x + bounds.w).toInt() step s) {
      for (ty in bounds.y.toInt() until (bounds.y + bounds.h).toInt() step s) {
        val checker = ((tx / s) + (ty / s)) % 2 == 0
        val noise = rng.nextInt(9)
        p.color = if (checker) {
          (0xFF shl 24) or ((48 + noise) shl 16) or ((41 + noise) shl 8) or (34 + noise)
        } else {
          (0xFF shl 24) or ((22 + noise) shl 16) or ((19 + noise) shl 8) or (17 + noise)
        }
        c.drawRect(tx + 1f, ty + 1f, (tx + s - 1).toFloat(), (ty + s - 1).toFloat(), p)
      }
    }
    // Ash smudge / coffee stain beneath table
    p.color = 0x330B0908
    c.drawOval(RectF(330f, 236f, 620f, 368f), p)
    addGrimeNoise(c, rng, 220)
  }

  private fun drawStudyTexture(c: Canvas, rng: Random) {
    val bounds = WorldData.playableBounds(RoomId.LOC_05)
    val p = Paint().apply { isAntiAlias = false }
    p.color = 0xFF171219.toInt()
    c.drawRect(0f, 0f, WorldData.WORLD_W, WorldData.WORLD_H, p)

    // Wall paneling with subtle indigo cracks
    for (x in 0..WorldData.WORLD_W.toInt() step 60) {
      p.color = 0xFF1E1721.toInt()
      c.drawRect(x + 2f, 8f, x + 56f, bounds.y - 12f, p)
      p.color = 0xFF0E0B10.toInt()
      c.drawRect(x.toFloat(), 0f, x + 2f, bounds.y, p)
    }

    // Dark occult parlor herringbone planks
    val h = 24
    for (row in 0..(bounds.h / h).toInt()) {
      val y = bounds.y + row * h
      for (col in 0..14) {
        val x = bounds.x + col * 58f
        val r = 24 + rng.nextInt(12)
        val g = 18 + rng.nextInt(8)
        val b = 26 + rng.nextInt(12)
        p.color = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        c.drawRect(x + 1f, y + 1f, (x + 56f).coerceAtMost(bounds.x + bounds.w), y + h - 1f, p)
      }
    }

    // Scattered ritual parchment scraps
    p.color = 0xFF9C917D.toInt()
    repeat(10) {
      val px = bounds.x + 60f + rng.nextFloat() * (bounds.w - 120f)
      val py = bounds.y + 40f + rng.nextFloat() * (bounds.h - 80f)
      c.drawRect(px, py, px + 14f, py + 9f, p)
    }
    // Outer protective chalk smudge ring around ritual anchor
    p.style = Paint.Style.STROKE
    p.strokeWidth = 2f
    p.color = 0x44CFC7B8
    c.drawCircle(480f, 292f, 118f, p)
    p.style = Paint.Style.FILL
    addGrimeNoise(c, rng, 300)
  }

  private fun addGrimeNoise(c: Canvas, rng: Random, count: Int) {
    val p = Paint()
    repeat(count) {
      val x = rng.nextFloat() * WorldData.WORLD_W
      val y = rng.nextFloat() * WorldData.WORLD_H
      val dark = rng.nextBoolean()
      p.color = if (dark) 0x26000000 else 0x16CFC7B8
      val s = 1f + rng.nextFloat() * 2.5f
      c.drawRect(x, y, x + s, y + s, p)
    }
  }
}
