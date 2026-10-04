package com.kirillex.multilingo.utils

import java.util.Locale

fun getLanguageName(code: String): String {
    val locale = Locale.forLanguageTag(code)
    // Получаем имя языка на текущем языке системы телефона
    return locale.getDisplayName(Locale.getDefault())
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}
