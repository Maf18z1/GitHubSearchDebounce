// data/SearchRepository.kt
package com.example.githubsearchdebounce.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

class SearchRepository(private val context: Context) {

    private var allRepos: List<GithubRepo>? = null

    // Загружаем JSON один раз (имитация загрузки из сети/диска)
    private suspend fun loadRepos(): List<GithubRepo> = withContext(Dispatchers.IO) {
        if (allRepos != null) return@withContext allRepos!!

        delay(500) // Имитация задержки загрузки списка (как в методичке)
        val jsonString = context.assets.open("github_repos.json")
            .bufferedReader().use { it.readText() }

        // Используем kotlinx.serialization для парсинга
        allRepos = Json { ignoreUnknownKeys = true }.decodeFromString(jsonString)
        return@withContext allRepos!!
    }

    // Функция поиска с искусственной задержкой (имитация сети)
    suspend fun searchRepos(query: String): List<GithubRepo> = withContext(Dispatchers.Default) {
        if (query.isBlank()) return@withContext emptyList()

        val repos = loadRepos()
        delay(800) // Имитация долгого поиска/сетевого запроса

        // Фильтрация по названию и описанию
        repos.filter { repo ->
            repo.full_name.contains(query, ignoreCase = true) ||
                    (repo.description?.contains(query, ignoreCase = true) == true)
        }
    }
}