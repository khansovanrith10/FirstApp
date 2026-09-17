package com.example.firstapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.R

class LoadingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_loading)
        val targetActivityName = intent.getStringExtra("target_activity")
        val targetClass = if (targetActivityName != null) {
            try {
                Class.forName(targetActivityName)
            } catch (e: Exception) {
                Log.e("LoadingActivity", "Could not find class: $targetActivityName", e)
                BalanceActivity::class.java
            }
        } else {
            BalanceActivity::class.java
        }
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, targetClass))
            finish()
        }, 1500)
    }
}
