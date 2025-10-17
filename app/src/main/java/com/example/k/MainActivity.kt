package com.example.k

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.k.presentation.screens.WorkoutsFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WorkoutsFragment.newInstance())
                .commit()
        }
    }
}