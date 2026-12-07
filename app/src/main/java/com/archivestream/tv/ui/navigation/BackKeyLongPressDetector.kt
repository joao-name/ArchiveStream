package com.archivestream.tv.ui.navigation

enum class BackKeyDecision {
    PASS_THROUGH,
    CONSUME_ONLY,
    TRIGGER_HOME
}

/**
 * Detecta toque longo (long-press) na tecla física BACK do controle remoto:
 * - Toque curto (< longPressThresholdMs): PASS_THROUGH (comportamento padrão volta 1 tela).
 * - Segurar BACK (>= longPressThresholdMs): dispara TRIGGER_HOME uma única vez (tanto via
 *   repeats de ACTION_DOWN quanto via ACTION_UP prolongado para controles Bluetooth/CEC)
 *   e suprime os repeats/ACTION_UP restantes daquele pressionamento.
 */
class BackKeyLongPressDetector(
    private val longPressThresholdMs: Long = 450L
) {
    private var downTimeMs: Long = -1L
    private var triggeredForCurrentPress: Boolean = false

    fun onBackKeyEvent(
        isActionDown: Boolean,
        isActionUp: Boolean,
        repeatCount: Int,
        downTime: Long,
        eventTime: Long,
        isLongPressFlag: Boolean = false
    ): BackKeyDecision = when {
        isActionDown -> handleActionDown(repeatCount, downTime, eventTime, isLongPressFlag)
        isActionUp -> handleActionUp(eventTime)
        else -> BackKeyDecision.PASS_THROUGH
    }

    private fun handleActionDown(
        repeatCount: Int,
        downTime: Long,
        eventTime: Long,
        isLongPressFlag: Boolean
    ): BackKeyDecision {
        if (repeatCount == 0) {
            downTimeMs = downTime
            triggeredForCurrentPress = false
            return BackKeyDecision.PASS_THROUGH
        }
        if (triggeredForCurrentPress) {
            return BackKeyDecision.CONSUME_ONLY
        }
        val baseDown = if (downTimeMs >= 0L) downTimeMs else downTime
        val heldMs = (eventTime - baseDown).coerceAtLeast(0L)
        if (!isLongPressFlag && heldMs < longPressThresholdMs) {
            return BackKeyDecision.PASS_THROUGH
        }
        triggeredForCurrentPress = true
        return BackKeyDecision.TRIGGER_HOME
    }

    private fun handleActionUp(eventTime: Long): BackKeyDecision {
        val wasTriggered = triggeredForCurrentPress
        val baseDown = downTimeMs
        reset()
        if (wasTriggered) {
            return BackKeyDecision.CONSUME_ONLY
        }
        if (baseDown < 0L) {
            return BackKeyDecision.PASS_THROUGH
        }
        val heldMs = (eventTime - baseDown).coerceAtLeast(0L)
        return if (heldMs >= longPressThresholdMs) {
            BackKeyDecision.TRIGGER_HOME
        } else {
            BackKeyDecision.PASS_THROUGH
        }
    }

    fun reset() {
        downTimeMs = -1L
        triggeredForCurrentPress = false
    }
}
