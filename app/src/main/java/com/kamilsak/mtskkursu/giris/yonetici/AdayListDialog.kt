package com.kamilsak.mtskkursu.giris.yonetici

import android.app.AlertDialog
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.kamilsak.mtskkursu.R
import com.kamilsak.mtskkursu.databinding.ItemAdayBinding
import com.kamilsak.mtskkursu.entity.Aday
import com.kamilsak.mtskkursu.util.Util


class AdayListDialog(private val kursId: String) : DialogFragment() {
    private var recyclerView: RecyclerView? = null
    private var adapter: AdayAdapter? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val drawable = ContextCompat.getDrawable(requireContext(), R.drawable.dialog_background)
        var bg: GradientDrawable? = null
        if (drawable is GradientDrawable) {
            bg = drawable.mutate() as GradientDrawable
            bg.setColor(Color.parseColor("#FF9800"))
        }
        val builder = AlertDialog.Builder(requireActivity())
        val view: View = requireActivity().layoutInflater.inflate(R.layout.dialog_aday_list, null)

        val toolbar = view.findViewById<Toolbar>(R.id.toolbar_aday_list)
        toolbar.background = bg

        val menu = toolbar.menu
        val settingsItem = menu.findItem(R.id.action_search)
        val menuItemSearchView = settingsItem.actionView as SearchView?
        menuItemSearchView!!.queryHint = "Aday Ara"


        menuItemSearchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String): Boolean {
                adapter?.getFilter()?.filter(newText)
                return true
            }
        })


        toolbar.setOnMenuItemClickListener { item: MenuItem ->
            val id = item.itemId
            if (id == R.id.action_search) {
                return@setOnMenuItemClickListener true
            } else if (id == R.id.action_iptal) {
                dismiss()
                return@setOnMenuItemClickListener true
            }
            false
        }
        recyclerView = view.findViewById<RecyclerView>(R.id.recyclerAday)
        recyclerView?.setLayoutManager(LinearLayoutManager(context))
        recyclerView?.setHasFixedSize(true)


        val adapterD = GenericSectionedAdapter<Aday, ItemAdayBinding>(
            context = requireContext(),
            bindingInflater = ItemAdayBinding::inflate,
            getItemText = { "${it.ad.orEmpty()} ${it.soyad.orEmpty()}" },
            onBind = { binding, aday ->
                binding.tvAd.text = aday.ad.orEmpty()
                binding.tvSoyad.text = aday.soyad.orEmpty()
            },
            onItemClick = { aday -> Toast.makeText(context, "Tıklandı: ${aday.ad}", Toast.LENGTH_SHORT).show() },
            onItemLongClick = { aday -> Toast.makeText(context, "Uzun tık: ${aday.ad}", Toast.LENGTH_SHORT).show() },
            areItemsSame = { old, new -> old.ad == new.ad && old.soyad == new.soyad }, // id yoksa ad+soyad
            areContentsSame = { old, new -> old == new }
        )


        adapter = AdayAdapter(requireContext())
        recyclerView?.setAdapter(adapter)

        builder.setView(view)

        loadAdaylar()

        return builder.create()
    }

    private fun loadAdaylar() {
        val adayRef = FirebaseDatabase.getInstance().getReference("adaylar")
        adayRef.orderByChild("kursid").equalTo(kursId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {

                    val temp = mutableListOf<Aday>()

                    for (ds in snapshot.children) {

                        val aday = ds.getValue(Aday::class.java) ?: continue

                        aday.apply {
                            ad = Util.ilkHarfBuyuk(ad).toString()
                            soyad = Util.ilkHarfBuyuk(soyad).toString()
                        }

                        temp.add(aday)
                    }

                    // combinedList burada güncelleniyor
                    adapter?.setData(temp)
                }
                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(context, "Hata: " + error.message, Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onStart() {
        super.onStart()
        if (dialog != null && dialog!!.window != null) {
            // Arka plan drawable
            dialog!!.window!!.setBackgroundDrawableResource(R.drawable.dialog_background)
            dialog!!.window!!.attributes.windowAnimations = R.style.DialogAnimation

            // Elevation (gölge, derinlik)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                dialog!!.window!!.setElevation(20f)
            }
        }
    }
}
