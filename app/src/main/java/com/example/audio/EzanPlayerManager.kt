package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import com.example.R
import com.example.model.EzanSourceOption
import com.example.model.LockScreenSettings
import java.io.File
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class EzanPlaybackState(
  val isPlaying: Boolean = false,
  val activePrayerName: String = "",
  val volume: Float = 0.85f,
  val errorNote: String? = null,
)

/**
 * Coordinates Ezan playback across background prayer alerts and UI test controls.
 * Playback status intentionally remains generic ("Ezan Okunuyor") with prayer name,
 * volume control, and stop/mute button — never displaying location/reciter-specific
 * "Okunuyor" titles.
 */
object EzanPlayerManager {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val _state = MutableStateFlow(EzanPlaybackState())
  val state: StateFlow<EzanPlaybackState> = _state.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var synthJob: Job? = null
  private var activeAudioTrack: AudioTrack? = null

  @Volatile
  private var currentVolume: Float = 0.85f

  fun playEzan(
    context: Context,
    settings: LockScreenSettings,
    prayerName: String,
    onStopComplete: (() -> Unit)? = null,
  ) {
    stop()
    currentVolume = settings.ezanVolume.coerceIn(0f, 1f)
    _state.value = EzanPlaybackState(
      isPlaying = true,
      activePrayerName = prayerName,
      volume = currentVolume,
      errorNote = null,
    )

    val appContext = context.applicationContext
    val localMp3 = settings.customEzanMp3Path?.let { path -> File(path).takeIf { it.exists() && it.length() > 0 } }
    val externalUrl = settings.externalEzanUrl.trim()

    when {
      settings.ezanSourceOption == EzanSourceOption.LOCAL_MP3 && localMp3 != null -> {
        startMediaPlayerSource(appContext, localMp3.absolutePath, onStopComplete)
      }
      settings.ezanSourceOption == EzanSourceOption.EXTERNAL_AUDIO_URL && externalUrl.isNotEmpty() -> {
        startMediaPlayerSource(appContext, externalUrl, onStopComplete)
      }
      else -> {
        startRawResource(appContext, R.raw.ezan_sesi, onStopComplete)
      }
    }
  }

  fun setVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    currentVolume = clamped
    _state.value = _state.value.copy(volume = clamped)
    runCatching { mediaPlayer?.setVolume(clamped, clamped) }
    runCatching {
      activeAudioTrack?.setVolume(clamped)
    }
  }

  fun stop(onStopped: (() -> Unit)? = null) {
    synthJob?.cancel()
    synthJob = null
    runCatching {
      activeAudioTrack?.pause()
      activeAudioTrack?.flush()
      activeAudioTrack?.release()
    }
    activeAudioTrack = null

    runCatching {
      mediaPlayer?.stop()
    }
    runCatching {
      mediaPlayer?.release()
    }
    mediaPlayer = null

    _state.value = _state.value.copy(
      isPlaying = false,
      errorNote = null,
    )
    onStopped?.invoke()
  }

  private fun startRawResource(
    context: Context,
    rawResId: Int,
    onStopComplete: (() -> Unit)?,
  ) {
    scope.launch(Dispatchers.Main) {
      runCatching {
        val afd = context.resources.openRawResourceFd(rawResId)
          ?: error("Raw Ezan resource could not be opened")
        val player = MediaPlayer()
        try {
          player.setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        } finally {
          runCatching { afd.close() }
        }
        player.setVolume(currentVolume, currentVolume)
        player.setOnPreparedListener { mp ->
          mp.setVolume(currentVolume, currentVolume)
          mp.start()
        }
        player.setOnCompletionListener {
          stop(onStopComplete)
        }
        player.setOnErrorListener { _, _, _ ->
          runCatching { player.release() }
          mediaPlayer = null
          startOfflineMakamChime(onStopComplete)
          true
        }
        mediaPlayer = player
        player.prepareAsync()
      }.onFailure {
        startOfflineMakamChime(onStopComplete)
      }
    }
  }

  private fun startMediaPlayerSource(
    context: Context,
    dataSource: String,
    onStopComplete: (() -> Unit)?,
  ) {
    scope.launch(Dispatchers.Main) {
      runCatching {
        val player = MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          setDataSource(dataSource)
          setVolume(currentVolume, currentVolume)
          setOnPreparedListener { mp ->
            mp.setVolume(currentVolume, currentVolume)
            mp.start()
          }
          setOnCompletionListener {
            stop(onStopComplete)
          }
          setOnErrorListener { _, _, _ ->
            // Fall back to bundled Ezan MP3 if external stream or user file fails
            runCatching { release() }
            mediaPlayer = null
            startRawResource(context, R.raw.ezan_sesi, onStopComplete)
            true
          }
          prepareAsync()
        }
        mediaPlayer = player
      }.onFailure {
        startRawResource(context, R.raw.ezan_sesi, onStopComplete)
      }
    }
  }

  private fun startOfflineMakamChime(onStopComplete: (() -> Unit)?) {
    synthJob = scope.launch(Dispatchers.IO) {
      val sampleRate = 22050
      // Soothing Hicaz-inspired melodic intervals (Hz, durationSec)
      val phrases = listOf(
        293.66 to 0.90, // D4
        311.13 to 0.70, // Eb4
        369.99 to 1.25, // F#4
        392.00 to 0.85, // G4
        440.00 to 1.35, // A4
        392.00 to 0.80, // G4
        369.99 to 1.10, // F#4
        311.13 to 0.75, // Eb4
        293.66 to 1.75, // D4
      )

      val minBuf = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(4096)

      val track = runCatching {
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setSampleRate(sampleRate)
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(minBuf)
          .setTransferMode(AudioTrack.MODE_STREAM)
          .build()
      }.getOrNull()

      if (track == null) {
        stop(onStopComplete)
        return@launch
      }

      activeAudioTrack = track
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
          track.setVolume(currentVolume)
        }
        track.play()

        // Repeat soothing melodic cycles a few times unless stopped
        for (cycle in 0 until 3) {
          if (!isActive) break
          for ((freq, durationSec) in phrases) {
            if (!isActive) break
            val totalSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(totalSamples)
            val attackSamples = (sampleRate * 0.08).toInt().coerceAtLeast(1)
            val releaseSamples = (sampleRate * 0.18).toInt().coerceAtLeast(1)
            for (i in 0 until totalSamples) {
              val env = when {
                i < attackSamples -> i.toDouble() / attackSamples
                i > totalSamples - releaseSamples ->
                  ((totalSamples - i).coerceAtLeast(0)).toDouble() / releaseSamples
                else -> 1.0
              }
              val t = i.toDouble() / sampleRate
              val fundamental = sin(2.0 * PI * freq * t)
              val overtone2 = 0.25 * sin(2.0 * PI * (freq * 2.0) * t)
              val overtone3 = 0.08 * sin(2.0 * PI * (freq * 3.0) * t)
              val sample = (fundamental + overtone2 + overtone3) * env * 0.42 * Short.MAX_VALUE
              pcm[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            if (isActive) {
              track.write(pcm, 0, pcm.size)
            }
          }
        }
      }

      if (isActive) {
        stop(onStopComplete)
      }
    }
  }
}
