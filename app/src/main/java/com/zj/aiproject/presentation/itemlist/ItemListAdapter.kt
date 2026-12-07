package com.zj.aiproject.presentation.itemlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.zj.aiproject.databinding.ItemListItemBinding
import com.zj.aiproject.domain.model.Categories
import com.zj.aiproject.domain.model.Item

/**
 * 列表适配器——ListAdapter + DiffUtil 自动做最小化刷新。
 */
class ItemListAdapter(
    private val onDeleteClick: (Item) -> Unit
) : ListAdapter<Item, ItemListAdapter.ItemViewHolder>(DIFF) {

    class ItemViewHolder(
        private val binding: ItemListItemBinding,
        private val onDeleteClick: (Item) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) {
            binding.titleText.text = item.title
            binding.descText.text = item.description
            binding.metaText.text = "${Categories.displayName(item.category)} · ${item.status.name} · ${item.tags.joinToString(" / ")}"
            binding.deleteButton.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder =
        ItemViewHolder(
            ItemListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false),
            onDeleteClick
        )

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(oldItem: Item, newItem: Item) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Item, newItem: Item) =
                oldItem == newItem
        }
    }
}
