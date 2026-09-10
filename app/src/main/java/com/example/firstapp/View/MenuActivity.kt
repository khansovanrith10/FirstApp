package com.example.firstapp.View

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

import androidx.fragment.app.Fragment
import com.example.firstapp.R
import com.example.firstapp.View.fragmentpageActivity.DashboardFragment
import com.example.firstapp.View.fragmentpageActivity.HomeFragment
import com.example.firstapp.View.fragmentpageActivity.ProfileFragment
import com.example.firstapp.View.fragmentpageActivity.ScanQrFragment
import com.example.firstapp.View.fragmentpageActivity.WalletFragment
import com.example.firstapp.databinding.ActivityMenuBinding


class MenuActivity : AppCompatActivity() {

    private fun fragmentMenu(fragment: Fragment){
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, fragment).commit()
    }
    private val viewBinding by lazy { ActivityMenuBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(viewBinding.root)

        // Set initial fragment
        if (savedInstanceState == null) {
            fragmentMenu(HomeFragment())
        }

        viewBinding.apply {
            buttonNavbar.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.iconHome -> {
                        fragmentMenu(HomeFragment())
                        true
                    }
                    R.id.iconWallet -> {
                        fragmentMenu(WalletFragment())
                        true
                    }
                    R.id.iconScan -> {
                        fragmentMenu(ScanQrFragment())
                        true
                    }
                    R.id.iconGraph -> {
                        fragmentMenu(DashboardFragment())
                        true
                    }
                    R.id.iconProfile -> {
                        fragmentMenu(ProfileFragment())
                        true
                    }
                    else -> false
                }
            }
        }
    }
}