package com.example.firstapp.View.ViewPgae

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.firstapp.R
import com.example.firstapp.databinding.ActivityCardBinding

class CardActivity : AppCompatActivity() {
    private val binding by lazy { ActivityCardBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        binding.btnBack.setOnClickListener {
            finish()
        }

    }
}