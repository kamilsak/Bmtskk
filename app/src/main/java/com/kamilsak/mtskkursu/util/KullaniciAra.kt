package com.kamilsak.mtskkursu.util

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.kamilsak.mtskkursu.entity.Aday
import com.kamilsak.mtskkursu.entity.Calisan
import com.kamilsak.mtskkursu.entity.KursBilgi

object KullaniciAra {

    interface KullaniciAraCallback {
        fun onYetkiAlindi(
            rol: OnlineUserManager.UserRole?,
            data: Any?
        )
    }

    fun kayitlimiKontrol(
        phoneNumber: String,
        callback: KullaniciAraCallback
    ) {
        val sorgular = listOf(
            RoleQuery(
                OnlineUserManager.UserRole.KURUCU,
                FirebaseUtil.kurslarRef,
                KursBilgi::class.java
            ),
            RoleQuery(
                OnlineUserManager.UserRole.CALISAN,
                FirebaseUtil.calisanlarRef,
                Calisan::class.java
            ),
            RoleQuery(
                OnlineUserManager.UserRole.ADAY,
                FirebaseUtil.adaylarRef,
                Aday::class.java
            )
        )

        kontrolEt(phoneNumber, sorgular, 0, callback)
    }

    private fun kontrolEt(
        phoneNumber: String,
        sorgular: List<RoleQuery<*>>,
        index: Int,
        callback: KullaniciAraCallback
    ) {
        if (index >= sorgular.size) {
            Log.d("Kullanıcı", "Veri bulunamadı.")
            callback.onYetkiAlindi(null, null)
            return
        }

        val sorgu = sorgular[index]

        sorgu.ref.child(phoneNumber)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val obj = snapshot.getValue(sorgu.clazz)

                        if (obj != null) {
                            callback.onYetkiAlindi(sorgu.rol, obj)
                        } else {
                            kontrolEt(
                                phoneNumber,
                                sorgular,
                                index + 1,
                                callback
                            )
                        }
                    } else {
                        kontrolEt(
                            phoneNumber,
                            sorgular,
                            index + 1,
                            callback
                        )
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e(
                        "Firebase",
                        "Veri alınamadı: ${error.message}"
                    )
                    callback.onYetkiAlindi(null, null)
                }
            })
    }

    private data class RoleQuery<T>(
        val rol: OnlineUserManager.UserRole,
        val ref: DatabaseReference,
        val clazz: Class<T>
    )
}
