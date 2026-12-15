package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/** Les retours haptiques de Pisca (mouvement.md §5) : un seul par geste confirmé. Noms des constantes Android. */
internal enum class HapticKind(
    val type: HapticFeedbackType,
) {
    CONFIRM(HapticFeedbackType.Confirm),
    REJECT(HapticFeedbackType.Reject),
    SEGMENT_FREQUENT_TICK(HapticFeedbackType.SegmentFrequentTick),
    LONG_PRESS(HapticFeedbackType.LongPress),
}
