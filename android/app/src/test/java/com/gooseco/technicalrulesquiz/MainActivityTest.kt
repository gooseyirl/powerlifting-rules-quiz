package com.gooseco.technicalrulesquiz

import android.os.Looper
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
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

    private lateinit var controller: ActivityController<MainActivity>

    @Before
    fun setUp() {
        controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun homeHasNoAdOrPurchaseButtons() {
        val activity = controller.get()
        val ids = listOf("btn_remove_ads", "privacy_settings", "ad_view")
        for (name in ids) {
            val id = activity.resources.getIdentifier(name, "id", activity.packageName)
            assertEquals("$name should be gone", 0, id)
        }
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
