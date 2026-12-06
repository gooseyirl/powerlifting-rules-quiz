package com.gooseco.technicalrulesquiz

import android.app.Activity
import android.content.Context
import com.gooseco.technicalrulesquiz.ads.AdsConsent

/** Stands in for Google's consent SDK and the Mobile Ads SDK in tests. */
class FakeConsentGateway(
    var canRequestAds: Boolean = false,
    var privacyOptionsRequired: Boolean = false,
    /** What canRequestAds becomes once the consent form is answered. */
    var consentAfterForm: Boolean = true,
) : AdsConsent.Gateway {
    var consentRequests = 0
    var adsStarts = 0
    var privacyFormsShown = 0
    private var pendingConsent: (() -> Unit)? = null

    override fun requestConsent(activity: Activity, onDone: () -> Unit) {
        consentRequests++
        pendingConsent = onDone
    }

    /** The user answers the consent form (or no form was needed). */
    fun finishConsent() {
        canRequestAds = consentAfterForm
        pendingConsent?.invoke()
        pendingConsent = null
    }

    override fun canRequestAds(context: Context) = canRequestAds
    override fun isPrivacyOptionsRequired(context: Context) = privacyOptionsRequired

    override fun showPrivacyOptions(activity: Activity, onDone: () -> Unit) {
        privacyFormsShown++
        onDone()
    }

    override fun startAds(context: Context, onDone: () -> Unit) {
        adsStarts++
        onDone()
    }
}
