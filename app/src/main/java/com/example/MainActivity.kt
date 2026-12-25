package com.example

import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.ControlsVisibilityMode
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.HotbarItem
import com.example.game.InputDeviceType
import com.example.game.Localization
import com.example.ui.ActionCircleButton
import com.example.ui.DialogueStoryOverlay
import com.example.ui.EndingChoiceOverlay
import com.example.ui.EndingScreen
import com.example.ui.GameCanvas
import com.example.ui.GameOverOverlay
import com.example.ui.HotbarRow
import com.example.ui.InfoOverlay
import com.example.ui.PauseDossierOverlay
import com.example.ui.SettingsOverlay
import com.example.ui.SprintHoldButton
import com.example.ui.TitleBootScreen
import com.example.ui.TopHudBar
import com.example.ui.VirtualThumbstick
import com.example.ui.theme.ConstanTheme
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirParchment
import com.example.ui.theme.NoirRift
import com.example.ui.theme.NoirSlate
import kotlin.math.abs

class MainActivity : ComponentActivity() {
  private val vm: GameViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val darkBar = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B0D10"))
    enableEdgeToEdge(statusBarStyle = darkBar, navigationBarStyle = darkBar)

    // Immersive horizontal fullscreen for monitors, tablets & phones
    WindowCompat.getInsetsController(window, window.decorView).apply {
      systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      hide(WindowInsetsCompat.Type.systemBars())
    }

    // Detect display refresh rate (60 / 90 / 120 / 144 / 240 Hz) via DisplayManager
    val dm = getSystemService(DisplayManager::class.java)
    val refresh = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate?.toInt() ?: 60
    vm.setDisplayRefreshRate(refresh)

