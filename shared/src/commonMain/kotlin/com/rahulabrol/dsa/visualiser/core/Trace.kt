package com.rahulabrol.dsa.visualiser.core

/**
 * A change an algorithm makes to its state of type [S]. Actions that only highlight (e.g. a
 * comparison) return the state unchanged.
 */
interface Action<S> {
    fun applyTo(state: S): S
}

/**
 * A translatable explanation: [key] is a string resource name, [args] are its format arguments.
 * The UI resolves it; `shared` never holds English text.
 */
data class Explanation(val key: String, val args: List<Any> = emptyList())

/**
 * One step of a trace.
 *
 * @property action the change made in this step.
 * @property explanation one-sentence description of the step.
 * @property line 0-based index into [AlgorithmInfo.pseudocodeKeys] of the line being executed.
 */
data class Step<S>(
    val action: Action<S>,
    val explanation: Explanation,
    val line: Int,
)

/**
 * An immutable, replayable recording of one algorithm run.
 *
 * Steps are stored as diffs ([Action]s). To make random access (stepping back, scrubbing) cheap,
 * a snapshot of the state is kept every [CHECKPOINT_INTERVAL] steps, so [stateAt] replays at
 * most that many actions.
 */
class Trace<S>(
    val initial: S,
    val steps: List<Step<S>>,
) {
    private val checkpoints: List<S>

    /** The state after every step has been applied. */
    val final: S

    init {
        require(steps.size <= MAX_STEPS) { "Trace has ${steps.size} steps, max is $MAX_STEPS" }
        val snapshots = ArrayList<S>(steps.size / CHECKPOINT_INTERVAL + 1)
        var state = initial
        snapshots += state
        steps.forEachIndexed { index, step ->
            state = step.action.applyTo(state)
            if ((index + 1) % CHECKPOINT_INTERVAL == 0) snapshots += state
        }
        checkpoints = snapshots
        final = state
    }

    val size: Int get() = steps.size

    /**
     * The state after applying the first [count] steps: `stateAt(0)` is [initial],
     * `stateAt(size)` is [final].
     */
    fun stateAt(count: Int): S {
        require(count in 0..steps.size) { "count $count out of 0..${steps.size}" }
        val checkpoint = count / CHECKPOINT_INTERVAL
        var state = checkpoints[checkpoint]
        for (i in checkpoint * CHECKPOINT_INTERVAL until count) {
            state = steps[i].action.applyTo(state)
        }
        return state
    }

    companion object {
        /** Upper bound on steps so that a bounded input can never freeze the UI. */
        const val MAX_STEPS = 20_000
        const val CHECKPOINT_INTERVAL = 32
    }
}

/** Collects steps while an algorithm runs. Keeps algorithm code short and readable. */
class TraceBuilder<S>(private val initial: S) {
    private val steps = mutableListOf<Step<S>>()

    fun step(action: Action<S>, line: Int, key: String, vararg args: Any) {
        check(steps.size < Trace.MAX_STEPS) { "Step cap ${Trace.MAX_STEPS} exceeded" }
        steps += Step(action, Explanation(key, args.toList()), line)
    }

    fun build(): Trace<S> = Trace(initial, steps.toList())
}
