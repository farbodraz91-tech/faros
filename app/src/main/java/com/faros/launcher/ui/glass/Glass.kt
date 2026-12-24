package com.faros.launcher.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

// Light glass look without blur, so weak phones stay fast
fun Modifier.glass(shape: Shape): Modifier = this
    .clip(shape)
    .background(Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x14FFFFFF))))
    .border(
        1.dp,
        Brush.linearGradient(listOf(Color(0xB3FFFFFF), Color(0x1AFFFFFF), Color(0x66FFFFFF))),
        shape
    )
