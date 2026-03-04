package com.example.githubsearchdebounce.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

class SearchRepository(private val context: Context) {

    private var allRepos: List<GithubRepo>? = null

    private suspend fun loadRepos(): List<GithubRepo> = withContext(Dispatchers.IO) {
        if (allRepos != null) return@withContext allRepos!!

        delay(500)
        val jsonString = context.assets.open("github_repos.json")
            .bufferedReader().use { it.readText() }

        allRepos = Json { ignoreUnknownKeys = true }.decodeFromString(jsonString)
        return@withContext allRepos!!
    }

    suspend fun searchRepos(query: String): List<GithubRepo> = withContext(Dispatchers.Default) {
        if (query.isBlank()) return@withContext emptyList()

        val repos = loadRepos()
        delay(800)

        repos.filter { repo ->
            repo.full_name.contains(query, ignoreCase = true) ||
                    (repo.description?.contains(query, ignoreCase = true) == true)
        }
    }
}