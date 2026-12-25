package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural Android AudioTrack engine featuring:
 * - Adaptive dark noir soundtrack (D-minor drone, melancholy celesta arpeggio, tension strings, hunt pulse)
 * - Dynamic rain loop, lighter click, chalk draw, veil shift, recorder static, heartbeat & jumpscare sting
 * - Separate Music / SFX volume mixing & instant mute
 */
class NoirAudioEngine(private val scope: CoroutineScope) {
  private val sampleRate = 22050
  @Volatile private var muted = false
  @Volatile private var musicVolume = 0.75f
  @Volatile private var sfxVolume = 0.85f
  @Volatile private var started = false
  @Volatile private var heartbeatIntensity = 0f
  @Volatile private var veilActive = false
  @Volatile private var tensionLevel = 0.2f
  @Volatile private var hunting = false
  private var rainJob: Job? = null
  private var musicJob: Job? = null
  private var heartbeatJob: Job? = null

  fun startIfNeeded() {
    if (started) return
    started = true
    rainJob = scope.launch(Dispatchers.IO) { runRainLoop() }
    musicJob = scope.launch(Dispatchers.IO) { runAdaptiveMusicLoop() }
    heartbeatJob = scope.launch(Dispatchers.IO) { runHeartbeatLoop() }
  }

  fun applyAudioSettings(isMuted: Boolean, musicVol: Float, sfxVol: Float) {
    muted = isMuted
    musicVolume = musicVol.coerceIn(0f, 1f)
    sfxVolume = sfxVol.coerceIn(0f, 1f)
  }

  fun updateAtmosphere(heartbeat: Float, veil: Boolean, tension: Float, isHunting: Boolean) {
    heartbeatIntensity = heartbeat.coerceIn(0f, 1f)
    veilActive = veil
    tensionLevel = tension.coerceIn(0f, 1f)
    hunting = isHunting
  }

  fun playLighterClick() {
    if (muted || !started || sfxVolume <= 0.01f) return
    scope.launch(Dispatchers.IO) {
      val len = (sampleRate * 0.14f).toInt()
      val pcm = ShortArray(len)
      for (i in 0 until len) {
        val t = i.toFloat() / sampleRate
        val click = if (t < 0.025f) sin(2.0 * PI * 1850 * t) * exp(-t * 140.0) else 0.0
        val spark = if (t in 0.02f..0.11f) (Random.nextDouble() * 2 - 1) * exp(-(t - 0.02) * 32.0) * 0.45 else 0.0
        pcm[i] = ((click * 0.7 + spark) * Short.MAX_VALUE * 0.5 * sfxVolume).toInt().coerceIn(-32767, 32767).toShort()
      }
      playOneShot(pcm)
    }
  }

  fun playChalkDraw() {
    if (muted || !started || sfxVolume <= 0.01f) return
    scope.launch(Dispatchers.IO) {
      val len = (sampleRate * 0.36f).toInt()
      val pcm = ShortArray(len)
      var prev = 0.0
      for (i in 0 until len) {
        val t = i.toFloat() / sampleRate
        val env = sin(PI * (i.toDouble() / len))
        val raw = Random.nextDouble() * 2 - 1
        val filtered = raw - prev * 0.72
        prev = raw
        val grit = sin(2.0 * PI * (310 + 180 * t) * t) * 0.18
        pcm[i] = (((filtered * 0.42) + grit) * env * Short.MAX_VALUE * 0.36 * sfxVolume).toInt().coerceIn(-32767, 32767).toShort()
      }
      playOneShot(pcm)
    }
  }

  fun playVeilShift(entering: Boolean) {
    if (muted || !started || sfxVolume <= 0.01f) return
    scope.launch(Dispatchers.IO) {
      val len = (sampleRate * 0.45f).toInt()
      val pcm = ShortArray(len)
      val f0 = if (entering) 190.0 else 95.0
      val f1 = if (entering) 72.0 else 185.0
      var phase = 0.0
      for (i in 0 until len) {
        val u = i.toDouble() / len
        val freq = f0 + (f1 - f0) * u
        phase += 2.0 * PI * freq / sampleRate
        val env = sin(PI * u)
        val tone = sin(phase) * 0.55 + sin(phase * 1.498) * 0.25 + (Random.nextDouble() * 2 - 1) * 0.12
        pcm[i] = (tone * env * Short.MAX_VALUE * 0.45 * sfxVolume).toInt().coerceIn(-32767, 32767).toShort()
      }
      playOneShot(pcm)
    }
  }

