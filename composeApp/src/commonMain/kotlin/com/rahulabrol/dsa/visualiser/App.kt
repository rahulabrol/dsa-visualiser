package com.rahulabrol.dsa.visualiser

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rahulabrol.dsa.visualiser.algorithms.AlgorithmCatalog
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.lesson.LessonActions
import com.rahulabrol.dsa.visualiser.problem.ProblemActions
import com.rahulabrol.dsa.visualiser.problem.ProblemScreen
import com.rahulabrol.dsa.visualiser.problem.ProblemViewModel
import com.rahulabrol.dsa.visualiser.ui.taskTitle
import com.rahulabrol.dsa.visualiser.lesson.LessonReaderScreen
import com.rahulabrol.dsa.visualiser.lesson.LessonViewModel
import com.rahulabrol.dsa.visualiser.navigation.Navigator
import com.rahulabrol.dsa.visualiser.navigation.Screen
import com.rahulabrol.dsa.visualiser.plan.PlanSetupScreen
import com.rahulabrol.dsa.visualiser.plan.SetupActions
import com.rahulabrol.dsa.visualiser.player.PlayerViewModel
import com.rahulabrol.dsa.visualiser.roadmap.RoadmapScreen
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.LessonKind
import com.rahulabrol.dsa.visualiser.study.LessonTask
import com.rahulabrol.dsa.visualiser.study.Task
import com.rahulabrol.dsa.visualiser.study.StudyViewModel
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.study.TopicProgress
import com.rahulabrol.dsa.visualiser.study.TopicStep
import com.rahulabrol.dsa.visualiser.today.TodayActions
import com.rahulabrol.dsa.visualiser.topic.TopicActions
import com.rahulabrol.dsa.visualiser.topic.TopicScreen
import com.rahulabrol.dsa.visualiser.today.TodayScreen
import com.rahulabrol.dsa.visualiser.visualiser.VisualiserScreen

/** Topic id -> visualiser id, for "Watch" lessons whose visualiser exists. */
private val TopicVisualisers = DsaCurriculum.curriculum.units
    .flatMap { it.topics }
    .mapNotNull { topic -> topic.visualiser?.takeIf { it in AlgorithmCatalog }?.let { topic.id to it } }
    .toMap()

