package com.gurthuchey.design.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * App theme. Uses dynamic colour on Android 12+ when [dynamic] is true, otherwise [BrandColors].
 * Light/dark follows the system.
 */
@Composable
fun RemindMeTheme(
    dynamic: Boolean = true,
    content: @Composable () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val colors = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dark -> BrandColors.dark
        else -> BrandColors.light
    }
    MaterialTheme(
        colorScheme = colors,
        typography = RemindMeTypography,
        shapes = RemindMeShapes,
        content = content,
    )
}
