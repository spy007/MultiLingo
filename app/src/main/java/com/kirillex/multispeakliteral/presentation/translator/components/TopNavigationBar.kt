package com.kirillex.multispeakliteral.presentation.translator.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kirillex.multispeakliteral.R
import com.kirillex.multispeakliteral.ui.theme.BackgroundGray
import com.kirillex.multispeakliteral.ui.theme.BrandBlue
import com.kirillex.multispeakliteral.ui.theme.TestAppTheme
import com.kirillex.multispeakliteral.ui.theme.TextPrimary
import com.kirillex.multispeakliteral.ui.theme.titleBarFont

@Composable
fun TopNavigationBar(
    onFavoritesClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
    ) {
        Row(modifier = Modifier.align(Alignment.Center)) {
            val multi = "Multi"
            Text(
                text = multi,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                // Changed to titleBarFont as requested in TODO for a more stylish look
                fontFamily = titleBarFont,
                fontSize = 18.sp,
            )
            val lingo = "Lingo"
            Text(
                text = lingo,
                color = TextPrimary,
                // Changed to titleBarFont as requested in TODO for a more stylish look
                fontFamily = titleBarFont,
                fontSize = 18.sp,
            )
        }
        IconButton(
            onClick = onFavoritesClick,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_star),
                contentDescription = "Favorites",
                tint = BrandBlue,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview
@Composable
fun TopNavigationBarPreview() {
    TestAppTheme {
        Surface(color = BackgroundGray) {
            TopNavigationBar(onFavoritesClick = {})
        }
    }
}