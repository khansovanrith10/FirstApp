package com.example.firstapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.firstapp.Data.ItemCard
import com.example.firstapp.databinding.ItemServiceBinding

class CardAdapter(
    private var listCard: List<ItemCard>,
    private val onItemClick: ((ItemCard) -> Unit)? = null
) : RecyclerView.Adapter<CardAdapter.MyViewHolder>() {

    class MyViewHolder(val binding: ItemServiceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemServiceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = listCard[position]
        holder.binding.apply {
            cardImage.setImageResource(item.image_card)
            mainTitle.text = item.main_title
            subTitle.text = item.sub_title
            root.setOnClickListener {
                onItemClick?.invoke(item)
            }
        }
    }

    override fun getItemCount(): Int {
        return listCard.size
    }

    fun updateList(newList: List<ItemCard>) {
        listCard = newList
        notifyDataSetChanged()
    }
}
