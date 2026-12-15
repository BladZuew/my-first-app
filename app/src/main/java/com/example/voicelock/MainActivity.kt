package com.example.voicelock

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var phraseInput: EditText
    private lateinit var pinInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("lock", MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Voice Lock"
            textSize = 24f
        }

        phraseInput = EditText(this).apply {
            hint = "Фраза для разблокировки"
            setText(prefs.getString("phrase", "разблокируй"))
        }

        pinInput = EditText(this).apply {
            hint = "Резервный PIN (4 цифры)"
            setText(prefs.getString("pin", "1234"))
        }

        statusText = TextView(this).apply {
            text = "Настройте фразу и PIN, затем нажмите «Сохранить»"
        }

        val saveBtn = Button(this).apply {
            text = "Сохранить"
            setOnClickListener {
                prefs.edit()
                    .putString("phrase", phraseInput.text.toString())
                    .putString("pin", pinInput.text.toString())
                    .apply()
                statusText.text = "Сохранено"
            }
        }

        val overlayBtn = Button(this).apply {
            text = "Разрешить поверх других окон"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                        startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                                data = android.net.Uri.parse("package:$packageName")
                            }
                        )
                    } else {
                        statusText.text = "Разрешение уже есть"
                    }
                }
            }
        }

        val startServiceBtn = Button(this).apply {
            text = "Запустить службу"
            setOnClickListener {
                ContextCompat.startForegroundService(
                    this@MainActivity,
                    Intent(this@MainActivity, LockService::class.java)
                )
                statusText.text = "Служба запущена"
            }
        }

        val lockScreenBtn = Button(this).apply {
            text = "Показать экран блокировки (тест)"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, LockScreenActivity::class.java))
            }
        }

        layout.addView(title)
        layout.addView(phraseInput)
        layout.addView(pinInput)
        layout.addView(saveBtn)
        layout.addView(overlayBtn)
        layout.addView(startServiceBtn)
        layout.addView(lockScreenBtn)
        layout.addView(statusText)

        setContentView(layout)
    }
}
