package com.rahulabrol.dsa.visualiser.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulabrol.dsa.visualiser.content.LessonDoc
import com.rahulabrol.dsa.visualiser.data.LessonContent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LessonUiState {
    data object Loading : LessonUiState

    data class Ready(val doc: LessonDoc) : LessonUiState

    /** The lesson has no content yet. */
    data object Missing : LessonUiState

    /** The content exists but could not be read: a bug, never shown as "coming soon". */
    data object Failed : LessonUiState
}

/** Loads one lesson. Which card is showing is UI state, kept by the pager. */
class LessonViewModel(
    val lessonId: String,
    private val content: LessonContent,
    private val language: String,
) : ViewModel() {

    private val _state = MutableStateFlow<LessonUiState>(LessonUiState.Loading)
    val state: StateFlow<LessonUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = runCatching { content.lesson(lessonId, language) }.fold(
                onSuccess = { doc -> if (doc == null || doc.cards.isEmpty()) LessonUiState.Missing else LessonUiState.Ready(doc) },
                onFailure = { LessonUiState.Failed },
            )
        }
    }
}
