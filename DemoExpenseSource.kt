package com.example.myapplication.ui.theme

import java.io.IOException
import kotlinx.coroutines.delay

suspend fun loadDemo(fail: Boolean): List<Pair<String, Int>> {
    delay(1500)
    if (fail) throw IOException("Ошибка загрузки")
    return listOf(
        "Кофе" to 150,
        "Такси" to 500,
        "Интернет" to 400
    )
}