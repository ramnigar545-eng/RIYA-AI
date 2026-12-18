package com.yasinxpertz.riyaai

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var moodText: TextView
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    private val moods = arrayOf(
        "😊 Happy", "😂 Laughing", "❤️ Love", "🥰 Sweet",
        "🙈 Shy", "😢 Sad", "😠 Angry", "🤩 Excited",
        "😴 Sleepy", "😲 Surprised", "😎 Confident",
        "🤔 Thinking", "🥹 Emotional", "😌 Calm", "😜 Playful"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUI()
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
        }
    }

    private fun buildUI() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 35, 24, 24)
            setBackgroundColor(Color.rgb(15, 12, 30))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val title = TextView(this).apply {
            text = "RIYA AI"
            textSize = 34f
            setTextColor(Color.rgb(205, 155, 255))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Your Personal AI Assistant"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        moodText = TextView(this).apply {
            text = "Current Mood: 😊 Happy"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 35, 10, 20)
        }

        status = TextView(this).apply {
            text = "Hello! I am Riya. Ready to talk."
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 25)
        }

        val moodButton = makeButton("CHOOSE MOOD")
        moodButton.setOnClickListener { chooseMood() }

        val voiceButton = makeButton("🎤 START HINDI VOICE")
        voiceButton.setOnClickListener { startVoice() }

        val speakButton = makeButton("🔊 RIYA SPEAK")
        speakButton.setOnClickListener {
            speak("Namaste! Main Riya hoon. Aap mujhse Hindi mein baat kar sakte hain.")
        }

        content.addView(title)
        content.addView(subtitle)
        content.addView(moodText)
        content.addView(status)
        content.addView(moodButton)
        content.addView(voiceButton)
        content.addView(speakButton)

        val credit = TextView(this).apply {
            text = "\nMade by Yasin Xpertz"
            textSize = 13f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }
        content.addView(credit)

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(105, 55, 160))
            isAllCaps = false
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            p.setMargins(0, 12, 0, 12)
            layoutParams = p
        }
    }

    private fun chooseMood() {
        AlertDialog.Builder(this)
            .setTitle("Choose Riya's Mood")
            .setItems(moods) { _, which ->
                moodText.text = "Current Mood: ${moods[which]}"
                status.text = "Riya ka mood ${moods[which]} set hua."
            }
            .show()
    }

    private fun startVoice() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition is not available on this phone."
            return
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 101
            )
            return
        }

        try {
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                recognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        status.text = "Riya sun rahi hai... Boliye!"
                    }

                    override fun onBeginningOfSpeech() {
                        status.text = "Aapki baat sun rahi hoon..."
                    }

                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        status.text = "Aapki baat process ho rahi hai..."
                    }

                    override fun onError(error: Int) {
                        status.text = "Voice error: $error. Dobara try karein."
                    }

                    override fun onResults(results: Bundle?) {
                        val words = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )
                        val spoken = words?.firstOrNull()
                        status.text = if (spoken != null) {
                            "Aapne kaha:\n$spoken"
                        } else {
                            "Awaaz samajh nahi aayi. Dobara boliye."
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            }

            recognizer?.startListening(intent)
        } catch (e: Exception) {
            status.text = "Voice start nahi ho payi: ${e.message}"
        }
    }

    private fun speak(message: String) {
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "riya_voice")
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoice()
        } else {
            status.text = "Voice chalane ke liye microphone permission zaroori hai."
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
