package com.archivestream.tv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.archivestream.tv.domain.model.VaultButtonShapeStyle
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

/**
 * Retorna a cor de contorno para bordas em repouso, preservando o croma característico de cada tema.
 */
fun vaultHairlineColor(): Color = VaultPalette.SlateOutline

/**
 * Retorna o raio de canto efetivo respeitando temas sem arredondamento (Teletexto / Win95 / MPC).
 */
fun vaultEffectiveRadius(preferred: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp =
    if (VaultPalette.IsFlatTeletext || VaultPalette.PanelCornerRadius == 0.dp) 0.dp else preferred

@Composable
fun primaryVaultButtonColors() = ButtonDefaults.colors(
    containerColor = VaultPalette.BtnTop,
    contentColor = VaultPalette.ManilaFocus,
    focusedContainerColor = VaultPalette.HighlightYellow,
    focusedContentColor = VaultPalette.ManilaInk
)

@Composable
fun secondaryVaultButtonColors() = ButtonDefaults.colors(
    containerColor = VaultPalette.RowTop,
    contentColor = VaultPalette.ManilaFocus,
    focusedContainerColor = VaultPalette.HighlightYellow,
    focusedContentColor = VaultPalette.ManilaInk
)

@Composable
fun ghostVaultButtonColors(
    contentColor: Color = VaultPalette.ManilaFocus
) = ButtonDefaults.colors(
    containerColor = Color.Transparent,
    contentColor = contentColor,
    focusedContainerColor = VaultPalette.HighlightYellow,
    focusedContentColor = VaultPalette.ManilaInk
)

fun vaultButtonCornerShape(): Shape = when (VaultPalette.ButtonShapeStyle) {
    VaultButtonShapeStyle.SHARP -> RoundedCornerShape(0.dp)
    VaultButtonShapeStyle.SOFT_RECT -> RoundedCornerShape(VaultPalette.InsetCornerRadius.coerceIn(4.dp, 8.dp))
    VaultButtonShapeStyle.PILL -> CircleShape
}

@Composable
fun vaultButtonShape() = ButtonDefaults.shape(
    shape = vaultButtonCornerShape()
)

@Composable
fun ghostVaultButtonShape() = vaultButtonShape()

@Composable
fun compactVaultButtonScale() = ButtonDefaults.scale(
    focusedScale = 1.03f,
    pressedScale = 0.98f
)

fun compactVaultButtonPadding() = PaddingValues(
    horizontal = 12.dp,
    vertical = 8.dp
)

/**
 * Etiqueta catalográfica em destaque adaptável ao tema (metadados, coleções, ano, formato).
 */
@Composable
fun VaultChipBadge(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    isCeladon: Boolean = false,
    subtle: Boolean = false
) {
    val shape = RoundedCornerShape(vaultEffectiveRadius(4.dp))
    val bg = when {
        emphasized -> VaultPalette.HighlightYellow
        isCeladon -> VaultPalette.BtnTop
        subtle -> VaultPalette.InsetSurface
        else -> VaultPalette.EpgHeaderBar
    }
    val fg = when {
        emphasized -> VaultPalette.ManilaInk
        isCeladon -> VaultPalette.ManilaFocus
        subtle -> VaultPalette.MistSecondary
        else -> VaultPalette.MistSecondary
    }
    val borderColor = when {
        emphasized -> VaultPalette.HighlightBorderLight
        isCeladon -> VaultPalette.BevelBtnLightLeft
        subtle -> VaultPalette.BevelLightLeft
        else -> VaultPalette.BevelBtnLightLeft
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        ScrollingText(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            focused = false,
            unfocusedMaxLines = 1
        )
    }
}

/**
 * Keycap compacto em monospace tabular para indicar atalhos de controle remoto (ex.: OK).
 */
@Composable
fun VaultKeycap(
    keyLabel: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(vaultEffectiveRadius(4.dp))
    Box(
        modifier = modifier
            .clip(shape)
            .background(VaultPalette.InsetSurface)
            .border(width = 1.dp, color = vaultHairlineColor(), shape = shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = keyLabel,
            style = MaterialTheme.typography.labelMedium,
            color = VaultPalette.ManilaFocus,
            maxLines = 1
        )
    }
}

/**
 * Cartão unificado para estados vazios, informativos ou de erro amigáveis na TV.
 */
@Composable
fun VaultStateCard(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionFocusRequester: FocusRequester? = null
) {
    val shape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(VaultPalette.SlateSurface)
            .border(1.dp, vaultHairlineColor(), shape)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.ManilaFocus
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = VaultPalette.MistSecondary
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Button(
                onClick = onAction,
                modifier = if (actionFocusRequester != null) {
                    Modifier.focusRequester(actionFocusRequester)
                } else {
                    Modifier
                },
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors()
            ) {
                Text(text = actionLabel)
            }
        }
    }
}

