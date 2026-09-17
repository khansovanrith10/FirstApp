package com.example.firstapp.View

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.firstapp.R
import com.example.firstapp.databinding.ActivityOtpPageBinding

class OtpPageActivity : AppCompatActivity() {
    private val viewBinding by lazy { ActivityOtpPageBinding.inflate(layoutInflater) }
    private  var currentIndex =1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(viewBinding.root)

        viewBinding.apply {
            btn0.setOnClickListener {addDigi("0")}
            btn1.setOnClickListener {addDigi("1")}
            btn2.setOnClickListener {addDigi("2")}
            btn3.setOnClickListener {addDigi("3")}
            btn4.setOnClickListener {addDigi("4")}
            btn5.setOnClickListener {addDigi("5")}
            btn6.setOnClickListener {addDigi("6")}
            btn7.setOnClickListener {addDigi("7")}
            btn8.setOnClickListener {addDigi("8")}
            btn9.setOnClickListener {addDigi("9")}
            btnClear.setOnClickListener { ClearOTp("") }
        }

    }
    private fun ClearOTp(emptyValue:String){
        viewBinding.apply {
            when(currentIndex){
                1->digi1.setText(emptyValue)
                2->digi2.setText(emptyValue)
                3->digi3.setText(emptyValue)
                4->digi4.setText(emptyValue)
                5->digi5.setText(emptyValue)

            }
            if(currentIndex>1){
                currentIndex--
            }


        }
    }
    private fun addDigi(digi:String){
        viewBinding.apply {
            when(currentIndex){
                1->digi1.setText(digi)
                2->digi2.setText(digi)
                3->digi3.setText(digi)
                4->digi4.setText(digi)
                5->digi5.setText(digi)
            }
        }
        if(currentIndex<5){
            currentIndex++
        }

    }
}