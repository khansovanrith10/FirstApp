package com.example.firstapp.View

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.firstapp.MainActivity
import com.example.firstapp.R

class LoadingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_loading)
        val targetActivityName = intent.getStringExtra("target_activity")
        val targetClass = if (targetActivityName != null) {
            Class.forName(targetActivityName)
        } else {
            MainActivity::class.java
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val routeNext = Intent(this, targetClass)
            startActivity(routeNext)
            finish()
        }, 2000)
    }
}