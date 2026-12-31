package com.aca.appmovil.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

@Composable
fun GestCafeWordmark(
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    gestColor: Color = MaterialTheme.colorScheme.primary,
    cafeColor: Color = MaterialTheme.colorScheme.secondary,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = gestColor,
                    fontWeight = FontWeight.Bold,
                ),
            ) {
                append("Gest")
            }
            withStyle(
                SpanStyle(
                    color = cafeColor,
                    fontWeight = FontWeight.Bold,
                ),
            ) {
                append("Café")
            }
        },
        modifier = modifier,
        style = style,
    )
}