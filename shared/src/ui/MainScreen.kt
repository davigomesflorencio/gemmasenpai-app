@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.davi.dev.gemmasenpai.ui

import androidx.a2ui.compose.runtime.A2uiMessageParser
import androidx.a2ui.compose.runtime.A2uiMessageProcessor
import androidx.a2ui.model.processor.A2uiMessageProcessor
import androidx.a2ui.model.processor.processInput
import androidx.a2ui.model.protocol.A2uiClientEventMessage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.a2ui.A2uiSurface
import androidx.compose.material3.a2ui.catalog.A2uiImageRenderer
import androidx.compose.material3.a2ui.catalog.MaterialA2uiBasicCatalogV1Defaults
import androidx.compose.material3.a2ui.catalog.materialA2uiBasicCatalogV1
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.davi.dev.gemmasenpai.catalogFunctions
import com.davi.dev.gemmasenpai.rememberVoiceInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val CoilImages = A2uiImageRenderer { url, contentDescription, contentScale, modifier, onError ->
    if (url.isBlank()) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    } else {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
            onError = { onError(it.result.throwable) },
        )
    }
}

@Composable
private fun rememberProcessor(generation: Int): A2uiMessageProcessor {
    val functions = catalogFunctions()
    val processor = remember(functions, generation) {
        A2uiMessageProcessor(
            catalogs = listOf(
                materialA2uiBasicCatalogV1(
                    image = MaterialA2uiBasicCatalogV1Defaults.image(CoilImages),
                    // The back-end sends no video/audio.
                    video = MaterialA2uiBasicCatalogV1Defaults.video { _, _, _ -> },
                    audioPlayer = MaterialA2uiBasicCatalogV1Defaults.audioPlayer { _, _, _, _ -> },
                    card = StyledCard,
                    button = StyledButton,
                    functions = functions,
                ),
            ),
        )
    }
    LaunchedEffect(processor) { withContext(Dispatchers.Default) { processor.collectMessages() } }
    return processor
}

@Composable
fun MainScreen(vm: MainViewModel) {
    val state by vm.state.collectAsState()
    val processor = rememberProcessor(state.generation)
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    // Close the keyboard so the results are visible, then search.
    val submit = { keyboard?.hide(); focus.clearFocus(); vm.send() }
    val voice = rememberVoiceInput(vm::search)

    LaunchedEffect(processor) {
        val parser = A2uiMessageParser()
        launch { vm.messages.collect { processor.processInput(parser, it) } }
        processor.outboundEvents.collect { msg ->
            // The back-end has no action route: buttons are handled here.
            if (msg is A2uiClientEventMessage) vm.onAction(msg.type, msg.context)
        }
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (state.status) {
                Status.Idle -> Centered { Text("Peça uma recomendação de anime.") }
                Status.Empty -> Centered { Text("Nada encontrado. Tente outro pedido.") }
                Status.Error -> Centered {
                    Text("Não foi possível carregar as recomendações.")
                    Button(onClick = vm::send, shape = AppStyle.shape, elevation = AppStyle.buttonElevation()) { Text("Tentar de novo") }
                }
                Status.Loading -> Centered { CircularProgressIndicator() }
                Status.Content -> Surfaces(processor)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.prompt,
                onValueChange = vm::onPrompt,
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = AppStyle.shape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { if (state.prompt.isNotBlank()) submit() }),
                placeholder = { Text("Ex.: cyberpunk curtos", maxLines = 1) },
            )
            IconButton(onClick = { keyboard?.hide(); focus.clearFocus(); voice.toggle() }) {
                Icon(
                    MicIcon,
                    contentDescription = if (voice.listening) "Parar de ouvir" else "Buscar por voz",
                    tint = if (voice.listening) MaterialTheme.colorScheme.error else LocalContentColor.current,
                )
            }
            Button(
                onClick = submit,
                enabled = state.prompt.isNotBlank(),
                modifier = Modifier.size(48.dp),
                shape = AppStyle.shape,
                elevation = AppStyle.buttonElevation(),
                contentPadding = PaddingValues(0.dp),
            ) { Icon(SendHorizontalIcon, contentDescription = "Enviar") }
        }
    }

    state.sheet?.let { StreamingSheet(it, vm::dismissSheet) }
}

@Composable
private fun Surfaces(processor: A2uiMessageProcessor) {
    val surfaces by processor.activeSurfaces.collectAsState()
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        surfaces.forEach { surface -> key(surface.id) { A2uiSurface(surface) } }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) = Column(
    Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
) { content() }

@Composable
private fun StreamingSheet(sheet: Sheet, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (sheet) {
                Sheet.Loading -> CircularProgressIndicator()
                Sheet.Failed -> Text("Não foi possível buscar os streamings.")
                is Sheet.Loaded -> {
                    Text(sheet.info.title, style = MaterialTheme.typography.titleMedium)
                    if (sheet.info.streaming.isEmpty()) {
                        Text("Sem informação de streaming no Brasil")
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sheet.info.streaming.forEach { AssistChip(
                                onClick = {},
                                label = { Text(it) },
                                shape = AppStyle.shape,
                                border = null,
                                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = AssistChipDefaults.assistChipElevation(elevation = 4.dp),
                            ) }
                        }
                    }
                }
            }
        }
    }
}
