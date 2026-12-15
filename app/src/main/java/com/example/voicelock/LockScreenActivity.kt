package com.example.voicelock

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LockScreenActivity : AppCompatActivity() {

    private lateinit var speech: SpeechHelper
    private lateinit var statusText: TextView
    private lateinit var pinInput: EditText
    private lateinit var savedPhrase: String
    private lateinit var savedPin: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speech = SpeechHelper(this)

        val prefs = getSharedPreferences("lock", MODE_PRIVATE)
        savedPhrase = prefs.getString("phrase", "разблокируй") ?: "разблокируй"
        savedPin = prefs.getString("pin", "1234") ?: "1234"

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 128, 64, 64)
        }

        val title = TextView(this).apply {
            text = "🔒 Заблокировано"
            textSize = 28f
        }

        statusText = TextView(this).apply {
            text = "Нажмите «Говорить» и произнесите фразу"
            textSize = 16f
        }

        val speakBtn = Button(this).apply {
            text = "🎤 Говорить"
            setOnClickListener {
                statusText.text = "Слушаю..."
                speech.startListening(
                    onResult = { text ->
                        statusText.text = "Распознано: $text"
                        if (isSimilar(text, savedPhrase)) {
                            unlock()
                        } else {
                            statusText.text = "Фраза не совпала: $text"
                        }
                    },
                    onError = { err ->
                        statusText.text = err
                    }
                )
            }
        }

        pinInput = EditText(this).apply {
            hint = "Резервный PIN"
        }

        val pinBtn = Button(this).apply {
            text = "Войти по PIN"
            setOnClickListener {
                if (pinInput.text.toString() == savedPin) {
                    unlock()
                } else {
                    statusText.text = "Неверный PIN"
                }
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(speakBtn)
        layout.addView(pinInput)
        layout.addView(pinBtn)

        setContentView(layout)
    }

    override fun onDestroy() {
        super.onDestroy()
        speech.stop()
    }

    private fun unlock() {
        speech.stop()
        finishAndRemoveTask()
    }

    private fun isSimilar(a: String, b: String): Boolean {
        val x = a.lowercase().trim().replace(Regex("[^а-яa-z0-9 ]"), "")
        val y = b.lowercase().trim().replace(Regex("[^а-яa-z0-9 ]"), "")
        if (x.contains(y) || y.contains(x)) return true
        val maxLen = maxOf(x.length, y.length)
        if (maxLen == 0) return false
        val dist = levenshtein(x, y)
        return 1.0 - dist.toDouble() / maxLen >= 0.7
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                )
            }
        }
        return dp[a.length][b.length]
    }
}
