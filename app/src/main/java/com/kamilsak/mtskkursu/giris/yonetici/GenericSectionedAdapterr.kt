package com.kamilsak.mtskkursu.ortak

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.kamilsak.mtskkursu.databinding.ItemHeaderBinding
import java.text.Collator
import java.util.Locale

/**
 * A-Z tarzı bölüm başlıklı (header), filtrelenebilir, DiffUtil destekli
 * generic RecyclerView adapter.
 *
 * Bu sınıf hiçbir entity'ye (Aday, Ogretmen, Arac...) özel bilgi içermez.
 * Entity'ye özel olan her şey constructor'dan lambda/callback olarak alınır:
 *  - satır (item) binding'ini inflate etme
 *  - satırı bind etme (metinleri set etme, popup menu vb.)
 *  - hangi harfe/bölüme ait olduğunu belirleme (sıralama/header anahtarı)
 *  - filtre metniyle eşleşme kontrolü
 *  - iki öğenin "aynı kayıt" olup olmadığı (DiffUtil için)
 *
 * @param T  Liste elemanının tipi (Aday, Ogretmen, Arac, ...)
 * @param VB Satır (item) için kullanılan ViewBinding tipi
 *
 * @param itemBindingInflater  Satır binding'ini oluşturan fonksiyon.
 *                             Örn: { inflater, parent, attach -> ItemAdayBinding.inflate(inflater, parent, attach) }
 * @param sectionKeyOf         Öğenin header anahtarını (örn. ilk harf) döndürür.
 * @param onBindItem           Binding + öğe + pozisyon + seçili mi bilgisiyle satırı doldurur.
 * @param onItemClick          Satıra tıklanınca çağrılır (opsiyonel).
 * @param onItemLongClick      Satıra uzun basılınca çağrılır (opsiyonel, örn. popup menu açmak için).
 * @param matchesQuery         Filtreleme sırasında bir öğenin arama metniyle eşleşip eşleşmediğini belirler.
 * @param areItemsTheSame      DiffUtil için: iki kaydın "aynı kayıt" (örn. aynı id) olup olmadığı.
 * @param areContentsTheSame   DiffUtil için: iki kaydın içeriğinin aynı olup olmadığı (varsayılan: equals).
 * @param locale               Sıralama ve header harfi için kullanılacak locale (varsayılan tr-TR).
 */
class GenericSectionedAdapterr<T : Any, VB : ViewBinding>(
    private val itemBindingInflater: (LayoutInflater, ViewGroup, Boolean) -> VB,
    private val sectionKeyOf: (T) -> String,
    private val onBindItem: (binding: VB, item: T, position: Int, isSelected: Boolean) -> Unit,
    private val onItemClick: ((item: T, position: Int) -> Unit)? = null,
    private val onItemLongClick: ((view: View, item: T, position: Int) -> Unit)? = null,
    private val matchesQuery: (item: T, query: String) -> Boolean = { _, _ -> true },
    private val areItemsTheSame: (old: T, new: T) -> Boolean = { old, new -> old == new },
    private val areContentsTheSame: (old: T, new: T) -> Boolean = { old, new -> old == new },
    private val locale: Locale = Locale("tr", "TR")
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }

    /** Header ya da içerik satırını temsil eden sarmalayıcı (wrapper). */
    private sealed class Row<out T> {
        data class Header(val title: String) : Row<Nothing>()
        data class Content<T>(val item: T) : Row<T>()
    }

    private val collator: Collator = Collator.getInstance(locale).apply {
        strength = Collator.PRIMARY
    }

    private val source = mutableListOf<T>()
    private var filteredSource: List<T> = emptyList()
    private val combinedList = mutableListOf<Row<T>>()

    private var selectedPosition = RecyclerView.NO_POSITION

    /** Listenin tamamını günceller (DiffUtil ile). */
    fun setData(newList: List<T>?) {
        val updatedList = newList ?: emptyList()
        val diffResult = DiffUtil.calculateDiff(
            GenericDiffCallback(source, updatedList, areItemsTheSame, areContentsTheSame)
        )
        source.clear()
        source.addAll(updatedList)
        filteredSource = source
        buildCombinedList(filteredSource)
        diffResult.dispatchUpdatesTo(this)
    }

    /** Seçili öğeyi dışarıdan okumak istersen. */
    fun getItemAt(position: Int): T? = (combinedList.getOrNull(position) as? Row.Content<T>)?.item

    private fun buildCombinedList(list: List<T>) {
        val sortedList = list.sortedWith { a1, a2 ->
            collator.compare(sectionKeyOf(a1), sectionKeyOf(a2))
        }

        combinedList.clear()
        var lastHeader: String? = null

        for (item in sortedList) {
            val key = sectionKeyOf(item)
            val header = key.firstOrNull()?.uppercase(locale) ?: "#"

            if (header != lastHeader) {
                combinedList.add(Row.Header(header))
                lastHeader = header
            }
            combinedList.add(Row.Content(item))
        }
    }

    override fun getItemViewType(position: Int) = when (combinedList[position]) {
        is Row.Header -> TYPE_HEADER
        is Row.Content -> TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderVH(ItemHeaderBinding.inflate(inflater, parent, false))
            else -> ItemVH(itemBindingInflater(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        /*
        when (val row = combinedList[position]) {
            is Row.Header -> (holder as GenericSectionedAdapterr<*, *>.HeaderVH).bind(row.title)
            is Row.Content -> (holder as GenericSectionedAdapterr<*, *>.ItemVH).bind(row.item, position)
        }

         */
    }

    override fun getItemCount() = combinedList.size

    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val filtered = if (constraint.isNullOrBlank()) {
                source
            } else {
                val query = constraint.toString().lowercase(locale)
                source.filter { matchesQuery(it, query) }
            }
            return FilterResults().apply { values = filtered }
        }

        @Suppress("UNCHECKED_CAST")
        override fun publishResults(constraint: CharSequence?, results: FilterResults) {
            filteredSource = results.values as List<T>
            buildCombinedList(filteredSource)
            notifyDataSetChanged()
        }
    }

    private inner class HeaderVH(private val binding: ItemHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(header: String) {
            binding.txtHeader.text = header
        }
    }

    private inner class ItemVH(private val binding: VB) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: T, position: Int) {
            onBindItem(binding, item, position, position == selectedPosition)

            itemView.setBackgroundColor(
                if (position == selectedPosition) Color.LTGRAY else Color.WHITE
            )

            itemView.setOnClickListener {
                updateSelection(position)
                onItemClick?.invoke(item, position)
            }

            itemView.setOnLongClickListener {
                updateSelection(position)
                onItemLongClick?.invoke(it, item, position)
                true
            }
        }

        private fun updateSelection(position: Int) {
            val prev = selectedPosition
            selectedPosition = position
            if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
        }
    }

    private class GenericDiffCallback<T>(
        private val oldList: List<T>,
        private val newList: List<T>,
        private val itemsTheSame: (T, T) -> Boolean,
        private val contentsTheSame: (T, T) -> Boolean
    ) : DiffUtil.Callback() {
        override fun getOldListSize() = oldList.size
        override fun getNewListSize() = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
            itemsTheSame(oldList[oldItemPosition], newList[newItemPosition])

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
            contentsTheSame(oldList[oldItemPosition], newList[newItemPosition])
    }
}