    setContent {
      ConstanTheme {
        ConstanGameRoot(vm)
      }
    }
  }

  override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
    val isGamepad = event?.source?.let {
      (it and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
        (it and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    } == true
    if (isGamepad) {
      vm.reportInputDevice(InputDeviceType.GAMEPAD)
    } else {
      vm.reportInputDevice(InputDeviceType.KEYBOARD_MOUSE)
    }
    if (event != null && event.repeatCount > 0) return super.onKeyDown(keyCode, event)

    return when (keyCode) {
      KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> { vm.setKeyboardDirection(up = true); true }
      KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> { vm.setKeyboardDirection(down = true); true }
      KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> { vm.setKeyboardDirection(left = true); true }
      KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> { vm.setKeyboardDirection(right = true); true }
      KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT,
      KeyEvent.KEYCODE_BUTTON_R2, KeyEvent.KEYCODE_BUTTON_THUMBL,
      -> { vm.setKeyboardSprint(true); true }
      KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER,
      KeyEvent.KEYCODE_BUTTON_A,
      -> { vm.triggerInteractOrUse(); true }
      KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_L1 -> {
        vm.toggleVeil(); true
      }
      KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_R1 -> {
        vm.toggleFlashlight(); true
      }
      KeyEvent.KEYCODE_1 -> { vm.selectSlot(HotbarItem.LIGHTER); true }
      KeyEvent.KEYCODE_2 -> { vm.selectSlot(HotbarItem.CHALK); true }
      KeyEvent.KEYCODE_3 -> { vm.selectSlot(HotbarItem.ROSARY); true }
      KeyEvent.KEYCODE_4 -> { vm.selectSlot(HotbarItem.RECORDER); true }
      KeyEvent.KEYCODE_BUTTON_SELECT -> { vm.cycleHotbar(1); true }
      KeyEvent.KEYCODE_M -> { vm.toggleMute(); true }
      KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_TAB, KeyEvent.KEYCODE_BUTTON_START,
      KeyEvent.KEYCODE_BUTTON_B,
      -> { vm.togglePause(); true }
      else -> super.onKeyDown(keyCode, event)
    }
  }

  override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean = when (keyCode) {
    KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> { vm.setKeyboardDirection(up = false); true }
    KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> { vm.setKeyboardDirection(down = false); true }
    KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> { vm.setKeyboardDirection(left = false); true }
    KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> { vm.setKeyboardDirection(right = false); true }
    KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT,
    KeyEvent.KEYCODE_BUTTON_R2, KeyEvent.KEYCODE_BUTTON_THUMBL,
    -> { vm.setKeyboardSprint(false); true }
    else -> super.onKeyUp(keyCode, event)
  }

  override fun onGenericMotionEvent(event: MotionEvent?): Boolean {
    if (event != null &&
      (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK &&
      event.action == MotionEvent.ACTION_MOVE
    ) {
      vm.reportInputDevice(InputDeviceType.GAMEPAD)
      val lx = deadzone(event.getAxisValue(MotionEvent.AXIS_X))
      val ly = deadzone(event.getAxisValue(MotionEvent.AXIS_Y))
      val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
      val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
      val moveX = if (abs(hatX) > 0.2f) hatX else lx
      val moveY = if (abs(hatY) > 0.2f) hatY else ly
      vm.setMoveInput(moveX, moveY)

      val rx = deadzone(event.getAxisValue(MotionEvent.AXIS_Z))
      val ry = deadzone(event.getAxisValue(MotionEvent.AXIS_RZ))
      vm.aimFlashlightByStick(rx, ry)

      val r2 = event.getAxisValue(MotionEvent.AXIS_RTRIGGER)
      vm.setKeyboardSprint(r2 > 0.35f)
      return true
    }
    return super.onGenericMotionEvent(event)
  }

  private fun deadzone(v: Float): Float = if (abs(v) < 0.16f) 0f else v
}

@Composable
private fun ConstanGameRoot(vm: GameViewModel) {
  val state by vm.uiState.collectAsStateWithLifecycle()

  BackHandler(enabled = state.showInfoModal || state.showSettingsModal || state.mode == GameMode.GAMEPLAY || state.mode == GameMode.PAUSED) {
    vm.togglePause()
  }

  Box(modifier = Modifier.fillMaxSize().background(NoirCarbon)) {
    when (state.mode) {
      GameMode.BOOT -> {
        TitleBootScreen(
          hasSavedGame = state.hasSavedGame,
          settings = state.settings,
          displayRefreshHz = state.displayRefreshHz,
          onNewGame = vm::startNewGame,
          onContinue = vm::continueFromCheckpoint,
          onOpenSettings = { vm.openSettings(true) },
          onOpenInfo = { vm.openInfo(true) },
          onSelectLanguage = { lang -> vm.updateSettings { it.copy(language = lang) } },
        )
      }

      GameMode.GAMEPLAY,
      GameMode.STORY,
      GameMode.PAUSED,
      GameMode.ENDING_CHOICE,
      -> {
        HorizontalGameplayShell(
          state = state,
          onAim = vm::aimFlashlightAt,
          onPrimaryClick = vm::triggerInteractOrUse,
          onSecondaryClick = vm::toggleVeil,
          onScrollHotbar = vm::cycleHotbar,
          onReportDevice = vm::reportInputDevice,
          onMove = { dx, dy ->
            vm.reportInputDevice(InputDeviceType.TOUCH)
            vm.setMoveInput(dx, dy)
          },
          onSprint = vm::setSprintHeld,
          onToggleVeil = vm::toggleVeil,
          onInteract = vm::triggerInteractOrUse,
          onToggleFlashlight = vm::toggleFlashlight,
          onSelectSlot = vm::selectSlot,
          onPause = vm::togglePause,
          onToggleMute = vm::toggleMute,
          onOpenSettings = { vm.openSettings(true) },
        )

        if (state.mode == GameMode.STORY && state.currentDialogue != null) {
          DialogueStoryOverlay(
            node = state.currentDialogue!!,
            lang = state.settings.language,
            isIntro = state.currentDialogue!!.id.startsWith("intro_"),
            onAdvance = vm::advanceDialogue,
            onSkip = vm::skipStory,
          )
        }

        if (state.mode == GameMode.PAUSED && !state.showSettingsModal && !state.showInfoModal) {
          PauseDossierOverlay(
            state = state,
            onResume = vm::togglePause,
            onOpenSettings = { vm.openSettings(true) },
            onOpenInfo = { vm.openInfo(true) },
            onRetryCheckpoint = vm::continueFromCheckpoint,
            onRestartCase = vm::startNewGame,
          )
        }

        if (state.mode == GameMode.ENDING_CHOICE) {
          EndingChoiceOverlay(
            state = state,
            onChooseA = { vm.chooseEnding(endingA = true) },
            onChooseB = { vm.chooseEnding(endingA = false) },
          )
        }
      }

      GameMode.ENDING_A -> EndingScreen(isEndingA = true, state = state, onRestart = vm::startNewGame)
      GameMode.ENDING_B -> EndingScreen(isEndingA = false, state = state, onRestart = vm::startNewGame)
      GameMode.GAME_OVER -> {
        GameOverOverlay(
          state = state,
          onRetryCheckpoint = vm::continueFromCheckpoint,
          onRestartCase = vm::startNewGame,
        )
      }
    }

    if (state.showSettingsModal) {
      SettingsOverlay(
        settings = state.settings,
        displayRefreshHz = state.displayRefreshHz,
        onUpdate = vm::updateSettings,
        onClose = { vm.openSettings(false) },
      )
    }

    if (state.showInfoModal) {
      InfoOverlay(
        lang = state.settings.language,
        onClose = { vm.openInfo(false) },
      )
    }
  }
}

@Composable
private fun HorizontalGameplayShell(
  state: GameUiState,
  onAim: (Float, Float) -> Unit,
  onPrimaryClick: () -> Unit,
  onSecondaryClick: () -> Unit,
  onScrollHotbar: (Int) -> Unit,
  onReportDevice: (InputDeviceType) -> Unit,
  onMove: (Float, Float) -> Unit,
  onSprint: (Boolean) -> Unit,
  onToggleVeil: () -> Unit,
  onInteract: () -> Unit,
  onToggleFlashlight: () -> Unit,
  onSelectSlot: (HotbarItem) -> Unit,
  onPause: () -> Unit,
  onToggleMute: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val lang = state.settings.language
  val showTouchOverlay = when (state.settings.controlsMode) {
    ControlsVisibilityMode.ALWAYS -> true
    ControlsVisibilityMode.HIDE -> false
    ControlsVisibilityMode.AUTO -> state.activeInputDevice == InputDeviceType.TOUCH
  }

  Box(modifier = Modifier.fillMaxSize().background(NoirCarbon)) {
    GameCanvas(
      state = state,
      onAimAtWorld = onAim,
      onPrimaryClick = onPrimaryClick,
      onSecondaryClick = onSecondaryClick,
      onScrollHotbar = onScrollHotbar,
      onReportDevice = onReportDevice,
      modifier = Modifier.fillMaxSize(),
    )

    TopHudBar(
      state = state,
      onPause = onPause,
      onToggleMute = onToggleMute,
      onOpenSettings = onOpenSettings,
      modifier = Modifier
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars),
    )

    // Floating interaction prompt / checkpoint toast near bottom center above hotbar
    if (state.activePrompt != null || state.checkpointToast != null) {
      val msg = state.activePrompt ?: state.checkpointToast ?: ""
      val keyHint = when (state.activeInputDevice) {
        InputDeviceType.GAMEPAD -> "[A]"
        InputDeviceType.KEYBOARD_MOUSE -> "[E]"
        InputDeviceType.TOUCH -> "[${Localization.ui(lang, "use")}]"
      }
      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(bottom = 64.dp)
          .background(NoirSlate.copy(alpha = 0.92f), RoundedCornerShape(4.dp))
          .border(1.dp, if (state.activePrompt != null) NoirAmber else NoirRift, RoundedCornerShape(4.dp))
          .clickable(enabled = state.activePrompt != null) { onInteract() }
          .padding(horizontal = 14.dp, vertical = 6.dp),
      ) {
        Text(
          text = if (state.activePrompt != null) "$keyHint $msg" else msg,
          style = MaterialTheme.typography.bodyMedium,
          color = NoirParchment,
        )
      }
    }

    HotbarRow(
      state = state,
      onSelectSlot = onSelectSlot,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(bottom = 8.dp),
    )

    if (showTouchOverlay) {
      VirtualThumbstick(
        onMoveVector = onMove,
        modifier = Modifier
          .align(Alignment.BottomStart)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(14.dp),
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(14.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ActionCircleButton(
            label = Localization.ui(lang, "light"),
            icon = Icons.Filled.FlashlightOn,
            active = state.flashlightOn,
            accent = NoirAmber,
            onClick = onToggleFlashlight,
            testTag = "btn_flashlight",
          )
          ActionCircleButton(
            label = Localization.ui(lang, "veil"),
            icon = Icons.Filled.Visibility,
            active = state.veilActive,
            accent = NoirRift,
            onClick = onToggleVeil,
            testTag = "btn_veil_toggle",
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          SprintHoldButton(
            label = Localization.ui(lang, "sprint"),
            active = state.isSprinting,
            onSprintChanged = onSprint,
          )
          ActionCircleButton(
            label = if (state.activePrompt != null) Localization.ui(lang, "use") else if (state.activeSlot == HotbarItem.CHALK) Localization.ui(lang, "seal") else Localization.ui(lang, "use"),
            icon = Icons.Filled.TouchApp,
            active = state.activePrompt != null,
            accent = NoirAmber,
            onClick = onInteract,
            testTag = "btn_interact",
            sizeDp = 58,
          )
        }
      }
    }
  }
}
