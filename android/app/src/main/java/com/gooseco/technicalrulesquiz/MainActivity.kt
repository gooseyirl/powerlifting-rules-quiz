package com.gooseco.technicalrulesquiz

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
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

        if (savedInstanceState == null) openDemoScene()
    }

    /** Debug builds only: open the screen named by `--es demo <scene>` (see [Demo]). */
    private fun openDemoScene() {
        val debuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val scene = (if (debuggable) intent.getStringExtra("demo") else null) ?: return
        Demo.scene = scene
        Demo.reviewOpened = false
        binding.root.post {
            val navController = (supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
            when (scene) {
                "setup" -> navController.navigate(R.id.action_home_to_quiz_setup)
                "quiz", "result", "review" ->
                    navController.navigate(R.id.quizFragment, bundleOf("questionCount" to 10))
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
