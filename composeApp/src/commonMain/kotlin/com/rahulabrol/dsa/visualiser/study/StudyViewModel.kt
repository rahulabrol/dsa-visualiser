package com.rahulabrol.dsa.visualiser.study

import androidx.lifecycle.ViewModel
import com.rahulabrol.dsa.visualiser.content.ProblemDoc
import com.rahulabrol.dsa.visualiser.data.LessonContent
import com.rahulabrol.dsa.visualiser.data.StudyStore
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

enum class StartChoice { TODAY, TOMORROW, NEXT_MONDAY }

fun LocalDate.weekday(): Weekday = Weekday.entries[dayOfWeek.isoDayNumber - 1]

fun StartChoice.dateFrom(today: LocalDate): LocalDate = when (this) {
    StartChoice.TODAY -> today
    StartChoice.TOMORROW -> today.plus(1, DateTimeUnit.DAY)
    StartChoice.NEXT_MONDAY -> today.plus(7 - today.weekday().ordinal, DateTimeUnit.DAY)
}

val StudyPlan.topicCount: Int get() = tasks.filterIsInstance<LessonTask>().map { it.topicId }.toSet().size
val StudyPlan.problemCount: Int get() = tasks.count { it is LessonTask && it.lesson.kind == LessonKind.PROBLEM }


/** Choices on the setup screen, with a preview plan for every duration. */
data class SetupState(
    val duration: Duration = Duration.SIX_MONTHS,
    val studyDays: StudyDays = StudyDays.EVERY_DAY,
    val start: StartChoice = StartChoice.TODAY,
    val previews: Map<Duration, StudyPlan> = emptyMap(),
) {
    val selected: StudyPlan? get() = previews[duration]

    /** The 1-month plan only fits when studying every day (measured; see STUDY_PLAN.md). */
    val weekdaysAllowed: Boolean get() = duration != Duration.ONE_MONTH
}

/** Shown when re-planning can't fit the remaining work: drop problems or finish later. */
data class ReplanOffer(val extend: StudyPlan, val trim: StudyPlan)

data class StudyState(
    val plan: StudyPlan? = null,
    val start: LocalDate? = null,
    val today: LocalDate,
    val done: Set<String> = emptySet(),
    val replanOffer: ReplanOffer? = null,
    /** Lessons with written content; the rest show "coming soon". */
    val readable: Set<String> = emptySet(),
    val ratings: Map<String, Rating> = emptyMap(),
    /** The day each finished task was finished, as epoch days. */
    val doneOn: Map<String, Long> = emptyMap(),
    /** The solution tab to open on; the first language until the learner picks one. */
    val solutionLanguage: String = ProblemDoc.LANGUAGES.first(),
) {
    /** Days since the plan started; negative before it starts. */
    val offset: Int get() = start?.let { (today.toEpochDays() - it.toEpochDays()).toInt() } ?: 0

    val todayPlan: PlanDay? get() = plan?.days?.firstOrNull { it.offset == offset }

    val nextStudyDay: PlanDay? get() = plan?.days?.firstOrNull { it.offset > offset && it.tasks.isNotEmpty() }

    /**
     * Unfinished tasks from days before today that are not scheduled again from today on
     * (after a re-plan, past days stay as history but their work has moved forward).
     */
    val behind: Int
        get() {
            val days = plan?.days.orEmpty()
            val ahead = days.filter { it.offset >= offset }.flatMap { it.tasks }.map { it.id }.toSet()
            return days.filter { it.offset < offset }.flatMap { it.tasks }.map { it.id }.toSet()
                .count { it !in done && it !in ahead }
        }

    val totalTasks: Int get() = plan?.tasks?.map { it.id }?.toSet()?.size ?: 0
    val doneTasks: Int get() = plan?.tasks?.map { it.id }?.toSet()?.count { it in done } ?: 0
    val finished: Boolean get() = plan != null && totalTasks > 0 && doneTasks == totalTasks

    fun upcoming(count: Int): List<PlanDay> =
        plan?.days.orEmpty().filter { it.offset > offset && it.tasks.isNotEmpty() }.take(count)

    fun dateOf(dayOffset: Int): LocalDate? = start?.plus(dayOffset, DateTimeUnit.DAY)

    /**
     * Today's first unfinished task that can be opened now ([hasContent]), for the "Up next"
     * card; `null` before the plan starts, on rest, revision and catch-up days, or when nothing
     * ready is left today.
     */
    fun nextTask(hasContent: (Task) -> Boolean): Task? {
        val day = todayPlan ?: return null
        if (offset < 0 || finished || day.kind != DayKind.STUDY) return null
        return day.tasks.firstOrNull { it.id !in done && hasContent(it) }
    }

    val calendar: StudyCalendar
        get() = StudyCalendar.of(plan, start?.toEpochDays()?.toLong(), today.toEpochDays().toLong(), doneOn)
}

/**
 * Owns the learner's plan and progress. Plans come from [PlanGenerator]; this class only stores
 * them, tracks what is done, and applies the learner's choices.
 */
