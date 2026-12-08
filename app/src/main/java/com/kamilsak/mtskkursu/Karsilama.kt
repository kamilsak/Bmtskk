package com.kamilsak.mtskkursu

import android.content.Intent
import android.graphics.drawable.AnimatedVectorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.vectordrawable.graphics.drawable.AnimatedVectorDrawableCompat
import com.google.firebase.auth.FirebaseUser
import com.kamilsak.mtskkursu.databinding.KarsilamaBinding
import com.kamilsak.mtskkursu.giris.AnaSayfa
import com.kamilsak.mtskkursu.giris.Login
import com.kamilsak.mtskkursu.util.FirebaseUtil
import com.kamilsak.mtskkursu.util.KullaniciAra
import com.kamilsak.mtskkursu.util.OnlineUserManager
import com.kamilsak.mtskkursu.util.SharedPrefManager
import com.kamilsak.mtskkursu.util.Util

class Karsilama : ComponentActivity() {

    private lateinit var binding: KarsilamaBinding

    private val SPLASH_DELAY_MS: Long = 4300
    private var imageView: ImageView? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = KarsilamaBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            v.setPadding(0, 0, 0, 0)
            insets
        }
        initViews()
        startLogoAnimation()
        startSplashDelay()
    }

    private fun initViews() {
        imageView = binding.imageLogo
    }

    private fun startLogoAnimation() {
        imageView!!.setImageResource(R.drawable.avd_anim)
        val drawable = imageView!!.drawable
        if (drawable is AnimatedVectorDrawableCompat) {
            drawable.start()
        } else if (drawable is AnimatedVectorDrawable) {
            drawable.start()
        }
    }

    private fun startSplashDelay() {
        handler.postDelayed({
            var currentUser: FirebaseUser? = FirebaseUtil.auth.currentUser
            if (currentUser != null) {
                SharedPrefManager.clear(this)
                SharedPrefManager.kullaniciKaydet(this, currentUser)

                OnlineUserManager.initialize(currentUser)

                KullaniciAra.kayitlimiKontrol(currentUser.phoneNumber.toString(), object : KullaniciAra.KullaniciAraCallback {
                    override fun onYetkiAlindi(rol: OnlineUserManager.UserRole?, data: Any?) {
                        if (rol != null) {
                            OnlineUserManager.setRole(rol)
                        }
                        OnlineUserManager.setObjUser(data)
                        val target: Class<*> = Util.navigateToHome()

                        startActivity(Intent(this@Karsilama, target))
                        finish()
                    }

                })
            } else {
                startActivity(Intent(this, Login::class.java))
                finish()
            }
        }, SPLASH_DELAY_MS)
    }

}
