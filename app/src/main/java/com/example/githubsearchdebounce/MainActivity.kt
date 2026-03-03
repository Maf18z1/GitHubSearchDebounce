// MainActivity.kt
package com.example.githubsearchdebounce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.githubsearchdebounce.data.SearchRepository
import com.example.githubsearchdebounce.ui.SearchScreen
import com.example.githubsearchdebounce.viewmodel.SearchViewModel
import com.example.githubsearchdebounce.viewmodel.SearchViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Создаем репозиторий
        val repository = SearchRepository(applicationContext)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Фабрика для ViewModel с параметром
                    val viewModel: SearchViewModel = viewModel(
                        factory = SearchViewModelFactory(repository)
                    )
                    SearchScreen(viewModel = viewModel)
                }
            }
        }
    }
}