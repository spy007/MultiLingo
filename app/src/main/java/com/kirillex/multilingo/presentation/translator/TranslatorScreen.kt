package com.kirillex.multilingo.presentation.translator

import android.annotation.SuppressLint
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kirillex.multilingo.R
import com.kirillex.multilingo.presentation.translator.components.*
import com.kirillex.multilingo.ui.theme.*
import com.kirillex.multilingo.utils.TextToSpeechManager

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun TranslatorScreen(modifier: Modifier = Modifier) {
    val viewModel: TranslatorViewModel = hiltViewModel()
    val state by viewModel.viewState.collectAsState()

    val context = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    val ttsManager = remember {
        if (isInspectionMode) null else TextToSpeechManager(context)
    }
    val clipboard = LocalClipboard.current

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val spokenText =
                data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            spokenText?.let {
                viewModel.handleIntent(TranslatorIntent.ChangeInputText(it))
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { ttsManager?.shutdown() }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TranslatorEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }

                is TranslatorEffect.ShowToastRes -> {
                    val message = context.getString(effect.resId, *effect.args.toTypedArray())
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }

                is TranslatorEffect.PlaySpeech -> {
                    ttsManager?.speak(effect.text, effect.langCode)
                }

                is TranslatorEffect.CopyToClipboard -> {
                    val clipData = ClipData.newPlainText("Translation", effect.text)
                    clipboard.setClipEntry(clipData.toClipEntry())
                }

                is TranslatorEffect.ShareText -> {
                    val sendIntent: Intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, null)
                    context.startActivity(shareIntent)
                }

                TranslatorEffect.TriggerHapticFeedback -> {
                }

                is TranslatorEffect.OpenVoiceRecognition -> {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, effect.langCode)
                        putExtra(
                            RecognizerIntent.EXTRA_PROMPT,
                            context.getString(R.string.voice_prompt)
                        )
                    }
                    try {
                        voiceLauncher.launch(intent)
                    } catch (_: Exception) {
                        Toast.makeText(
                            context,
                            "Voice recognition not supported",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    TranslatorScreenContent(
        state = state,
        modifier = modifier,
        onIntent = (viewModel::handleIntent)
    )

    if (state.isShowingFavorites) {
        FavoritesSheet(
            favorites = state.favorites,
            onIntent = viewModel::handleIntent
        )
    }
}

@Composable
fun TranslatorScreenContent(
    state: TranslatorState,
    onIntent: (TranslatorIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTab = state.currentTab

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        DecorativeBackground()

        Column {
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp), // Отступы для всего заголовка
                contentAlignment = Alignment.Center
            ) {
                AppLogoHeader()
                IconButton(
                    onClick = { onIntent(TranslatorIntent.OpenFavorites) },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp), // Выравнивание внутри Box
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_star),
                        tint = BrandOrange,
                        contentDescription = "Favorites"
                    )
                }
            }
            TranslationTabs(
                tabs = state.tabs,
                selectedTabId = state.selectedTabId,
                onTabSelected = { onIntent(TranslatorIntent.SelectInputTab(it)) },
                onAddTab = { onIntent(TranslatorIntent.AddInputTab) },
                onRemoveTab = { onIntent(TranslatorIntent.RemoveInputTab(it)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (currentTab != null) {
                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        item {
                            SourceCard(
                                languageName = currentTab.sourceLanguageName,
                                inputText = currentTab.inputText,
                                selectedWordRange = currentTab.selectedWordRange,
                                selectedWordTranslation = currentTab.selectedWordTranslation,
                                isSelectedWordFavorite = currentTab.isSelectedWordFavorite,
                                onInputTextChange = {
                                    onIntent(
                                        TranslatorIntent.ChangeInputText(
                                            it
                                        )
                                    )
                                },
                                onLanguageClick = { onIntent(TranslatorIntent.ClickSourceLanguage) },
                                onSpeakClick = { onIntent(TranslatorIntent.SpeakSourceText) },
                                onSelectWord = { onIntent(TranslatorIntent.SelectWord(it)) },
                                onToggleFavoriteWord = { onIntent(TranslatorIntent.ToggleFavoriteSelectedWord) },
                                onSpeakWord = { onIntent(TranslatorIntent.SpeakSelectedWordTranslation) },
                                onCopyClick = { onIntent(TranslatorIntent.CopyTranslation(currentTab.inputText)) },
                                onShareClick = { onIntent(TranslatorIntent.ShareTranslation(currentTab.inputText)) }
                            )
                        }

                        item {
                            CenteredWithTrailing(
                                modifier = Modifier.fillMaxWidth(),
                                center = {
                                    MicButtonSection(
                                        onMicClick = { onIntent(TranslatorIntent.StartVoiceInput) }
                                    )
                                },
                                trailing = {
                                    Button(
                                        onClick = {
                                            onIntent(TranslatorIntent.AddTranslationTarget(currentTab.id))
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = BrandBlue
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        elevation = ButtonDefaults.buttonElevation(
                                            defaultElevation = 2.dp
                                        ),
                                        contentPadding = PaddingValues(
                                            horizontal = 8.dp,
                                            vertical = 8.dp
                                        )
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.add_language),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            )


//                                val firstResultId = currentTab.results.firstOrNull()?.id
//                                if (firstResultId != null) {
//                                    SwapLanguagesButton(
//                                        onSwapClick = {
//                                            onIntent(
//                                                TranslatorIntent.SwapLanguages(
//                                                    firstResultId
//                                                )
//                                            )
//                                        },
//                                        modifier = Modifier.padding(vertical = 4.dp)
//                                    )
//                                }
                        }

                        items(currentTab.results, key = { it.id }) { result ->
                            TargetCard(
                                languageName = result.targetLanguageName,
                                translatedText = result.translatedText,
                                isFavorite = result.isTranslationFavorite,
                                onLanguageClick = {
                                    onIntent(
                                        TranslatorIntent.ClickTargetLanguage(
                                            result.id
                                        )
                                    )
                                },
                                onSpeakClick = {
                                    onIntent(
                                        TranslatorIntent.SpeakTargetText(
                                            result.id
                                        )
                                    )
                                },
                                onFavoriteClick = {
                                    onIntent(
                                        TranslatorIntent.ToggleFavoriteTranslation(
                                            result.id
                                        )
                                    )
                                },
                                onCopyClick = { onIntent(TranslatorIntent.CopyTranslation(result.id)) },
                                onRemoveClick = if (currentTab.results.size > 1) {
                                    {
                                        onIntent(
                                            TranslatorIntent.RemoveTranslationTarget(
                                                currentTab.id,
                                                result.id
                                            )
                                        )
                                    }
                                } else null,
                                onShareClick = { onIntent(TranslatorIntent.ShareTranslation(result.id)) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isSelectingSourceLang && currentTab != null) {
        LanguageSelectionSheet(
            title = stringResource(R.string.translate_from),
            languages = state.availableLanguages,
            selectedLanguageCode = currentTab.sourceLangCode,
            onLanguageSelected = { onIntent(TranslatorIntent.SelectSourceLanguage(it)) },
            onDismiss = { onIntent(TranslatorIntent.DismissLanguageSelection) }
        )
    }

    if (state.isSelectingTargetLang) {
        val targetId = state.selectingTargetId
        val currentTarget = currentTab?.results?.find { it.id == targetId }
        if (currentTarget != null) {
            LanguageSelectionSheet(
                title = stringResource(R.string.translate_to),
                languages = state.availableLanguages,
                selectedLanguageCode = currentTarget.targetLangCode,
                onLanguageSelected = { onIntent(TranslatorIntent.SelectTargetLanguage(it)) },
                onDismiss = { onIntent(TranslatorIntent.DismissLanguageSelection) }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun TranslatorScreenPreview() {
    MultiLingoAppTheme {
        TranslatorScreenContent(
            state = TranslatorState(
                tabs = listOf(
                    TranslationTabState(
                        id = "1",
                        tabName = "EN",
                        inputText = "How are you?",
                        results = listOf(
                            TranslationResultState(
                                id = "res1",
                                targetLanguageName = "Russian",
                                translatedText = "Как дела?"
                            )
                        )
                    ),
                    TranslationTabState(
                        id = "2",
                        tabName = "RU",
                        inputText = "",
                        results = listOf(
                            TranslationResultState(
                                id = "res2",
                                targetLanguageName = "English",
                                translatedText = ""
                            )
                        )
                    )
                ),
                selectedTabId = "1"
            ),
            onIntent = {}
        )
    }
}

/**
 * Places [center] horizontally centered and [trailing] at the end edge.
 * If both don't fit, [center] shifts toward the start instead of overlapping;
 * [trailing] is only constrained (e.g. ellipsized) when even that isn't enough.
 */
@Composable
private fun CenteredWithTrailing(
    center: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = 8.dp,
    horizontalPadding: Dp = 16.dp
) {
    Layout(contents = listOf(center, trailing), modifier = modifier) { (centerMeasurables, trailingMeasurables), constraints ->
        val gapPx = gap.roundToPx()
        val padPx = horizontalPadding.roundToPx()
        val width = constraints.maxWidth
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val c = centerMeasurables.first().measure(loose)
        val t = trailingMeasurables.first().measure(
            loose.copy(maxWidth = (width - 2 * padPx - gapPx - c.width).coerceAtLeast(0))
        )
        val height = maxOf(c.height, t.height)
        val trailingX = width - padPx - t.width
        val centerX = minOf((width - c.width) / 2, trailingX - gapPx - c.width).coerceAtLeast(padPx)
        layout(width, height) {
            c.placeRelative(centerX, (height - c.height) / 2)
            t.placeRelative(trailingX, (height - t.height) / 2)
        }
    }
}
