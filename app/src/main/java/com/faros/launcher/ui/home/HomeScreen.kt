package com.faros.launcher.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faros.launcher.data.AppInfo
import com.faros.launcher.ui.glass.glass

private val white = TextStyle(color = Color.White, fontSize = 16.sp)

@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    columns: Int,
    iconSize: Int,
    search: String,
    onSearch: (String) -> Unit,
    onPanel: () -> Unit,
    onOpen: (AppInfo, androidx.compose.ui.geometry.Rect) -> Unit
) {
    val shown = apps.filter { it.name.contains(search.trim(), ignoreCase = true) }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = search,
                onValueChange = onSearch,
                singleLine = true,
                textStyle = white,
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.weight(1f).glass(RoundedCornerShape(24.dp)).padding(16.dp),
                decorationBox = { field ->
                    if (search.isEmpty()) BasicText("🔍 جستجو", style = white)
                    field()
                }
            )
            Spacer(Modifier.width(8.dp))
            Box(Modifier.glass(RoundedCornerShape(24.dp)).clickable(onClick = onPanel).padding(16.dp)) {
                BasicText("⚙", style = white)
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(shown, key = { it.component.flattenToString() }) { app ->
                AppIcon(app, iconSize, onOpen)
            }
        }
    }
}

@Composable
private fun AppIcon(
    app: AppInfo,
    size: Int,
    onOpen: (AppInfo, androidx.compose.ui.geometry.Rect) -> Unit
) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    // Icon shrinks and bounces back when touched
    val scale by animateFloatAsState(
        if (pressed) 0.82f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "press"
    )
    var bounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(touch, indication = null) { onOpen(app, bounds) }
    ) {
        Image(
            bitmap = app.icon,
            contentDescription = app.name,
            modifier = Modifier
                .size(size.dp)
                .onGloballyPositioned { bounds = it.boundsInWindow() }
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(RoundedCornerShape((size / 4).dp))
        )
        Spacer(Modifier.height(6.dp))
        BasicText(
            app.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = white.copy(fontSize = 12.sp, textAlign = TextAlign.Center)
        )
    }
}
