package com.ojasos.app.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.ojasos.app.platform.HinglishTtsEngine
import java.util.Locale
import java.util.UUID

class AndroidHinglishTtsEngine(
    private val context: Context
) : HinglishTtsEngine, TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isMuted = false
    private var pendingSpeech: Triple<String, Float, (() -> Unit)?>? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val callbacks = mutableMapOf<String, () -> Unit>()
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null

    override fun initialize() {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val engine = tts ?: return

        val enIn = Locale("en", "IN")
        val hiIn = Locale("hi", "IN")
        val result = engine.setLanguage(enIn)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(hiIn)
        }

        val femaleVoice = engine.voices?.firstOrNull { voice ->
            !voice.isNetworkConnectionRequired &&
                (voice.locale.language == "en" || voice.locale.language == "hi") &&
                voice.name.contains("female", ignoreCase = true)
        } ?: engine.voices?.firstOrNull { voice ->
            !voice.isNetworkConnectionRequired &&
                voice.locale == enIn
        }
        if (femaleVoice != null) {
            engine.voice = femaleVoice
        }

        engine.setPitch(1.06f)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                val cb = utteranceId?.let { callbacks.remove(it) }
                if (cb != null) {
                    mainHandler.post { cb() }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                val cb = utteranceId?.let { callbacks.remove(it) }
                if (cb != null) {
                    mainHandler.post { cb() }
                }
            }
        })

        isReady = true
        pendingSpeech?.let { (text, rate, onDone) ->
            pendingSpeech = null
            speak(text, rate, onDone)
        }
    }

    override fun speak(text: String, speechRate: Float, onDone: (() -> Unit)?) {
        if (!isReady) {
            pendingSpeech = Triple(text, speechRate, onDone)
            initialize()
            return
        }
        val engine = tts ?: return
        requestAudioFocus()
        engine.setSpeechRate(speechRate)

        val utteranceId = UUID.randomUUID().toString()
        if (onDone != null) {
            callbacks[utteranceId] = onDone
        }

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, if (isMuted) 0f else 1f)
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    override fun stop() {
        callbacks.clear()
        tts?.stop()
        abandonAudioFocus()
    }

    override fun setSpeakerphone(enabled: Boolean) {
        audioManager.mode = if (enabled) AudioManager.MODE_NORMAL else AudioManager.MODE_IN_COMMUNICATION
        @Suppress("DEPRECATION")
        audioManager.isSpeakerphoneOn = enabled
    }

    override fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    override fun release() {
        stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    private fun requestAudioFocus() {
        if (focusRequest != null) return
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .build()
        focusRequest = req
        audioManager.requestAudioFocus(req)
    }

    private fun abandonAudioFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }
}
