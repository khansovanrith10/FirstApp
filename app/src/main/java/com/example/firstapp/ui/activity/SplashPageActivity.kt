package com.example.firstapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.MainActivity
import com.example.firstapp.R

class SplashPageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.splash_page)
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, LoadingActivity::class.java)
            intent.putExtra("target_activity", MainActivity::class.java.name)
            startActivity(intent)
            finish()
        }, 2000)
    }
}
