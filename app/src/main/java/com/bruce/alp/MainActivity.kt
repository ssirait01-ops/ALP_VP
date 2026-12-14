package com.bruce.alp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.navigation.AppNavGraph
import com.bruce.alp.rest.RestSessionState
import com.bruce.alp.ui.theme.ALPTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Repository jadwal & alarm sudah disiapkan di AlpApp.
        ExerciseRepository.init(applicationContext)

        setContent {
            ALPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavGraph()
                }
            }
        }
    }

    // Dipakai receiver timer istirahat: kalau aplikasi sedang terlihat, pop up di layar sudah cukup.
    override fun onStart() {
        super.onStart()
        RestSessionState.appVisible = true
    }

    override fun onStop() {
        RestSessionState.appVisible = false
        super.onStop()
    }
}
