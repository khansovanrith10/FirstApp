package com.example.firstapp.View

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.Data.LoginRequest
import com.example.firstapp.Service.ResponseInstance
import com.example.firstapp.View.ViewPgae.BanlaceActivity
import com.example.firstapp.databinding.ActivitySingInBinding
import kotlinx.coroutines.launch

class SignInActivity : AppCompatActivity() {
    private val viewBinding by lazy { ActivitySingInBinding.inflate(layoutInflater) }
    private lateinit var sharePref: SharedPreferences
    private var isOpen =false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(viewBinding.root)

        viewBinding.apply {
            btnShowPassword.setOnClickListener {
                isOpen=!isOpen
                if (isOpen) {
                    textPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                } else {
                    textPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                }
                textPassword.setSelection(textPassword.text?.length ?: 0)
            }
            btnSignIn.setOnClickListener {
                val inputUsername = textEmail.text.toString().trim()
                val inputPhone = textPassword.text.toString().trim()
                val isCheck = isCheck.isChecked

                if (inputUsername.isEmpty()) {
                    Toast.makeText(this@SignInActivity, "Please enter username and phone number", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Call Spring Boot Login API: POST /api/auth/login
                lifecycleScope.launch {
                    try {
                        val loginReq = LoginRequest(
                            username = inputUsername,
                            email = inputUsername,
                            phoneNumber = if (inputPhone.isNotEmpty()) inputPhone else inputUsername,
                            password = if (inputPhone.isNotEmpty()) inputPhone else inputUsername
                        )
                        val response = ResponseInstance.api.login(loginReq)
                        if (response.isSuccessful && response.body()?.data != null) {
                            val data = response.body()?.data
                            val token = data?.token ?: ""
                            val userId = data?.user?.userId ?: 13
                            val username = data?.user?.username ?: inputUsername
                            val fullName = data?.user?.fullName ?: username

                            sharePref.edit().apply {
                                putString("useremail", inputUsername)
                                putString("token", token)
                                putInt("userId", userId)
                                putString("username", username)
                                putString("fullName", fullName)
                                putBoolean("IsCheck", isCheck)
                                apply()
                            }
                            Toast.makeText(this@SignInActivity, "Login Successful! Welcome $fullName", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@SignInActivity, BanlaceActivity::class.java))
                            finish()
                        } else {
                            val msg = response.body()?.message ?: "Account does not exist or wrong phone number!"
                            Log.e("LOGIN_ERROR", "Login failed code: ${response.code()} - $msg")
                            Toast.makeText(this@SignInActivity, "Sign in failed: $msg", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Log.e("LOGIN_EXCEPTION", "Exception during login: ${e.message}", e)
                        Toast.makeText(this@SignInActivity, "Cannot connect to server. Sign in failed!", Toast.LENGTH_LONG).show()
                    }
                }
            }

            forgetPassword.setOnClickListener {
                val intent = Intent(this@SignInActivity, OtpPageActivity::class.java)
                startActivity(intent)
            }

            txtCreate.setOnClickListener {
                startActivity(Intent(this@SignInActivity, CreateActivity::class.java))
            }
        }
    }
}