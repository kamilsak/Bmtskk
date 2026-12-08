package com.kamilsak.mtskkursu.giris


import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.semantics.error
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.kamilsak.mtskkursu.R
import com.kamilsak.mtskkursu.databinding.ActivityLoginBinding
import com.kamilsak.mtskkursu.util.FirebaseUtil
import com.kamilsak.mtskkursu.util.OnlineUserManager
import com.kamilsak.mtskkursu.util.SMSReceiver
import com.kamilsak.mtskkursu.util.SharedPrefManager
import androidx.core.view.WindowCompat
import com.kamilsak.mtskkursu.util.KullaniciAra
import com.kamilsak.mtskkursu.util.Util

import java.util.concurrent.TimeUnit

class Login : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var pref: SharedPrefManager

    private var verificationId: String = ""


    private val smsConsentLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {
                val data = result.data

                val message =
                    data?.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)

                if (!message.isNullOrEmpty()) {
                    val code = Util.parseOneTimeCode(message)

                    binding.editTextKod.setText(code)

                    verifyCode(code)
                } else {
                    Toast.makeText(
                        this,
                        "SMS mesajı boş",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(
                    this,
                    "SMS alma başarısız oldu",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val smsBroadcastReceiver = SMSReceiver { consentIntent ->
        try {
            consentIntent?.let {
                smsConsentLauncher.launch(it)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.login_iki)
        ) { view, insets ->

            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        initializeViews()
    }

    private fun initializeViews() = with(binding) {

        editTextPhone.setText(
            SharedPrefManager.getValue(this@Login, "phone")
        )

        startSmsUserConsent()

        loginProgressBar.visibility = View.INVISIBLE

        phoneGonder.setOnClickListener(clickListener)
        kodGonder.setOnClickListener(clickListener)

        editTextKod.addTextChangedListener(codeTextWatcher)


    }

    private val codeTextWatcher = object : TextWatcher {

        override fun beforeTextChanged(
            s: CharSequence?,
            start: Int,
            count: Int,
            after: Int
        ) {
        }

        override fun onTextChanged(
            s: CharSequence?,
            start: Int,
            before: Int,
            count: Int
        ) {
            binding.kodGonder.isEnabled = true
        }

        override fun afterTextChanged(s: Editable?) {
        }
    }

    private val clickListener = View.OnClickListener { view ->
        when (view) {
            binding.phoneGonder -> handlePhoneGonderClick()
            binding.kodGonder -> handleKodGonderClick()
        }
    }

    private fun handlePhoneGonderClick() {
        setLoadingState(true, binding.phoneGonder)

        val phone =
            binding.editTextPhone.text.toString().trim()

        val formattedPhone =
            Util.formatPhoneNumber(phone)

        if (formattedPhone == null) {
            binding.editTextPhone.error =
                "Lütfen geçerli bir telefon numarası giriniz"

            setLoadingState(false, binding.phoneGonder)
            return
        }

        KullaniciAra.kayitlimiKontrol(formattedPhone , object : KullaniciAra.KullaniciAraCallback {
            override fun onYetkiAlindi(
                rol: OnlineUserManager.UserRole?,
                data: Any?
            ) {

                if (rol != null) {
                    OnlineUserManager.setRole(rol)
                    OnlineUserManager.setObjUser(data)
                    phoneGonder(formattedPhone)
                } else {
                    binding.editTextPhone.error = "Kursta kayıtınız bulunamadı."
                    setLoadingState(false, binding.phoneGonder)
                }
            }

        })
        /*
        KullaniciAra.kayitlimiKontrol(formattedPhone, object : KullaniciAra.KullaniciAraCallback ){
            override fun onYetkiAlindi(
                rol: OnlineUserManager.UserRole?,
                data: Any?
            ) {

        }

        KullaniciAra.kayitlimiKontrol(formattedPhone) { rol, data ->

            if (rol != null) {
                OnlineUserManager.setRole(rol)
                OnlineUserManager.setObjUser(data)
                phoneGonder(formattedPhone)
            } else {
                binding.editTextPhone.error =
                    "Kursta kayıtınız bulunamadı."

                setLoadingState(false, binding.phoneGonder)
            }
        }

         */
    }



    private fun handleKodGonderClick() {
        setLoadingState(true, binding.kodGonder)

        val code =
            binding.editTextKod.text.toString().trim()

        if (code.isEmpty()) {
            binding.editTextKod.error =
                "Lütfen geçerli bir kod giriniz"

            setLoadingState(false, binding.kodGonder)
            return
        }

        verifyCode(code)
    }

    private fun setLoadingState(
        isLoading: Boolean,
        button: View
    ) {
        button.isEnabled = !isLoading

        binding.loginProgressBar.visibility =
            if (isLoading) View.VISIBLE else View.INVISIBLE
    }

    private fun phoneGonder(phoneNumber: String) {
        val options =
            PhoneAuthOptions
                .newBuilder(FirebaseUtil.auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(0L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(phoneAuthCallbacks)
                .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private val phoneAuthCallbacks =
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onCodeSent(
                id: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                super.onCodeSent(id, token)

                verificationId = id

                setLoadingState(false, binding.phoneGonder)

                binding.linearKod.visibility = View.VISIBLE
                binding.linearPhone.visibility = View.GONE
            }

            override fun onVerificationCompleted(
                credential: PhoneAuthCredential
            ) {
                val code = credential.smsCode

                if (!code.isNullOrEmpty()) {
                    binding.editTextKod.setText(code)
                    verifyCode(code)
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Toast.makeText(
                    this@Login,
                    "Gönderi başarısız: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

                Log.e(
                    "HATA",
                    e.localizedMessage ?: "Firebase doğrulama hatası"
                )

                setLoadingState(false, binding.phoneGonder)

                binding.linearKod.visibility = View.GONE
                binding.linearPhone.visibility = View.VISIBLE
            }
        }

    private fun verifyCode(code: String) {
        if (verificationId.isEmpty()) {
            Toast.makeText(
                this,
                "Doğrulama ID bulunamadı. Kodu tekrar gönderin.",
                Toast.LENGTH_SHORT
            ).show()

            setLoadingState(false, binding.kodGonder)
            return
        }

        val credential =
            PhoneAuthProvider.getCredential(
                verificationId,
                code
            )

        signInWithCredential(credential)
    }

    private fun signInWithCredential(
        credential: PhoneAuthCredential
    ) {
        FirebaseUtil.auth
            .signInWithCredential(credential)
            .addOnCompleteListener { task ->

                binding.loginProgressBar.visibility = View.INVISIBLE

                if (task.isSuccessful) {
                    val user = FirebaseUtil.auth.currentUser

                    if (user == null) {
                        Toast.makeText(
                            this,
                            "Kullanıcı bilgisi alınamadı",
                            Toast.LENGTH_SHORT
                        ).show()

                        binding.kodGonder.isEnabled = true
                        return@addOnCompleteListener
                    }

                    user.getIdToken(true)
                        .addOnSuccessListener {
                            OnlineUserManager.initialize(user)

                            saveUserData(user)

                            val target =
                                Util.navigateToHome()
                            navigateTo(target)
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(
                                this,
                                "Token alınamadı: ${e.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()

                            binding.kodGonder.isEnabled = true
                        }

                } else {
                    Toast.makeText(
                        this,
                        "Kod doğrulama başarısız: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()

                    binding.kodGonder.isEnabled = true
                }
            }
    }

    private fun startSmsUserConsent() {
        val client = SmsRetriever.getClient(this)

        client.startSmsUserConsent(null)
    }

    override fun onResume() {
        super.onResume()

        val intentFilter =
            IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                smsBroadcastReceiver,
                intentFilter,
                Context.RECEIVER_EXPORTED
            )
        } else {
            registerReceiver(
                smsBroadcastReceiver,
                SMSReceiver.getIntentFilter()
            )
        }
    }

    override fun onPause() {
        super.onPause()

        try {
            unregisterReceiver(smsBroadcastReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveUserData(user: FirebaseUser) {
        SharedPrefManager.clear(this)
        SharedPrefManager.kullaniciKaydet(this, user)
    }

    private fun navigateTo(targetActivity: Class<*>) {
        val intent = Intent(this, targetActivity)
        startActivity(intent)
        finish()
    }
}