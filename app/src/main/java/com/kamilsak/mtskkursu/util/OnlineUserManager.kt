package com.kamilsak.mtskkursu.util

import com.google.firebase.auth.FirebaseUser
import com.kamilsak.mtskkursu.entity.Aday
import com.kamilsak.mtskkursu.entity.Calisan
import com.kamilsak.mtskkursu.entity.KursBilgi

object OnlineUserManager {

    private var objUser: Any? = null
    private var firebaseUser: FirebaseUser? = null

    private var rol: UserRole? = null
    private var kursId: String? = null

    fun initialize(user: FirebaseUser) {
        firebaseUser = user
    }
    fun getFirebaseUser(): FirebaseUser? {
        return this.firebaseUser
    }

    fun clearUserData() {
        firebaseUser = null
        objUser = null
        rol = null
    }

    enum class UserRole {
        KURUCU,
        CALISAN,
        ADAY
    }

    fun setObjUser(user: Any?) {
        objUser = user
    }

    fun getObjUser(): Any? {
        return when (objUser) {
            is KursBilgi -> objUser as KursBilgi
            is Calisan -> objUser as Calisan
            is Aday -> objUser as Aday
            else -> null
        }
    }

    fun setRole(role: UserRole) {
        rol = role
    }

    fun getRole(): UserRole? {
        return rol
    }
}

// chatGPT cevabı
/*
package com.kamilsak.kurs01.giris.util

import com.google.firebase.auth.FirebaseUser
import com.kamilsak.kurs01.giris.usermodel.Aday
import com.kamilsak.kurs01.giris.usermodel.BaseUser
import com.kamilsak.kurs01.giris.usermodel.Calisan
import com.kamilsak.kurs01.giris.usermodel.KursBilgi

object OnlineUserManager {

    private var firebaseUser: FirebaseUser? = null
    private var customDisplayName: String? = null
    private var profileImageUrl: String? = null

    private var lastActiveTimestamp: Long = System.currentTimeMillis()
    private var isOnline: Boolean = true
    private var status: UserStatus = UserStatus.ONLINE

    var yetki: Rol? = null
        private set

    private var objUser: Any? = null

    enum class UserStatus {
        ONLINE,
        OFFLINE,
        AWAY,
        BUSY,
        INVISIBLE
    }

    enum class Rol {
        KURUCU,
        CALISAN,
        ADAY
    }

    fun setObjUser(user: Any?) {
        objUser = user
    }

    fun getObjUser(): Any? {
        return when (objUser) {
            is KursBilgi -> objUser as KursBilgi
            is Calisan -> objUser as Calisan
            is Aday -> objUser as Aday
            else -> null
        }
    }

    fun getFirebaseUser(): FirebaseUser? {
        return firebaseUser
    }

    fun initializeWithFirebaseUser(user: FirebaseUser) {
        firebaseUser = user
        updateLastActiveTimestamp()
    }

    fun clearUserData() {
        firebaseUser = null
        customDisplayName = null
        profileImageUrl = null
        objUser = null
        yetki = null
        isOnline = false
        status = UserStatus.OFFLINE
    }

    fun getUserId(): String? {
        return firebaseUser?.uid
    }

    fun getDisplayName(): String? {
        customDisplayName?.let {
            return it
        }

        val baseUser = objUser as? BaseUser
        return baseUser?.ad

        // Firebase displayName kullanmak istersen:
        // return firebaseUser?.displayName
    }

    fun getEmail(): String? {
        return firebaseUser?.email
    }

    fun getProfileImageUrl(): String? {
        return profileImageUrl
    }

    fun setYetki(rol: Rol?) {
        yetki = rol
    }

    fun getLastActiveTimestamp(): Long {
        return lastActiveTimestamp
    }

    fun isOnline(): Boolean {
        return isOnline
    }

    fun getStatus(): UserStatus {
        return status
    }

    fun setCustomDisplayName(displayName: String?) {
        customDisplayName = displayName
    }

    fun setProfileImageUrl(imageUrl: String?) {
        profileImageUrl = imageUrl
    }

    fun updateLastActiveTimestamp() {
        lastActiveTimestamp = System.currentTimeMillis()
    }

    fun setOnlineStatus(online: Boolean) {
        isOnline = online
        status = if (online) UserStatus.ONLINE else UserStatus.OFFLINE

        if (online) {
            updateLastActiveTimestamp()
        }
    }

    fun setStatus(newStatus: UserStatus) {
        status = newStatus
        isOnline = newStatus != UserStatus.OFFLINE &&
                newStatus != UserStatus.INVISIBLE
    }

    fun isUserInitialized(): Boolean {
        return firebaseUser != null
    }

    fun getMinutesSinceLastActivity(): Long {
        return (System.currentTimeMillis() - lastActiveTimestamp) / (60 * 1000)
    }

    fun isInactive(inactiveThresholdMinutes: Long): Boolean {
        return getMinutesSinceLastActivity() > inactiveThresholdMinutes
    }
}
 */