package com.example.firstapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.firstapp.Data.TransactionData
import com.example.firstapp.databinding.TransactipnItemsBinding
import java.text.DecimalFormat

class TransactionAdapter(
    private val listItem: List<TransactionData>
) : RecyclerView.Adapter<TransactionAdapter.MyViewHolder>() {
    class MyViewHolder(val binding: TransactipnItemsBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        val binding = TransactipnItemsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        val item = listItem[position]
        val formatter = DecimalFormat("#,##0.00")
        holder.binding.apply {
            imageItem.setImageResource(item.image_item)
            accNumber.text = item.acc_number
            dateTime.text = item.data_time
            val formattedMoney = formatter.format(item.money_store)
            money.text = if (item.key_money.equals("KHR", ignoreCase = true)) {
                "$formattedMoney KHR"
            } else {
                "$formattedMoney USD"
            }
        }
    }

    override fun getItemCount(): Int {
        return listItem.size
    }
}