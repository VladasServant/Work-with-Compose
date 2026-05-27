package com.example.coursework

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnOpenXml = findViewById<Button>(R.id.btnOpenXml)
        val btnOpenCompose = findViewById<Button>(R.id.btnOpenCompose)

        if (savedInstanceState == null) {
            replaceFragment(ComposeNoteFragment())
        }

        btnOpenXml.setOnClickListener {
            replaceFragment(ClassicNotesFragment())
        }

        btnOpenCompose.setOnClickListener {
            replaceFragment(ComposeNoteFragment())
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}