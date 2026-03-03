// util/Debounce.kt
package com.example.githubsearchdebounce.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Универсальная функция debounce, как в методичке (Часть V, Задание 3)
fun <T> CoroutineScope.debounce(
    waitMs: Long = 500L, // Задержка 500 мс, как в примере
    destinationFunction: (T) -> Unit
): (T) -> Unit {
    var debounceJob: Job? = null

    return { param: T ->
        debounceJob?.cancel() // Отменяем предыдущую задачу (ключевое требование!)
        debounceJob = launch {
            delay(waitMs)      // Ждем, пока пользователь перестанет печатать
            destinationFunction(param) // Запускаем поиск
        }
    }
}