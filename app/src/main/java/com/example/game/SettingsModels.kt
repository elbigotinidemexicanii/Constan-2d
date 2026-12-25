package com.example.game

enum class GameLanguage(val code: String, val nativeName: String) {
  ES("ES", "Español"),
  EN("EN", "English"),
  PT("PT", "Português"),
  FR("FR", "Français"),
  DE("DE", "Deutsch"),
  IT("IT", "Italiano"),
}

enum class RenderResolution(
  val label: String,
  val width: Int,
  val height: Int,
  val description: String,
) {
  P144("144p", 256, 144, "256×144 · Retro"),
  P240("240p", 426, 240, "426×240 · Lo-Fi"),
  P360("360p", 640, 360, "640×360 · Clásico"),
  P480("480p", 854, 480, "854×480 · SD"),
  P720("720p", 1280, 720, "1280×720 · HD"),
  P1080("1080p", 1920, 1080, "1920×1080 · Full HD"),
  P1440("1440p", 2560, 1440, "2560×1440 · 2K QHD"),
  UHD4K("4K", 3840, 2160, "3840×2160 · Ultra HD"),
  AUTO("AUTO", 0, 0, "Nativa del monitor"),
}

enum class FpsTarget(val label: String, val hz: Int) {
  FPS_60("60 FPS", 60),
  FPS_90("90 FPS", 90),
  FPS_120("120 FPS", 120),
  FPS_144("144 FPS", 144),
  FPS_240("240 FPS", 240),
  FPS_MAX("MAX / Nativo", 0),
}

enum class ControlsVisibilityMode(val labelKey: String) {
  AUTO("ctrl_auto"),
  ALWAYS("ctrl_always"),
  HIDE("ctrl_hide"),
}

enum class InputDeviceType {
  TOUCH,
  KEYBOARD_MOUSE,
  GAMEPAD,
}

data class GameSettings(
  val language: GameLanguage = GameLanguage.ES,
  val resolution: RenderResolution = RenderResolution.P1080,
  val fpsTarget: FpsTarget = FpsTarget.FPS_MAX,
  val controlsMode: ControlsVisibilityMode = ControlsVisibilityMode.AUTO,
  val showFpsCounter: Boolean = true,
  val crispPixelFilter: Boolean = true,
  val musicVolume: Float = 0.75f,
  val sfxVolume: Float = 0.85f,
  val muted: Boolean = false,
)
