package com.example.timpemorsian

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        if (savedInstanceState == null) {
            openFragment(HomeFragment())
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {
                R.id.navHome -> {
                    openFragment(HomeFragment())
                    true
                }

                R.id.navOmpreng -> {
                    openFragment(OmprengFragment())
                    true
                }

                R.id.navSisa -> {
                    openFragment(SisaMakananFragment())
                    true
                }

                R.id.navRiwayat -> {
                    openFragment(RiwayatFragment())
                    true
                }

                R.id.navProfil -> {
                    openFragment(ProfilFragment())
                    true
                }

                else -> false
            }
        }
    }

    private fun openFragment(fragment: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.frameLayout, fragment)
            .commit()
    }
}