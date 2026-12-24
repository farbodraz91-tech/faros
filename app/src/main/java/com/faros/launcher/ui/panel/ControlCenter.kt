package com.faros.launcher.ui.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faros.launcher.ui.glass.glass

private val white = TextStyle(color = Color.White, fontSize = 15.sp)

// A list of (label, action) pairs becomes a row of glass buttons
@Composable
fun ButtonRow(buttons: List<Pair<String, () -> Unit>>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        buttons.forEach { (label, action) ->
            Box(
                Modifier.weight(1f).height(64.dp).glass(RoundedCornerShape(22.dp)).clickable(onClick = action),
                contentAlignment = Alignment.Center
            ) { BasicText(label, style = white) }
        }
    }
}

@Composable
fun VolumeSlider(start: Float, onChange: (Float) -> Unit) {
    var level by remember { mutableFloatStateOf(start) }
    fun set(x: Float, width: Int) {
        level = (x / width).coerceIn(0f, 1f)
        onChange(level)
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .glass(RoundedCornerShape(26.dp))
                .pointerInput(Unit) { detectTapGestures { set(it.x, size.width) } }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ -> set(change.position.x, size.width) }
                }
        ) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(level).background(Color(0x99FFFFFF)))
        }
    }
}
