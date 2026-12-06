package com.rahulabrol.dsa.visualiser.core

/** Reads an array the learner typed, such as `5, 1, 4, 2` or `5 1 4 2`. */
object ArrayInput {

    sealed interface Result {
        data class Valid(val values: List<Int>) : Result
        data class Invalid(val error: InputError) : Result
    }

    private val separators = Regex("[\\s,;]+")
    private val wholeNumber = Regex("[-+]?\\d+")

    /**
     * Numbers separated by commas, semicolons or spaces. Checks [ArrayLimits] and then [validate]
     * (the algorithm's own rules), so a [Result.Valid] can always be traced.
     */
    fun parse(
        text: String,
        values: IntRange = ArrayLimits.VALUES,
        validate: (List<Int>) -> InputError? = { ArrayLimits.validate(it, values) },
    ): Result {
        val tokens = text.split(separators).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return Result.Invalid(InputError.Empty)
        if (tokens.size > ArrayLimits.MAX_SIZE) return Result.Invalid(InputError.TooLarge(ArrayLimits.MAX_SIZE))
        val numbers = tokens.map { token ->
            token.toIntOrNull() ?: return Result.Invalid(
                // Too many digits for an Int is still a number, just out of range.
                if (token.matches(wholeNumber)) InputError.ValueOutOfRange(values.first, values.last)
                else InputError.NotANumber(token),
            )
        }
        val error = ArrayLimits.validate(numbers, values) ?: validate(numbers)
        return if (error == null) Result.Valid(numbers) else Result.Invalid(error)
    }

    /** The text form of [values] that [parse] reads back. */
    fun format(values: List<Int>): String = values.joinToString(", ")
}
