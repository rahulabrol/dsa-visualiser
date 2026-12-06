package com.rahulabrol.dsa.visualiser.content

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** Checks on composeApp's text resources that the generated accessors and parsers can't express. */
class StringsFileTest {
    private val resources = File("../composeApp/src/commonMain/composeResources")
    private val values = resources.listFiles { f -> f.isDirectory && f.name.startsWith("values") }.orEmpty()

    /**
     * The web build's default font has no glyphs for the Unicode superscripts block (U+2070..U+209F),
     * so `10⁹` shows as empty boxes there. Write `10^9`. (Latin-1 `²` and `³` are fine.)
     */
    @Test
    fun noGlyphsMissingOnWeb() {
        val bad = resources.walkTopDown()
            .filter { it.isFile && (it.extension == "xml" || it.extension == "md") }
            .flatMap { file ->
                file.readLines().withIndex()
                    .filter { (_, line) -> line.any { it in '\u2070'..'\u209F' } }
                    .map { "${file.relativeTo(resources)}:${it.index + 1}: ${it.value.trim()}" }
            }.toList()
        assertTrue(bad.isEmpty(), "superscript characters don't render on web; write 10^9:\n" + bad.joinToString("\n"))
    }

    /** Compose resources show `\'` literally (unlike Android resources), so apostrophes must be plain. */
    @Test
    fun noEscapedApostrophes() {
        val bad = values.flatMap { dir ->
            File(dir, "strings.xml").takeIf { it.exists() }?.readLines().orEmpty().withIndex()
                .filter { "\\'" in it.value }
                .map { "${dir.name}/strings.xml:${it.index + 1}: ${it.value.trim()}" }
        }
        assertTrue(values.isNotEmpty(), "strings.xml not found")
        assertTrue(bad.isEmpty(), "use a plain ' instead of \\':\n" + bad.joinToString("\n"))
    }
}
