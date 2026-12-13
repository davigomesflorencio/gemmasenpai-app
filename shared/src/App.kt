package com.davi.dev.gemmasenpai

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.davi.dev.gemmasenpai.data.A2uiSseClient
import com.davi.dev.gemmasenpai.data.AnimeApi
import com.davi.dev.gemmasenpai.data.installApi
import com.davi.dev.gemmasenpai.ui.MainScreen
import com.davi.dev.gemmasenpai.ui.MainViewModel
import io.ktor.client.HttpClient
import org.jetbrains.compose.reload.DevelopmentEntryPoint

private val http by lazy { HttpClient { installApi() } }

@Composable
@DevelopmentEntryPoint
@OptIn(coil3.annotation.ExperimentalCoilApi::class)
fun App() {
    // Coil only auto-registers its network fetcher on JVM/Android; iOS needs it explicit.
    setSingletonImageLoaderFactory { ctx ->
        ImageLoader.Builder(ctx).components { add(KtorNetworkFetcherFactory(http)) }.build()
    }
    MaterialTheme {
        val vm = viewModel { MainViewModel(A2uiSseClient(http, baseUrl), AnimeApi(http, baseUrl)) }
        MainScreen(vm)
    }
}
