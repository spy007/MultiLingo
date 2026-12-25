package com.kirillex.multilingo.presentation.translator.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import com.kirillex.multilingo.R
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.kirillex.multilingo.ui.theme.*
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.gestures.waitForUpOrCancellation

@Composable
fun DecorativeBackground(modifier: Modifier = Modifier) {
    Box(modifier = modifier
        .fillMaxWidth()
        .height(200.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val orangePath = Path().apply {
                moveTo(0f, 0f)
                lineTo(width * 0.3f, 0f)
                quadraticTo(width * 0.3f, height * 0.4f, 0f, height * 0.6f)
                close()
            }
            drawPath(orangePath, BrandOrange)

            val bluePath = Path().apply {
                moveTo(width, 0f)
                lineTo(width * 0.7f, 0f)
                quadraticTo(width * 0.80f, height * 0.5f, width, height * 0.7f)
                close()
            }
            drawPath(
                bluePath,
                brush = Brush.linearGradient(
                    colors = listOf(BrandBlue, Color(0xFF64B5F6)),
                    start = Offset(width * 0.5f, 0f),
                    end = Offset(width, height * 0.7f)
                )
            )

            val wavePath = Path().apply {
                moveTo(width, height * 0.1f)
                quadraticTo(width * 0.8f, height * 0.2f, width * 0.9f, height * 0.5f)
                lineTo(width, height * 0.55f)
                close()
            }
            drawPath(wavePath, Color.White.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun AppLogoHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.wrapContentWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "multi",
                fontFamily = titleBarFont,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                color = BrandOrange
            )
            Text(
                text = "lingo",
                fontFamily = titleBarFont,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                color = BrandBlue
            )
        }
        Text(
            text = "& literal",
            fontFamily = titleBarFont,
            fontSize = 14.sp,
            color = Color(0xFF757575),
            modifier = Modifier.offset(y = (-4).dp)
        )
    }
}

