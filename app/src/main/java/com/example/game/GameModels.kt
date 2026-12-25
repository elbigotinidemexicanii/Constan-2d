package com.example.game

enum class GameMode {
  BOOT,
  STORY,
  GAMEPLAY,
  PAUSED,
  ENDING_CHOICE,
  ENDING_A,
  ENDING_B,
  GAME_OVER,
}

enum class GameOverReason(val code: String, val title: String, val description: String) {
  MIND(
    code = "GAME_OVER_MIND",
    title = "RUPTURA MENTAL",
    description = "El Otro Lado reclamó tu lucidez. La grieta del 4B ahora lleva tu voz.",
  ),
  BODY(
    code = "GAME_OVER_BODY",
    title = "DESGARRO FÍSICO",
    description = "La Sombra del Yeso rasgó la carne antes de que pudieras cerrar el sello.",
  ),
  UMBRAL(
    code = "GAME_OVER_UMBRAL",
    title = "ATRAPADO EN EL UMBRAL",
    description = "Sin sal activa, la entidad te arrastró detrás del espejo del 4B.",
  ),
}

enum class RoomId(val code: String, val title: String, val shortHint: String) {
  LOC_01("LOC-01", "Callejón y Entrada", "Habla con Mateo o cruza al 4B"),
  LOC_02("LOC-02", "Pasillo del 4B", "Explora el baño (O) y cocina (E)"),
  LOC_03("LOC-03", "Baño / Lavabo", "Cuidado con el espejo agrietado"),
  LOC_04("LOC-04", "Cocina / Comedor", "Cierra la ventana y busca tiza"),
  LOC_05("LOC-05", "Estudio / Cuarto Principal", "Completa el sello del umbral"),
}

enum class ShadowState {
  DORMANT,
  STALKING,
  HUNTING,
  BANISHED,
}

enum class CharacterId(val code: String, val displayName: String) {
  JOHN("CHR-01", "JOHN"),
  MATEO("CHR-02", "MATEO"),
  ELENA("CHR-03", "ELENA"),
  SHADOW("CHR-04", "SOMBRA DEL YESO"),
}

enum class PortraitExpression {
  JOHN_NEUTRAL,
  JOHN_SMOKE,
  JOHN_TENSE,
  JOHN_VEIL,
  MATEO_WORRIED,
  ELENA_PLEADING,
  ELENA_VEIL,
}

enum class HotbarItem(val code: String, val label: String, val shortCode: String) {
  LIGHTER("ITM-01", "Encendedor", "LUZ"),
  CHALK("ITM-02", "Sal / Tiza", "SAL"),
  ROSARY("ITM-03", "Rosario", "ROS"),
  RECORDER("ITM-04", "Grabadora", "AUD"),
}

enum class CheckpointId(val code: String, val label: String) {
  CP_01("CP-01", "Entrada al Pasillo 4B"),
  CP_02("CP-02", "Segunda pista reunida"),
  CP_03("CP-03", "Umbral del Estudio"),
}

data class DialogueNode(
  val id: String,
  val speaker: CharacterId,
  val expression: PortraitExpression,
  val veil: Boolean,
  val text: String,
  val nextId: String? = null,
  val setMode: GameMode? = null,
  val triggerCheckpoint: CheckpointId? = null,
  val unlockClue: String? = null,
  val showEndingChoice: Boolean = false,
)

data class RoomRect(
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
) {
  fun contains(px: Float, py: Float, pad: Float = 0f): Boolean =
    px >= x - pad && px <= x + w + pad && py >= y - pad && py <= y + h + pad
}

data class RoomDoor(
  val id: String,
  val rect: RoomRect,
  val targetRoom: RoomId,
  val spawnX: Float,
  val spawnY: Float,
  val label: String,
  val requiresLockCheck: Boolean = false,
)

enum class InteractableKind {
  NPC_MATEO,
  MIRROR_TRG,
  ROSARY_ITEM,
  WINDOW_DRAFT_TRG,
  SALT_PICKUP,
  CONTRACT_NOTE,
  RECORDER_ITEM,
  MIRROR_SHARD,
  SIGIL_ANCHOR,
  LIGHTER_CANDLE,
}

data class RoomInteractable(
  val id: String,
  val kind: InteractableKind,
  val x: Float,
  val y: Float,
  val radius: Float = 68f,
  val prompt: String,
  val veilOnlyHint: Boolean = false,
)

