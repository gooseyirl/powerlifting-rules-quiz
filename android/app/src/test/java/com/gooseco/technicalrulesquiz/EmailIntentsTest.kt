package com.gooseco.technicalrulesquiz

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gooseco.technicalrulesquiz.util.EmailIntents
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * The "Suggest a question" and "Report question" buttons used to check
 * resolveActivity() first. On Android 11+ that returns null without a
 * <queries> entry, so the buttons did nothing.
 */
@RunWith(AndroidJUnit4::class)
class EmailIntentsTest {

    private lateinit var activity: Activity
    private val intent = EmailIntents.compose("dev@example.com", "Subject", "Body")

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        // Make startActivity behave like a device: throw when nothing handles the intent.
        shadowOf(activity.application).checkActivities(true)
    }

    @Test
    fun composeBuildsAMailtoIntent() {
        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals("mailto", intent.data?.scheme)
        assertArrayEquals(arrayOf("dev@example.com"), intent.getStringArrayExtra(Intent.EXTRA_EMAIL))
        assertEquals("Subject", intent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals("Body", intent.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun opensTheEmailAppWhenThereIsOne() {
        val mailApp = ComponentName("com.example.mail", "com.example.mail.Compose")
        val pm = shadowOf(activity.packageManager)
        pm.addActivityIfNotPresent(mailApp)
        pm.addIntentFilterForActivity(
            mailApp,
            IntentFilter(Intent.ACTION_SENDTO).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addDataScheme("mailto")
            }
        )

        EmailIntents.open(activity, intent)

        assertEquals(Intent.ACTION_SENDTO, shadowOf(activity).nextStartedActivity?.action)
        assertNull(ShadowToast.getLatestToast())
    }

    @Test
    fun explainsWhenThereIsNoEmailApp() {
        EmailIntents.open(activity, intent)

        assertNull(shadowOf(activity).nextStartedActivity)
        assertEquals(
            activity.getString(R.string.no_email_app),
            ShadowToast.getTextOfLatestToast()
        )
    }
}
