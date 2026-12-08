package com.kamilsak.mtskkursu.giris

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.kamilsak.mtskkursu.R
import com.kamilsak.mtskkursu.giris.yonetici.AdayEkleDialog
import com.kamilsak.mtskkursu.giris.yonetici.AdayListDialog
import com.kamilsak.mtskkursu.util.OnlineUserManager

class AnaSayfa : AdayAnasayfa() {


    var database: FirebaseDatabase? = null
    var reference: DatabaseReference? = null
    private val saveDatabase: Button? = null
    private val deleteDatabase: Button? = null
    private val dX = 0f
    private val dY = 0f
    private val lastAction = 0
    private val startClickTime: Long = 0

    private var fab: FloatingActionButton? = null

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeViews()
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun initializeViews() {
        database =
            FirebaseDatabase.getInstance("https://kurs01-8eb43-default-rtdb.europe-west1.firebasedatabase.app/")
        reference = database!!.getReference("users")
        fab = findViewById(R.id.fabMenu)
        fab?.visibility = View.VISIBLE

        if (fab != null) {
            fab!!.contentDescription = "Ekle butonu, sürüklenebilir"
            fab!!.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES

            fab!!.setOnTouchListener(object : OnTouchListener {
                private var dX = 0f
                private var dY = 0f
                private var lastAction = 0

                override fun onTouch(view: View, event: MotionEvent): Boolean {
                    val parent =
                        view.parent as RelativeLayout // FAB'in bağlı olduğu parent
                    val parentWidth = parent.width
                    val parentHeight = parent.height

                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            dX = view.x - event.rawX
                            dY = view.y - event.rawY
                            lastAction = MotionEvent.ACTION_DOWN
                            return true
                        }

                        MotionEvent.ACTION_MOVE -> {
                            // Yeni koordinatlar
                            var newX = event.rawX + dX
                            var newY = event.rawY + dY

                            // FAB boyutları
                            val fabWidth = view.width
                            val fabHeight = view.height

                            // Yatay sınırlar
                            if (newX < 0) newX = 0f
                            if (newX > parentWidth - fabWidth) newX =
                                (parentWidth - fabWidth).toFloat()

                            // Dikey sınırlar
                            if (newY < 0) newY = 0f
                            if (newY > parentHeight - fabHeight) newY =
                                (parentHeight - fabHeight).toFloat()

                            // Pozisyonu güncelle
                            view.animate()
                                .x(newX)
                                .y(newY)
                                .setDuration(0)
                                .start()

                            lastAction = MotionEvent.ACTION_MOVE
                            return true
                        }

                        MotionEvent.ACTION_UP -> {
                            if (lastAction == MotionEvent.ACTION_DOWN) {
                                // showTopSnackbar("FAB yeni  tıklandı!", "Kapat");

                                view.performClick() // Tıklama olayını tetikler
                                Toast.makeText(
                                    this@AnaSayfa,
                                    "rol " + OnlineUserManager.getRole()
                                        .toString(),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            return true
                        }

                        else -> return false
                    }
                }
            })





            fab!!.setOnClickListener { v: View? ->
                val bottomSheetDialog = BottomSheetDialog(this@AnaSayfa)
                val sheetView: View =
                    layoutInflater.inflate(R.layout.snackbar_custom, null)
                bottomSheetDialog.setContentView(sheetView)

                sheetView.findViewById<View>(R.id.btnAdayEkle)
                    .setOnClickListener { v1: View? ->
                        val dialog: AdayEkleDialog = AdayEkleDialog()
                        dialog.show(supportFragmentManager, "AdayEkleDialog")
                        Toast.makeText(
                            this@AnaSayfa,
                            "Aday Ekle",
                            Toast.LENGTH_SHORT
                        ).show()
                        bottomSheetDialog.dismiss()
                    }

                sheetView.findViewById<View>(R.id.btnCalisanEkle)
                    .setOnClickListener { v1: View? ->
                        val tel: String =
                            OnlineUserManager.getFirebaseUser()?.phoneNumber.toString()
                        AdayListDialog(tel).show(supportFragmentManager, "aday_list")

                        Toast.makeText(
                            this@AnaSayfa,
                            "Çalışan Ekle",
                            Toast.LENGTH_SHORT
                        ).show()
                        bottomSheetDialog.dismiss()
                    }

                sheetView.findViewById<View>(R.id.btnSinavPerformans)
                    .setOnClickListener { v1: View? ->
                        Toast.makeText(
                            this@AnaSayfa,
                            "Sınav Performansları",
                            Toast.LENGTH_SHORT
                        ).show()
                        bottomSheetDialog.dismiss()
                    }
                bottomSheetDialog.show()
            }

        }
    }

}