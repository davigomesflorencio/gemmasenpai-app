@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.davi.dev.gemmasenpai

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryRecord
import platform.AVFAudio.setActive
import platform.Foundation.NSLocale
import platform.Speech.SFSpeechAudioBufferRecognitionRequest
import platform.Speech.SFSpeechRecognitionTask
import platform.Speech.SFSpeechRecognizer
import platform.Speech.SFSpeechRecognizerAuthorizationStatus
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberVoiceInput(onResult: (String) -> Unit): VoiceInput {
    val latest = rememberUpdatedState(onResult)
    return remember { IosVoiceInput { latest.value(it) } }
}

private class IosVoiceInput(private val onResult: (String) -> Unit) : VoiceInput {
    override var listening by mutableStateOf(false)
        private set

    private val engine = AVAudioEngine()
    private val recognizer = SFSpeechRecognizer(locale = NSLocale("pt-BR"))
    private var request: SFSpeechAudioBufferRecognitionRequest? = null
    private var task: SFSpeechRecognitionTask? = null

    override fun toggle() {
        if (listening) {
            stopCapture()
            return
        }
        SFSpeechRecognizer.requestAuthorization { status ->
            // shortcut: if speech/mic access is denied nothing happens, add a message when it matters.
            if (status == SFSpeechRecognizerAuthorizationStatus.SFSpeechRecognizerAuthorizationStatusAuthorized) {
                dispatch_async(dispatch_get_main_queue()) { start() }
            }
        }
    }

    private fun start() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryRecord, error = null)
        session.setActive(true, error = null)
        val req = SFSpeechAudioBufferRecognitionRequest().apply { shouldReportPartialResults = false }
        request = req
        val input = engine.inputNode
        input.installTapOnBus(0u, 1024u, input.outputFormatForBus(0u)) { buffer, _ ->
            buffer?.let { req.appendAudioPCMBuffer(it) }
        }
        engine.prepare()
        engine.startAndReturnError(null)
        task = recognizer.recognitionTaskWithRequest(req) { result, error ->
            if (result != null && result.final) {
                val text = result.bestTranscription.formattedString
                dispatch_async(dispatch_get_main_queue()) {
                    stopCapture()
                    if (text.isNotBlank()) onResult(text)
                }
            } else if (error != null) {
                dispatch_async(dispatch_get_main_queue()) { stopCapture() }
            }
        }
        listening = true
    }

    /** Closes the mic; the recognizer still delivers the final result after endAudio. */
    private fun stopCapture() {
        if (engine.running) {
            engine.stop()
            engine.inputNode.removeTapOnBus(0u)
        }
        request?.endAudio()
        request = null
        listening = false
    }
}
