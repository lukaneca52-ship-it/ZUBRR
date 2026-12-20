package com.zubrrp.launcher
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
class MainActivity : AppCompatActivity() {
    private val SERVER_IP = "147.185.221.221"
    private val SERVER_PORT = 14806
    private val GAME_PACKAGE = "com.rockstargames.gtasa"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val etNickname = findViewById<EditText>(R.id.etNickname)
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        val prefs = getSharedPreferences("zubr_prefs", MODE_PRIVATE)
        etNickname.setText(prefs.getString("nickname", ""))
        btnPlay.setOnClickListener {
            val nick = etNickname.text.toString().trim()
            if (!nick.contains("_") || nick.length < 5) {
                Toast.makeText(this, "Введите ник в формате Имя_Фамилия!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString("nickname", nick).apply()
            try {
                val dir = File(Environment.getExternalStorageDirectory(), "Android/data/$GAME_PACKAGE/files/SAMP")
                if (!dir.exists()) dir.mkdirs()
                File(dir, "settings.ini").writeText("[client]\nname = $nick\nhost = $SERVER_IP\nport = $SERVER_PORT")
            } catch (_: Exception) {}
            val intent = packageManager.getLaunchIntentForPackage(GAME_PACKAGE)
            if (intent != null) {
                intent.putExtra("host", SERVER_IP)
                intent.putExtra("port", SERVER_PORT)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Клиент игры не установлен!", Toast.LENGTH_LONG).show()
            }
        }
    }
}
