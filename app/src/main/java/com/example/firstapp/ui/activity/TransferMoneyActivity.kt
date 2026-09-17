package com.example.firstapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firstapp.ui.adapter.CardAdapter
import com.example.firstapp.data.model.ItemCard
import com.example.firstapp.R
import com.example.firstapp.databinding.ActivityTransferMoneyBinding

class TransferMoneyActivity : AppCompatActivity() {
    private val binding by lazy { ActivityTransferMoneyBinding.inflate(layoutInflater) }
    private lateinit var cardAdapter: CardAdapter
    private val fullList = arrayListOf(
        ItemCard(R.drawable.card_, "Cambodia", "Transfer to Cambodia Bank"),
        ItemCard(R.drawable.cam, "China", "International Transfer"),
        ItemCard(R.drawable.usa, "United States", "USD International Transfer"),
        ItemCard(R.drawable.usa, "Singapore", "SWIFT Transfer"),
        ItemCard(R.drawable.usa, "Thailand", "PromptPay International"),
        ItemCard(R.drawable.usa, "Vietnam", "Fast Transfer")
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        cardAdapter = CardAdapter(fullList) { item ->
            Toast.makeText(this, "Selected ${item.cardTitleName}", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ScreenDepositActivity::class.java))
        }
        binding.apply {
            btnBack.setOnClickListener {
                finish()
            }
            recycleCard.adapter = cardAdapter
            recycleCard.layoutManager = LinearLayoutManager(this@TransferMoneyActivity)
            searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    filter(query)
                    return true
                }
                override fun onQueryTextChange(newText: String?): Boolean {
                    filter(newText)
                    return true
                }
            })
        }
    }
    private fun filter(text: String?) {
        val filteredList = if (text.isNullOrEmpty()) {
            fullList
        } else {
            fullList.filter {
                it.cardTitleName.contains(text, ignoreCase = true) ||
                it.cardDescribe.contains(text, ignoreCase = true)
            }
        }
        cardAdapter.updateList(ArrayList(filteredList))
    }
}