data class SaltSeal(
  val id: Int,
  val roomId: RoomId,
  val x: Float,
  val y: Float,
  val lifeRemaining: Float = 18f,
)

data class FootstepAsh(
  val roomId: RoomId,
  val x: Float,
  val y: Float,
  val angle: Float,
)

data class ClueNote(
  val id: String,
  val title: String,
  val text: String,
)

data class SaveSnapshot(
  val checkpoint: CheckpointId,
  val roomId: RoomId,
  val playerX: Float,
  val playerY: Float,
  val hp: Float,
  val sanity: Float,
  val stamina: Float,
  val lighterFuel: Float,
  val saltCharges: Int,
  val hasRosary: Boolean,
  val hasRecorder: Boolean,
  val hasMirrorShard: Boolean,
  val hasContractNote: Boolean,
  val windowClosed: Boolean,
  val mirrorCovered: Boolean,
  val studyUnlocked: Boolean,
  val cluesCollected: Set<String>,
  val veilExposureSec: Float,
  val shadowState: ShadowState,
  val shadowX: Float,
  val shadowY: Float,
  val muted: Boolean,
)

data class GameUiState(
  val mode: GameMode = GameMode.BOOT,
  val roomId: RoomId = RoomId.LOC_01,
  val actNumber: Int = 1,
  val playerX: Float = 140f,
  val playerY: Float = 390f,
  val facingRight: Boolean = true,
  val isMoving: Boolean = false,
  val isSprinting: Boolean = false,
  val animTime: Float = 0f,
  val hurtTimer: Float = 0f,
  val castTimer: Float = 0f,

  // Core stats
  val hp: Float = 100f,
  val sanity: Float = 100f,
  val stamina: Float = 100f,
  val lighterFuel: Float = 100f,
  val lighterOn: Boolean = true,
  val flashlightOn: Boolean = false,
  val aimAngleRad: Float = 0f,

  // Veil / Otro Lado
  val veilActive: Boolean = false,
  val veilCooldown: Float = 0f,
  val veilExposureSec: Float = 0f,
  val veilTransitionFlash: Float = 0f,

  // Inventory
  val activeSlot: HotbarItem = HotbarItem.LIGHTER,
  val saltCharges: Int = 5,
  val saltMax: Int = 8,
  val saltCooldown: Float = 0f,
  val hasRosary: Boolean = false,
  val hasRecorder: Boolean = false,
  val hasMirrorShard: Boolean = false,
  val hasContractNote: Boolean = false,
  val recorderPlayingTimer: Float = 0f,

  // World triggers & progress
  val windowClosed: Boolean = false,
  val mirrorCovered: Boolean = false,
  val studyUnlocked: Boolean = false,
  val saltPickupTaken: Boolean = false,
  val cluesCollected: Set<String> = emptySet(),
  val seals: List<SaltSeal> = emptyList(),
  val activeCheckpoint: CheckpointId? = null,
  val hasSavedGame: Boolean = false,
  val checkpointToast: String? = null,
  val toastTimer: Float = 0f,

  // Entity CHR-04
  val shadowRoom: RoomId = RoomId.LOC_02,
  val shadowX: Float = 480f,
  val shadowY: Float = 190f,
  val shadowState: ShadowState = ShadowState.DORMANT,
  val shadowBanishTimer: Float = 0f,
  val shadowVisibleAlpha: Float = 0f,
  val heartbeatIntensity: Float = 0f,
  val jumpscareFlash: Float = 0f,
  val screenShake: Float = 0f,

  // Dialogue & prompts
  val currentDialogue: DialogueNode? = null,
  val activePrompt: String? = null,
  val activeInteractId: String? = null,
  val gameOverReason: GameOverReason? = null,
  val elapsedSeconds: Float = 0f,
  val sealsDrawnCount: Int = 0,
  val muted: Boolean = false,
  val lampFlicker: Float = 1f,
  val settings: GameSettings = GameSettings(),
  val showSettingsModal: Boolean = false,
  val showInfoModal: Boolean = false,
  val activeInputDevice: InputDeviceType = InputDeviceType.TOUCH,
  val currentFps: Int = 60,
  val displayRefreshHz: Int = 60,
)