/** Whether a task has something to open now; the rest say "coming soon". */
private fun Task.hasContent(readable: Set<String>): Boolean = when (this) {
    is LessonTask -> when (lesson.kind) {
        LessonKind.VISUAL -> topicId in TopicVisualisers
        else -> lesson.id in readable
    }
    else -> false
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
@Preview
fun App(container: AppContainer = remember { AppContainer() }) {
    AppTheme {
        Surface(Modifier.fillMaxSize()) {
            val study = viewModel { StudyViewModel(container.studyStore, container.lessonContent) }
            val state by study.state.collectAsStateWithLifecycle()
            val setup by study.setup.collectAsStateWithLifecycle()
            val navigator = viewModel { Navigator(if (study.state.value.plan != null) Screen.Today else Screen.Roadmap) }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { study.refreshToday() }
            BackHandler(enabled = navigator.canGoBack) { navigator.pop() }

            val openSetup = {
                study.openSetup()
                navigator.push(Screen.Setup)
            }
            val watch = { id: String -> navigator.push(Screen.Visualiser(id)) }
            val openTopic = { id: String -> navigator.push(Screen.Topic(id)) }
            val todayActions = remember(study, navigator) {
                TodayActions(
                    toggleDone = study::toggleDone,
                    watch = watch,
                    openTask = { task ->
                        if (task is LessonTask) {
                            val problem = task.lesson.kind == LessonKind.PROBLEM && task.id in study.state.value.readable
                            navigator.push(if (problem) Screen.Problem(task.id) else Screen.Topic(task.topicId, TopicStep.of(task.lesson.kind)))
                        }
                    },
                    replan = study::replan,
                    acceptReplan = study::acceptReplan,
                    dismissReplan = study::dismissReplan,
                    openRoadmap = { navigator.push(Screen.Roadmap) },
                    newPlan = openSetup,
                )
            }
            val setupActions = remember(study, navigator) {
                SetupActions(
                    selectDuration = study::selectDuration,
                    selectStudyDays = study::selectStudyDays,
                    selectStart = study::selectStart,
                    confirm = { if (study.confirmSetup()) navigator.resetTo(Screen.Today) },
                    back = { navigator.pop() },
                )
            }

            val topicActions = remember(study, navigator) {
                TopicActions(
                    toggleDone = study::toggleDone,
                    read = { id -> navigator.push(Screen.Lesson(id)) },
                    openProblem = { id -> navigator.push(Screen.Problem(id)) },
                    watch = watch,
                    openTopic = openTopic,
                    back = { navigator.pop() },
                )
            }

            AnimatedContent(
                targetState = navigator.current,
                transitionSpec = {
                    val dir = if (navigator.forward) 1 else -1
                    (slideInHorizontally(tween(260)) { dir * it / 6 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(260)) { -dir * it / 6 } + fadeOut(tween(160)))
                },
                label = "screen",
            ) { screen ->
                when (screen) {
                    Screen.Roadmap -> RoadmapScreen(
                        curriculum = DsaCurriculum.curriculum,
                        onWatch = watch,
                        onOpenTopic = openTopic,
                        onStart = if (state.plan == null) openSetup else null,
                        onBack = if (navigator.canGoBack) ({ navigator.pop() }) else null,
                    )
                    Screen.Setup -> PlanSetupScreen(setup, state.today, hasProgress = state.done.isNotEmpty(), setupActions)
                    Screen.Today -> TodayScreen(
                        state = state,
                        visualiserFor = { task ->
                            (task as? LessonTask)?.takeIf { it.lesson.kind == LessonKind.VISUAL }?.let { TopicVisualisers[it.topicId] }
                        },
                        hasContent = { task -> task.hasContent(state.readable) },
                        actions = todayActions,
                    )
                    is Screen.Topic -> {
                        val curriculum = DsaCurriculum.curriculum
                        val topic = curriculum.topic(screen.topicId)
                        val unit = curriculum.unitOf(screen.topicId)
                        if (topic != null && unit != null) {
                            TopicScreen(
                                progress = TopicProgress.of(topic, state.done, state.plan?.tasks?.map { it.id }?.toSet()),
                                unitNumber = curriculum.units.indexOf(unit) + 1,
                                unitTitleKey = unit.titleKey,
                                visualiser = TopicVisualisers[topic.id],
                                readable = state.readable,
                                ratings = state.ratings,
                                initialStep = screen.step,
                                actions = topicActions,
                            )
                        }
                    }
                    is Screen.Lesson -> {
                        val language = Locale.current.language
                        val lesson = viewModel(key = "lesson:${screen.lessonId}:$language") {
                            LessonViewModel(screen.lessonId, container.lessonContent, language)
                        }
                        val lessonState by lesson.state.collectAsStateWithLifecycle()
                        LessonReaderScreen(
                            state = lessonState,
                            done = screen.lessonId in state.done,
                            actions = LessonActions(
                                finish = {
                                    study.markDone(screen.lessonId)
                                    navigator.pop()
                                },
                                back = { navigator.pop() },
                            ),
                        )
                    }
                    is Screen.Problem -> {
                        val language = Locale.current.language
                        val problem = viewModel(key = "problem:${screen.problemId}:$language") {
                            ProblemViewModel(screen.problemId, container.lessonContent, language)
                        }
                        val problemState by problem.state.collectAsStateWithLifecycle()
                        val task = DsaCurriculum.curriculum.lessonTask(screen.problemId)
                        ProblemScreen(
                            state = problemState,
                            label = task?.let { taskTitle(it) }.orEmpty(),
                            minutes = task?.minutes ?: 0,
                            language = state.solutionLanguage,
                            rating = state.ratings[screen.problemId],
                            actions = ProblemActions(
                                showNextHint = problem::showNextHint,
                                showApproach = problem::showApproach,
                                showSolution = problem::showSolution,
                                selectLanguage = study::setSolutionLanguage,
                                rate = { rating -> study.rate(screen.problemId, rating) },
                                back = { navigator.pop() },
                            ),
                        )
                    }
                    is Screen.Visualiser -> {
                        val algorithm = AlgorithmCatalog[screen.algorithmId] ?: BubbleSort
                        VisualiserScreen(
                            viewModel(key = screen.algorithmId) { PlayerViewModel(algorithm) },
                            onBack = { navigator.pop() },
                        )
                    }
                }
            }
        }
    }
}
