package com.example.ads

import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform

/** Requests UMP consent before the first ad request. */
object ConsentManager {
    private const val TAG = "ConsentManager"
    private var consentInformation: ConsentInformation? = null

    val privacyOptionsRequired: Boolean
        get() = consentInformation?.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun gather(activity: Activity, onComplete: (Boolean) -> Unit) {
        val information = UserMessagingPlatform.getConsentInformation(activity)
        consentInformation = information
        val parameters = ConsentRequestParameters.Builder().build()
        information.requestConsentInfoUpdate(
            activity,
            parameters,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                    if (error != null) Log.w(TAG, "UMP form: ${error.message}")
                    onComplete(information.canRequestAds())
                }
            },
            { error ->
                Log.w(TAG, "UMP update: ${error.message}")
                // The SDK may use a previously saved consent decision after a
                // transient update failure.
                onComplete(information.canRequestAds())
            },
        )
    }

    fun showPrivacyOptions(activity: Activity, onComplete: (Boolean) -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error: FormError? ->
            if (error != null) Log.w(TAG, "UMP privacy options: ${error.message}")
            onComplete(consentInformation?.canRequestAds() == true)
        }
    }
}