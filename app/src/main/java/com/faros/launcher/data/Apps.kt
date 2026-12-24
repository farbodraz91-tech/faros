package com.faros.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

data class AppInfo(val name: String, val component: ComponentName, val icon: ImageBitmap)

// Reads every app that has an icon. Call from a background thread.
fun loadApps(context: Context): List<AppInfo> {
    val pm = context.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(query, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .map {
            // Small bitmaps keep memory low
            val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
            val drawable = it.loadIcon(pm)
            drawable.setBounds(0, 0, 144, 144)
            drawable.draw(Canvas(bitmap))
            AppInfo(
                it.loadLabel(pm).toString(),
                ComponentName(it.activityInfo.packageName, it.activityInfo.name),
                bitmap.asImageBitmap()
            )
        }
        .sortedBy { it.name.lowercase() }
}
