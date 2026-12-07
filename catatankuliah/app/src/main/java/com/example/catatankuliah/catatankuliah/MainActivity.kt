package com.example.catatankuliah.catatankuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.catatankuliah.catatankuliah.ui.TugasScreen
import com.example.catatankuliah.catatankuliah.ui.theme.CatatanKuliahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatatanKuliahTheme {
                TugasScreen()
            }
        }
    }
}
