package com.kamilsak.mtskkursu.giris.yonetici

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.database.DatabaseReference
import com.kamilsak.mtskkursu.R
import com.kamilsak.mtskkursu.util.FirebaseUtil
import com.kamilsak.mtskkursu.util.KullaniciAra
import com.kamilsak.mtskkursu.entity.Aday
import com.kamilsak.mtskkursu.util.OnlineUserManager
import com.kamilsak.mtskkursu.util.Util.formatPhoneNumber

class AdayEkleDialog : DialogFragment() {
    private var etAd: EditText? = null
    private var etSoyad: EditText? = null
    private var etTel: EditText? = null
    private var etKursId: EditText? = null

    private var context: Context? = null


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val drawable = ContextCompat.getDrawable(requireContext(), R.drawable.dialog_background)
        var bg: GradientDrawable? = null
        if (drawable is GradientDrawable) {
            bg = drawable.mutate() as GradientDrawable
            bg.setColor(Color.parseColor("#FF9800"))
        }


        val builder = AlertDialog.Builder(requireActivity())
        val inflater = requireActivity().layoutInflater
        val view: View = inflater.inflate(R.layout.dialog_aday_ekle, null)

        etAd = view.findViewById<EditText>(R.id.inputAd)
        etSoyad = view.findViewById<EditText>(R.id.inputSoyad)
        etTel = view.findViewById<EditText>(R.id.inputTelefon)
        etKursId = view.findViewById<EditText>(R.id.inputKursId)
        etKursId?.visibility = View.GONE

        val toolbar = view.findViewById<Toolbar>(R.id.toolbar)
        toolbar.background = bg
        val menu = toolbar.menu
        val settingsItem = menu.findItem(R.id.action_search)
        settingsItem.setVisible(false)

        toolbar.setOnMenuItemClickListener { item: MenuItem ->
            val id = item.itemId
            if (id == R.id.action_save) {
                val ad = etAd?.getText().toString().trim { it <= ' ' }
                val soyad = etSoyad?.getText().toString().trim { it <= ' ' }
                var tel = etTel?.getText().toString().trim { it <= ' ' }


                if (ad.isEmpty() || soyad.isEmpty() || tel.isEmpty()) {
                    Toast.makeText(getContext(), "Tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                    return@setOnMenuItemClickListener false
                } else {
                    tel = formatPhoneNumber(tel).toString()
                    if (tel == null) {
                        Toast.makeText(
                            getContext(),
                            "Geçerli bir telefon numarası girin",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnMenuItemClickListener false
                    }

                    val kursiD: String =
                        OnlineUserManager.getFirebaseUser()?.getPhoneNumber().toString()
                    val aday: Aday = Aday(ad, soyad, kursiD)
                    adayKaydet(aday, tel)
                }
                return@setOnMenuItemClickListener true
            } else if (id == R.id.action_iptal) {
                dismiss()
                return@setOnMenuItemClickListener true
            }
            false
        }

        builder.setView(view)
        return builder.create()
    }

    override fun onStart() {
        super.onStart()
        context = getContext()
        if (dialog != null && dialog!!.window != null) {
            dialog!!.window!!.setLayout(
                (resources.displayMetrics.widthPixels * 0.85).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            // Arka plan drawable
            dialog!!.window!!.setBackgroundDrawableResource(R.drawable.dialog_background)
            dialog!!.window!!.attributes.windowAnimations = R.style.DialogAnimation

            // Elevation (gölge, derinlik)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                dialog!!.window!!.setElevation(20f)
            }
        }
    }


    fun adayKaydet(aday: Aday?, girilenNumara: String) {

        KullaniciAra.kayitlimiKontrol(girilenNumara, object : KullaniciAra.KullaniciAraCallback {
            override fun onYetkiAlindi(rol: OnlineUserManager.UserRole?, data: Any?) {

                if (data != null) {
                    Toast.makeText(context, "Aday zaten var: $girilenNumara ", Toast.LENGTH_SHORT)
                        .show()
                } else {
                    val adaylarRef: DatabaseReference = FirebaseUtil.adaylarRef
                    adaylarRef.child(girilenNumara).setValue(aday)
                        .addOnSuccessListener(OnSuccessListener<Void?> {
                            dismiss()
                            Toast.makeText(
                                context,
                                "Firebase , Yeni aday kaydedildi: $girilenNumara",
                                Toast.LENGTH_SHORT
                            ).show()
                        })
                        .addOnFailureListener { e: Exception ->
                            Log.e("Firebase", "Hata: " + e.message)
                        }
                }
        }})
    }








}