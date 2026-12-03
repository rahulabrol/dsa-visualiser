package com.rahulabrol.dsa.visualiser.data

import com.rahulabrol.dsa.visualiser.content.LessonDoc
import com.rahulabrol.dsa.visualiser.content.LessonParser
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import visualiser.composeapp.generated.resources.Res

/** Where lessons come from. The app bundles them; tests use [InMemoryLessonContent]. */
interface LessonContent {
    /** Ids of lessons that have content (in English, the base language). */
    suspend fun available(): Set<String>

    /** The lesson in [language], falling back to English; `null` if it has no content yet. */
    suspend fun lesson(id: String, language: String): LessonDoc?
}

/**
 * Reads `composeResources/files/content/<language>/<lesson id>.md`, bundled in the app, so
 * lessons work offline. Parsing runs off the main thread.
 */
class BundledLessonContent(private val background: CoroutineDispatcher = Dispatchers.Default) : LessonContent {

    override suspend fun available(): Set<String> = withContext(background) {
        read("files/content/index.txt")?.lines()?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
    }

    override suspend fun lesson(id: String, language: String): LessonDoc? = withContext(background) {
        val text = read("files/content/$language/$id.md") ?: read("files/content/$BASE/$id.md")
        text?.let { LessonParser.parse(it).doc }
    }

    private suspend fun read(path: String): String? = runCatching { Res.readBytes(path).decodeToString() }.getOrNull()

    private companion object {
        const val BASE = "en"
    }
}

/** For tests and previews: lessons by id, already written as text. */
class InMemoryLessonContent(private val lessons: Map<String, String>) : LessonContent {
    override suspend fun available(): Set<String> = lessons.keys

    override suspend fun lesson(id: String, language: String): LessonDoc? = lessons[id]?.let { LessonParser.parse(it).doc }
}
