package com.kamilsak.mtskkursu.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status

class SMSReceiver(
    private val listener: (Intent?) -> Unit = {}
) : BroadcastReceiver() {

    override fun onReceive(
        context: Context?,
        intent: Intent?
    ) {

        if (SmsRetriever.SMS_RETRIEVED_ACTION == intent?.action) {

            val extras = intent.extras ?: return

            val status: Status? =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    extras.getParcelable(
                        SmsRetriever.EXTRA_STATUS,
                        Status::class.java
                    )
                } else {
                    @Suppress("DEPRECATION")
                    extras.getParcelable(SmsRetriever.EXTRA_STATUS)
                }

            if (status == null) return

            when (status.statusCode) {

                CommonStatusCodes.SUCCESS -> {
                    val consentIntent: Intent? =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            extras.getParcelable(
                                SmsRetriever.EXTRA_CONSENT_INTENT,
                                Intent::class.java
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            extras.getParcelable(SmsRetriever.EXTRA_CONSENT_INTENT)
                        }

                    listener(consentIntent)
                }

                CommonStatusCodes.TIMEOUT -> {
                    // Zaman aşımı
                }

                else -> {
                    throw IllegalStateException(
                        "SMSReceiver.kt Beklenmeyen değer: ${status.statusCode}"
                    )
                }
            }
        }
    }

    companion object {

        fun getIntentFilter(): IntentFilter {
            return IntentFilter(
                SmsRetriever.SMS_RETRIEVED_ACTION
            )
        }
    }
}