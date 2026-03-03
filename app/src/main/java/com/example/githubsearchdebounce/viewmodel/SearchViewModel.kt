package com.example.githubsearchdebounce.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubsearchdebounce.data.GithubRepo
import com.example.githubsearchdebounce.data.SearchRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: SearchRepository
) : ViewModel() {

    // Состояния UI, обёрнутые в mutableStateOf (теперь Compose будет видеть изменения)
    var searchResults by mutableStateOf(emptyList<GithubRepo>())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var currentSearchJob: Job? = null

    fun performSearch(query: String) {
        // Отменяем предыдущий поиск, если он ещё выполняется
        currentSearchJob?.cancel()

        currentSearchJob = viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = try {
                repository.searchRepos(query)
            } catch (e: Exception) {
                errorMessage = "Ошибка: ${e.message}"
                emptyList()
            } finally {
                // Гарантированно сбрасываем флаг загрузки, даже если произошла отмена или исключение
                isLoading = false
            }

            searchResults = result
        }
    }

    fun cancelSearch() {
        currentSearchJob?.cancel()
        isLoading = false
    }
}