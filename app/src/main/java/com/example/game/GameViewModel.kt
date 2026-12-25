package com.example.game

import android.app.Application
import android.view.Choreographer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.yield
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class GameViewModel(application: Application) : AndroidViewModel(application) {
  private val saveRepo = SaveRepository(application.applicationContext)
  private val audio = NoirAudioEngine(viewModelScope)

  private val initialSettings = saveRepo.loadSettings()

  private val _uiState = MutableStateFlow(
    GameUiState(
      hasSavedGame = saveRepo.hasCheckpoint(),
      muted = initialSettings.muted,
      settings = initialSettings,
    ),
  )
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  // Live input vectors updated directly by touch / keyboard / gamepad
  @Volatile private var moveInputX = 0f
  @Volatile private var moveInputY = 0f
  @Volatile private var keyUp = false
  @Volatile private var keyDown = false
  @Volatile private var keyLeft = false
  @Volatile private var keyRight = false
  @Volatile private var sprintHeld = false
  @Volatile private var keySprintHeld = false

  private var staminaRegenDelay = 0f
  private var nextSealId = 1
  private var loopJob: Job? = null
  private var doorCooldown = 0f
  private var lastCP1Saved = false
  private var lastCP2Saved = false
  private var lastCP3Saved = false
  private var recorderTargetX = 480f
  private var recorderTargetY = 270f
  private var recorderRoom: RoomId? = null
  private var flickerAcc = 0f

  // FPS measurement
  private var fpsFrameCount = 0
  private var fpsTimerSec = 0f
  @Volatile private var measuredFps = 60

  init {
    audio.applyAudioSettings(initialSettings.muted, initialSettings.musicVolume, initialSettings.sfxVolume)
    startLoop()
  }

  private suspend fun awaitVsyncFrameNanos(): Long = suspendCancellableCoroutine { cont ->
    val choreographer = Choreographer.getInstance()
    val callback = Choreographer.FrameCallback { frameTimeNanos ->
      if (cont.isActive) {
        cont.resume(frameTimeNanos)
      }
    }
    choreographer.postFrameCallback(callback)
    cont.invokeOnCancellation {
      choreographer.removeFrameCallback(callback)
    }
  }

  private fun startLoop() {
    loopJob?.cancel()
    loopJob = viewModelScope.launch {
      var lastNs = System.nanoTime()
      while (isActive) {
        val targetHz = _uiState.value.settings.fpsTarget.hz
        if (targetHz <= 0) {
          // MAX / Native monitor refresh via hardware Choreographer vsync
          val frameNs = awaitVsyncFrameNanos()
          val rawDt = (frameNs - lastNs) / 1_000_000_000f
          lastNs = frameNs
          val dt = rawDt.coerceIn(0.0005f, 0.05f)
          updateFpsCounter(rawDt)
          tick(dt)
        } else {
          // Precision pacing for 60 / 90 / 120 / 144 / 240 FPS
          val frameBudgetNs = 1_000_000_000L / targetHz
          val nowNs = System.nanoTime()
          val elapsedNs = nowNs - lastNs
          if (elapsedNs < frameBudgetNs) {
            val sleepMs = (frameBudgetNs - elapsedNs) / 1_000_000L
            if (sleepMs > 0L) delay(sleepMs) else yield()
            continue
          }
          val rawDt = elapsedNs / 1_000_000_000f
          lastNs = nowNs
          val dt = rawDt.coerceIn(0.0005f, 0.05f)
          updateFpsCounter(rawDt)
          tick(dt)
        }
      }
    }
  }

  private fun updateFpsCounter(rawDt: Float) {
    fpsFrameCount++
    fpsTimerSec += rawDt.coerceIn(0f, 0.5f)
    if (fpsTimerSec >= 0.5f) {
      measuredFps = (fpsFrameCount / fpsTimerSec).toInt().coerceAtLeast(1)
      fpsFrameCount = 0
      fpsTimerSec = 0f
    }
  }

  fun setDisplayRefreshRate(hz: Int) {
    _uiState.update { it.copy(displayRefreshHz = hz.coerceAtLeast(60)) }
  }

  fun reportInputDevice(device: InputDeviceType) {
    if (_uiState.value.activeInputDevice != device) {
      _uiState.update { it.copy(activeInputDevice = device) }
    }
  }

  fun updateSettings(transform: (GameSettings) -> GameSettings) {
    val updated = transform(_uiState.value.settings)
    saveRepo.saveSettings(updated)
    audio.applyAudioSettings(updated.muted, updated.musicVolume, updated.sfxVolume)
    _uiState.update {
      it.copy(
        settings = updated,
        muted = updated.muted,
      )
    }
  }

  fun openSettings(open: Boolean) {
    onUserGestureAudioInit()
    _uiState.update { it.copy(showSettingsModal = open, showInfoModal = if (open) false else it.showInfoModal) }
  }

  fun openInfo(open: Boolean) {
    onUserGestureAudioInit()
    _uiState.update { it.copy(showInfoModal = open, showSettingsModal = if (open) false else it.showSettingsModal) }
  }

  fun onUserGestureAudioInit() {
    audio.startIfNeeded()
    val s = _uiState.value.settings
    audio.applyAudioSettings(s.muted, s.musicVolume, s.sfxVolume)
  }

  fun startNewGame() {
    onUserGestureAudioInit()
    audio.playLighterClick()
    lastCP1Saved = false
    lastCP2Saved = false
    lastCP3Saved = false
    doorCooldown = 0.5f
    staminaRegenDelay = 0f
    recorderRoom = null
    clearDirectionalState()
    val s = _uiState.value.settings
    _uiState.value = GameUiState(
      mode = GameMode.STORY,
      roomId = RoomId.LOC_01,
      actNumber = 1,
      currentDialogue = StoryData.dialogues["intro_01"],
      hasSavedGame = saveRepo.hasCheckpoint(),
      muted = s.muted,
      settings = s,
      activeInputDevice = _uiState.value.activeInputDevice,
      currentFps = measuredFps,
      displayRefreshHz = _uiState.value.displayRefreshHz,
    )
  }

  fun continueFromCheckpoint() {
    onUserGestureAudioInit()
    val snap = saveRepo.loadCheckpoint() ?: run {
      startNewGame()
      return
    }
    audio.playLighterClick()
    restoreSnapshot(snap)
  }

  private fun restoreSnapshot(snap: SaveSnapshot) {
    clearDirectionalState()
    doorCooldown = 0.6f
    staminaRegenDelay = 0f
    val s = _uiState.value.settings
    _uiState.value = GameUiState(
      mode = GameMode.GAMEPLAY,
      roomId = snap.roomId,
      actNumber = when {
        snap.roomId == RoomId.LOC_05 -> 4
        snap.cluesCollected.isNotEmpty() -> 3
        else -> 2
      },
      playerX = snap.playerX,
      playerY = snap.playerY,
      hp = snap.hp.coerceAtLeast(45f),
      sanity = snap.sanity.coerceAtLeast(45f),
      stamina = 100f,
      lighterFuel = snap.lighterFuel.coerceAtLeast(35f),
      lighterOn = true,
      saltCharges = snap.saltCharges.coerceAtLeast(3),
      hasRosary = snap.hasRosary,
      hasRecorder = snap.hasRecorder,
      hasMirrorShard = snap.hasMirrorShard,
      hasContractNote = snap.hasContractNote,
      windowClosed = snap.windowClosed,
      mirrorCovered = snap.mirrorCovered,
      studyUnlocked = snap.studyUnlocked,
      cluesCollected = snap.cluesCollected,
      veilExposureSec = snap.veilExposureSec * 0.5f,
      shadowState = if (snap.shadowState == ShadowState.HUNTING) ShadowState.STALKING else snap.shadowState,
      shadowRoom = if (snap.roomId == RoomId.LOC_05) RoomId.LOC_05 else RoomId.LOC_02,
      shadowX = snap.shadowX,
      shadowY = snap.shadowY,
      activeCheckpoint = snap.checkpoint,
      hasSavedGame = true,
      checkpointToast = "Checkpoint: ${snap.checkpoint.code}",
      toastTimer = 2.4f,
      muted = s.muted,
      settings = s,
      activeInputDevice = _uiState.value.activeInputDevice,
      currentFps = measuredFps,
      displayRefreshHz = _uiState.value.displayRefreshHz,
    )
    audio.applyAudioSettings(s.muted, s.musicVolume, s.sfxVolume)
  }

  private fun clearDirectionalState() {
    moveInputX = 0f
    moveInputY = 0f
    keyUp = false
    keyDown = false
    keyLeft = false
    keyRight = false
    sprintHeld = false
    keySprintHeld = false
  }

  fun skipStory() {
    onUserGestureAudioInit()
    audio.playLighterClick()
    _uiState.update {
      it.copy(
        mode = GameMode.GAMEPLAY,
        currentDialogue = null,
        actNumber = 1,
        checkpointToast = Localization.roomTitle(it.settings.language, RoomId.LOC_01),
        toastTimer = 2.6f,
      )
    }
  }

  fun advanceDialogue() {
    onUserGestureAudioInit()
    val current = _uiState.value.currentDialogue ?: return
    audio.playLighterClick()

    if (current.showEndingChoice) {
      _uiState.update { it.copy(currentDialogue = null, mode = GameMode.ENDING_CHOICE) }
      return
    }

    var stateAfterClue = _uiState.value
    if (current.unlockClue != null && current.unlockClue !in stateAfterClue.cluesCollected) {
      val newClues = stateAfterClue.cluesCollected + current.unlockClue
      val unlockedNow = !stateAfterClue.studyUnlocked && (newClues.size >= 2 || stateAfterClue.hasMirrorShard)
      stateAfterClue = stateAfterClue.copy(
        cluesCollected = newClues,
        studyUnlocked = stateAfterClue.studyUnlocked || unlockedNow,
        actNumber = maxOf(stateAfterClue.actNumber, if (newClues.size >= 2) 3 else 2),
      )
      if (newClues.size >= 2 && !lastCP2Saved) {
        lastCP2Saved = true
        stateAfterClue = stateAfterClue.copy(
          activeCheckpoint = CheckpointId.CP_02,
          checkpointToast = "CP-02 · 4B ESTUDIO",
          toastTimer = 3.2f,
        )
        saveStateSnapshot(stateAfterClue, CheckpointId.CP_02)
      }
      if (unlockedNow && current.nextId == null) {
        _uiState.value = stateAfterClue.copy(
          currentDialogue = StoryData.dialogues["study_unlock_notice"],
          mode = GameMode.STORY,
        )
        return
      }
    }

    val nextNode = current.nextId?.let { StoryData.dialogues[it] }
    if (nextNode != null) {
      _uiState.value = stateAfterClue.copy(currentDialogue = nextNode)
    } else {
      _uiState.value = stateAfterClue.copy(
        currentDialogue = null,
        mode = current.setMode ?: GameMode.GAMEPLAY,
      )
    }
  }

  fun setMoveInput(dx: Float, dy: Float) {
    val mag = hypot(dx, dy)
    if (mag > 0.01f) {
      moveInputX = dx / maxOf(1f, mag)
      moveInputY = dy / maxOf(1f, mag)
    } else {
      moveInputX = 0f
      moveInputY = 0f
    }
  }

  fun setKeyboardDirection(up: Boolean? = null, down: Boolean? = null, left: Boolean? = null, right: Boolean? = null) {
    reportInputDevice(InputDeviceType.KEYBOARD_MOUSE)
    up?.let { keyUp = it }
    down?.let { keyDown = it }
    left?.let { keyLeft = it }
    right?.let { keyRight = it }
  }

  fun setKeyboardSprint(held: Boolean) {
    reportInputDevice(InputDeviceType.KEYBOARD_MOUSE)
    keySprintHeld = held
  }

  fun setSprintHeld(held: Boolean) {
    sprintHeld = held
  }

  fun aimFlashlightAt(worldX: Float, worldY: Float) {
    val st = _uiState.value
    val angle = atan2(worldY - st.playerY, worldX - st.playerX)
    _uiState.update {
      it.copy(
        aimAngleRad = angle,
        facingRight = cos(angle) >= 0f,
      )
    }
  }

  fun aimFlashlightByStick(dx: Float, dy: Float) {
    if (hypot(dx, dy) < 0.25f) return
    val angle = atan2(dy, dx)
    _uiState.update {
      it.copy(
        aimAngleRad = angle,
        facingRight = cos(angle) >= 0f,
      )
    }
  }

  fun toggleFlashlight() {
    onUserGestureAudioInit()
    audio.playLighterClick()
    _uiState.update {
      it.copy(
        flashlightOn = !it.flashlightOn,
        lighterOn = if (!it.flashlightOn) true else it.lighterOn,
      )
    }
  }

  fun toggleVeil() {
    onUserGestureAudioInit()
    val st = _uiState.value
    if (st.mode != GameMode.GAMEPLAY || st.veilCooldown > 0f) return
    val entering = !st.veilActive
    audio.playVeilShift(entering)
    _uiState.update {
      it.copy(
        veilActive = entering,
        veilCooldown = 0.6f,
        veilTransitionFlash = 1f,
      )
    }
  }

  fun cycleHotbar(direction: Int) {
    onUserGestureAudioInit()
    val items = HotbarItem.entries
    val curIdx = items.indexOf(_uiState.value.activeSlot)
    val nextIdx = (curIdx + direction + items.size) % items.size
    selectSlot(items[nextIdx])
  }

  fun selectSlot(item: HotbarItem) {
    onUserGestureAudioInit()
    _uiState.update { st ->
      if (item == HotbarItem.LIGHTER) {
        audio.playLighterClick()
        st.copy(activeSlot = item, lighterOn = !st.lighterOn)
      } else {
        st.copy(activeSlot = item)
      }
    }
  }

  fun triggerInteractOrUse() {
    onUserGestureAudioInit()
    val st = _uiState.value
    if (st.mode == GameMode.STORY) {
      advanceDialogue()
      return
    }
    if (st.mode == GameMode.BOOT) {
      startNewGame()
      return
    }
    if (st.mode != GameMode.GAMEPLAY) return

    val nearest = findNearestInteractable(st)
    if (nearest != null) {
      handleInteractable(nearest)
      return
    }

    when (st.activeSlot) {
      HotbarItem.CHALK -> drawSaltSeal()
      HotbarItem.RECORDER -> playRecorderLure()
      HotbarItem.LIGHTER -> {
        audio.playLighterClick()
        _uiState.update { it.copy(lighterOn = !it.lighterOn) }
      }
      HotbarItem.ROSARY -> {
        if (st.hasRosary) {
          audio.playChalkDraw()
          _uiState.update {
            it.copy(
              sanity = (it.sanity + 6f).coerceAtMost(100f),
              checkpointToast = "+6 CORDURA",
              toastTimer = 1.8f,
            )
          }
        }
      }
    }
  }

  fun drawSaltSeal() {
    val st = _uiState.value
    if (st.mode != GameMode.GAMEPLAY || st.saltCooldown > 0f) return
    if (st.saltCharges <= 0) {
      _uiState.update {
        it.copy(checkpointToast = "0/8 SAL", toastTimer = 1.8f)
      }
      return
    }
    audio.playChalkDraw()
    val sealX = st.playerX + if (st.facingRight) 26f else -26f
    val sealY = st.playerY + 12f
    val seal = SaltSeal(
      id = nextSealId++,
      roomId = st.roomId,
      x = sealX,
      y = sealY,
      lifeRemaining = 20f,
    )
    _uiState.update {
      var updated = it.copy(
        saltCharges = it.saltCharges - 1,
        saltCooldown = 1.2f,
        castTimer = 0.35f,
        sealsDrawnCount = it.sealsDrawnCount + 1,
        seals = (it.seals + seal).takeLast(6),
        checkpointToast = "${Localization.ui(it.settings.language, "seal")} (${it.saltCharges - 1})",
        toastTimer = 1.6f,
      )
      if (it.shadowRoom == it.roomId && hypot(it.shadowX - sealX, it.shadowY - sealY) < 120f &&
        it.shadowState != ShadowState.DORMANT
      ) {
        updated = updated.copy(
          shadowState = ShadowState.BANISHED,
          shadowBanishTimer = 4.5f,
          screenShake = 6f,
        )
      }
      updated
    }
  }

  private fun playRecorderLure() {
    val st = _uiState.value
    if (!st.hasRecorder) return
    audio.playRecorderStatic()
    recorderTargetX = st.playerX
    recorderTargetY = st.playerY
    recorderRoom = st.roomId
    _uiState.update {
      val attracted = it.shadowRoom == it.roomId &&
        hypot(it.shadowX - st.playerX, it.shadowY - st.playerY) <= 290f
      it.copy(
        recorderPlayingTimer = 4.0f,
        shadowState = if (attracted && it.shadowState != ShadowState.BANISHED) ShadowState.STALKING else it.shadowState,
        checkpointToast = "REC ▶ CHR-04",
        toastTimer = 2.0f,
      )
    }
  }

  private fun handleInteractable(target: RoomInteractable) {
    when (target.kind) {
      InteractableKind.NPC_MATEO -> openDialogue("mateo_repeat")
      InteractableKind.LIGHTER_CANDLE -> {
        audio.playLighterClick()
        _uiState.update {
          it.copy(
            lighterFuel = 100f,
            lighterOn = true,
            sanity = (it.sanity + 8f).coerceAtMost(100f),
            checkpointToast = "LUZ 100% · +8 COR",
            toastTimer = 2.0f,
          )
        }
      }
      InteractableKind.ROSARY_ITEM -> {
        audio.playChalkDraw()
        _uiState.update { it.copy(hasRosary = true, activeSlot = HotbarItem.ROSARY) }
        openDialogue("rosary_found")
      }
      InteractableKind.MIRROR_TRG -> {
        audio.playChalkDraw()
        _uiState.update {
          it.copy(
            mirrorCovered = true,
            saltCharges = (it.saltCharges - 1).coerceAtLeast(0),
            castTimer = 0.35f,
          )
        }
        openDialogue("mirror_covered")
      }
      InteractableKind.WINDOW_DRAFT_TRG -> {
        audio.playLighterClick()
        _uiState.update { it.copy(windowClosed = true) }
        openDialogue("window_closed")
      }
      InteractableKind.SALT_PICKUP -> {
        audio.playChalkDraw()
        _uiState.update {
          it.copy(
            saltPickupTaken = true,
            saltCharges = (it.saltCharges + 3).coerceAtMost(it.saltMax),
            activeSlot = HotbarItem.CHALK,
          )
        }
        openDialogue("salt_found")
      }
      InteractableKind.CONTRACT_NOTE -> {
        audio.playLighterClick()
        _uiState.update { it.copy(hasContractNote = true) }
        openDialogue("contract_found")
      }
      InteractableKind.RECORDER_ITEM -> {
        audio.playRecorderStatic()
        _uiState.update { it.copy(hasRecorder = true, activeSlot = HotbarItem.RECORDER) }
        openDialogue("recorder_found")
      }
      InteractableKind.MIRROR_SHARD -> {
        audio.playVeilShift(true)
        _uiState.update {
          it.copy(
            hasMirrorShard = true,
            shadowState = ShadowState.HUNTING,
            shadowRoom = RoomId.LOC_05,
            shadowX = 240f,
            shadowY = 200f,
            jumpscareFlash = 0.65f,
            screenShake = 8f,
          )
        }
        audio.playJumpscareSting()
        openDialogue("shard_found")
      }
      InteractableKind.SIGIL_ANCHOR -> {
        if (_uiState.value.hasMirrorShard) {
          audio.playVeilShift(true)
          openDialogue("sigil_ready")
        } else {
          openDialogue("sigil_incomplete")
        }
      }
    }
  }

  private fun openDialogue(nodeId: String) {
    val node = StoryData.dialogues[nodeId] ?: return
    clearDirectionalState()
    _uiState.update {
      it.copy(
        mode = GameMode.STORY,
        currentDialogue = node,
      )
    }
  }

  fun chooseEnding(endingA: Boolean) {
    onUserGestureAudioInit()
    audio.playVeilShift(!endingA)
    _uiState.update {
      it.copy(
        mode = if (endingA) GameMode.ENDING_A else GameMode.ENDING_B,
        currentDialogue = null,
        veilActive = !endingA,
      )
    }
  }

  fun togglePause() {
    val st = _uiState.value
    if (st.showInfoModal) {
      openInfo(false)
      return
    }
    if (st.showSettingsModal) {
      openSettings(false)
      return
    }
    when (st.mode) {
      GameMode.GAMEPLAY -> {
        clearDirectionalState()
        _uiState.update { it.copy(mode = GameMode.PAUSED) }
      }
      GameMode.PAUSED -> _uiState.update { it.copy(mode = GameMode.GAMEPLAY) }
      else -> Unit
    }
  }

  fun toggleMute() {
    onUserGestureAudioInit()
    updateSettings { it.copy(muted = !it.muted) }
  }

  private fun saveStateSnapshot(st: GameUiState, cp: CheckpointId) {
    saveRepo.saveCheckpoint(
      SaveSnapshot(
        checkpoint = cp,
        roomId = st.roomId,
        playerX = st.playerX,
        playerY = st.playerY,
        hp = st.hp,
        sanity = st.sanity,
        stamina = st.stamina,
        lighterFuel = st.lighterFuel,
        saltCharges = st.saltCharges,
        hasRosary = st.hasRosary,
        hasRecorder = st.hasRecorder,
        hasMirrorShard = st.hasMirrorShard,
        hasContractNote = st.hasContractNote,
        windowClosed = st.windowClosed,
        mirrorCovered = st.mirrorCovered,
        studyUnlocked = st.studyUnlocked,
        cluesCollected = st.cluesCollected,
        veilExposureSec = st.veilExposureSec,
        shadowState = st.shadowState,
        shadowX = st.shadowX,
        shadowY = st.shadowY,
        muted = st.settings.muted,
      ),
    )
    _uiState.update { it.copy(hasSavedGame = true) }
  }

  private fun findNearestInteractable(st: GameUiState): RoomInteractable? {
    val items = WorldData.interactables(st)
    var best: RoomInteractable? = null
    var bestDist = Float.MAX_VALUE
    for (item in items) {
      val d = hypot(st.playerX - item.x, st.playerY - item.y)
      if (d <= item.radius && d < bestDist) {
        best = item
        bestDist = d
      }
    }
    return best
  }

  private fun tick(dt: Float) {
    val cur = _uiState.value
    flickerAcc += dt

    val lamp = if (cur.roomId == RoomId.LOC_02) {
      val wave = sin(flickerAcc * 9f) * sin(flickerAcc * 23f)
      if (wave > 0.72f) 0.42f else if (wave < -0.68f) 0.72f else 1f
    } else {
      0.92f + sin(flickerAcc * 3.2f) * 0.08f
    }

    if (cur.mode != GameMode.GAMEPLAY) {
      val bgTension = when (cur.mode) {
        GameMode.ENDING_CHOICE -> 0.85f
        GameMode.ENDING_B -> 0.72f
        GameMode.STORY -> 0.35f
        else -> 0.15f
      }
      audio.updateAtmosphere(
        heartbeat = if (cur.mode == GameMode.ENDING_CHOICE) 0.65f else 0.0f,
        veil = cur.veilActive || cur.currentDialogue?.veil == true,
        tension = bgTension,
        isHunting = cur.mode == GameMode.ENDING_CHOICE,
      )
      _uiState.update {
        it.copy(
          animTime = it.animTime + dt,
          lampFlicker = lamp,
          currentFps = measuredFps,
          toastTimer = (it.toastTimer - dt).coerceAtLeast(0f),
          checkpointToast = if (it.toastTimer - dt <= 0f) null else it.checkpointToast,
          jumpscareFlash = (it.jumpscareFlash - dt * 1.8f).coerceAtLeast(0f),
          screenShake = (it.screenShake - dt * 16f).coerceAtLeast(0f),
          veilTransitionFlash = (it.veilTransitionFlash - dt * 2.5f).coerceAtLeast(0f),
        )
      }
      return
    }

    doorCooldown = (doorCooldown - dt).coerceAtLeast(0f)

    // Combine touch/gamepad stick vector + keyboard directional keys
    var vx = moveInputX
    var vy = moveInputY
    if (keyLeft) vx -= 1f
    if (keyRight) vx += 1f
    if (keyUp) vy -= 1f
    if (keyDown) vy += 1f
    val mag = hypot(vx, vy)
    if (mag > 1f) {
      vx /= mag
      vy /= mag
    }
    val moving = mag > 0.05f

    var stamina = cur.stamina
    val sprinting = moving && (sprintHeld || keySprintHeld) && stamina > 1.5f
    if (sprinting) {
      stamina = (stamina - 22f * dt).coerceAtLeast(0f)
      staminaRegenDelay = 1.2f
    } else {
      staminaRegenDelay = (staminaRegenDelay - dt).coerceAtLeast(0f)
      if (staminaRegenDelay <= 0f) {
        stamina = (stamina + 15f * dt).coerceAtMost(100f)
      }
    }

    val speed = if (sprinting) 215f else 135f
    var px = cur.playerX
    var py = cur.playerY
    var facing = cur.facingRight
    var aimAngle = cur.aimAngleRad

    if (moving) {
      val bounds = WorldData.playableBounds(cur.roomId)
      val obs = WorldData.obstacles(cur.roomId)
      val nx = (px + vx * speed * dt).coerceIn(bounds.x + 20f, bounds.x + bounds.w - 20f)
      if (obs.none { it.contains(nx, py, pad = 16f) }) px = nx
      val ny = (py + vy * speed * dt).coerceIn(bounds.y + 20f, bounds.y + bounds.h - 14f)
      if (obs.none { it.contains(px, ny, pad = 16f) }) py = ny
      if (abs(vx) > 0.1f) facing = vx > 0f
      if (!cur.flashlightOn && cur.activeInputDevice != InputDeviceType.KEYBOARD_MOUSE) {
        aimAngle = atan2(vy, vx)
      }
    }

    // Door transitions
    if (doorCooldown <= 0f) {
      val door = WorldData.doors(cur.roomId).firstOrNull { it.rect.contains(px, py, pad = 18f) }
      if (door != null) {
        if (door.requiresLockCheck && !cur.studyUnlocked) {
          doorCooldown = 0.9f
          _uiState.update { it.copy(playerY = py + 34f) }
          openDialogue("door_locked")
          return
        }
        doorCooldown = 0.65f
        val newRoom = door.targetRoom
        var nextState = cur.copy(
          roomId = newRoom,
          playerX = door.spawnX,
          playerY = door.spawnY,
          actNumber = when {
            newRoom == RoomId.LOC_05 -> 4
            newRoom == RoomId.LOC_02 && cur.actNumber < 2 -> 2
            else -> cur.actNumber
          },
          shadowRoom = if (newRoom == RoomId.LOC_01) RoomId.LOC_02 else newRoom,
          shadowX = if (newRoom == RoomId.LOC_05) 720f else 480f,
          shadowY = 175f,
        )
        if (newRoom == RoomId.LOC_02 && !lastCP1Saved) {
          lastCP1Saved = true
          nextState = nextState.copy(
            activeCheckpoint = CheckpointId.CP_01,
            checkpointToast = "CP-01 · ${Localization.roomTitle(cur.settings.language, RoomId.LOC_02)}",
            toastTimer = 2.8f,
          )
          saveStateSnapshot(nextState, CheckpointId.CP_01)
        } else if (newRoom == RoomId.LOC_05 && cur.hasMirrorShard && !lastCP3Saved) {
          lastCP3Saved = true
          nextState = nextState.copy(
            activeCheckpoint = CheckpointId.CP_03,
            checkpointToast = "CP-03 · ${Localization.roomTitle(cur.settings.language, RoomId.LOC_05)}",
            toastTimer = 2.8f,
          )
          saveStateSnapshot(nextState, CheckpointId.CP_03)
        }
        audio.playLighterClick()
        _uiState.value = nextState
        return
      }
    }

    var fuel = cur.lighterFuel
    var lighterOn = cur.lighterOn
    if (lighterOn) {
      fuel = (fuel - 0.4f * dt).coerceAtLeast(0f)
      if (fuel <= 0f) lighterOn = false
    } else if (cur.roomId == RoomId.LOC_01) {
      fuel = (fuel + 5f * dt).coerceAtMost(100f)
    }

    var sanity = cur.sanity
    var hp = cur.hp
    var veilExposure = cur.veilExposureSec
    val rosaryFactor = if (cur.hasRosary && cur.roomId == RoomId.LOC_03) 0.65f else 1f

    if (cur.veilActive) {
      veilExposure += dt
      sanity -= 8.5f * rosaryFactor * dt
    } else if (cur.roomId == RoomId.LOC_01) {
      sanity = (sanity + 2.0f * dt).coerceAtMost(100f)
    }

    if (cur.roomId == RoomId.LOC_03 && !cur.mirrorCovered && hypot(px - 620f, py - 196f) < 175f) {
      sanity -= 14f * rosaryFactor * dt
    }
    if (cur.roomId == RoomId.LOC_04 && !cur.windowClosed) {
      sanity -= 2.8f * dt
    }

    val updatedSeals = cur.seals
      .map { it.copy(lifeRemaining = it.lifeRemaining - dt) }
      .filter { it.lifeRemaining > 0f }

    var sState = cur.shadowState
    var sx = cur.shadowX
    var sy = cur.shadowY
    var sRoom = cur.shadowRoom
    var banishTimer = cur.shadowBanishTimer
    var hurtTimer = (cur.hurtTimer - dt).coerceAtLeast(0f)
    var jumpscare = (cur.jumpscareFlash - dt * 1.8f).coerceAtLeast(0f)
    var shake = (cur.screenShake - dt * 16f).coerceAtLeast(0f)
    val recTimer = (cur.recorderPlayingTimer - dt).coerceAtLeast(0f)

    if (cur.roomId != RoomId.LOC_01) {
      if (sState == ShadowState.DORMANT && (veilExposure > 4.0f || cur.cluesCollected.isNotEmpty() || cur.roomId == RoomId.LOC_05)) {
        sState = ShadowState.STALKING
        sRoom = cur.roomId
        sx = if (px > 480f) 180f else 780f
        sy = 210f
      }
      if (sState == ShadowState.BANISHED) {
        banishTimer -= dt
        val angAway = atan2(sy - py, sx - px)
        sx = (sx + cos(angAway) * 65f * dt).coerceIn(100f, 860f)
        sy = (sy + sin(angAway) * 65f * dt).coerceIn(135f, 455f)
        if (banishTimer <= 0f) {
          sState = if (cur.hasMirrorShard) ShadowState.HUNTING else ShadowState.STALKING
        }
      } else if (sState == ShadowState.STALKING || sState == ShadowState.HUNTING) {
        val targetX = if (recTimer > 0f && recorderRoom == cur.roomId) recorderTargetX else px
        val targetY = if (recTimer > 0f && recorderRoom == cur.roomId) recorderTargetY else py
        val distPlayer = hypot(px - sx, py - sy)

        if (cur.flashlightOn && sRoom == cur.roomId && distPlayer < 280f) {
          val angToShadow = atan2(sy - py, sx - px)
          val diff = abs(normalizeAngle(angToShadow - aimAngle))
          if (diff < Math.toRadians(21.0).toFloat() && sState != ShadowState.HUNTING) {
            sState = ShadowState.HUNTING
            jumpscare = 0.45f
            shake = 6f
            audio.playJumpscareSting()
          }
        }

        val touchingSeal = updatedSeals.any {
          it.roomId == sRoom && hypot(it.x - sx, it.y - sy) < 64f
        }
        if (touchingSeal) {
          sState = ShadowState.BANISHED
          banishTimer = 4.5f
          shake = 5f
          audio.playChalkDraw()
        } else {
          val sSpeed = if (sState == ShadowState.HUNTING) 185f else 95f
          val ang = atan2(targetY - sy, targetX - sx)
          sx = (sx + cos(ang) * sSpeed * dt).coerceIn(85f, 875f)
          sy = (sy + sin(ang) * sSpeed * dt).coerceIn(120f, 465f)

          if (sRoom == cur.roomId && distPlayer < 175f) {
            sanity -= (if (sState == ShadowState.HUNTING) 9f else 3.8f) * dt
          }

          if (sRoom == cur.roomId && distPlayer < 38f) {
            val sealProtectsPlayer = updatedSeals.any {
              it.roomId == cur.roomId && hypot(it.x - px, it.y - py) < 88f
            }
            if (sealProtectsPlayer) {
              sState = ShadowState.BANISHED
              banishTimer = 4.5f
              audio.playChalkDraw()
            } else if (sState == ShadowState.HUNTING && hurtTimer <= 0f) {
              audio.playJumpscareSting()
              _uiState.update {
                it.copy(
                  mode = GameMode.GAME_OVER,
                  gameOverReason = GameOverReason.UMBRAL,
                  jumpscareFlash = 1f,
                  screenShake = 12f,
                  shadowState = sState,
                  shadowX = sx,
                  shadowY = sy,
                )
              }
              return
            } else if (hurtTimer <= 0f) {
              hp -= 28f
              sanity -= 12f
              hurtTimer = 1.4f
              jumpscare = 0.7f
              shake = 9f
              audio.playJumpscareSting()
              sx = (sx - cos(ang) * 70f).coerceIn(90f, 870f)
              sy = (sy - sin(ang) * 70f).coerceIn(125f, 460f)
            }
          }
        }
      }
    }

    if (sanity <= 0f) {
      audio.playJumpscareSting()
      _uiState.update {
        it.copy(sanity = 0f, mode = GameMode.GAME_OVER, gameOverReason = GameOverReason.MIND, jumpscareFlash = 1f)
      }
      return
    }
    if (hp <= 0f) {
      audio.playJumpscareSting()
      _uiState.update {
        it.copy(hp = 0f, mode = GameMode.GAME_OVER, gameOverReason = GameOverReason.BODY, jumpscareFlash = 1f)
      }
      return
    }

    val shadowVisible = when {
      cur.roomId == RoomId.LOC_01 || sRoom != cur.roomId || sState == ShadowState.DORMANT -> 0f
      sState == ShadowState.BANISHED -> 0.45f
      cur.veilActive -> 0.96f
      sState == ShadowState.HUNTING -> 0.88f
      cur.flashlightOn -> 0.55f
      else -> 0.24f
    }

    val proximityThreat = if (sRoom == cur.roomId && sState != ShadowState.DORMANT && cur.roomId != RoomId.LOC_01) {
      (1f - (hypot(px - sx, py - sy) / 360f)).coerceIn(0f, 1f)
    } else {
      0f
    }
    val heartbeat = maxOf(
      ((100f - sanity) / 100f) * 0.85f,
      if (sState == ShadowState.HUNTING) 0.9f else proximityThreat * 0.78f,
    ).coerceIn(0f, 1f)

    val tension = when {
      cur.roomId == RoomId.LOC_01 -> 0.12f
      sState == ShadowState.HUNTING -> 1f
      cur.roomId == RoomId.LOC_05 -> 0.8f
      else -> (0.3f + (100f - sanity) / 140f + cur.cluesCollected.size * 0.1f).coerceIn(0.25f, 0.95f)
    }
    audio.updateAtmosphere(heartbeat, cur.veilActive, tension, sState == ShadowState.HUNTING)

    val nearest = findNearestInteractable(cur.copy(playerX = px, playerY = py))
    val localizedPrompt = nearest?.let {
      Localization.promptText(cur.settings.language, it.kind, cur.hasMirrorShard)
    }

    _uiState.update {
      it.copy(
        playerX = px,
        playerY = py,
        facingRight = facing,
        isMoving = moving,
        isSprinting = sprinting,
        animTime = it.animTime + dt,
        hurtTimer = hurtTimer,
        castTimer = (it.castTimer - dt).coerceAtLeast(0f),
        hp = hp.coerceIn(0f, 100f),
        sanity = sanity.coerceIn(0f, 100f),
        stamina = stamina.coerceIn(0f, 100f),
        lighterFuel = fuel,
        lighterOn = lighterOn,
        aimAngleRad = aimAngle,
        veilCooldown = (it.veilCooldown - dt).coerceAtLeast(0f),
        veilExposureSec = veilExposure,
        veilTransitionFlash = (it.veilTransitionFlash - dt * 2.5f).coerceAtLeast(0f),
        saltCooldown = (it.saltCooldown - dt).coerceAtLeast(0f),
        seals = updatedSeals,
        shadowRoom = sRoom,
        shadowX = sx,
        shadowY = sy,
        shadowState = sState,
        shadowBanishTimer = banishTimer,
        shadowVisibleAlpha = shadowVisible,
        heartbeatIntensity = heartbeat,
        jumpscareFlash = jumpscare,
        screenShake = shake,
        recorderPlayingTimer = recTimer,
        activePrompt = localizedPrompt,
        activeInteractId = nearest?.id,
        toastTimer = (it.toastTimer - dt).coerceAtLeast(0f),
        checkpointToast = if (it.toastTimer - dt <= 0f) null else it.checkpointToast,
        elapsedSeconds = it.elapsedSeconds + dt,
        lampFlicker = lamp,
        currentFps = measuredFps,
      )
    }
  }

  private fun normalizeAngle(a: Float): Float {
    var x = a
    while (x > Math.PI) x -= (2 * Math.PI).toFloat()
    while (x < -Math.PI) x += (2 * Math.PI).toFloat()
    return x
  }

  override fun onCleared() {
    super.onCleared()
    loopJob?.cancel()
    audio.release()
  }
}
