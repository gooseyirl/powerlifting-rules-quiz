package com.gooseco.technicalrulesquiz

import android.os.Looper
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gooseco.technicalrulesquiz.ads.AdsConsent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp-port")
class MainActivityTest {

    private val gateway = FakeConsentGateway()
    private lateinit var controller: ActivityController<MainActivity>

    @Before
    fun setUp() {
        AdsConsent.resetForTest(gateway)
        controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun privacySettings(): View = controller.get().findViewById(R.id.privacy_settings)

    @Test
    fun launchAsksForAdConsent() {
        assertEquals(1, gateway.consentRequests)
    }

    @Test
    fun privacySettingsHiddenWhereConsentIsNotRequired() {
        gateway.finishConsent()
        assertEquals(View.GONE, privacySettings().visibility)
    }

    @Test
    fun privacySettingsShownWhereConsentIsRequired() {
        gateway.privacyOptionsRequired = true
        gateway.finishConsent()
        assertEquals(View.VISIBLE, privacySettings().visibility)

        privacySettings().performClick()
        assertEquals(1, gateway.privacyFormsShown)
    }

    @Test
    fun rotationKeepsTheSameActivity() {
        val before = controller.get()
        RuntimeEnvironment.setQualifiers("w891dp-h411dp-land")
        controller.configurationChange()
        shadowOf(Looper.getMainLooper()).idle()
        assertSame("rotation must not restart the activity", before, controller.get())
        assertEquals(View.VISIBLE, controller.get().findViewById<View>(R.id.btn_start_quiz).visibility)
    }
}
