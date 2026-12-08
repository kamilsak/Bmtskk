package com.kamilsak.mtskkursu.util

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

object FirebaseUtil {

    private const val DATABASE_URL =
        "https://kurs01-8eb43-default-rtdb.europe-west1.firebasedatabase.app/"

    private val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DATABASE_URL)
    }

    val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    fun ref(path: String): DatabaseReference {
        return database.getReference(path)
    }

    val kurslarRef: DatabaseReference by lazy {
        ref("kursgenelbilgileri")
    }

    val calisanlarRef: DatabaseReference by lazy {
        ref("calisanlar")
    }

    val adaylarRef: DatabaseReference by lazy {
        ref("adaylar")
    }

    val soruKaynaklariRef: DatabaseReference by lazy {
        ref("sorukaynaklari")
    }

    val sinavlarRef: DatabaseReference by lazy {
        ref("sinavlar")
    }
}