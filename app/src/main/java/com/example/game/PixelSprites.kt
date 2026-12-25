package com.example.game

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Hand-crafted chibi pixel-art sprites inspired by the bold-outline, large-head
 * adventure sprite style (aventura reference), adapted strictly to the
 * Constantine (2005) noir occult palette (#0B0D10, #1C222B, #3B4654, #6E3B2E, #E09F3E).
 */
object PixelSprites {
  private val johnPalette = mapOf(
    '.' to AndroidColor.TRANSPARENT,
    'K' to 0xFF0B0D10.toInt(), // Thick pixel outline
    'H' to 0xFF191D24.toInt(), // Wet dark hair base
    'h' to 0xFF333B48.toInt(), // Rain hair highlight
    'S' to 0xFFC59D82.toInt(), // Skin midtone (no pure white)
    's' to 0xFF9A7158.toInt(), // Skin shadow / stubble
    'W' to 0xFFB8B4A9.toInt(), // Rumpled muted white shirt
    'E' to 0xFF111419.toInt(), // Weary eye / tie
    'T' to 0xFF6B5A45.toInt(), // Trenchcoat khaki mid
    't' to 0xFF473B2D.toInt(), // Trenchcoat shadow
    'U' to 0xFF8A7559.toInt(), // Trenchcoat amber highlight
    'C' to 0xFF21262F.toInt(), // Charcoal suit & pants
    'c' to 0xFF13161C.toInt(), // Dark boots
    'F' to 0xFFE09F3E.toInt(), // Brass lighter flame outer
    'f' to 0xFFF2CF7E.toInt(), // Flame core (warm parchment yellow)
    'B' to 0xFFB58632.toInt(), // Brass lighter body
  )

  private val mateoPalette = mapOf(
    '.' to AndroidColor.TRANSPARENT,
    'K' to 0xFF0B0D10.toInt(),
    'H' to 0xFF2A211C.toInt(),
    'h' to 0xFF4A3A31.toInt(),
    'S' to 0xFFBE967B.toInt(),
    's' to 0xFF946C52.toInt(),
    'E' to 0xFF111419.toInt(),
    'O' to 0xFF28323F.toInt(), // Slate overcoat
    'o' to 0xFF1A222B.toInt(),
    'R' to 0xFF4B6285.toInt(), // Blue rain rimlight
    'W' to 0xFFC5BCA9.toInt(), // Damp envelope note
    'w' to 0xFF8E8574.toInt(),
    'D' to 0xFF4C2E26.toInt(), // Dark scarf
    'c' to 0xFF14181F.toInt(),
  )

  private val elenaPalette = mapOf(
    '.' to AndroidColor.TRANSPARENT,
    'K' to 0xFF0B0D10.toInt(),
    'H' to 0xFF1E1D24.toInt(),
    'h' to 0xFF44528A.toInt(), // Indigo mirror rim
    'S' to 0xFFB5B2BC.toInt(), // Pale ghostly face
    's' to 0xFF7D8094.toInt(),
    'E' to 0xFF12141A.toInt(),
    'R' to 0xFF6E3B2E.toInt(), // Burgundy scarf
    'r' to 0xFF47241C.toInt(),
    'C' to 0xFF2A313D.toInt(), // Coat
    'G' to 0xFF5C7AEA.toInt(), // Rift glow wisp
  )

  private val shadowPalette = mapOf(
    '.' to AndroidColor.TRANSPARENT,
    'K' to 0xFF07080A.toInt(),
    'P' to 0xFF232730.toInt(), // Plaster shadow body
    'p' to 0xFF14171D.toInt(),
    'M' to 0xFF9C968A.toInt(), // Cracked gypsum mask
    'm' to 0xFF5C5852.toInt(),
    'G' to 0xFF5C7AEA.toInt(), // Stalking indigo eye
    'R' to 0xFFC23B3C.toInt(), // Hunting crimson eye
    'A' to 0xFF3E4554.toInt(), // Ash wisps
  )

  private val itemPalette = mapOf(
    '.' to AndroidColor.TRANSPARENT,
    'K' to 0xFF0B0D10.toInt(),
    'G' to 0xFFE09F3E.toInt(), // Gold / Amber
    'g' to 0xFF8E601F.toInt(),
    'W' to 0xFFCFC7B8.toInt(), // Chalk / Paper / Salt
    'w' to 0xFF8A8378.toInt(),
    'R' to 0xFF9E2A2B.toInt(), // Wax / Blood seal
    'B' to 0xFF5C7AEA.toInt(), // Mirror rift glint
    'b' to 0xFF2E3F7F.toInt(),
    'S' to 0xFF3B4654.toInt(), // Steel body
    's' to 0xFF1C222B.toInt(),
    'D' to 0xFF6E3B2E.toInt(), // Wood beads
  )

  private fun compile(rows: List<String>, palette: Map<Char, Int>): ImageBitmap {
    val h = rows.size
    val w = rows.maxOf { it.length }
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    for (y in 0 until h) {
      val row = rows[y]
      for (x in 0 until w) {
        val ch = if (x < row.length) row[x] else '.'
        bmp.setPixel(x, y, palette[ch] ?: AndroidColor.TRANSPARENT)
      }
    }
    return bmp.asImageBitmap()
  }

  val johnIdle0: ImageBitmap by lazy {
    compile(
      listOf(
        ".....KKKKKKKKK......",
        "...KKHHHHHHHHHKK....",
        "..KHHhHHHHhHHHHHK...",
        ".KHHhHHHHHHHHHHhHK..",
        ".KHHHHHHHHHHHHHHHK..",
        ".KHHKSSHHHHHSSKHHK..",
        "..KKSSEESSSSEESKK...",
        "..KKSSKKSSSSKKSSK...",
        "..KKSSSSSSSSSSSSK...",
        "...KssSSssssSSssK...",
        "...KKKssssssssKKK...",
        "..KTTKWWKEEKWWKTTK..",
        ".KUTTKWWKEEKWWKTTUK.",
        ".KUTTKKCKEEKCKKTTUK.",
        ".KtTTKCKCEEKCKKTTBK.",
        ".KtTTKCKCCCCCKKTFfK.",
        "..KttKCKCCCCCKKFFK..",
        "..KttKKCCCCCCKKttK..",
        "...KKKCCKKKKCCKKK...",
        "...KCCK.KKKK.KCCK...",
        "...KCCK......KCCK...",
        "...KccK......KccK...",
        "..KcccK......KcccK..",
        "...KKKK......KKKK...",
      ),
      johnPalette,
    )
  }

  val johnIdle1: ImageBitmap by lazy {
    compile(
      listOf(
        "....................",
        ".....KKKKKKKKK......",
        "...KKHHHHHHHHHKK....",
        "..KHHhHHHHhHHHHHK...",
        ".KHHhHHHHHHHHHHhHK..",
        ".KHHHHHHHHHHHHHHHK..",
        ".KHHKSSHHHHHSSKHHK..",
        "..KKSSEESSSSEESKK...",
        "..KKSSKKSSSSKKSSK...",
        "..KKSSSSSSSSSSSSK...",
        "...KssSSssssSSssK...",
        "...KKKssssssssKKK...",
        "..KTTKWWKEEKWWKTTK..",
        ".KUTTKWWKEEKWWKTTUK.",
        ".KUTTKKCKEEKCKKTFfK.",
        ".KtTTKCKCEEKCKKTBfK.",
        ".KtTTKCKCCCCCKKTTK..",
        "..KttKCKCCCCCKKttK..",
        "..KttKKCCCCCCKKttK..",
        "...KKKCCKKKKCCKKK...",
        "...KCCK.KKKK.KCCK...",
        "...KccK......KccK...",
        "..KcccK......KcccK..",
        "...KKKK......KKKK...",
      ),
      johnPalette,
    )
  }

  val johnWalk0: ImageBitmap by lazy {
    compile(
      listOf(
        ".....KKKKKKKKK......",
        "...KKHHHHHHHHHKK....",
        "..KHHhHHHHhHHHHHK...",
        ".KHHhHHHHHHHHHHhHK..",
        ".KHHHHHHHHHHHHHHHK..",
        ".KHHKSSHHHHHSSKHHK..",
        "..KKSSEESSSSEESKK...",
        "..KKSSKKSSSSKKSSK...",
        "..KKSSSSSSSSSSSSK...",
        "...KssSSssssSSssK...",
        "...KKKssssssssKKK...",
        "..KTTKWWKEEKWWKTTK..",
        ".KUTTKWWKEEKWWKTTUK.",
        "KUTTTKKCKEEKCKKTTUK.",
        "KtTTTKKKKCCKKKKTFfK.",
        ".KtTTKCKCCCCCKKBFK..",
        "..KttKCKCCCCCKKttK..",
        "...KKKCCCCCCCCKKK...",
        "..KCCKK.KKKK.KKCCK..",
        ".KCCK..........KCCK.",
        ".KccK..........KccK.",
        ".KcccK........KcccK.",
        "..KKKK.........KKKK.",
        "....................",
      ),
      johnPalette,
    )
  }

  val johnWalk1: ImageBitmap by lazy {
    compile(
      listOf(
        ".....KKKKKKKKK......",
        "...KKHHHHHHHHHKK....",
        "..KHHhHHHHhHHHHHK...",
        ".KHHhHHHHHHHHHHhHK..",
        ".KHHHHHHHHHHHHHHHK..",
        ".KHHKSSHHHHHSSKHHK..",
        "..KKSSEESSSSEESKK...",
        "..KKSSKKSSSSKKSSK...",
        "..KKSSSSSSSSSSSSK...",
        "...KssSSssssSSssK...",
        "...KKKssssssssKKK...",
        "..KTTKWWKEEKWWKTTK..",
        ".KUTTKWWKEEKWWKTTUK.",
        ".KUTTKKCKEEKCKKTTUK.",
        ".KtTTKCKCEEKCKKTFfK.",
        ".KtTTKCKCCCCCKKBFK..",
        "..KttKCKCCCCCKKttK..",
        "..KttKKCCCCCCKKttK..",
        "....KKCCKKKKCCKK....",
        "....KCCK....KCCK....",
        "....KCCK....KCCK....",
        "....KccK....KccK....",
        "...KcccK....KcccK...",
        "....KKKK....KKKK....",
      ),
      johnPalette,
    )
  }

  val johnCast: ImageBitmap by lazy {
    compile(
      listOf(
        ".................f..",
        ".....KKKKKKKKK..FfF.",
        "...KKHHHHHHHHHKKfFf.",
        "..KHHhHHHHhHHHHHKFK.",
        ".KHHhHHHHHHHHHHhHK..",
        ".KHHHHHHHHHHHHHHHK..",
        ".KHHKSSHHHHHSSKHHK..",
        "..KKSSEESSSSEESKK...",
        "..KKSSKKSSSSKKSSK...",
        "..KKSSSSSSSSSSSSK...",
        "...KssSSssssSSssK...",
        "...KKKssssssssKKKKK.",
        "..KTTKWWKEEKWWKTUUK.",
        ".KUTTKWWKEEKWWKTTK..",
        ".KUTTKKCKEEKCKKTTK..",
        ".KtTTKCKCEEKCKKttK..",
        ".KtTTKCKCCCCCKKttK..",
        "..KttKCKCCCCCKKKK...",
        "..KttKKCCCCCCKKttK..",
        "...KKKCCKKKKCCKKK...",
        "...KCCK.KKKK.KCCK...",
        "...KccK......KccK...",
        "..KcccK......KcccK..",
        "...KKKK......KKKK...",
      ),
      johnPalette,
    )
  }

  val mateoIdle: ImageBitmap by lazy {
    compile(
      listOf(
        ".....KKKKKKKKK......",
        "...KKHHHHHHHHHKK....",
        "..KHHhHHHHHHHHhHK...",
        ".KHHHHHHHHHHHHHHHK..",
        ".KHHhKSSHHHHSSKHHK..",
        "..KKSSEESSSSEESKK...",
        "..KKSSKKSSSSKKSSK...",
        "..KKSSSSSSSSSSSSK...",
        "...KssSSssssSSssK...",
        "...KKKDDDDDDDDKKK...",
        "..KRROKDDDDDDKOOK...",
        ".KROOOKOOOOOOKOOK...",
        ".KROOOKWWWWWWKOOK...",
        ".KoOOOKWwWWwWKOOK...",
        ".KoOOOKWWwwWWKooK...",
        ".KoOOOKWWWWWWKooK...",
        "..KooOKOOOOOOKooK...",
        "..KooOKOOOOOOKooK...",
        "...KKKooKKKKooKKK...",
        "...KooK.KKKK.KooK...",
        "...KccK......KccK...",
        "..KcccK......KcccK..",
        "...KKKK......KKKK...",
        "....................",
      ),
      mateoPalette,
    )
  }

  val elenaSpirit: ImageBitmap by lazy {
    compile(
      listOf(
        "....GGKKKKKKKKGG....",
        "...KHHhHHHHHHhHHK...",
        "..KHHhHHHHHHHHhHHK..",
        ".KHHhKSSSSSSSSKHHHK.",
        ".KHHKSSEESSSEESKHHK.",
        ".KHHKSSKKSSSSKKSHHK.",
        ".KHHKSSSSSSSSSSKHHK.",
        ".KHHKKssSSSSssKKHHK.",
        "..KhhKRRRRRRRRKhhK..",
        "..KhhKRRrRRrRRKhhK..",
        "...KKKCCCCCCCCKKK...",
        "...KCCKCCRRCCKCCK...",
        "...KCCKCCRRCCKCCK...",
        "...KCCKCCCCCCKCCK...",
        "....GGKKKKKKKKGG....",
        "...GG.KCC..CCK.GG...",
        "..G...KCC..CCK...G..",
        ".......GG..GG.......",
      ),
      elenaPalette,
    )
  }

  val shadowStalk: ImageBitmap by lazy {
    compile(
      listOf(
        "......KKKKKKKK......",
        "....KKPPPPPPPPKK....",
        "...KPPMMMMMMMMPPK...",
        "..KPMMmMMMMMMmMMPK..",
        "..KPMMKGGMMGGKMMPK..",
        "..KPMMmMMMMMMmMMPK..",
        "..KPMMMmKMMKmMMMPK..",
        "...KPPMMMMMMMMPPK...",
        "..KAAKPPPPPPPPKAAK..",
        ".KAPPPKppPPppKPPPAK.",
        ".KAPPpKppPPppKpPPAK.",
        "KAPppPKpPPPPpKPppPAK",
        "KA.KppKPPPPPPKppK.AK",
        "...KppKppPPppKppK...",
        "..KAAKpPppPPpPKAAK..",
        "..KppK.KpPPpK.KppK..",
        ".KppK..KppPppK..KppK",
        ".KAK...KAK.KAK...KAK",
        "A.A...A.A...A.A...A.",
        "....................",
      ),
      shadowPalette,
    )
  }

  val shadowHunt: ImageBitmap by lazy {
    compile(
      listOf(
        "....KKK..KK..KKK....",
        "...KPPMMMMMMMMPPK...",
        "..KPMMKRRMMRRKMMPK..",
        "..KPMMRmMMMMmRMMPK..",
        "..KPMMmKKKKKKmMMPK..",
        "..KPMMmK.KK.KmMMPK..",
        "..KPPmMMMMMMMMmPPK..",
        ".KAAKPPPPPPPPPPKAAK.",
        "KAPPPPKppPPppKPPPPAK",
        "KAPPppKppPPppKppPPAK",
        "KA.KppKPPPPPPKppK.AK",
        "A..KppKppPPppKppK..A",
        "..KAAKppPPPPppKAAK..",
        "..KppK.KppppK.KppK..",
        ".KppK..Kp..pK..KppK.",
        ".KAK..KAK..KAK..KAK.",
        "A..A.A..A..A..A.A..A",
        "....................",
      ),
      shadowPalette,
    )
  }

  val itemRosary: ImageBitmap by lazy {
    compile(
      listOf(
        "...KKKK...",
        "..KD..DK..",
        ".KD.KK.DK.",
        ".KD....DK.",
        "..KDDDDK..",
        "...KGGK...",
        "...KGGK...",
        "..KGGGGK..",
        "...KGGK...",
        "...KGGK...",
        "....KK....",
      ),
      itemPalette,
    )
  }

  val itemSalt: ImageBitmap by lazy {
    compile(
      listOf(
        "..KKKKKK..",
        ".KWWWWWWK.",
        ".KWBBBBWK.",
        ".KWWWWWWK.",
        ".KWwWWwWK.",
        ".KWWWWWWK.",
        ".KWBBBBWK.",
        ".KWWWWWWK.",
        ".KwwwwwwK.",
        "..KKKKKK..",
      ),
      itemPalette,
    )
  }

  val itemContract: ImageBitmap by lazy {
    compile(
      listOf(
        ".KKKKKKKK.",
        ".KWWWWWWK.",
        ".KWwWWwWK.",
        ".KWWWWWWK.",
        ".KWWwwWWK.",
        ".KWWRRWWK.",
        ".KWWRRWWK.",
        ".KWWWWWWK.",
        ".KwwwwwwK.",
        ".KKKKKKKK.",
      ),
      itemPalette,
    )
  }

  val itemRecorder: ImageBitmap by lazy {
    compile(
      listOf(
        "KKKKKKKKKK",
        "KSSSSSSSSK",
        "KSKGGKGGKS",
        "KSKssKssKS",
        "KSSSSSSSSK",
        "KSSRRRRSSK",
        "KssssssssK",
        "KKKKKKKKKK",
      ),
      itemPalette,
    )
  }

  val itemShard: ImageBitmap by lazy {
    compile(
      listOf(
        "....KK....",
        "...KBBK...",
        "..KBBWWK..",
        ".KBBBBWWK.",
        ".KbbbBBWK.",
        "..KbbbBK..",
        "...KbbK...",
        "....KK....",
      ),
      itemPalette,
    )
  }
}
