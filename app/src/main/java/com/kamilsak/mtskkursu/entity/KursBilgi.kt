package com.kamilsak.mtskkursu.entity

class KursBilgi : BaseUser {
    var kursAdi: String? = null
    var sehir: String? = null

    constructor()

    constructor(ad: String?, soyad: String?, kursadi: String?, sehir: String?) : super(
        ad!!, soyad!!
    ) {
        this.kursAdi = kursadi
        this.sehir = sehir
    }

    override fun toString(): String {
        super.toString()
        return "KursBilgi{" +
                "kursadi='" + kursAdi + '\'' +
                ", sehir='" + sehir + '\'' + super.toString() +
                '}'
    }
}
