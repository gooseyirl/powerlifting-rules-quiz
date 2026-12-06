package com.gooseco.technicalrulesquiz

import android.app.Activity
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gooseco.technicalrulesquiz.ads.AdsConsent
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric

/** Ads must not be requested until consent allows it (AdMob's EU consent rule). */
@RunWith(AndroidJUnit4::class)
class AdsConsentTest {

    private val gateway = FakeConsentGateway()
    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()
    private lateinit var activity: Activity

    @Before
    fun setUp() {
        AdsConsent.resetForTest(gateway)
        activity = Robolectric.buildActivity(Activity::class.java).setup().get()
    }

    @Test
    fun bannerWaitsUntilConsentIsGiven() {
        var loads = 0
        AdsConsent.gather(activity)
        AdsConsent.whenReady(context) { loads++ }
        assertEquals("no ad before consent", 0, loads)
        assertEquals(0, gateway.adsStarts)

        gateway.finishConsent()
        assertEquals(1, loads)
        assertEquals(1, gateway.adsStarts)
    }

    @Test
    fun noAdsWhenConsentDoesNotAllowThem() {
        gateway.consentAfterForm = false
        var loads = 0
        AdsConsent.gather(activity)
        AdsConsent.whenReady(context) { loads++ }
        gateway.finishConsent()
        assertEquals(0, loads)
        assertEquals(0, gateway.adsStarts)
    }

    @Test
    fun consentFromAnEarlierLaunchStartsAdsStraightAway() {
        gateway.canRequestAds = true
        var loads = 0
        AdsConsent.gather(activity)
        AdsConsent.whenReady(context) { loads++ }
        assertEquals(1, loads)
        assertEquals("consent is still refreshed on every launch", 1, gateway.consentRequests)
    }

    @Test
    fun adsSdkStartsOnlyOnce() {
        gateway.canRequestAds = true
        AdsConsent.gather(activity)
        repeat(3) { AdsConsent.whenReady(context) {} }
        gateway.finishConsent()
        AdsConsent.gather(activity)
        assertEquals(1, gateway.adsStarts)
    }

    @Test
    fun changingConsentInPrivacySettingsCanStartAds() {
        var loads = 0
        AdsConsent.whenReady(context) { loads++ }
        gateway.canRequestAds = true
        AdsConsent.showPrivacyOptions(activity)
        assertEquals(1, gateway.privacyFormsShown)
        assertEquals(1, loads)
    }
}
