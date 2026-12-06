package com.rahulabrol.dsa.visualiser.core

import com.rahulabrol.dsa.visualiser.core.ArrayInput.Result.Invalid
import com.rahulabrol.dsa.visualiser.core.ArrayInput.Result.Valid
import kotlin.test.Test
import kotlin.test.assertEquals

class ArrayInputTest {

    @Test
    fun acceptsCommasSpacesAndSemicolons() {
        assertEquals(Valid(listOf(5, 1, 4, 2)), ArrayInput.parse("5, 1, 4, 2"))
        assertEquals(Valid(listOf(5, 1, 4, 2)), ArrayInput.parse("  5 1\n4;2, "))
        assertEquals(Valid(listOf(7)), ArrayInput.parse("7"))
    }

    @Test
    fun emptyText() {
        assertEquals(Invalid(InputError.Empty), ArrayInput.parse(""))
        assertEquals(Invalid(InputError.Empty), ArrayInput.parse(" , ; "))
    }

    @Test
    fun rejectsWordsAndDecimals() {
        assertEquals(Invalid(InputError.NotANumber("abc")), ArrayInput.parse("1, abc, 3"))
        assertEquals(Invalid(InputError.NotANumber("2.5")), ArrayInput.parse("1 2.5"))
    }

    @Test
    fun appliesLimits() {
        val range = Invalid(InputError.ValueOutOfRange(ArrayLimits.MIN_VALUE, ArrayLimits.MAX_VALUE))
        assertEquals(range, ArrayInput.parse("1, -4"))
        assertEquals(range, ArrayInput.parse("1000"))
        assertEquals(range, ArrayInput.parse("99999999999999"))
        val tooMany = List(ArrayLimits.MAX_SIZE + 1) { "1" }.joinToString(" ")
        assertEquals(Invalid(InputError.TooLarge(ArrayLimits.MAX_SIZE)), ArrayInput.parse(tooMany))
    }

    @Test
    fun appliesTheAlgorithmsOwnRules() {
        val error = InputError.TooLarge(3)
        assertEquals(Invalid(error), ArrayInput.parse("1 2 3 4") { if (it.size > 3) error else null })
        val small = Invalid(InputError.ValueOutOfRange(0, 9))
        assertEquals(small, ArrayInput.parse("3 12", values = 0..9))
        assertEquals(small, ArrayInput.parse("3 99999999999", values = 0..9))
    }

    @Test
    fun formatReadsBack() {
        val values = listOf(9, 0, 999, 4)
        assertEquals(Valid(values), ArrayInput.parse(ArrayInput.format(values)))
    }
}