@Composable
fun TranslationTabs(
    tabs: List<com.kirillex.multilingo.presentation.translator.TranslationTabState>,
    selectedTabId: String,
    onTabSelected: (String) -> Unit,
    onAddTab: () -> Unit,
    onRemoveTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier
                .weight(1f)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(tabs, key = { it.id }) { tab ->
                val isSelected = tab.id == selectedTabId
                Surface(
                    selected = isSelected,
                    onClick = { onTabSelected(tab.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                    border = if (isSelected) null else BorderStroke(1.dp, TabInactiveBorder),
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier.semantics { role = Role.Tab }
                ) {
                    val showClose = tabs.size > 1
                    Row(
                        // 16.dp of visual space on both sides: with the close button, the 48.dp touch box
                        // centers its 16.dp icon, leaving 16.dp of built-in space before and after the glyph.
                        // Fixed 48.dp height in both states (the close box is exactly 48.dp), so the
                        // row doesn't jump when a second tab is added; no vertical padding needed.
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(
                                start = 16.dp,
                                end = if (showClose) 0.dp else 16.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tab.tabName,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) BrandBlue else TextPrimary,
                            fontSize = 14.sp
                        )
                        if (showClose) {
                            Box(
                                modifier = Modifier
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { onRemoveTab(tab.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove tab",
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) BrandBlue.copy(alpha = 0.6f) else TextPrimary.copy(
                                        alpha = 0.4f
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        IconButton(
            onClick = onAddTab,
            modifier = Modifier
                .size(36.dp)
                .background(Color.White, CircleShape)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Add tab",
                tint = BrandBlue,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SourceCard(
    languageName: String,
    inputText: String,
    selectedWordRange: IntRange?,
    selectedWordTranslation: String,
    isSelectedWordFavorite: Boolean,
    onInputTextChange: (String) -> Unit,
    onLanguageClick: () -> Unit,
    onSpeakClick: () -> Unit,
    onSelectWord: (IntRange?) -> Unit,
    onToggleFavoriteWord: () -> Unit,
    onSpeakWord: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(role = Role.Button, onClick = onLanguageClick),
                    verticalAlignment = Alignment.CenterVertically
                ) {
//                    FlagIcon(languageName)
//                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = languageName,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(start = 4.dp)
                    )
                }
                IconButton(onClick = onSpeakClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sound),
                        contentDescription = stringResource(R.string.cd_speak),
                        tint = BrandBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val focusRequester = remember { FocusRequester() }
            val textFieldVerticalPadding = 8.dp
            val keyboardController = LocalSoftwareKeyboardController.current
            var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
            val annotatedInput = buildAnnotatedString {
                append(inputText)
                selectedWordRange?.let { range ->
                    if (range.first in inputText.indices && range.last < inputText.length) {
                        addStyle(
                            SpanStyle(color = Color.Red, fontWeight = FontWeight.Bold),
                            range.first,
                            range.last + 1
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 80.dp)
                    .pointerInput(inputText) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitFirstDown(pass = PointerEventPass.Initial)
                                val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                if (up != null) {
                                    textLayoutResult?.let { layout ->
                                        // Tap is in Box coordinates; the text starts below the field's top padding.
                                        val local = up.position - Offset(0f, textFieldVerticalPadding.toPx())
                                        // Ignore taps outside the laid-out text (empty card space only focuses the field).
                                        if (local.y < 0f || local.y >= layout.size.height) return@let
                                        val line = layout.getLineForVerticalPosition(local.y)
                                        if (local.x < layout.getLineLeft(line) || local.x >= layout.getLineRight(line)) return@let
                                        val position = layout.getOffsetForPosition(local)
                                        if (inputText.isNotEmpty() && position in inputText.indices && !inputText[position].isWhitespace()) {
                                            var start = position
                                            while (start > 0 && !inputText[start - 1].isWhitespace()) start--
                                            var end = position
                                            while (end < inputText.length && !inputText[end].isWhitespace()) end++
                                            onSelectWord(start until end)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        })
                    }
            ) {
                BasicTextField(
                    value = inputText,
                    onValueChange = onInputTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .padding(vertical = textFieldVerticalPadding),
                    onTextLayout = { textLayoutResult = it },
                    visualTransformation = {
                        TransformedText(
                            annotatedInput,
                            OffsetMapping.Identity
                        )
                    },
                    textStyle = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    decorationBox = { innerTextField ->
                        if (inputText.isEmpty()) {
                            Text(
                                "Type something...",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.LightGray
                            )
                        }
                        innerTextField()
                    }
                )

                // Word selection popup
                selectedWordRange?.let { range ->
                    textLayoutResult?.let { layout ->
                        if (range.first in inputText.indices) {
                            val firstBounds = layout.getBoundingBox(range.first)
                            val lastBounds = layout.getBoundingBox(range.last)
                            val density = LocalDensity.current
                            val positionProvider = remember(firstBounds, lastBounds, density) {
                                WordPopupPositionProvider(
                                    wordCenterX = (firstBounds.left + lastBounds.right) / 2,
                                    // Layout coords are relative to the text; the Box anchor starts above the field's top padding.
                                    wordTop = firstBounds.top + with(density) { textFieldVerticalPadding.toPx() },
                                    wordBottom = lastBounds.bottom + with(density) { textFieldVerticalPadding.toPx() },
                                    gapPx = with(density) { 4.dp.roundToPx() }
                                )
                            }
                            Popup(
                                popupPositionProvider = positionProvider,
                                onDismissRequest = { onSelectWord(null) }
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    shadowElevation = 6.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp,
                                            vertical = 4.dp
                                        ), verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (selectedWordTranslation.isBlank()) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = BrandBlue
                                            )
                                        } else {
                                            IconButton(
                                                onClick = onSpeakWord,
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_sound),
                                                    contentDescription = stringResource(R.string.cd_speak),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Text(
                                                text = selectedWordTranslation,
                                                color = BrandBlue,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            IconButton(
                                                onClick = onToggleFavoriteWord,
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = if (isSelectedWordFavorite) R.drawable.ic_star else R.drawable.ic_star_outlined),
                                                    contentDescription = stringResource(
                                                        if (isSelectedWordFavorite) R.string.cd_remove_from_favorites else R.string.cd_add_to_favorites
                                                    ),
                                                    modifier = Modifier.size(14.dp),
                                                    tint = if (isSelectedWordFavorite) Color(
                                                        0xFFFFB300
                                                    ) else IconSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onCopyClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_copy),
                        contentDescription = stringResource(R.string.cd_copy),
                        tint = IconSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onShareClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_share),
                        contentDescription = stringResource(R.string.cd_share),
                        tint = IconSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TargetCard(
    languageName: String,
    translatedText: String,
    isFavorite: Boolean,
    onLanguageClick: () -> Unit,
    onSpeakClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onCopyClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(role = Role.Button, onClick = onLanguageClick),
                    verticalAlignment = Alignment.CenterVertically
                ) {
//                    FlagIcon(languageName)
//                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = languageName,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(start = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onSpeakClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sound),
                            contentDescription = stringResource(R.string.cd_speak),
                            tint = BrandBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    if (onRemoveClick != null) {
                        IconButton(onClick = onRemoveClick) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                tint = Color.Red.copy(alpha = 0.5f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            Text(
                text = translatedText.ifEmpty { "Translation..." },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (translatedText.isEmpty()) Color.LightGray else BrandBlue,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        painter = painterResource(id = if (isFavorite) R.drawable.ic_star else R.drawable.ic_star_outlined),
                        contentDescription = stringResource(
                            if (isFavorite) R.string.cd_remove_from_favorites else R.string.cd_add_to_favorites
                        ),
                        tint = if (isFavorite) BrandOrange else IconSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onCopyClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_copy),
                        contentDescription = stringResource(R.string.cd_copy),
                        tint = IconSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onShareClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_share),
                        contentDescription = stringResource(R.string.cd_share),
                        tint = IconSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MicButtonSection(
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onMicClick,
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = Color.Transparent,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF42A5F5),
                                Color(0xFF1976D2)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_mic),
                    contentDescription = "Microphone",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SwapLanguagesButton(
    onSwapClick: () -> Unit
) {
    Box {
        Surface(
            onClick = onSwapClick,
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_swap),
                    contentDescription = "Swap",
                    tint = BrandBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Positions the word popup so its bottom sits [gapPx] above the selected word, horizontally
 * centered on it and clamped to the window. Flips below the word if there is no room above.
 * Word coordinates are relative to the popup's anchor (the input Box).
 */
private class WordPopupPositionProvider(
    private val wordCenterX: Float,
    private val wordTop: Float,
    private val wordBottom: Float,
    private val gapPx: Int
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val x = (anchorBounds.left + wordCenterX.roundToInt() - popupContentSize.width / 2)
            .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val above = anchorBounds.top + wordTop.roundToInt() - gapPx - popupContentSize.height
        val y = if (above >= 0) above else anchorBounds.top + wordBottom.roundToInt() + gapPx
        return IntOffset(x, y)
    }
}
