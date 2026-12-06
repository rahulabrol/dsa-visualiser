package com.rahulabrol.dsa.visualiser.data

import com.rahulabrol.dsa.visualiser.study.PlanCodec
import com.rahulabrol.dsa.visualiser.study.Rating
import com.russhwolf.settings.Settings

/** On-device storage for the learner's plan and progress. Nothing leaves the device. */
interface StudyStore {
    /** The current plan encoded by [PlanCodec], or `null` when there is none. */
    var planText: String?

    /** Start date of the plan as days since 1970-01-01. */
    var startEpochDay: Long?

    /** Ids of finished lessons and unit tests. Kept when a plan is replaced. */
    var done: Set<String>

    /** Self-ratings of problems, by problem id. Kept when a plan is replaced. */
    var ratings: Map<String, Rating>

    /** The day (days since 1970-01-01) each finished task was finished, by task id. Feeds the calendar. */
    var doneOn: Map<String, Long>

    /** Preferred solution language (an id from [com.rahulabrol.dsa.visualiser.content.ProblemDoc.LANGUAGES]). */
    var solutionLanguage: String?

    /** Whether the first-launch welcome has been shown. */
    var welcomeSeen: Boolean
}

/** Backed by SharedPreferences (Android), NSUserDefaults (iOS) or localStorage (web). */
class SettingsStudyStore(
    private val settings: Settings? = try {
        Settings()
    } catch (_: Throwable) {
        null
    }
) : StudyStore {
    private val delegate: StudyStore = if (settings != null) {
        object : StudyStore {
            override var planText: String?
                get() = settings.getStringOrNull(PLAN)
                set(value) = if (value == null) settings.remove(PLAN) else settings.putString(PLAN, value)

            override var startEpochDay: Long?
                get() = settings.getLongOrNull(START)
                set(value) = if (value == null) settings.remove(START) else settings.putLong(START, value)

            override var done: Set<String>
                get() = settings.getStringOrNull(DONE)?.split("\n")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
                set(value) = settings.putString(DONE, value.sorted().joinToString("\n"))

            override var ratings: Map<String, Rating>
                get() = settings.getStringOrNull(RATINGS)?.lines()?.mapNotNull { line ->
                    val rating = Rating.entries.firstOrNull { it.name == line.substringAfter("=") }
                    rating?.let { line.substringBefore("=") to it }
                }?.toMap() ?: emptyMap()
                set(value) = settings.putString(RATINGS, value.entries.sortedBy { it.key }.joinToString("\n") { "${it.key}=${it.value}" })

            override var doneOn: Map<String, Long>
                get() = settings.getStringOrNull(DONE_ON)?.lines()?.mapNotNull { line ->
                    line.substringAfterLast("=").toLongOrNull()?.let { line.substringBeforeLast("=") to it }
                }?.toMap() ?: emptyMap()
                set(value) = settings.putString(DONE_ON, value.entries.sortedBy { it.key }.joinToString("\n") { "${it.key}=${it.value}" })

            override var solutionLanguage: String?
                get() = settings.getStringOrNull(LANGUAGE)
                set(value) = if (value == null) settings.remove(LANGUAGE) else settings.putString(LANGUAGE, value)

            override var welcomeSeen: Boolean
                get() = settings.getBoolean(WELCOME_SEEN, false)
                set(value) = settings.putBoolean(WELCOME_SEEN, value)
        }
    } else {
        MemoryStudyStore()
    }

    override var planText: String?
        get() = delegate.planText
        set(value) { delegate.planText = value }

    override var startEpochDay: Long?
        get() = delegate.startEpochDay
        set(value) { delegate.startEpochDay = value }

    override var done: Set<String>
        get() = delegate.done
        set(value) { delegate.done = value }

    override var ratings: Map<String, Rating>
        get() = delegate.ratings
        set(value) { delegate.ratings = value }

    override var doneOn: Map<String, Long>
        get() = delegate.doneOn
        set(value) { delegate.doneOn = value }

    override var solutionLanguage: String?
        get() = delegate.solutionLanguage
        set(value) { delegate.solutionLanguage = value }

    override var welcomeSeen: Boolean
        get() = delegate.welcomeSeen
        set(value) { delegate.welcomeSeen = value }

    private companion object {
        const val PLAN = "study.plan"
        const val START = "study.start"
        const val DONE = "study.done"
        const val RATINGS = "study.ratings"
        const val DONE_ON = "study.doneOn"
        const val LANGUAGE = "study.solutionLanguage"
        const val WELCOME_SEEN = "app.welcomeSeen"
    }
}

/** For tests and previews. */
class MemoryStudyStore(
    override var planText: String? = null,
    override var startEpochDay: Long? = null,
    override var done: Set<String> = emptySet(),
    override var ratings: Map<String, Rating> = emptyMap(),
    override var doneOn: Map<String, Long> = emptyMap(),
    override var solutionLanguage: String? = null,
    override var welcomeSeen: Boolean = false,
) : StudyStore
