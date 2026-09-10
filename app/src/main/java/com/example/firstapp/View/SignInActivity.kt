package com.example.firstapp.View

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.firstapp.R
import com.example.firstapp.databinding.ActivitySingInBinding

class SignInActivity : AppCompatActivity() {
    private val viewBinding by lazy { ActivitySingInBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(viewBinding.root)
        viewBinding.apply {
            btnSignIn.setOnClickListener {
                val intent = Intent(this@SignInActivity, MenuActivity::class.java)
                val user_email = textEmail.text.toString()
                val user_password = textPassword.text.toString()
                intent.putExtra("email",user_email)
                intent.putExtra("password",user_password)
                if(user_email == "khansovanrith@gmail.com" && user_password =="12345"){
                    startActivity(intent)

                }
                else{
                    Toast.makeText(this@SignInActivity,"Try again", Toast.LENGTH_LONG).show()
                }


            }
            forgetPassword.setOnClickListener {
                val intent = Intent(this@SignInActivity, OtpPageActivity::class.java)
                startActivity(intent)
            }
        }

    }
}