class StudyViewModel(
    private val store: StudyStore,
    private val content: LessonContent? = null,
    private val curriculum: Curriculum = DsaCurriculum.curriculum,
    private val clock: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
    private val background: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val _state = MutableStateFlow(load())
    val state: StateFlow<StudyState> = _state.asStateFlow()

    private val _setup = MutableStateFlow(SetupState())
    val setup: StateFlow<SetupState> = _setup.asStateFlow()
    private var previewJob: Job? = null

    init {
        content?.let { source ->
            viewModelScope.launch {
                val readable = runCatching { source.available() }.getOrDefault(emptySet())
                _state.update { it.copy(readable = readable) }
            }
        }
    }

    private fun load(): StudyState {
        val plan = store.planText?.let { PlanCodec.decode(it, curriculum) }
        val start = store.startEpochDay?.let { LocalDate.fromEpochDays(it) }
        return StudyState(
            plan = plan?.takeIf { start != null },
            start = start,
            today = clock(),
            done = store.done,
            ratings = store.ratings,
            doneOn = store.doneOn.filterKeys { it in store.done },
            solutionLanguage = store.solutionLanguage?.takeIf { it in ProblemDoc.LANGUAGES } ?: ProblemDoc.LANGUAGES.first(),
        )
    }

    /** Call when the app returns to the foreground: the date may have changed. */
    fun refreshToday() = _state.update { it.copy(today = clock()) }

    /** Records how an attempt went. Any rating counts as done; it can be changed later. */
    fun rate(problemId: String, rating: Rating) {
        val ratings = _state.value.ratings + (problemId to rating)
        store.ratings = ratings
        _state.update { it.copy(ratings = ratings) }
        markDone(problemId)
    }

    fun setSolutionLanguage(language: String) {
        if (language !in ProblemDoc.LANGUAGES) return
        store.solutionLanguage = language
        _state.update { it.copy(solutionLanguage = language) }
    }

    fun markDone(taskId: String) {
        if (taskId !in _state.value.done) toggleDone(taskId)
    }

    fun toggleDone(taskId: String) {
        val s = _state.value
        val finishing = taskId !in s.done
        val done = if (finishing) s.done + taskId else s.done - taskId
        // Undoing a task takes its day off the calendar too: it wasn't really done then.
        val today = clock().toEpochDays().toLong()
        val doneOn = if (finishing) s.doneOn + (taskId to today) else s.doneOn - taskId
        store.done = done
        store.doneOn = doneOn
        _state.update { it.copy(done = done, doneOn = doneOn) }
    }

    // --- Re-planning ---------------------------------------------------------------------------

    fun replan() {
        val s = _state.value
        val plan = s.plan ?: return
        if (s.offset < 0) return
        val extend = PlanGenerator.reschedule(curriculum, plan, s.done, s.offset, allowTrim = false)
        if (extend.fits) {
            save(extend, s.start!!)
        } else {
            val trim = PlanGenerator.reschedule(curriculum, plan, s.done, s.offset, allowTrim = true)
            _state.update { it.copy(replanOffer = ReplanOffer(extend, trim)) }
        }
    }

    fun acceptReplan(trim: Boolean) {
        val s = _state.value
        val offer = s.replanOffer ?: return
        save(if (trim) offer.trim else offer.extend, s.start!!)
    }

    fun dismissReplan() = _state.update { it.copy(replanOffer = null) }

    /**
     * Whether to open on the welcome screen: only on a fresh install (never welcomed, no plan,
     * nothing done), so people updating the app with progress go straight to Today.
     */
    val showWelcome: Boolean = !store.welcomeSeen && store.planText == null && store.done.isEmpty()

    /** The welcome was shown; never show it again. */
    fun welcomeShown() {
        store.welcomeSeen = true
    }

    fun clearPlan() {
        store.planText = null
        store.startEpochDay = null
        _state.update { it.copy(plan = null, start = null, replanOffer = null) }
    }

    // --- Setup ---------------------------------------------------------------------------------

    fun openSetup() {
        _setup.value = SetupState()
        recomputePreviews()
    }

    fun selectDuration(duration: Duration) {
        _setup.update {
            it.copy(duration = duration, studyDays = if (duration == Duration.ONE_MONTH) StudyDays.EVERY_DAY else it.studyDays)
        }
        recomputePreviews()
    }

    fun selectStudyDays(studyDays: StudyDays) {
        if (studyDays == StudyDays.WEEKDAYS && !_setup.value.weekdaysAllowed) return
        _setup.update { it.copy(studyDays = studyDays) }
        recomputePreviews()
    }

    fun selectStart(start: StartChoice) {
        _setup.update { it.copy(start = start) }
        recomputePreviews()
    }

    /** Saves the selected plan. Returns `false` if previews are not ready yet. */
    fun confirmSetup(): Boolean {
        val setup = _setup.value
        val plan = setup.selected ?: return false
        save(plan, setup.start.dateFrom(clock()))
        return true
    }

    /** Previews for all four durations, off the main thread (each is a full plan). */
    private fun recomputePreviews() {
        val setup = _setup.value
        val done = _state.value.done
        val startWeekday = setup.start.dateFrom(clock()).weekday()
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            val previews = withContext(background) {
                Duration.entries.associateWith { duration ->
                    val days = if (duration == Duration.ONE_MONTH) StudyDays.EVERY_DAY else setup.studyDays
                    PlanGenerator.generate(curriculum, PlanOptions.of(duration, days, startWeekday), done)
                }
            }
            _setup.update { if (it.studyDays == setup.studyDays && it.start == setup.start) it.copy(previews = previews) else it }
        }
    }

    private fun save(plan: StudyPlan, start: LocalDate) {
        store.planText = PlanCodec.encode(plan)
        store.startEpochDay = start.toEpochDays().toLong()
        _state.update { it.copy(plan = plan, start = start, today = clock(), replanOffer = null) }
    }
}
