package com.kirillex.multilingo.presentation.translator

import com.kirillex.multilingo.R
import com.kirillex.multilingo.domain.model.FavoriteModel
import com.kirillex.multilingo.domain.model.LanguageModel
import com.kirillex.multilingo.domain.repository.TranslationRepository
import com.kirillex.multilingo.utils.getLanguageName
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class TranslatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeTranslationRepository

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        repository = FakeTranslationRepository()
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    private fun createViewModel(): TranslatorViewModel = TranslatorViewModel(repository)

    @Test
    fun `when view model is created then initial state is initialized`() = runTest {
        val availableLanguages = listOf(
            LanguageModel("en", "English"),
            LanguageModel("es", "Spanish"),
            LanguageModel("fr", "French")
        )
        repository.availableLanguagesResult = Result.success(availableLanguages)

        val viewModel = createViewModel()

        val state = viewModel.viewState.value
        val systemLangCode = Locale.getDefault().language
        val expectedTargetCode = if (systemLangCode == "es") "en" else "es"

        assertEquals(1, state.tabs.size)
        assertTrue(state.selectedTabId.isNotBlank())
        assertEquals(state.tabs.first().id, state.selectedTabId)

        val tab = state.currentTab
        assertNotNull(tab)
        tab!!
        assertEquals(systemLangCode.uppercase(Locale.ROOT), tab.tabName)
        assertEquals(systemLangCode, tab.sourceLangCode)
        assertEquals(getLanguageName(systemLangCode), tab.sourceLanguageName)
        assertEquals("", tab.inputText)
        assertNull(tab.selectedWordRange)

        assertEquals(1, tab.results.size)
        val result = tab.results.first()
        assertEquals(expectedTargetCode, result.targetLangCode)
        assertEquals(getLanguageName(expectedTargetCode), result.targetLanguageName)
        assertEquals("", result.translatedText)
        assertFalse(result.isLoading)
        assertNull(result.error)
        assertFalse(result.isTranslationFavorite)

        advanceUntilIdle()

        assertEquals(availableLanguages, viewModel.viewState.value.availableLanguages)
    }

    @Test
    fun `when input text changes then state updates source text`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(TranslatorIntent.ChangeInputText("Hello world"))

        val tab = viewModel.viewState.value.currentTab
        assertNotNull(tab)
        assertEquals("Hello world", tab!!.inputText)
        assertNull(tab.selectedWordRange)
    }

    @Test
    fun `when input text changes then translation runs after debounce`() = runTest {
        repository.translateResult = Result.success("Hola mundo")
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(TranslatorIntent.ChangeInputText("Hello world"))

        advanceTimeBy(599)
        runCurrent()
        assertTrue(repository.translateCalls.isEmpty())

        advanceTimeBy(1)
        advanceUntilIdle()

        val tab = viewModel.viewState.value.currentTab!!
        val result = tab.results.first()
        val expectedSource = Locale.getDefault().language
        val expectedTarget = if (expectedSource == "es") "en" else "es"

        assertEquals(1, repository.translateCalls.size)
        val call = repository.translateCalls.single()
        assertEquals("Hello world", call.text)
        assertEquals(expectedSource, call.sourceLangCode)
        assertEquals(expectedTarget, call.targetLangCode)

        assertEquals("Hola mundo", result.translatedText)
        assertFalse(result.isLoading)
        assertNull(result.error)
    }

    @Test
    fun `when execute translation succeeds then state shows loading then translated text`() = runTest {
        repository.translateResult = Result.success("Bonjour")
        repository.translateGate = CompletableDeferred()
        val viewModel = createViewModel()
        advanceUntilIdle()

        val tabBefore = viewModel.viewState.value.currentTab!!
        viewModel.handleIntent(TranslatorIntent.ChangeInputText("Hello"))
        // Complete the debounced auto-translation first so we can observe ExecuteTranslation cleanly.
        repository.translateGate!!.complete(Unit)
        advanceUntilIdle()
        repository.translateCalls.clear()

        // Prepare a new gate for the explicit ExecuteTranslation call.
        repository.translateGate = CompletableDeferred()
        repository.translateResult = Result.success("Salut")

        viewModel.handleIntent(TranslatorIntent.ExecuteTranslation)
        runCurrent()

        val loadingResult = viewModel.viewState.value.currentTab!!.results.first()
        assertTrue(loadingResult.isLoading)
        assertNull(loadingResult.error)

        repository.translateGate!!.complete(Unit)
        advanceUntilIdle()

        val successResult = viewModel.viewState.value.currentTab!!.results.first()
        assertFalse(successResult.isLoading)
        assertEquals("Salut", successResult.translatedText)
        assertNull(successResult.error)
        assertEquals(1, repository.translateCalls.size)
        assertEquals("Hello", repository.translateCalls.single().text)
        assertEquals(tabBefore.sourceLangCode, repository.translateCalls.single().sourceLangCode)
    }

    @Test
    fun `when execute translation fails then state shows error and emits toast effect`() = runTest {
        repository.translateResult = Result.success("ok")
        val viewModel = createViewModel()
        advanceUntilIdle()

        val effects = mutableListOf<TranslatorEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.collect { effects.add(it) }
        }

        viewModel.handleIntent(TranslatorIntent.ChangeInputText("Hello"))
        advanceUntilIdle()
        effects.clear()
        repository.translateCalls.clear()

        repository.translateGate = CompletableDeferred()
        repository.translateResult = Result.failure(IllegalStateException("boom"))

        viewModel.handleIntent(TranslatorIntent.ExecuteTranslation)
        runCurrent()

        val loadingResult = viewModel.viewState.value.currentTab!!.results.first()
        assertTrue(loadingResult.isLoading)
        assertNull(loadingResult.error)

        repository.translateGate!!.complete(Unit)
        advanceUntilIdle()

        val failedResult = viewModel.viewState.value.currentTab!!.results.first()
        assertFalse(failedResult.isLoading)
        assertEquals("boom", failedResult.error)

        val toast = effects.filterIsInstance<TranslatorEffect.ShowToastRes>().lastOrNull()
        assertNotNull(toast)
        assertEquals(R.string.error_prefix, toast!!.resId)
        assertEquals(listOf("boom"), toast.args)
    }

    @Test
    fun `when input text becomes blank then translation result is cleared`() = runTest {
        repository.translateResult = Result.success("Hola")
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.handleIntent(TranslatorIntent.ChangeInputText("Hello"))
        advanceUntilIdle()
        assertEquals("Hola", viewModel.viewState.value.currentTab!!.results.first().translatedText)

        viewModel.handleIntent(TranslatorIntent.ChangeInputText(""))
        advanceUntilIdle()

        val result = viewModel.viewState.value.currentTab!!.results.first()
        assertEquals("", result.translatedText)
        assertFalse(result.isTranslationFavorite)
        assertFalse(result.isLoading)
        assertNull(result.error)
    }

    private class FakeTranslationRepository : TranslationRepository {
        var availableLanguagesResult: Result<List<LanguageModel>> = Result.success(emptyList())
        var translateResult: Result<String> = Result.success("")
        var translateGate: CompletableDeferred<Unit>? = null
        val translateCalls = mutableListOf<TranslateCall>()
        val favoritesFlow = MutableStateFlow<List<FavoriteModel>>(emptyList())
        val favoriteKeys: MutableSet<String> = linkedSetOf()

        data class TranslateCall(
            val text: String,
            val sourceLangCode: String,
            val targetLangCode: String
        )

        override suspend fun translateText(
            text: String,
            sourceLangCode: String,
            targetLangCode: String
        ): Result<String> {
            translateCalls += TranslateCall(text, sourceLangCode, targetLangCode)
            translateGate?.await()
            return translateResult
        }

        override suspend fun getAvailableLanguages(): Result<List<LanguageModel>> = availableLanguagesResult

        override suspend fun toggleFavorite(
            word: String,
            translation: String,
            sourceLang: String,
            targetLang: String
        ) {
            val key = favoriteKey(word, sourceLang, targetLang)
            if (!favoriteKeys.add(key)) {
                favoriteKeys.remove(key)
            }
        }

        override suspend fun isFavorite(word: String, sourceLang: String, targetLang: String): Boolean {
            return favoriteKey(word, sourceLang, targetLang) in favoriteKeys
        }

        override fun getAllFavorites(): Flow<List<FavoriteModel>> = favoritesFlow

        override suspend fun deleteFavoriteById(id: Int) {
            // No-op for tests.
        }

        private fun favoriteKey(word: String, sourceLang: String, targetLang: String): String {
            return "$word|$sourceLang|$targetLang"
        }
    }
}