  fun playJumpscareSting() {
    if (muted || !started || sfxVolume <= 0.01f) return
    scope.launch(Dispatchers.IO) {
      val len = (sampleRate * 0.65f).toInt()
      val pcm = ShortArray(len)
      for (i in 0 until len) {
        val t = i.toDouble() / sampleRate
        val env = exp(-t * 3.8)
        val dissonant = sin(2 * PI * 110 * t) * 0.45 +
          sin(2 * PI * 156 * t) * 0.35 +
          sin(2 * PI * 412 * t) * 0.25 +
          (Random.nextDouble() * 2 - 1) * 0.25
        pcm[i] = (dissonant * env * Short.MAX_VALUE * 0.65 * sfxVolume).toInt().coerceIn(-32767, 32767).toShort()
      }
      playOneShot(pcm)
    }
  }

  fun playRecorderStatic() {
    if (muted || !started || sfxVolume <= 0.01f) return
    scope.launch(Dispatchers.IO) {
      val len = (sampleRate * 0.8f).toInt()
      val pcm = ShortArray(len)
      for (i in 0 until len) {
        val t = i.toDouble() / sampleRate
        val env = sin(PI * (i.toDouble() / len))
        val hum = sin(2 * PI * 240 * t) * 0.25 + (Random.nextDouble() * 2 - 1) * 0.38
        pcm[i] = (hum * env * Short.MAX_VALUE * 0.30 * sfxVolume).toInt().coerceIn(-32767, 32767).toShort()
      }
      playOneShot(pcm)
    }
  }

