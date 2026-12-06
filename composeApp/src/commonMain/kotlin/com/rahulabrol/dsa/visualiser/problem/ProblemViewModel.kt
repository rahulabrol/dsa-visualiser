package com.rahulabrol.dsa.visualiser.problem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulabrol.dsa.visualiser.content.ProblemDoc
import com.rahulabrol.dsa.visualiser.data.LessonContent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ProblemUiState {
    data object Loading : ProblemUiState

    /**
     * @property hintsShown how many hints are revealed, in order; help comes one step at a time.
     */
    data class Ready(
        val doc: ProblemDoc,
        val hintsShown: Int = 0,
        val approachShown: Boolean = false,
        val solutionShown: Boolean = false,
    ) : ProblemUiState {
        val moreHints: Boolean get() = hintsShown < doc.hints.size

        /** Whether the learner took any help, to suggest the honest rating. */
        val usedHelp: Boolean get() = hintsShown > 0 || approachShown || solutionShown
    }

    data object Missing : ProblemUiState

    data object Failed : ProblemUiState
}

/**
 * Loads one problem and tracks what has been revealed. Ratings and the preferred language are
 * progress, so they live in StudyViewModel; reveals reset when the problem is reopened, so a
 * retry on a revision day starts clean.
 */
class ProblemViewModel(
    val problemId: String,
    private val content: LessonContent,
    private val language: String,
) : ViewModel() {

    private val _state = MutableStateFlow<ProblemUiState>(ProblemUiState.Loading)
    val state: StateFlow<ProblemUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = runCatching { content.problem(problemId, language) }.fold(
                onSuccess = { doc -> if (doc == null) ProblemUiState.Missing else ProblemUiState.Ready(doc) },
                onFailure = { ProblemUiState.Failed },
            )
        }
    }

    fun showNextHint() = reveal { if (it.moreHints) it.copy(hintsShown = it.hintsShown + 1) else it }

    fun showApproach() = reveal { it.copy(approachShown = true) }

    fun showSolution() = reveal { it.copy(solutionShown = true) }

    private fun reveal(change: (ProblemUiState.Ready) -> ProblemUiState.Ready) =
        _state.update { if (it is ProblemUiState.Ready) change(it) else it }
}
