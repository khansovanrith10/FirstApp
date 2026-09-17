package com.example.firstapp.View.ViewPgae

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.Adapter.ProfileListAdapter
import com.example.firstapp.Data.ProfileListData
import com.example.firstapp.R
import com.example.firstapp.View.SignInActivity
import com.example.firstapp.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {
    private val binding by lazy { ActivityProfileBinding.inflate(layoutInflater) }
    private lateinit var sharedPref: SharedPreferences
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        sharedPref=getSharedPreferences("Transfer",MODE_PRIVATE)
        val arrItemProfile = listOf(
            ProfileListData(R.drawable.ic_language_24, "Language"),
            ProfileListData(R.drawable.ic_locator_24, "Locator"),
            ProfileListData(R.drawable.ic_terms_24, "Terms and Conditions"),
            ProfileListData(R.drawable.ic_products_services_24, "Products & Services"),
            ProfileListData(R.drawable.ic_faq_24, "FAQs"),
            ProfileListData(R.drawable.ic_invite_friends_24, "Invite Friends"),
            ProfileListData(R.drawable.ic_stock_24, "ACLEDA Bank's Stock")
        )

        binding.apply {
            backFromProfile.setOnClickListener {
                finish()
            }
            listItemProfile.adapter = ProfileListAdapter(this@ProfileActivity, arrItemProfile)
            listItemProfile.setOnItemClickListener { _, _, position, _ ->
                val selectedItem = arrItemProfile[position]
                Toast.makeText(this@ProfileActivity, "${selectedItem.title}", Toast.LENGTH_SHORT).show()
            }
        }
        LogoutAccount()
    }
    private fun LogoutAccount(){
        binding.btnLogout.setOnClickListener{
            sharedPref.edit().clear().apply()
            startActivity(Intent(this, SignInActivity::class.java ))
            finish()
        }

    }
}
