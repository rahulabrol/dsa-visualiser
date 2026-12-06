package com.rahulabrol.dsa.visualiser

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.rahulabrol.dsa.visualiser.navigation.NavHost
import com.rahulabrol.dsa.visualiser.navigation.Navigator
import com.rahulabrol.dsa.visualiser.navigation.TabBar
import com.rahulabrol.dsa.visualiser.progress.ProgressScreen
import com.rahulabrol.dsa.visualiser.study.ProgressSummary
import com.rahulabrol.dsa.visualiser.navigation.Screen
import com.rahulabrol.dsa.visualiser.plan.PlanSetupScreen
import com.rahulabrol.dsa.visualiser.plan.SetupActions
import com.rahulabrol.dsa.visualiser.player.PlayerViewModel
import com.rahulabrol.dsa.visualiser.roadmap.RoadmapScreen
import com.rahulabrol.dsa.visualiser.roadmap.RoadmapsScreen
import com.rahulabrol.dsa.visualiser.study.RoadmapCatalog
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
import com.rahulabrol.dsa.visualiser.welcome.WelcomeActions
import com.rahulabrol.dsa.visualiser.welcome.WelcomeScreen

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

@Composable
@Preview
fun App(container: AppContainer = remember { AppContainer() }) {
    AppTheme {
        Surface(Modifier.fillMaxSize()) {
            val study = viewModel { StudyViewModel(container.studyStore, container.lessonContent) }
            val state by study.state.collectAsStateWithLifecycle()
            val setup by study.setup.collectAsStateWithLifecycle()
            val navigator = viewModel { Navigator(if (study.showWelcome) Screen.Welcome else Screen.Today) }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { study.refreshToday() }
            val tabBar: @Composable () -> Unit = { TabBar(navigator.tab) { tab -> navigator.switchTab(tab) } }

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
                    start = { task ->
                        if (task is LessonTask) {
                            val readable = task.id in study.state.value.readable
                            val visualiser = TopicVisualisers[task.topicId]
                            when {
                                task.lesson.kind == LessonKind.VISUAL && visualiser != null -> navigator.push(Screen.Visualiser(visualiser))
                                task.lesson.kind == LessonKind.PROBLEM && readable -> navigator.push(Screen.Problem(task.id))
                                readable -> navigator.push(Screen.Lesson(task.id))
                                else -> navigator.push(Screen.Topic(task.topicId, TopicStep.of(task.lesson.kind)))
                            }
                        }
                    },
                    replan = study::replan,
                    acceptReplan = study::acceptReplan,
                    dismissReplan = study::dismissReplan,
                    newPlan = openSetup,
                )
            }
            val setupActions = remember(study, navigator) {
                SetupActions(
                    selectDuration = study::selectDuration,
                    selectStudyDays = study::selectStudyDays,
                    selectStart = study::selectStart,
                    confirm = { if (study.confirmSetup()) navigator.switchTab(Screen.Today) },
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

            val welcomeActions = remember(study, navigator) {
                WelcomeActions(
                    shown = study::welcomeShown,
                    choosePlan = {
                        navigator.switchTab(Screen.Today)
                        openSetup()
                    },
                    explore = { navigator.switchTab(Screen.Roadmap) },
                )
            }

            NavHost(navigator) { screen ->
                when (screen) {
                    Screen.Welcome -> WelcomeScreen(welcomeActions)
                    Screen.Roadmap -> RoadmapsScreen(
                        roadmaps = RoadmapCatalog.all,
                        done = state.done,
                        onOpen = { id -> navigator.push(Screen.CourseRoadmap(id)) },
                        tabBar = tabBar,
                    )
                    is Screen.CourseRoadmap -> {
                        val curriculum = RoadmapCatalog[screen.roadmapId]?.curriculum
                        if (curriculum != null) {
                            RoadmapScreen(
                                curriculum = curriculum,
                                done = state.done,
                                onWatch = watch,
                                onOpenTopic = openTopic,
                                currentUnitId = curriculum.currentUnitId(state.done, state.plan),
                                onBack = { navigator.pop() },
                            )
                        }
                    }
                    Screen.Progress -> ProgressScreen(
                        summary = ProgressSummary.of(DsaCurriculum.curriculum, state.done, state.ratings, state.plan?.tasks?.map { it.id }?.toSet()),
                        calendar = state.calendar,
                        hasPlan = state.plan != null,
                        tabBar = tabBar,
                    )
                    Screen.Setup -> PlanSetupScreen(setup, state.today, hasProgress = state.done.isNotEmpty(), setupActions)
                    Screen.Today -> TodayScreen(
                        state = state,
                        visualiserFor = { task ->
                            (task as? LessonTask)?.takeIf { it.lesson.kind == LessonKind.VISUAL }?.let { TopicVisualisers[it.topicId] }
                        },
                        hasContent = { task -> task.hasContent(state.readable) },
                        actions = todayActions,
                        tabBar = tabBar,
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
