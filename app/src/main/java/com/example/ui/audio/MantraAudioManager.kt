package com.example.ui.audio

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.domain.data.DevotionalMantra
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

enum class MantraAudioState {
  IDLE,
  LOADING,
  PLAYING,
  PAUSED,
  ERROR,
}

data class MantraAudioStatus(
  val activeMantraId: String? = null,
  val state: MantraAudioState = MantraAudioState.IDLE,
  val progress: Float = 0f,
  val currentPositionMs: Int = 0,
  val durationMs: Int = 0,
  val repeatCount: Int = 1, // Target repeats: 1, 3, or 11
  val currentIteration: Int = 1, // Current cycle 1..repeatCount
  val errorMessage: String? = null,
)

/**
 * Centralized audio manager and hook for Devotional Mantras.
 * Enforces single active playback, safe asset resolution, auto-pause on page/tab exit,
 * repeat cycles (1x, 3x, 11x), and completion reset.
 */
class MantraAudioManager private constructor(private val appContext: Context) {

  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private var mediaPlayer: MediaPlayer? = null
  private var tickerJob: Job? = null

  private val _status = MutableStateFlow(MantraAudioStatus())
  val status: StateFlow<MantraAudioStatus> = _status.asStateFlow()

  private var activeMantra: DevotionalMantra? = null

  companion object {
    @Volatile
    private var INSTANCE: MantraAudioManager? = null

    fun getInstance(context: Context): MantraAudioManager {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: MantraAudioManager(context.applicationContext).also { INSTANCE = it }
      }
    }