  /**
   * Adaptive noir score in D minor / Phrygian:
   * - Low bowed cello drone shifts between D2, Bb1, G1, A1
   * - Melancholy noir celesta bell notes weave above during calm exploration
   * - Tritone dissonant overtones + pulsing bass ostinato fade in during STALKING/HUNTING
   */
  private suspend fun runAdaptiveMusicLoop() {
    val chunk = 4096
    val track = buildStreamTrack(chunk) ?: return
    val buffer = ShortArray(chunk)
    // D2, Bb1, G1, A1 root progression
    val roots = doubleArrayOf(73.42, 58.27, 49.0, 55.0)
    // D-minor / Phrygian noir motif (D4, F4, E4, Eb4, A3, C4, Bb3, A3)
    val motif = doubleArrayOf(293.66, 349.23, 329.63, 311.13, 220.0, 261.63, 233.08, 220.0)
    var sampleIdx = 0L
    var notePhase = 0.0
    var dronePhase1 = 0.0
    var dronePhase2 = 0.0
    var tritonePhase = 0.0

    try {
      track.play()
      while (scope.isActive) {
        if (muted || musicVolume <= 0.01f) {
          buffer.fill(0)
          track.write(buffer, 0, chunk)
          delay(120)
          continue
        }
        val gain = 0.16 * musicVolume
        val veilDetune = if (veilActive) 1.035 else 1.0
        val ten = tensionLevel
        val isHunt = hunting

        for (i in 0 until chunk) {
          val tSec = sampleIdx.toDouble() / sampleRate
          val bar = ((tSec / 4.0).toInt()) % roots.size
          val root = roots[bar] * veilDetune

          dronePhase1 += 2.0 * PI * root / sampleRate
          dronePhase2 += 2.0 * PI * (root * 1.498) / sampleRate
          tritonePhase += 2.0 * PI * (root * 2.828) / sampleRate // Devil's tritone when tense!

          val drone = sin(dronePhase1) * 0.45 + sin(dronePhase2) * 0.22 +
            sin(tritonePhase) * (0.04 + ten * 0.22)

          // Sparse noir piano/celesta bell note every 1.0s (or 0.5s during hunt)
          val beatPeriod = if (isHunt) 0.5 else 1.0
          val beatPos = tSec % beatPeriod
          val noteIdx = ((tSec / beatPeriod).toInt()) % motif.size
          val noteFreq = motif[noteIdx] * veilDetune
          notePhase += 2.0 * PI * noteFreq / sampleRate
          val bellEnv = exp(-beatPos * (if (isHunt) 5.5 else 2.2))
          val bell = (sin(notePhase) * 0.6 + sin(notePhase * 2.0) * 0.18) * bellEnv * (0.38 + if (veilActive) 0.15 else 0.0)

          // Pulsing sub-bass chase ostinato during HUNTING
          val huntPulse = if (isHunt) {
            val env = exp(-(tSec % 0.25) * 14.0)
            sin(2.0 * PI * 48.0 * tSec) * env * 0.55
          } else {
            0.0
          }

          val mixed = (drone * 0.68 + bell * 0.62 + huntPulse) * gain
          buffer[i] = (mixed * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
          sampleIdx++
        }
        track.write(buffer, 0, chunk)
      }
    } catch (_: Throwable) {
    } finally {
      runCatching { track.stop(); track.release() }
    }
  }

  private suspend fun runRainLoop() {
    val chunk = 4096
    val track = buildStreamTrack(chunk) ?: return
    val buffer = ShortArray(chunk)
    var lp = 0.0
    try {
      track.play()
      while (scope.isActive) {
        if (muted || sfxVolume <= 0.01f) {
          buffer.fill(0)
          track.write(buffer, 0, chunk)
          delay(120)
          continue
        }
        val gain = (if (veilActive) 0.09 else 0.055) * sfxVolume
        for (i in 0 until chunk) {
          val white = Random.nextDouble() * 2 - 1
          lp = lp * 0.86 + white * 0.14
          val veilHum = if (veilActive) sin(2.0 * PI * 64.0 * i / sampleRate) * 0.18 else 0.0
          buffer[i] = ((lp * 0.85 + veilHum) * Short.MAX_VALUE * gain).toInt().coerceIn(-32767, 32767).toShort()
        }
        track.write(buffer, 0, chunk)
      }
    } catch (_: Throwable) {
    } finally {
      runCatching { track.stop(); track.release() }
    }
  }

  private suspend fun runHeartbeatLoop() {
    while (scope.isActive) {
      val intensity = heartbeatIntensity
      if (muted || sfxVolume <= 0.01f || intensity < 0.14f) {
        delay(250)
        continue
      }
      playHeartbeatPulse(intensity)
      val pauseMs = (960L - (intensity * 540L)).toLong().coerceIn(320L, 1000L)
      delay(pauseMs)
    }
  }

  private fun playHeartbeatPulse(intensity: Float) {
    val len = (sampleRate * 0.34f).toInt()
    val pcm = ShortArray(len)
    for (i in 0 until len) {
      val t = i.toDouble() / sampleRate
      val beat1 = if (t < 0.12) sin(2 * PI * 54 * t) * exp(-t * 24.0) else 0.0
      val beat2 = if (t > 0.15 && t < 0.30) {
        val dt = t - 0.15
        sin(2 * PI * 48 * dt) * exp(-dt * 26.0) * 0.72
      } else {
        0.0
      }
      val sample = (beat1 + beat2) * intensity * 0.55 * sfxVolume * Short.MAX_VALUE
      pcm[i] = sample.toInt().coerceIn(-32767, 32767).toShort()
    }
    playOneShot(pcm)
  }

  private fun buildStreamTrack(chunk: Int): AudioTrack? {
    val minBuf = AudioTrack.getMinBufferSize(
      sampleRate,
      AudioFormat.CHANNEL_OUT_MONO,
      AudioFormat.ENCODING_PCM_16BIT,
    )
    return try {
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build(),
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build(),
        )
        .setBufferSizeInBytes(maxOf(minBuf, chunk * 2))
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()
    } catch (_: Throwable) {
      null
    }
  }

  private fun playOneShot(pcm: ShortArray) {
    val track = try {
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build(),
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build(),
        )
        .setBufferSizeInBytes(pcm.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()
    } catch (_: Throwable) {
      return
    }
    try {
      track.write(pcm, 0, pcm.size)
      track.play()
      Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
    } catch (_: Throwable) {
    } finally {
      runCatching { track.stop(); track.release() }
    }
  }

  fun release() {
    rainJob?.cancel()
    musicJob?.cancel()
    heartbeatJob?.cancel()
  }
}
