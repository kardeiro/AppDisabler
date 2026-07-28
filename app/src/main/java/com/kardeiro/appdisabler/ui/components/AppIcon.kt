package com.kardeiro.appdisabler.ui.components

import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.kardeiro.appdisabler.domain.model.AppInfo

@Composable
fun AppIcon(app: AppInfo, modifier: Modifier = Modifier) {
    val drawable = app.icon
    if (drawable != null) {
        Image(
            bitmap = drawable.toBitmap(width = 96, height = 96).asImageBitmap(),
            contentDescription = app.label,
            modifier = modifier
        )
    } else {
        Image(
            imageVector = Icons.Default.Android,
            contentDescription = app.label,
            modifier = modifier
        )
    }
}
