package com.kamilsak.mtskkursu.entity

class Calisan : BaseUser {
    var gorev: String? = null

    constructor()

    constructor(ad: String?, soyad: String?, kursid: String?, gorev: String?) : super(
        ad!!, soyad!!, kursid!!
    ) {
        this.gorev = gorev
    }

    override fun toString(): String {
        return "Calisan{" +
                "gorev='" + gorev + '\'' + super.toString() +
                '}'
    }
}