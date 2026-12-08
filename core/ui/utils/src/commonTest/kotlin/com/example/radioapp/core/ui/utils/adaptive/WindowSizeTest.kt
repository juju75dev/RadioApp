package com.example.radioapp.core.ui.utils.adaptive

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WindowSizeTest {

    @Test
    fun `compact width is not a large screen`() {
        assertFalse(WindowWidthSizeClass.Compact.isLargeScreen())
    }

    @Test
    fun `medium and expanded widths are large screens`() {
        assertTrue(WindowWidthSizeClass.Medium.isLargeScreen())
        assertTrue(WindowWidthSizeClass.Expanded.isLargeScreen())
    }
}
