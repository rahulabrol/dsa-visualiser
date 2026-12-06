package com.rahulabrol.dsa.visualiser.study

import com.rahulabrol.dsa.visualiser.data.InMemoryLessonContent
import com.rahulabrol.dsa.visualiser.data.MemoryStudyStore
import com.rahulabrol.dsa.visualiser.data.StudyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModelTest {
    private val friday = LocalDate(2026, 12, 4)
    private var today = friday

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(store: StudyStore) = StudyViewModel(store, clock = { today }, background = Dispatchers.Main)

    private fun savedPlan(duration: Duration = Duration.SIX_MONTHS, start: LocalDate = friday): MemoryStudyStore {
        val plan = PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions.of(duration, startWeekday = start.weekday()))
        return MemoryStudyStore(PlanCodec.encode(plan), start.toEpochDays().toLong())
    }

    @Test
    fun startDateChoices() {
        assertEquals(friday, StartChoice.TODAY.dateFrom(friday))
        assertEquals(LocalDate(2026, 12, 5), StartChoice.TOMORROW.dateFrom(friday))
        assertEquals(LocalDate(2026, 12, 7), StartChoice.NEXT_MONDAY.dateFrom(friday))
        val monday = LocalDate(2026, 12, 7)
        assertEquals(LocalDate(2026, 12, 14), StartChoice.NEXT_MONDAY.dateFrom(monday), "next Monday is never today")
        assertEquals(Weekday.FRIDAY, friday.weekday())
    }

    @Test
    fun setupSavesAPlanThatSurvivesRestart() {
        val store = MemoryStudyStore()
        val vm = viewModel(store)
        assertNull(vm.state.value.plan)
        vm.openSetup()
        vm.selectDuration(Duration.THREE_MONTHS)
        vm.selectStart(StartChoice.TOMORROW)
        assertEquals(Duration.entries.toSet(), vm.setup.value.previews.keys, "every duration has a preview")
        assertTrue(vm.confirmSetup())
        assertEquals(friday.plus(1, DateTimeUnit.DAY), vm.state.value.start)
        assertEquals(-1, vm.state.value.offset, "starts tomorrow")

        val reopened = viewModel(store).state.value
        assertEquals(vm.state.value.plan, reopened.plan)
        assertEquals(91, reopened.plan?.options?.totalDays)
    }

    @Test
    fun oneMonthForcesEveryDay() {
        val vm = viewModel(MemoryStudyStore())
        vm.openSetup()
        vm.selectStudyDays(StudyDays.WEEKDAYS)
        vm.selectDuration(Duration.ONE_MONTH)
        assertEquals(StudyDays.EVERY_DAY, vm.setup.value.studyDays)
        vm.selectStudyDays(StudyDays.WEEKDAYS)
        assertEquals(StudyDays.EVERY_DAY, vm.setup.value.studyDays, "weekdays is refused for 1 month")
        assertTrue(vm.setup.value.previews.getValue(Duration.ONE_MONTH).fits)
    }

    @Test
    fun progressIsSavedAndKeptAcrossNewPlans() {
        val store = savedPlan()
        val vm = viewModel(store)
        val first = vm.state.value.todayPlan!!.tasks.first().id
        vm.toggleDone(first)
        assertEquals(setOf(first), store.done)
        assertEquals(1, vm.state.value.doneTasks)

        vm.openSetup()
        assertTrue(vm.confirmSetup())
        assertEquals(setOf(first), vm.state.value.done, "a new plan keeps finished work")
        assertFalse(vm.state.value.plan!!.tasks.any { it.id == first }, "and doesn't schedule it again")

        vm.toggleDone(first)
        assertEquals(emptySet(), store.done, "toggling again undoes it")
    }

    @Test
    fun missedDaysAreReportedAndReplanned() {
        // Core topics only over six months at up to 2 h a day: lots of slack.
        val roomy = PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions(182, 120, Tier.CORE, startWeekday = friday.weekday()))
        val store = MemoryStudyStore(PlanCodec.encode(roomy), friday.toEpochDays().toLong())
        today = friday.plus(10, DateTimeUnit.DAY)
        val vm = viewModel(store)
        assertEquals(10, vm.state.value.offset)
        assertTrue(vm.state.value.behind > 0)

        vm.replan()
        // The slack absorbs ten missed days without asking.
        assertNull(vm.state.value.replanOffer)
        assertEquals(0, vm.state.value.behind)
        assertNotNull(vm.state.value.todayPlan)
    }

    @Test
    fun replanThatCannotFitOffersAChoice() {
        val store = savedPlan(Duration.ONE_MONTH)
        today = friday.plus(20, DateTimeUnit.DAY)
        val vm = viewModel(store)
        vm.replan()
        val offer = assertNotNull(vm.state.value.replanOffer)
        assertFalse(offer.extend.fits)
        vm.acceptReplan(trim = true)
        assertNull(vm.state.value.replanOffer)
        assertEquals(offer.trim, vm.state.value.plan)
        assertEquals(offer.trim, PlanCodec.decode(store.planText!!, DsaCurriculum.curriculum))
    }

    @Test
    fun damagedStorageStartsFresh() {
        val vm = viewModel(MemoryStudyStore(planText = "nonsense", startEpochDay = 0))
        assertNull(vm.state.value.plan)
    }

    @Test
    fun knowsWhichLessonsCanBeRead() {
        val content = InMemoryLessonContent(mapOf("bubble.theory" to "# Bubble sort\nHi"))
        val vm = StudyViewModel(MemoryStudyStore(), content, clock = { today }, background = Dispatchers.Main)
        assertEquals(setOf("bubble.theory"), vm.state.value.readable)
    }

    @Test
    fun markDoneNeverUndoes() {
        val store = MemoryStudyStore()
        val vm = viewModel(store)
        vm.markDone("bubble.theory")
        vm.markDone("bubble.theory")
        assertEquals(setOf("bubble.theory"), store.done)
    }

    @Test
    fun ratingAProblemMarksItDoneAndIsSaved() {
        val store = MemoryStudyStore()
        val vm = viewModel(store)
        vm.rate("two_pointers.p1", Rating.SOLVED_WITH_HINTS)
        assertEquals(mapOf("two_pointers.p1" to Rating.SOLVED_WITH_HINTS), store.ratings)
        assertTrue("two_pointers.p1" in store.done)
        vm.rate("two_pointers.p1", Rating.SOLVED)
        assertEquals(Rating.SOLVED, viewModel(store).state.value.ratings["two_pointers.p1"], "can change, survives restart")
    }

    @Test
    fun solutionLanguageIsRememberedAndValidated() {
        val store = MemoryStudyStore()
        val vm = viewModel(store)
        assertEquals("cpp", vm.state.value.solutionLanguage)
        vm.setSolutionLanguage("python")
        vm.setSolutionLanguage("cobol")
        assertEquals("python", viewModel(store).state.value.solutionLanguage)
        assertEquals("cpp", viewModel(MemoryStudyStore(solutionLanguage = "cobol")).state.value.solutionLanguage)
    }

    @Test
    fun finishingATaskTicksTodayOnTheCalendar() {
        val store = savedPlan()
        val vm = viewModel(store)
        val first = vm.state.value.todayPlan!!.tasks.first().id
        val day = friday.toEpochDays().toLong()
        assertEquals(DayStatus.TODAY, vm.state.value.calendar.status(day))

        vm.toggleDone(first)
        assertEquals(mapOf(first to day), store.doneOn)
        assertEquals(DayStatus.STUDIED, vm.state.value.calendar.status(day))
        assertEquals(day, vm.state.value.calendar.start)

        vm.toggleDone(first)
        assertEquals(emptyMap(), store.doneOn, "undoing a task takes its day off the calendar")
        assertEquals(DayStatus.TODAY, vm.state.value.calendar.status(day))
    }

    @Test
    fun aPlannedDayWithNothingDoneIsMissedTheNextDay() {
        val vm = viewModel(savedPlan())
        today = friday.plus(1, DateTimeUnit.DAY)
        vm.refreshToday()
        val calendar = vm.state.value.calendar
        assertEquals(DayStatus.MISSED, calendar.status(friday.toEpochDays().toLong()))
        assertEquals(1, calendar.daysMissed)
    }

    @Test
    fun welcomeShowsOnceOnAFreshInstall() {
        val store = MemoryStudyStore()
        val first = viewModel(store)
        assertTrue(first.showWelcome)
        first.welcomeShown()
        assertFalse(viewModel(store).showWelcome)
    }

    @Test
    fun welcomeIsSkippedForPeopleWhoAlreadyUseTheApp() {
        assertFalse(viewModel(savedPlan()).showWelcome)
        assertFalse(viewModel(MemoryStudyStore(done = setOf("course.theory"))).showWelcome)
    }

    @Test
    fun nextTaskIsTheFirstReadyUnfinishedTaskToday() {
        val vm = viewModel(savedPlan(start = today))
        val tasks = vm.state.value.todayPlan!!.tasks
        val ready = setOf(tasks[0].id, tasks[2].id)
        assertEquals(tasks[0], vm.state.value.nextTask { it.id in ready })
        vm.toggleDone(tasks[0].id)
        assertEquals(tasks[2], vm.state.value.nextTask { it.id in ready })
        vm.toggleDone(tasks[2].id)
        assertNull(vm.state.value.nextTask { it.id in ready })
    }

    @Test
    fun noNextTaskBeforeThePlanStarts() {
        val vm = viewModel(savedPlan(start = today.plus(3, DateTimeUnit.DAY)))
        assertNull(vm.state.value.nextTask { true })
    }
}
