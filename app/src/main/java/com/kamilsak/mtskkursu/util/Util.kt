package com.kamilsak.mtskkursu.util

import com.kamilsak.mtskkursu.Karsilama
import com.kamilsak.mtskkursu.giris.AdayAnasayfa
import com.kamilsak.mtskkursu.giris.AnaSayfa
import java.util.Locale

object Util {

    fun navigateToHome() =
        when (OnlineUserManager.getRole().toString()) {
            "KURUCU", "CALISAN" -> AnaSayfa::class.java
            "ADAY" -> AdayAnasayfa::class.java
            else -> Karsilama::class.java
        }

    fun formatPhoneNumber(phone: String): String? {

        val phoneLengthTr = 10
        val phoneLengthTrWithZero = 11
        val phoneLengthIntl = 13

        return when {
            phone.length == phoneLengthTr -> "+90$phone"
            phone.length == phoneLengthTrWithZero && phone.startsWith("0") -> "+9$phone"
            phone.length == phoneLengthIntl && phone.startsWith("+") -> phone
            else -> null
        }
    }


    fun parseOneTimeCode(message: String?): String {
        return Regex("\\b\\d{4,6}\\b")
            .find(message.orEmpty())
            ?.value
            .orEmpty()
    }

    fun ilkHarfBuyuk(text: String?): String? {
        if (text == null || text.isEmpty()) {
            return text
        }
        return text.substring(0, 1).uppercase(Locale.getDefault()) + text.substring(1)
            .lowercase(Locale.getDefault())
    }



}