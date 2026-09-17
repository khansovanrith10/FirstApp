package com.example.firstapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.firstapp.data.model.ItemCard
import com.example.firstapp.databinding.ItemServiceBinding

class CardAdapter(
    private var cardList: ArrayList<ItemCard>,
    private val onItemClick: (ItemCard) -> Unit
) : RecyclerView.Adapter<CardAdapter.MyViewHolder>() {
    class MyViewHolder(val binding: ItemServiceBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemServiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }
    override fun getItemCount(): Int {
        return cardList.size
    }
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentItem = cardList[position]
        holder.binding.cardImage.setImageResource(currentItem.logoImage)
        holder.binding.mainTitle.text = currentItem.cardTitleName
        holder.binding.subTitle.text = currentItem.cardDescribe
        holder.itemView.setOnClickListener {
            onItemClick(currentItem)
        }
    }
    fun updateList(newList: ArrayList<ItemCard>) {
        cardList = newList
        notifyDataSetChanged()
    }
}