/**
 * Linha padronizada de lista navegável por D-Pad (arquivos, faixas de áudio, playlist, canais).
 */
@Composable
fun VaultListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    indexLabel: String? = null,
    subtitle: String? = null,
    metadataLine: String? = null,
    trailingBadge: String? = null,
    isActive: Boolean = false,
    onFocused: (() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.InsetCornerRadius))

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { state ->
                val now = state.isFocused || state.hasFocus
                if (now && !isFocused) {
                    onFocused?.invoke()
                }
                isFocused = now
            },
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f, pressedScale = 1f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isActive) VaultPalette.BtnTop else VaultPalette.RowTop,
            contentColor = VaultPalette.ManilaFocus,
            focusedContainerColor = VaultPalette.HighlightYellow,
            focusedContentColor = VaultPalette.ManilaInk
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) VaultPalette.HighlightYellow else VaultPalette.BevelLightLeft
                ),
                shape = shape
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, VaultPalette.HighlightBorderLight),
                shape = shape
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TvSpacing.RowPaddingH, vertical = TvSpacing.RowPaddingV),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!indexLabel.isNullOrBlank()) {
                VaultListRowIndexBadge(indexLabel = indexLabel, isFocused = isFocused)
            }
            VaultListRowTextColumn(
                title = title,
                subtitle = subtitle,
                isFocused = isFocused,
                modifier = Modifier.weight(1f)
            )
            VaultListRowTrailingMeta(
                metadataLine = metadataLine,
                trailingBadge = trailingBadge,
                isFocused = isFocused
            )
        }
    }
}

@Composable
private fun VaultListRowIndexBadge(indexLabel: String, isFocused: Boolean) {
    val badgeShape = RoundedCornerShape(vaultEffectiveRadius(4.dp))
    Box(
        modifier = Modifier
            .clip(badgeShape)
            .background(if (isFocused) VaultPalette.ManilaInk else VaultPalette.EpgHeaderBar)
            .border(
                width = 1.dp,
                color = if (isFocused) VaultPalette.ManilaInk else VaultPalette.BevelBtnLightLeft,
                shape = badgeShape
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = indexLabel,
            style = MaterialTheme.typography.labelLarge,
            color = VaultPalette.HighlightYellowBright
        )
    }
}

@Composable
private fun VaultListRowTextColumn(
    title: String,
    subtitle: String?,
    isFocused: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ScrollingText(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (isFocused) VaultPalette.ManilaInk else VaultPalette.ManilaFocus,
            focused = isFocused,
            unfocusedMaxLines = 1
        )
        if (!subtitle.isNullOrBlank()) {
            val subtitleColor = if (isFocused) {
                VaultPalette.ManilaInk.copy(alpha = 0.8f)
            } else {
                VaultPalette.MistSecondary
            }
            ScrollingText(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor,
                focused = isFocused,
                unfocusedMaxLines = 1
            )
        }
    }
}

@Composable
private fun VaultListRowTrailingMeta(
    metadataLine: String?,
    trailingBadge: String?,
    isFocused: Boolean
) {
    if (!metadataLine.isNullOrBlank()) {
        Text(
            text = metadataLine,
            style = MaterialTheme.typography.labelMedium,
            color = if (isFocused) VaultPalette.ManilaInk else VaultPalette.HighlightYellowBright,
            maxLines = 1
        )
    }
    if (!trailingBadge.isNullOrBlank()) {
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = trailingBadge,
            style = MaterialTheme.typography.labelMedium,
            color = if (isFocused) VaultPalette.ManilaInk else VaultPalette.OsdGreenBright,
            maxLines = 1
        )
    }
}
