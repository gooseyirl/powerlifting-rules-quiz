package com.gooseco.technicalrulesquiz

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
import com.gooseco.technicalrulesquiz.ads.AdsConsent
import com.gooseco.technicalrulesquiz.billing.BillingManager
import com.gooseco.technicalrulesquiz.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Each screen pads itself for the status and navigation bars at the top
        // and bottom. In landscape the navigation bar or camera cutout can sit at
        // the side, so pad for those here and pass the insets on to the screens.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val sides = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(left = sides.left, right = sides.right)
            insets
        }

        // Ask for ad consent (where the law requires it) before any ad loads.
        // Users who removed ads never see a consent form.
        if (BuildConfig.SHOW_ADS && !BillingManager.isAdsRemoved(this)) {
            AdsConsent.gather(this)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
