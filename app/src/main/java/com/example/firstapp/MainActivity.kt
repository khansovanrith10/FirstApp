package com.example.firstapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.firstapp.View.CreateActivity
import com.example.firstapp.View.LoadingActivity
import com.example.firstapp.View.SignInActivity
import com.example.firstapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private val viewBinding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(viewBinding.root)
        viewBinding.apply {
            btnSignIN.setOnClickListener {
                val intent = Intent(this@MainActivity, LoadingActivity::class.java)
                intent.putExtra("target_activity", SignInActivity::class.java.name)
                startActivity(intent)
                finish()
            }
            btnCreatAcount.setOnClickListener {
                startActivity(Intent(this@MainActivity, CreateActivity::class.java))
                finish()
            }
        }

    }
}