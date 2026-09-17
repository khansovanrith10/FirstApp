package com.example.firstapp.View

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.Data.CreatAccount
import com.example.firstapp.Service.ResponseInstance
import com.example.firstapp.View.ViewPgae.BanlaceActivity
import com.example.firstapp.databinding.ActivityCreateBinding
import kotlinx.coroutines.launch

class CreateActivity : AppCompatActivity() {
    private val binding by lazy { ActivityCreateBinding.inflate(layoutInflater) }
    private lateinit var signInPref: SharedPreferences
    private lateinit var transferPref: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)
        transferPref = getSharedPreferences("Transfer", MODE_PRIVATE)

        binding.btnCreateAccount.setOnClickListener {
            val fullName = binding.txtFullname.text.toString().trim()
            val username = binding.textUser.text.toString().trim()
            val phoneNumber = binding.txtPhonenumber.text.toString().trim()
            val isChecked = binding.isCheck.isChecked

            if (fullName.isEmpty() || username.isEmpty() || phoneNumber.isEmpty()) {
                Toast.makeText(this, "Please enter full name, username, and phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val rawToken = signInPref.getString("token", null)
                    val authHeader = if (!rawToken.isNullOrEmpty()) "Bearer $rawToken" else null

                    val createReq = CreatAccount(
                        username = username,
                        fullName = fullName,
                        phoneNumber = phoneNumber
                    )

                    Log.d("CreateActivity", "Creating account on API: $createReq")
                    val response = ResponseInstance.api.createAccount(createReq, authHeader)

                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()
                        val accData = body?.data
                        val newAccNumber = accData?.accountNumber ?: "ACC-KHR-${System.currentTimeMillis() % 10000}"

                        signInPref.edit().apply {
                            putString("useremail", username)
                            putString("username", username)
                            putString("fullName", fullName)
                            putBoolean("IsCheck", isChecked)
                            apply()
                        }

                        transferPref.edit().apply {
                            putString("account_name", fullName)
                            putString("account_khr", newAccNumber)
                            apply()
                        }

                        Toast.makeText(this@CreateActivity, "Account created successfully! Welcome $fullName", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@CreateActivity, BanlaceActivity::class.java))
                        finish()
                    } else {
                        // Fallback local save if API returns error
                        saveLocalAndNavigate(username, fullName, isChecked)
                    }
                } catch (e: Exception) {
                    Log.e("CreateActivity", "Error during account creation: ${e.message}", e)
                    saveLocalAndNavigate(username, fullName, isChecked)
                }
            }
        }

        binding.txtGoToSignIn.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }

    private fun saveLocalAndNavigate(username: String, fullName: String, isChecked: Boolean) {
        val newAccNumber = "ACC-KHR-${(1000..9999).random()}"
        signInPref.edit().apply {
            putString("useremail", username)
            putString("username", username)
            putString("fullName", fullName)
            putBoolean("IsCheck", isChecked)
            apply()
        }

        transferPref.edit().apply {
            putString("account_name", fullName)
            putString("account_khr", newAccNumber)
            apply()
        }

        Toast.makeText(this, "Account created: $fullName", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, BanlaceActivity::class.java))
        finish()
    }
}
