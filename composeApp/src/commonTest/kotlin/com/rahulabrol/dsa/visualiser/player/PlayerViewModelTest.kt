package com.rahulabrol.dsa.visualiser.player

import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.algorithms.sorting.CountingSort
import com.rahulabrol.dsa.visualiser.core.ArrayInput
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlayerViewModelTest {

    private fun vm() = PlayerViewModel(BubbleSort, Random(1))

    @Test
    fun startsAtTheBeginning() {
        val s = vm().state.value
        assertEquals(0, s.position)
        assertEquals(BubbleSort.sampleInput(), s.array.values)
        assertNull(s.currentStep)
    }

    @Test
    fun stepForwardAndBackAreInverse() {
        val vm = vm()
        vm.stepForward()
        vm.stepForward()
        assertEquals(2, vm.state.value.position)
        assertEquals(vm.state.value.trace.stateAt(2), vm.state.value.array)
        vm.stepBack()
        assertEquals(1, vm.state.value.position)
        assertEquals(vm.state.value.trace.stateAt(1), vm.state.value.array)
        assertEquals(Timing.stepAnimationMs(Speed.NORMAL), vm.state.value.animationMs)
    }

    @Test
    fun cannotStepPastEitherEnd() {
        val vm = vm()
        vm.stepBack()
        assertEquals(0, vm.state.value.position)
        vm.jumpToEnd()
        vm.stepForward()
        assertEquals(vm.state.value.trace.size, vm.state.value.position)
        assertEquals(BubbleSort.sampleInput().sorted(), vm.state.value.array.values)
    }

    @Test
    fun jumpsUseTheShortGlide() {
        val vm = vm()
        vm.seek(10)
        assertEquals(Timing.JUMP_ANIMATION_MS, vm.state.value.animationMs)
        vm.seek(11)
        assertEquals(Timing.stepAnimationMs(Speed.NORMAL), vm.state.value.animationMs)
        vm.seek(-5)
        assertEquals(0, vm.state.value.position)
    }

    @Test
    fun speedChangesStepAnimation() {
        val vm = vm()
        vm.setSpeed(Speed.QUADRUPLE)
        vm.stepForward()
        assertEquals(Timing.stepAnimationMs(Speed.QUADRUPLE), vm.state.value.animationMs)
    }

    @Test
    fun randomiseKeepsSpeedAndRestarts() {
        val vm = vm()
        vm.setSpeed(Speed.HALF)
        vm.seek(5)
        vm.randomise()
        val s = vm.state.value
        assertEquals(0, s.position)
        assertEquals(Speed.HALF, s.speed)
        assertTrue(BubbleSort.validate(s.trace.initial.values) == null)
    }

    @Test
    fun startsFromAGivenInputOrFallsBackToTheSample() {
        assertEquals(listOf(3, 1, 2), PlayerViewModel(BubbleSort, input = listOf(3, 1, 2)).state.value.array.values)
        val invalid = List(100) { it }
        assertEquals(BubbleSort.sampleInput(), PlayerViewModel(BubbleSort, input = invalid).state.value.array.values)
    }

    @Test
    fun typedInputReplacesTheTraceAndKeepsTheSpeed() {
        val vm = vm()
        vm.setSpeed(Speed.DOUBLE)
        vm.stepForward()
        val parsed = vm.parseInput("9, 3 7")
        assertEquals(ArrayInput.Result.Valid(listOf(9, 3, 7)), parsed)
        vm.setInput((parsed as ArrayInput.Result.Valid).values)
        val s = vm.state.value
        assertEquals(listOf(9, 3, 7), s.array.values)
        assertEquals(0, s.position)
        assertEquals(Speed.DOUBLE, s.speed)
    }

    @Test
    fun invalidTypedInputChangesNothing() {
        val vm = vm()
        val before = vm.state.value
        vm.setInput(listOf(1, 5000))
        assertEquals(before, vm.state.value)
        assertTrue(vm.parseInput("1, x") is ArrayInput.Result.Invalid)
    }

    @Test
    fun randomInputStaysInTheAlgorithmsRange() {
        val vm = PlayerViewModel(CountingSort, Random(3))
        repeat(20) {
            vm.randomise()
            assertTrue(vm.state.value.trace.initial.values.all { it in 0..9 })
        }
        assertTrue(vm.state.value.hasCounts)
        assertTrue(vm.parseInput("3, 12") is ArrayInput.Result.Invalid)
    }
}
