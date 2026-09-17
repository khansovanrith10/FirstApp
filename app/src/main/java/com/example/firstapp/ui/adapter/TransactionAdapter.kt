package com.example.firstapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.firstapp.data.model.TransactionData
import com.example.firstapp.databinding.TransactipnItemsBinding

class TransactionAdapter(private val transList: ArrayList<TransactionData>) :
    RecyclerView.Adapter<TransactionAdapter.MyViewHolder>() {
    class MyViewHolder(val binding: TransactipnItemsBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = TransactipnItemsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }
    override fun getItemCount(): Int {
        return transList.size
    }
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentItem = transList[position]
        holder.binding.accNumber.text = currentItem.accountNumber
        holder.binding.dateTime.text = currentItem.date
        holder.binding.money.text = currentItem.amount
    }
}
