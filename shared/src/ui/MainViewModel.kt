package com.davi.dev.gemmasenpai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davi.dev.gemmasenpai.data.A2uiSseClient
import com.davi.dev.gemmasenpai.data.AnimeApi
import com.davi.dev.gemmasenpai.data.StreamingInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Status { Idle, Loading, Content, Empty, Error }

sealed interface Sheet {
    data object Loading : Sheet
    data class Loaded(val info: StreamingInfo) : Sheet
    data object Failed : Sheet
}

data class UiState(
    val prompt: String = "",
    val status: Status = Status.Idle,
    /** Bumped on every send: the screen starts a fresh A2UI processor for it. */
    val generation: Int = 0,
    val sheet: Sheet? = null,
)

const val ACTION_STREAMING = "detalhes_streaming"

class MainViewModel(private val chat: A2uiSseClient, private val api: AnimeApi) : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    // Buffered so nothing is lost while the screen swaps processors.
    private val _messages = Channel<String>(Channel.UNLIMITED)
    val messages = _messages.receiveAsFlow()

    private var chatJob: Job? = null
    private var sheetJob: Job? = null

    fun onPrompt(text: String) = _state.update { it.copy(prompt = text) }

    /** Spoken or otherwise ready-made query: fill the field and search right away. */
    fun search(text: String) {
        onPrompt(text)
        send()
    }

    fun send() {
        val prompt = _state.value.prompt.trim()
        if (prompt.isEmpty()) return
        chatJob?.cancel()
        _state.update { it.copy(status = Status.Loading, generation = it.generation + 1) }
        chatJob = viewModelScope.launch {
            try {
                chat.chat(prompt).collect {
                    _messages.send(it)
                    _state.update { s -> s.copy(status = Status.Content) }
                }
                _state.update { if (it.status == Status.Loading) it.copy(status = Status.Empty) else it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(status = Status.Error) }
            }
        }
    }

    fun onAction(name: String, context: Map<String, Any?>) {
        if (name != ACTION_STREAMING) return
        val id = (context["anime_id"] as? Number)?.toLong() ?: return
        sheetJob?.cancel()
        _state.update { it.copy(sheet = Sheet.Loading) }
        sheetJob = viewModelScope.launch {
            val sheet = try {
                Sheet.Loaded(api.streaming(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Sheet.Failed
            }
            _state.update { it.copy(sheet = sheet) }
        }
    }

    fun dismissSheet() {
        sheetJob?.cancel()
        _state.update { it.copy(sheet = null) }
    }
}
