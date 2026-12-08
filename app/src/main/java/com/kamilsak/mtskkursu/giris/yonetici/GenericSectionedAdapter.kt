package com.kamilsak.mtskkursu.giris.yonetici

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.kamilsak.mtskkursu.databinding.ItemHeaderBinding
import java.text.Collator
import java.util.Locale

class GenericSectionedAdapter<T : Any, VB : ViewBinding>(
    private val context: Context,
    private val bindingInflater: (LayoutInflater, ViewGroup, Boolean) -> VB,
    private val getItemText: (T) -> String,
    private val onBind: (VB, T) -> Unit,
    private val onItemClick: (T) -> Unit,
    private val onItemLongClick: (T) -> Unit,
    private val areItemsSame: (T, T) -> Boolean,          // DiffUtil için
    private val areContentsSame: (T, T) -> Boolean        // DiffUtil için
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {

    private val TYPE_HEADER = 0
    private val TYPE_ITEM = 1

    private val collator: Collator = Collator.getInstance(Locale("tr", "TR")).apply {
        strength = Collator.PRIMARY
    }

    private val source = mutableListOf<T>()
    private var filteredSource: List<T> = emptyList()
    private val combinedList = mutableListOf<Any>()

    fun setData(newList: List<T>?) {
        val updatedList = newList ?: emptyList()
        val diffResult = DiffUtil.calculateDiff(GenericDiffCallback(source, updatedList, areItemsSame, areContentsSame))
        source.clear()
        source.addAll(updatedList)
        filteredSource = source
        buildCombinedList(filteredSource)
        diffResult.dispatchUpdatesTo(this)
    }

    private fun buildCombinedList(list: List<T>) {
        val sortedList = list.sortedWith { a1, a2 ->
            collator.compare(getItemText(a1), getItemText(a2))
        }

        combinedList.clear()
        var lastHeader: String? = null

        for (item in sortedList) {
            val text = getItemText(item)
            val header = text.firstOrNull()?.uppercase(Locale("tr", "TR")) ?: "#"

            if (header != lastHeader) {
                combinedList.add(header)
                lastHeader = header
            }
            combinedList.add(item!!)
        }
    }

    override fun getItemViewType(position: Int) =
        if (combinedList[position] is String) TYPE_HEADER else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderVH(ItemHeaderBinding.inflate(inflater, parent, false))
        } else {
            ItemVH<T, VB>(
                bindingInflater(inflater, parent, false),
                onBind,
                onItemClick,
                onItemLongClick
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val data = combinedList[position]
        when (holder) {
            is HeaderVH -> {
                if (data is String) holder.bind(data)
            }
            is ItemVH<*, *> -> {
                // Cast the holder to the specific T and VB of this adapter
                @Suppress("UNCHECKED_CAST")
                val itemVH = holder as ItemVH<T, VB>
                itemVH.bind(data as T)
            }
        }
    }

    override fun getItemCount() = combinedList.size

    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val filtered = if (constraint.isNullOrBlank()) {
                source
            } else {
                val pattern = constraint.toString().lowercase(Locale("tr", "TR"))
                source.filter { getItemText(it).lowercase(Locale("tr", "TR")).contains(pattern) }
            }
            return FilterResults().apply { values = filtered }
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults) {
            filteredSource = results.values as List<T>
            buildCombinedList(filteredSource)
            notifyDataSetChanged()
        }
    }

    class HeaderVH(private val binding: ItemHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: String) { binding.txtHeader.text = header }
    }

    class ItemVH<T, VB : ViewBinding>(
        private val binding: VB,
        private val onBind: (VB, T) -> Unit,
        private val onItemClick: (T) -> Unit,
        private val onItemLongClick: (T) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: T) {
            onBind(binding, item)
            itemView.setOnClickListener { onItemClick(item) }
            itemView.setOnLongClickListener { onItemLongClick(item); true }
        }
    }

    class GenericDiffCallback<T>(
        private val oldList: List<T>,
        private val newList: List<T>,
        private val areItemsSame: (T, T) -> Boolean,
        private val areContentsSame: (T, T) -> Boolean
    ) : DiffUtil.Callback() {
        override fun getOldListSize() = oldList.size
        override fun getNewListSize() = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
            areItemsSame(oldList[oldItemPosition], newList[newItemPosition])

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
            areContentsSame(oldList[oldItemPosition], newList[newItemPosition])
    }


}
