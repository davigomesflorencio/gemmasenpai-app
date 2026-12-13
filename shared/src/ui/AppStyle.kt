package com.davi.dev.gemmasenpai.ui

import androidx.a2ui.compose.runtime.A2uiComponentScope
import androidx.a2ui.compose.runtime.A2uiComponentState
import androidx.a2ui.compose.ui.A2uiComponent
import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** One corner radius and one shadow for every card and button, with no borders. */
object AppStyle {
    val shape = RoundedCornerShape(8.dp)
    private val elevation = 4.dp

    @Composable
    fun buttonElevation() = ButtonDefaults.buttonElevation(
        defaultElevation = elevation,
        pressedElevation = 1.dp,
        focusedElevation = elevation,
        hoveredElevation = elevation,
    )

    @Composable
    fun cardElevation() = CardDefaults.cardElevation(defaultElevation = elevation)
}

// shortcut: the library's own Card/Button are outlined with fixed shapes; these drop its
// accessibility attributes, button variants and check messages. Port them if the back-end starts using them.
internal object StyledCard : A2uiBasicCatalogV1.Card {
    @Composable
    override fun A2uiComponentScope.TypedContent(
        childId: String,
        accessibility: A2uiBasicCatalogV1.AccessibilityAttributes?,
        modifier: Modifier,
    ) {
        Card(modifier = modifier, shape = AppStyle.shape, elevation = AppStyle.cardElevation()) {
            when (val state = observeA2uiComponentState(childId)) {
                is A2uiComponentState.Loading -> CircularProgressIndicator(Modifier.fillMaxWidth().height(48.dp))
                is A2uiComponentState.Error -> Text("Erro ao carregar", Modifier.padding(16.dp))
                is A2uiComponentState.Success -> A2uiComponent(modifier = Modifier.padding(16.dp), component = state.component)
            }
        }
    }
}

internal object StyledButton : A2uiBasicCatalogV1.Button {
    @Composable
    override fun A2uiComponentScope.TypedContent(
        childId: String,
        variant: A2uiBasicCatalogV1.Button.Variant,
        action: Map<String, Any?>,
        accessibility: A2uiBasicCatalogV1.AccessibilityAttributes?,
        checks: List<A2uiBasicCatalogV1.CheckRule>,
        modifier: Modifier,
    ) {
        val currentAction by rememberUpdatedState(action)
        val state = observeA2uiComponentState(childId)
        Button(
            onClick = { dispatchAction(currentAction) },
            enabled = state is A2uiComponentState.Success && checks.all { it.condition },
            modifier = modifier.padding(vertical = 4.dp),
            shape = AppStyle.shape,
            elevation = AppStyle.buttonElevation(),
        ) {
            when (state) {
                is A2uiComponentState.Loading -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                is A2uiComponentState.Error -> Text("Erro")
                is A2uiComponentState.Success -> A2uiComponent(component = state.component)
            }
        }
    }
}
