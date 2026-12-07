package com.archivestream.tv.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val inProgress: List<PlaybackHistoryItem> = emptyList(),
    val allPlayed: List<PlaybackHistoryItem> = emptyList()
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val playbackHistoryRepository: PlaybackHistoryRepository
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = playbackHistoryRepository.observeAllHistory()
        .map { all ->
            HistoryUiState(
                inProgress = all.filter { it.isResumeCandidate },
                allPlayed = all
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HistoryUiState()
        )

    fun clearHistory() {
        viewModelScope.launch {
            playbackHistoryRepository.clearAll()
        }
    }
}
