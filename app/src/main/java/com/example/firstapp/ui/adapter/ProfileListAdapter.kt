package com.example.firstapp.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.firstapp.data.model.ProfileListData
import com.example.firstapp.databinding.ItemListProfileBinding

class ProfileListAdapter(
    context: Context,
    private val listItems: List<ProfileListData>
) : ArrayAdapter<ProfileListData>(context, 0, listItems) {
    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val binding: ItemListProfileBinding
        val view: View
        if (convertView == null) {
            binding = ItemListProfileBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
            view = binding.root
            view.tag = binding
        } else {
            view = convertView
            binding = convertView.tag as ItemListProfileBinding
        }
        val item = getItem(position)
        if (item != null) {
            binding.txtItemTitle.text = item.title
            binding.imgItemIcon.setImageResource(item.image)
        }
        return view
    }
}
