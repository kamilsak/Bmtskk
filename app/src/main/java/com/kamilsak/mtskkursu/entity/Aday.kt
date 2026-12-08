package com.kamilsak.mtskkursu.entity

class Aday : BaseUser {
    constructor()

    constructor(ad: String?, soyad: String?, kursid: String?) : super(
        ad!!,
        soyad!!, kursid!!
    )

    override fun toString(): String {
        return super.toString()
    }
}