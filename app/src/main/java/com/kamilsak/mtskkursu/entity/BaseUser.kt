package com.kamilsak.mtskkursu.entity

abstract class BaseUser(

    open var ad: String = "",
    open var soyad: String = "",
    open var kursid: String = ""

) {

    constructor(
        ad: String,
        soyad: String
    ) : this(ad, soyad, "")

    override fun toString(): String {
        return "BaseUser(ad='$ad', soyad='$soyad', kursid='$kursid')"
    }
}