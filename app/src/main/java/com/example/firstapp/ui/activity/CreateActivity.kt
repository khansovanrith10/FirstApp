package com.example.firstapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.data.api.ResponseInstance
import com.example.firstapp.data.model.CreateAccount
import com.example.firstapp.databinding.ActivityCreateBinding
import kotlinx.coroutines.launch

class CreateActivity : AppCompatActivity() {
    private val binding by lazy { ActivityCreateBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        binding.btnCreateAccount.setOnClickListener {
            performCreateAccount()
        }
        binding.txtGoToSignIn.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }
    private fun performCreateAccount() {
        val name = binding.txtFullname.text.toString().trim()
        val user = binding.textUser.text.toString().trim()
        val phone = binding.txtPhonenumber.text.toString().trim()
        if (name.isEmpty() || user.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "សូមបញ្ចូលព័ត៌មានឱ្យបានគ្រប់គ្រាន់", Toast.LENGTH_SHORT).show()
            return
        }
        val createReq = CreateAccount(
            email = phone,
            fullName = name,
            username = user,
            userPass = phone
        )
        lifecycleScope.launch {
            try {
                val response = ResponseInstance.api.createAccount(createReq)
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()
                    Log.d("CreateAccountSuccess", "Response: $result")
                    val transferPref = getSharedPreferences("Transfer", MODE_PRIVATE)
                    transferPref.edit().apply {
                        putString("account_name", name)
                        putString("user_email", phone)
                        putString("username", user)
                        apply()
                    }
                    val signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)
                    signInPref.edit().apply {
                        putString("fullName", name)
                        putString("useremail", phone)
                        putString("username", user)
                        apply()
                    }
                    Toast.makeText(this@CreateActivity, "បង្កើតគណនីបានជោគជ័យ!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@CreateActivity, BalanceActivity::class.java))
                    finish()
                } else {
                    Log.e("CreateAccountError", "Error Code: ${response.code()}")
                    Toast.makeText(this@CreateActivity, "ការបង្កើតគណនីបានបរាជ័យ (${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("CreateAccountException", "Exception: ${e.message}", e)
                Toast.makeText(this@CreateActivity, "មិនអាចតភ្ជាប់ទៅកាន់ប្រព័ន្ធបានទេ", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
