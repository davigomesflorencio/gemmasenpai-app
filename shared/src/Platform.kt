package com.davi.dev.gemmasenpai

import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.compose.runtime.Composable

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

/** Dev back-end address as seen from the emulator/simulator. */
expect val baseUrl: String

/** Catalog functions need the platform's Context (Android's, or a2ui-compat's on iOS). */
@Composable
expect fun catalogFunctions(): A2uiBasicCatalogV1.Functions
