package me.wood.notr.mobileglues

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import git.artdeell.mojo.R

/** Fixed Material 3 scheme built from the launcher colors, without dynamic color. */
@Composable
fun LauncherTheme(content: @Composable () -> Unit) {
    val accent = colorResource(R.color.minebutton_color)
    val background = colorResource(R.color.background_app)
    val card = colorResource(R.color.background_status_bar)
    val text = colorResource(R.color.primary_text)
    val subText = colorResource(R.color.secondary_text)
    val outline = colorResource(R.color.background_overlay)
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent, onPrimary = Color.Black,
            secondaryContainer = outline, onSecondaryContainer = text,
            background = background, onBackground = text,
            surface = background, onSurface = text, onSurfaceVariant = subText,
            surfaceContainer = card, surfaceContainerLow = card,
            surfaceContainerHigh = card, surfaceContainerHighest = outline,
            outline = subText, outlineVariant = outline,
        ),
        content = content,
    )
}
