package com.kirillex.multilingo.domain.repository

import kotlinx.coroutines.flow.Flow

interface TranslationRepository {
    /**
     * Translates text
     * Auto-downloading of language packages if there is no on a device
     */
    suspend fun translateText(
        text: String,
        sourceLangCode: String,
        targetLangCode: String
    ): Result<String>

    suspend fun getAvailableLanguages(): Result<List<com.kirillex.multilingo.domain.model.LanguageModel>>

    suspend fun toggleFavorite(word: String, translation: String, sourceLang: String, targetLang: String)
    suspend fun isFavorite(word: String, sourceLang: String, targetLang: String): Boolean
    fun getAllFavorites(): Flow<List<com.kirillex.multilingo.domain.model.FavoriteModel>>
    suspend fun deleteFavoriteById(id: Int)
}
