package tn.tunimoyenne.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import tn.tunimoyenne.app.model.AppThemeMode

val TunisiaCrimson = Color(0xFFD90429)
val TunisiaCrimsonDeep = Color(0xFF8D0824)

val GradeExcellent = Color(0xFF0D9488)
val GradeGood = Color(0xFF16A34A)
val GradePass = Color(0xFFD97706)
val GradeFail = Color(0xFFEF4444)

private val LightColors = lightColorScheme(
    primary = TunisiaCrimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9DF),
    onPrimaryContainer = Color(0xFF6B0519),
    secondary = Color(0xFF1E293B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    background = Color(0xFFFFF5F6),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF3ECEE),
    onSurfaceVariant = Color(0xFF5C555B),
    outline = Color(0xFFE8DCE0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF4D6D),
    onPrimary = Color(0xFF3A030E),
    primaryContainer = Color(0xFF6B0519),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = Color(0xFFE2E8F0),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E161B),
    onSecondaryContainer = Color(0xFFF8FAFC),
    background = Color(0xFF0A0709),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF161115),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF231A20),
    onSurfaceVariant = Color(0xFFB5A8AF),
    outline = Color(0xFF35262E)
)

@Composable
fun isAppDarkTheme(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun TuniMoyenneTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = isAppDarkTheme(themeMode)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

/**
 * App background gradient:
 * - Dark theme: Black to deep Red
 * - Light theme: White to soft Red
 */
fun appBackgroundBrush(darkTheme: Boolean): Brush = if (darkTheme) {
    Brush.verticalGradient(
        colors = listOf(
            Color(0xFF070709),
            Color(0xFF1A070D),
            Color(0xFF3B0816)
        )
    )
} else {
    Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFFF0F3),
            Color(0xFFFFD6DE)
        )
    )
}

fun gradeColor(average: Double?): Color = when {
    average == null -> Color(0xFF64748B)
    average >= 16.0 -> GradeExcellent
    average >= 12.0 -> GradeGood
    average >= 10.0 -> GradePass
    else -> GradeFail
}
