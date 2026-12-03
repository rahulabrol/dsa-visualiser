package com.rahulabrol.dsa.visualiser.data

import com.rahulabrol.dsa.visualiser.study.PlanCodec
import com.russhwolf.settings.Settings

/** On-device storage for the learner's plan and progress. Nothing leaves the device. */
interface StudyStore {
    /** The current plan encoded by [PlanCodec], or `null` when there is none. */
    var planText: String?

    /** Start date of the plan as days since 1970-01-01. */
    var startEpochDay: Long?

    /** Ids of finished lessons and unit tests. Kept when a plan is replaced. */
    var done: Set<String>
}

/** Backed by SharedPreferences (Android), NSUserDefaults (iOS) or localStorage (web). */
class SettingsStudyStore(private val settings: Settings = Settings()) : StudyStore {
    override var planText: String?
        get() = settings.getStringOrNull(PLAN)
        set(value) = if (value == null) settings.remove(PLAN) else settings.putString(PLAN, value)

    override var startEpochDay: Long?
        get() = settings.getLongOrNull(START)
        set(value) = if (value == null) settings.remove(START) else settings.putLong(START, value)

    override var done: Set<String>
        get() = settings.getStringOrNull(DONE)?.split("\n")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
        set(value) = settings.putString(DONE, value.sorted().joinToString("\n"))

    private companion object {
        const val PLAN = "study.plan"
        const val START = "study.start"
        const val DONE = "study.done"
    }
}

/** For tests and previews. */
class MemoryStudyStore(
    override var planText: String? = null,
    override var startEpochDay: Long? = null,
    override var done: Set<String> = emptySet(),
) : StudyStore
