package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.ternakku.local.TokenManager
import com.example.ternakku.network.RetrofitClient
import com.example.ternakku.repository.TernakRepository
import com.example.ternakku.local.ui.navigation.AppNavigation
import com.example.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.createApiService(tokenManager)
        val repository = TernakRepository(apiService, tokenManager)

        setContent {
            TernakKUTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val repo = remember { repository }
                    val tm = remember { tokenManager }
                    AppNavigation(
                        repository = repo,
                        tokenManager = tm
                    )
                }
            }
        }
    }
}