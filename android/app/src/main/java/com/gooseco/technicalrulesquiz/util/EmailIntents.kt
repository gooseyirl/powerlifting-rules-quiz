package com.gooseco.technicalrulesquiz.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.gooseco.technicalrulesquiz.R

object EmailIntents {

    fun compose(to: String, subject: String, body: String): Intent =
        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }

    /**
     * Opens the email app. Starting the intent directly (rather than checking
     * resolveActivity first, which returns null on Android 11+ without a
     * <queries> entry) means the button works; if there's no email app the user
     * is told so instead of nothing happening.
     */
    fun open(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, R.string.no_email_app, Toast.LENGTH_LONG).show()
        }
    }
}
