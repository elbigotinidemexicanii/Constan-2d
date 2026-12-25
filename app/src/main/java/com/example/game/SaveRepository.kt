package com.example.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists both game checkpoint ("constan2d_save_v1") and user preferences
 * (language, resolution 144p-4K, FPS cap, controls mode, audio volumes).
 */
class SaveRepository(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun hasCheckpoint(): Boolean = prefs.contains(KEY_SAVE_JSON)

  fun saveSettings(s: GameSettings) {
    val json = JSONObject().apply {
      put("language", s.language.name)
      put("resolution", s.resolution.name)
      put("fpsTarget", s.fpsTarget.name)
      put("controlsMode", s.controlsMode.name)
      put("showFpsCounter", s.showFpsCounter)
      put("crispPixelFilter", s.crispPixelFilter)
      put("musicVolume", s.musicVolume.toDouble())
      put("sfxVolume", s.sfxVolume.toDouble())
      put("muted", s.muted)
    }
    prefs.edit().putString(KEY_SETTINGS_JSON, json.toString()).apply()
  }

  fun loadSettings(): GameSettings {
    val raw = prefs.getString(KEY_SETTINGS_JSON, null) ?: return GameSettings()
    return runCatching {
      val json = JSONObject(raw)
      GameSettings(
        language = GameLanguage.valueOf(json.optString("language", GameLanguage.ES.name)),
        resolution = RenderResolution.valueOf(json.optString("resolution", RenderResolution.P1080.name)),
        fpsTarget = FpsTarget.valueOf(json.optString("fpsTarget", FpsTarget.FPS_MAX.name)),
        controlsMode = ControlsVisibilityMode.valueOf(json.optString("controlsMode", ControlsVisibilityMode.AUTO.name)),
        showFpsCounter = json.optBoolean("showFpsCounter", true),
        crispPixelFilter = json.optBoolean("crispPixelFilter", true),
        musicVolume = json.optDouble("musicVolume", 0.75).toFloat().coerceIn(0f, 1f),
        sfxVolume = json.optDouble("sfxVolume", 0.85).toFloat().coerceIn(0f, 1f),
        muted = json.optBoolean("muted", false),
      )
    }.getOrDefault(GameSettings())
  }

  fun saveCheckpoint(snapshot: SaveSnapshot) {
    val cluesArr = JSONArray()
    snapshot.cluesCollected.forEach { cluesArr.put(it) }
    val json = JSONObject().apply {
      put("checkpoint", snapshot.checkpoint.name)
      put("roomId", snapshot.roomId.name)
      put("playerX", snapshot.playerX.toDouble())
      put("playerY", snapshot.playerY.toDouble())
      put("hp", snapshot.hp.toDouble())
      put("sanity", snapshot.sanity.toDouble())
      put("stamina", snapshot.stamina.toDouble())
      put("lighterFuel", snapshot.lighterFuel.toDouble())
      put("saltCharges", snapshot.saltCharges)
      put("hasRosary", snapshot.hasRosary)
      put("hasRecorder", snapshot.hasRecorder)
      put("hasMirrorShard", snapshot.hasMirrorShard)
      put("hasContractNote", snapshot.hasContractNote)
      put("windowClosed", snapshot.windowClosed)
      put("mirrorCovered", snapshot.mirrorCovered)
      put("studyUnlocked", snapshot.studyUnlocked)
      put("clues", cluesArr)
      put("veilExposureSec", snapshot.veilExposureSec.toDouble())
      put("shadowState", snapshot.shadowState.name)
      put("shadowX", snapshot.shadowX.toDouble())
      put("shadowY", snapshot.shadowY.toDouble())
      put("muted", snapshot.muted)
    }
    prefs.edit().putString(KEY_SAVE_JSON, json.toString()).apply()
  }

  fun loadCheckpoint(): SaveSnapshot? {
    val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return null
    return runCatching {
      val json = JSONObject(raw)
      val cluesSet = mutableSetOf<String>()
      val cluesArr = json.optJSONArray("clues")
      if (cluesArr != null) {
        for (i in 0 until cluesArr.length()) {
          cluesSet.add(cluesArr.getString(i))
        }
      }
      SaveSnapshot(
        checkpoint = CheckpointId.valueOf(json.optString("checkpoint", CheckpointId.CP_01.name)),
        roomId = RoomId.valueOf(json.optString("roomId", RoomId.LOC_02.name)),
        playerX = json.optDouble("playerX", 480.0).toFloat(),
        playerY = json.optDouble("playerY", 420.0).toFloat(),
        hp = json.optDouble("hp", 100.0).toFloat(),
        sanity = json.optDouble("sanity", 100.0).toFloat(),
        stamina = json.optDouble("stamina", 100.0).toFloat(),
        lighterFuel = json.optDouble("lighterFuel", 100.0).toFloat(),
        saltCharges = json.optInt("saltCharges", 5),
        hasRosary = json.optBoolean("hasRosary", false),
        hasRecorder = json.optBoolean("hasRecorder", false),
        hasMirrorShard = json.optBoolean("hasMirrorShard", false),
        hasContractNote = json.optBoolean("hasContractNote", false),
        windowClosed = json.optBoolean("windowClosed", false),
        mirrorCovered = json.optBoolean("mirrorCovered", false),
        studyUnlocked = json.optBoolean("studyUnlocked", false),
        cluesCollected = cluesSet,
        veilExposureSec = json.optDouble("veilExposureSec", 0.0).toFloat(),
        shadowState = ShadowState.valueOf(json.optString("shadowState", ShadowState.DORMANT.name)),
        shadowX = json.optDouble("shadowX", 480.0).toFloat(),
        shadowY = json.optDouble("shadowY", 190.0).toFloat(),
        muted = json.optBoolean("muted", false),
      )
    }.getOrNull()
  }

  companion object {
    private const val PREFS_NAME = "constan2d_prefs"
    private const val KEY_SAVE_JSON = "constan2d_save_v1"
    private const val KEY_SETTINGS_JSON = "constan2d_settings_v1"
  }
}
