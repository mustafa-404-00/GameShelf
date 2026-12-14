package com.gameshelf.app.core.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * GameShelf is Arabic-first: the whole UI is forced right-to-left
 * regardless of the device locale. Game titles stay as they are.
 */
@Composable
fun RtlProvider(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        content()
    }
}
