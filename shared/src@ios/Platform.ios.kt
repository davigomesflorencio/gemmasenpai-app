package com.davi.dev.gemmasenpai

import ai.littlepress.a2ui.compat.android.content.Context
import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual val baseUrl: String = "http://localhost:8000"

@Composable
actual fun catalogFunctions(): A2uiBasicCatalogV1.Functions = remember { A2uiBasicCatalogV1.Functions(Context()) }
