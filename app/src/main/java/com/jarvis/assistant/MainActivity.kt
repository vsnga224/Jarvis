package com.jarvis.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private val REQ_CODE = 101
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 250, 50, 50) }
        layout.addView(TextView(this).apply { text = "JARVIS Assistant\n\nBas START dabaein aur 'Jarvis' bol kar command dein."; textSize = 18f })
        
        layout.addView(Button(this).apply { 
            text = "START JARVIS"; 
            setOnClickListener { 
                if (hasPermission()) startJarvis() else requestPermission() 
            } 
        })
        
        layout.addView(Button(this).apply { 
            text = "STOP JARVIS"; 
            setOnClickListener { 
                stopService(Intent(this@MainActivity, JarvisService::class.java)) 
            } 
        })
        setContentView(layout)
    }

    private fun hasPermission() = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    private fun requestPermission() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        ActivityCompat.requestPermissions(this, perms.toTypedArray(), REQ_CODE)
    }
    private fun startJarvis() {
        val intent = Intent(this, JarvisService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
    }
}
