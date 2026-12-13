package com.davi.dev.gemmasenpai

import androidx.compose.runtime.Composable

interface VoiceInput {
    /** True while the microphone is open (iOS only; Android uses the system dialog). */
    val listening: Boolean

    /** Start listening, or stop and deliver the result if already listening. */
    fun toggle()
}

/** Calls [onResult] with the recognized phrase. */
@Composable
expect fun rememberVoiceInput(onResult: (String) -> Unit): VoiceInput
