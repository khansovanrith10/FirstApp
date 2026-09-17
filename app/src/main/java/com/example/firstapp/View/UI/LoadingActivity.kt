package com.example.firstapp.View.UI

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.R

class LoadingActivity : AppCompatActivity() {
    private lateinit var sharePref: SharedPreferences
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_loading)
        sharePref = getSharedPreferences("SingIN", MODE_PRIVATE)

        val rememberMe = sharePref.getBoolean("IsCheck", false)
        if (rememberMe) {
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, BanlaceActivity::class.java))
                finish()
            }, 2000)
            return
        }
    }
}