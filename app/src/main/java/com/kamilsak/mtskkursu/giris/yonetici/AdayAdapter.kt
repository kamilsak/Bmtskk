package com.kamilsak.mtskkursu.giris.yonetici

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.kamilsak.mtskkursu.R
import com.kamilsak.mtskkursu.databinding.ItemAdayBinding
import com.kamilsak.mtskkursu.databinding.ItemHeaderBinding
import com.kamilsak.mtskkursu.entity.Aday
import java.text.Collator
import java.util.*

class AdayAdapter(private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {

    private val TYPE_HEADER = 0
    private val TYPE_ADAY = 1

    private val collator: Collator = Collator.getInstance(Locale("tr", "TR")).apply {
        strength = Collator.PRIMARY
    }

    private val source = mutableListOf<Aday>()
    private var filteredSource: List<Aday> = emptyList()
    private val combinedList = mutableListOf<Any>()

    private var selectedPosition = RecyclerView.NO_POSITION

    fun setData(newList: List<Aday>?) {
        val updatedList = newList ?: emptyList()
        val diffResult = DiffUtil.calculateDiff(AdayDiffCallback(source, updatedList))
        source.clear()
        source.addAll(updatedList)
        filteredSource = source
        buildCombinedList(filteredSource)
        diffResult.dispatchUpdatesTo(this)
    }

    private fun buildCombinedList(list: List<Aday>) {
        val sortedList = list.sortedWith { a1, a2 ->
            collator.compare(a1.ad.orEmpty(), a2.ad.orEmpty())
        }

        combinedList.clear()
        var lastHeader: String? = null

        for (aday in sortedList) {
            val ad = aday.ad.orEmpty()
            val header = ad.firstOrNull()?.uppercase(Locale("tr", "TR")) ?: "#"

            if (header != lastHeader) {
                combinedList.add(header)
                lastHeader = header
            }
            combinedList.add(aday)
        }
    }

    override fun getItemViewType(position: Int) =
        if (combinedList[position] is Aday) TYPE_ADAY else TYPE_HEADER

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderVH(ItemHeaderBinding.inflate(inflater, parent, false))
            else -> AdayVH(ItemAdayBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderVH -> holder.bind(combinedList[position] as String)
            is AdayVH -> holder.bind(combinedList[position] as Aday, position)
        }
    }

    override fun getItemCount() = combinedList.size

    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val filtered = if (constraint.isNullOrBlank()) {
                source
            } else {
                val pattern = constraint.toString().lowercase(Locale("tr", "TR"))
                source.filter {
                    it.ad.orEmpty().lowercase(Locale("tr", "TR")).contains(pattern) ||
                            it.soyad.orEmpty().lowercase(Locale("tr", "TR")).contains(pattern)
                }
            }
            return FilterResults().apply { values = filtered }
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults) {
            filteredSource = results.values as List<Aday>
            buildCombinedList(filteredSource)
            notifyDataSetChanged()
        }
    }

    inner class HeaderVH(private val binding: ItemHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(header: String) {
            binding.txtHeader.text = header
        }
    }

    inner class AdayVH(private val binding: ItemAdayBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(aday: Aday, position: Int) {
            binding.tvAd.text = aday.ad.orEmpty()
            binding.tvSoyad.text = aday.soyad.orEmpty()

            itemView.setBackgroundColor(
                if (position == selectedPosition) Color.LTGRAY else Color.WHITE
            )

            itemView.setOnClickListener {
                updateSelection(position)
                Toast.makeText(context, "Tıklandı: ${aday.ad.orEmpty()}", Toast.LENGTH_SHORT).show()
            }

            itemView.setOnLongClickListener {
                updateSelection(position)
                showPopupMenu(it, aday)
                true
            }
        }

        private fun updateSelection(position: Int) {
            val prev = selectedPosition
            selectedPosition = position
            if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
        }

        private fun showPopupMenu(view: android.view.View, aday: Aday) {
            PopupMenu(view.context, view).apply {
                menuInflater.inflate(R.menu.menu_aday_item, menu)
                setOnMenuItemClickListener { item: MenuItem ->
                    when (item.itemId) {
                        R.id.menu_duzenle -> {
                            Toast.makeText(
                                context,
                                "Düzenle: ${aday.ad.orEmpty()}",
                                Toast.LENGTH_SHORT
                            ).show()
                            true
                        }

                        R.id.menu_sil -> {
                            Toast.makeText(context, "Sil: ${aday.ad.orEmpty()}", Toast.LENGTH_SHORT)
                                .show()
                            true
                        }

                        else -> false
                    }
                }
                show()
            }
        }
    }

    class AdayDiffCallback(
        private val oldList: List<Aday>,
        private val newList: List<Aday>
    ) : DiffUtil.Callback() {
        override fun getOldListSize() = oldList.size
        override fun getNewListSize() = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
                    oldList[oldItemPosition].soyad == newList[newItemPosition].soyad



        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
            oldList[oldItemPosition] == newList[newItemPosition]
    }
}
