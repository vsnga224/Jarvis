package com.jarvis.assistant

import android.app.*
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.app.NotificationCompat
import org.vosk.Recognizer
import org.vosk.android.StorageService
import java.util.Locale

class JarvisService : Service() {
    private var recognizer: Recognizer? = null
    private lateinit var tts: TextToSpeech
    private var isRunning = false
    private var isWaitingForCommand = false
    private var listeningThread: Thread? = null

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts.language = Locale.US }
        
        // Vosk Model Load
        StorageService.unpack(this, "vosk-model-small-en-us", "model", 
            { model -> 
                recognizer = Recognizer(model, 16000f) 
                Log.d("JARVIS", "Vosk Ready")
            }, 
            { e -> Log.e("JARVIS", "Vosk fail", e) }
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, buildNotification())
        if (!isRunning) { 
            isRunning = true
            speak("Jarvis online.")
            startListening()
        }
        return START_STICKY
    }

    private fun startListening() {
        listeningThread = Thread {
            val bufferSize = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val recorder = AudioRecord(MediaRecorder.AudioSource.MIC, 16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize)
            if (recorder.state != AudioRecord.STATE_INITIALIZED) return@Thread
            
            recorder.startRecording()
            val buffer = ByteArray(bufferSize)

            while (isRunning) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    recognizer?.let { rec ->
                        if (rec.acceptWaveForm(buffer, read)) {
                            val text = rec.result.replace("{\"text\" : \"", "").replace("\"}", "").lowercase()
                            
                            if (text.isNotBlank()) {
                                if (isWaitingForCommand) {
                                    // Command mil gayi
                                    CommandProcessor(this, ::speak).handle(text)
                                    isWaitingForCommand = false
                                } else {
                                    // Wake word check
                                    if (text.contains("jarvis") || text.contains("jervis")) {
                                        speak("Yes boss?")
                                        isWaitingForCommand = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
            recorder.stop()
            recorder.release()
        }
        listeningThread?.start()
    }

    private fun speak(msg: String) { tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "jarvis") }
    
    private fun buildNotification(): Notification {
        val channelId = "jarvis_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(channelId, "Jarvis", NotificationManager.IMPORTANCE_LOW))
        }
        return NotificationCompat.Builder(this, channelId).setContentTitle("Jarvis active").setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
    }

    override fun onDestroy() { 
        isRunning = false
        listeningThread?.interrupt()
        tts.shutdown()
        super.onDestroy() 
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