    /**
     * Checks if the given audio asset file exists and can be opened safely.
     * Prevents UI crashes and allows conditional rendering of audio action buttons.
     */
    fun hasAudioFile(context: Context, audioSrc: String?): Boolean {
      if (audioSrc.isNullOrBlank()) return false
      val cleanPath = audioSrc.trimStart('/')
      return try {
        context.assets.open(cleanPath).use { }
        true
      } catch (_: Exception) {
        false
      }
    }
  }

  fun play(mantra: DevotionalMantra, repeatTarget: Int = _status.value.repeatCount) {
    if (mantra.audioSrc.isNullOrBlank()) return

    // If currently paused on the exact same mantra, resume playback
    if (_status.value.activeMantraId == mantra.id && _status.value.state == MantraAudioState.PAUSED) {
      resume()
      return
    }

    // If currently playing the same mantra, pause it (toggle behavior)
    if (_status.value.activeMantraId == mantra.id && _status.value.state == MantraAudioState.PLAYING) {
      pause()
      return
    }

    // Stop and reset any ongoing playback from another mantra
    stopInternal(resetStatus = false)

    activeMantra = mantra
    _status.value = _status.value.copy(
      activeMantraId = mantra.id,
      state = MantraAudioState.LOADING,
      progress = 0f,
      currentPositionMs = 0,
      durationMs = 0,
      repeatCount = repeatTarget,
      currentIteration = 1,
      errorMessage = null,
    )

    scope.launch {
      startPlayback(mantra, iteration = 1, repeatTarget = repeatTarget)
    }
  }

  private fun startPlayback(mantra: DevotionalMantra, iteration: Int, repeatTarget: Int) {
    val cleanPath = mantra.audioSrc?.trimStart('/') ?: return
    try {
      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )
      }
      mediaPlayer = player

      try {
        val afd: AssetFileDescriptor = appContext.assets.openFd(cleanPath)
        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
      } catch (_: Exception) {
        // Fallback for compressed assets or environment without AssetFileDescriptor
        val tempFile = File(appContext.cacheDir, File(cleanPath).name)
        if (!tempFile.exists() || tempFile.length() == 0L) {
          appContext.assets.open(cleanPath).use { input ->
            tempFile.outputStream().use { output -> input.copyTo(output) }
          }
        }
        player.setDataSource(tempFile.absolutePath)
      }

      player.setOnPreparedListener { mp ->
        if (activeMantra?.id != mantra.id) {
          mp.release()
          return@setOnPreparedListener
        }
        val duration = mp.duration.coerceAtLeast(1)
        _status.value = _status.value.copy(
          state = MantraAudioState.PLAYING,
          durationMs = duration,
          currentIteration = iteration,
          repeatCount = repeatTarget,
        )
        mp.start()
        startTicker()
      }

      player.setOnCompletionListener { mp ->
        stopTicker()
        if (iteration < repeatTarget && activeMantra?.id == mantra.id) {
          // Play next repetition cycle
          val nextIter = iteration + 1
          _status.value = _status.value.copy(
            currentIteration = nextIter,
            progress = 0f,
            currentPositionMs = 0,
          )
          mp.seekTo(0)
          mp.start()
          startTicker()
        } else {
          // All repetitions finished: reset state and icons cleanly
          reset()
        }
      }

      player.setOnErrorListener { mp, _, _ ->
        stopTicker()
        runCatching {
          mp.reset()
          mp.release()
        }
        mediaPlayer = null
        _status.value = MantraAudioStatus(errorMessage = "অডিও চালানো সম্ভব হয়নি")
        true
      }

      player.prepareAsync()
    } catch (e: Exception) {
      stopTicker()
      mediaPlayer?.release()
      mediaPlayer = null
      _status.value = MantraAudioStatus(errorMessage = e.message ?: "অডিও লোড ত্রুটি")
    }
  }

  fun pause() {
    val player = mediaPlayer ?: return
    if (player.isPlaying) {
      player.pause()
      stopTicker()
      _status.value = _status.value.copy(state = MantraAudioState.PAUSED)
    }
  }

  fun resume() {
    val player = mediaPlayer ?: return
    if (_status.value.state == MantraAudioState.PAUSED) {
      player.start()
      _status.value = _status.value.copy(state = MantraAudioState.PLAYING)
      startTicker()
    }
  }

  fun stop() {
    stopInternal(resetStatus = true)
  }

  fun setRepeatCount(count: Int) {
    val validCount = if (count in listOf(1, 3, 11)) count else 1
    _status.value = _status.value.copy(repeatCount = validCount)
  }

  fun seekTo(fraction: Float) {
    val player = mediaPlayer ?: return
    val duration = _status.value.durationMs
    if (duration > 0) {
      val targetMs = (duration * fraction.coerceIn(0f, 1f)).toInt()
      player.seekTo(targetMs)
      _status.value = _status.value.copy(
        progress = fraction.coerceIn(0f, 1f),
        currentPositionMs = targetMs,
      )
    }
  }

  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob = scope.launch {
      while (isActive) {
        val player = mediaPlayer
        if (player != null && player.isPlaying) {
          val cur = player.currentPosition
          val dur = player.duration.coerceAtLeast(1)
          val frac = (cur.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
          _status.value = _status.value.copy(
            progress = frac,
            currentPositionMs = cur,
            durationMs = dur,
          )
        }
        delay(120)
      }
    }
  }

  private fun stopTicker() {
    tickerJob?.cancel()
    tickerJob = null
  }

  private fun stopInternal(resetStatus: Boolean) {
    stopTicker()
    mediaPlayer?.let { player ->
      runCatching {
        if (player.isPlaying) {
          player.stop()
        }
        player.reset()
        player.release()
      }
    }
    mediaPlayer = null
    if (resetStatus) {
      activeMantra = null
      _status.value = MantraAudioStatus(repeatCount = _status.value.repeatCount)
    }
  }

  fun reset() {
    stopInternal(resetStatus = true)
  }

  fun release() {
    stopInternal(resetStatus = true)
  }
}

/**
 * Composable hook providing the central MantraAudioManager instance,
 * automatically handling lifecycle-based auto-pausing when app is paused/stopped.
 */
@Composable
fun rememberMantraAudioManager(): MantraAudioManager {
  val context = LocalContext.current
  val manager = remember { MantraAudioManager.getInstance(context) }
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
        manager.pause()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  return manager
}
