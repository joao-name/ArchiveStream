package com.archivestream.tv.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelInset

/**
 * Campo de texto otimizado para Android TV (10-Foot UI):
 * - Navegar/focar com D-Pad NÃO abre o teclado virtual automaticamente.
 * - O teclado só abre quando o usuário pressiona OK/Center explicitamente sobre o campo.
 */
@Composable
fun TvVaultTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Search,
    onSubmit: (() -> Unit)? = null
) {
    var isEditing by remember { mutableStateOf(false) }
    var pendingRestoreOuterFocus by remember { mutableStateOf(false) }
    val outerFocusRequester = remember { FocusRequester() }
    val shape = RoundedCornerShape(vaultEffectiveRadius(8.dp))

    LaunchedEffect(isEditing, pendingRestoreOuterFocus) {
        if (!isEditing && pendingRestoreOuterFocus) {
            pendingRestoreOuterFocus = false
            runCatching { outerFocusRequester.requestFocus() }
        }
    }

    if (isEditing) {
        TvVaultEditingTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            shape = shape,
            imeAction = imeAction,
            modifier = modifier,
            onExitEditing = { restoreOuterFocus ->
                pendingRestoreOuterFocus = restoreOuterFocus
                isEditing = false
            },
            onSubmit = onSubmit
        )
    } else {
        TvVaultReadOnlySurface(
            value = value,
            placeholder = placeholder,
            shape = shape,
            outerFocusRequester = outerFocusRequester,
            onActivateEdit = { isEditing = true },
            modifier = modifier
        )
    }
}

@Composable
private fun TvVaultEditingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    shape: RoundedCornerShape,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
    onExitEditing: (restoreOuterFocus: Boolean) -> Unit,
    onSubmit: (() -> Unit)?
) {
    var hadInnerFocus by remember { mutableStateOf(false) }
    val innerFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val finishEditing: (Boolean) -> Unit = { restoreOuter ->
        keyboardController?.hide()
        hadInnerFocus = false
        onExitEditing(restoreOuter)
    }

    BackHandler { finishEditing(true) }

    LaunchedEffect(Unit) {
        hadInnerFocus = false
        runCatching { innerFocusRequester.requestFocus() }
        keyboardController?.show()
    }

    Box(
        modifier = modifier
            .bevelInset(cornerRadius = 8.dp)
            .border(BorderStroke(width = 2.dp, color = VaultPalette.HighlightYellow), shape = shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = VaultPalette.ManilaFocus),
            cursorBrush = SolidColor(VaultPalette.OxideAmber),
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            keyboardActions = KeyboardActions(
                onSearch = {
                    finishEditing(true)
                    onSubmit?.invoke()
                },
                onDone = {
                    finishEditing(true)
                    onSubmit?.invoke()
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(innerFocusRequester)
                .onFocusChanged { state ->
                    if (state.isFocused || state.hasFocus) {
                        hadInnerFocus = true
                    } else if (hadInnerFocus) {
                        finishEditing(false)
                    }
                },
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = VaultPalette.MutedCeladon
                    )
                }
                innerTextField()
            }
        )
    }
}

@Composable
private fun TvVaultReadOnlySurface(
    value: String,
    placeholder: String,
    shape: RoundedCornerShape,
    outerFocusRequester: FocusRequester,
    onActivateEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isOuterFocused by remember { mutableStateOf(false) }

    Surface(
        onClick = onActivateEdit,
        modifier = modifier
            .focusRequester(outerFocusRequester)
            .onFocusChanged { state -> isOuterFocused = state.hasFocus || state.isFocused }
            .bevelInset(cornerRadius = 8.dp),
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f, pressedScale = 0.99f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = VaultPalette.ManilaFocus,
            focusedContainerColor = Color.Transparent,
            focusedContentColor = VaultPalette.ManilaFocus
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border.None,
            focusedBorder = Border(
                border = BorderStroke(width = 2.dp, color = VaultPalette.HighlightYellow),
                shape = shape
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            TvVaultReadOnlyLabel(
                value = value,
                placeholder = placeholder,
                isOuterFocused = isOuterFocused
            )
        }
    }
}

@Composable
private fun TvVaultReadOnlyLabel(
    value: String,
    placeholder: String,
    isOuterFocused: Boolean
) {
    if (value.isEmpty()) {
        val placeholderColor = if (isOuterFocused) {
            VaultPalette.ManilaFocus.copy(alpha = 0.8f)
        } else {
            VaultPalette.MutedCeladon
        }
        Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyLarge,
            color = placeholderColor,
            maxLines = 1
        )
        return
    }
    ScrollingText(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
        color = VaultPalette.ManilaFocus,
        focused = isOuterFocused,
        unfocusedMaxLines = 1
    )
}
