package tn.tunimoyenne.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Smoothly scrolls single-line text horizontally when it overflows its available width.
 * Stays completely still when the text fits cleanly.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.marqueeIfOverflow(): Modifier = this.basicMarquee(
    iterations = Int.MAX_VALUE,
    initialDelayMillis = 1200,
    delayMillis = 1500
)
