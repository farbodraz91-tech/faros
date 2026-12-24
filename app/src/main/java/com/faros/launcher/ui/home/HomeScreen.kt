package com.faros.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faros.launcher.ui.theme.FarosColors

@Composable
fun HomeScreen(onSetDefault: () -> Unit) {
    // Full-screen gradient, very cheap to draw
    val background = Brush.verticalGradient(
        listOf(
            FarosColors.BackgroundTop,
            FarosColors.BackgroundMiddle,
            FarosColors.BackgroundBottom
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BasicText(
            text = "FarOS",
            style = TextStyle(
                color = FarosColors.TextPrimary,
                fontSize = 48.sp,
                fontWeight = FontWeight.Light
            )
        )
        Spacer(Modifier.height(8.dp))
        BasicText(
            text = "Your new home screen",
            style = TextStyle(color = FarosColors.TextSecondary, fontSize = 16.sp)
        )
        Spacer(Modifier.height(40.dp))

        // A first simple glass button (real Liquid Glass comes in Phase 3)
        val shape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .clip(shape)
                .background(FarosColors.GlassFill)
                .border(1.dp, FarosColors.GlassBorder, shape)
                .clickable(onClick = onSetDefault)
                .padding(horizontal = 28.dp, vertical = 16.dp)
        ) {
            BasicText(
                text = "Set as default launcher",
                style = TextStyle(color = FarosColors.TextPrimary, fontSize = 16.sp)
            )
        }
    }
}
