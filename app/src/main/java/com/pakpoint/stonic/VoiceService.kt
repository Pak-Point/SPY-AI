package com.pakpoint.stonic

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceService : Service(), RecognitionListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var restarting = false

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "STONIC voice assistant", NotificationManager.IMPORTANCE_LOW)
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL)
            else @Suppress("DEPRECATION") Notification.Builder(this)
        builder.setContentTitle("STONIC is active")
            .setContentText("Voice assistant is listening while this service is active")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
        startForeground(1001, builder.build())
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale("ur", "PK")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Speech recognition is not available on this device.")
            stopSelf()
            return START_NOT_STICKY
        }
        running = true
        startRecognition()
        return START_NOT_STICKY
    }

    private fun startRecognition() {
        if (!running || restarting) return
        restarting = true
        handler.postDelayed({
            restarting = false
            if (!running) return@postDelayed
            try {
                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(this).also {
                    it.setRecognitionListener(this)
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                recognizer?.startListening(intent)
            } catch (_: Exception) {
                scheduleRestart()
            }
        }, 350)
    }

    private fun scheduleRestart() {
        if (running) handler.postDelayed({ startRecognition() }, 900)
    }

    override fun onResults(results: android.os.Bundle?) {
        val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
        if (heard.isNotBlank()) handleCommand(heard)
        scheduleRestart()
    }

    override fun onError(error: Int) { scheduleRestart() }
    override fun onReadyForSpeech(params: android.os.Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: android.os.Bundle?) {}
    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}

    private fun handleCommand(raw: String) {
        val command = raw.lowercase(Locale.ROOT)
        when {
            command.contains("camera") || command.contains("کیمرہ") -> {
                speak("کیمرہ کھول رہا ہوں")
                launch(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
            }
            command.contains("settings") || command.contains("سیٹنگ") -> {
                speak("سیٹنگز کھول رہا ہوں")
                launch(android.provider.Settings.ACTION_SETTINGS)
            }
            command.contains("stop listening") || command.contains("بند") -> {
                speak("ٹھیک ہے، بند کر رہا ہوں")
                stopSelf()
            }
            command.contains("hello") || command.contains("السلام") || command.contains("ہیلو") -> {
                speak("السلام علیکم، میں اسٹونک ہوں۔ بتائیے کیا مدد کروں؟")
            }
            else -> speak("میں نے سنا: $raw۔ ابھی یہ کمانڈ دستیاب نہیں۔")
        }
    }

    private fun launch(action: String) {
        try { startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (_: Exception) { speak("یہ فیچر اس فون پر دستیاب نہیں۔") }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "stonic_reply")
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    companion object { private const val CHANNEL = "stonic_voice" }
}
