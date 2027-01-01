package sure

import kotlin.reflect.KClass

@Suppress("FunctionName")
public data class Message(
    /** Stable identifier for translation lookup, e.g. `"validation.lengthIn"`. */
    val key: String,
    /** Arguments referenced by the translation template, pre-stringified for transport safety. */
    val args: List<String> = emptyList(),
    /** Default English rendering, used as fallback when no translator resolves [key]. */
    val text: String = key,
) {
    /**
     * Renders the message. Calls [translator] with [key] and [args]; falls back to [text] when
     * the translator returns null or no translator is supplied.
     */
    public fun render(translator: Translator? = null): String =
        translator?.translate(key, args) ?: text

    override fun toString(): String = text

    public companion object {
        public val NotBlank: Message = Message("validation.notBlank", text = "must not be blank")

        public val NotNull: Message = Message("validation.notNull", text = "must not be null")

        public val NotEmpty: Message = Message("validation.notEmpty", text = "must not be empty")

        public val LeadingOrTrailingSpace: Message =
            Message("validation.noLeadingOrTrailingSpace", text = "must not have leading or trailing spaces")

        public val ConsecutiveSpaces: Message =
            Message("validation.noConsecutiveSpaces", text = "must not contain consecutive spaces")

        public val Positive: Message = Message("validation.positive", text = "must be positive")

        public val Negative: Message = Message("validation.negative", text = "must be negative")

        public val NonNegative: Message = Message("validation.nonNegative", text = "must not be negative")

        public val NonPositive: Message = Message("validation.nonPositive", text = "must not be positive")

        public val Unique: Message = Message("validation.unique", text = "must contain unique items")

        public val IsTrue: Message = Message("validation.isTrue", text = "must be true")

        public val IsFalse: Message = Message("validation.isFalse", text = "must be false")

        public fun InRange(range: IntRange): Message = inRange(range.toString())

        public fun InRange(range: ClosedRange<*>): Message = inRange(range.toString())

        private fun inRange(rangeRepr: String) = Message("validation.inRange", listOf(rangeRepr), "must be in $rangeRepr")

        public fun LengthIn(range: IntRange): Message = Message("validation.lengthIn", listOf(range.toString()), "must be $range characters")

        public fun AtMostCharacters(n: Int): Message = Message("validation.atMostCharacters", listOf(n.toString()), "must be at most $n characters")

        public fun AtLeastCharacters(n: Int): Message = Message("validation.atLeastCharacters", listOf(n.toString()), "must be at least $n characters")

        public fun AtMostItems(n: Int): Message = Message("validation.atMostItems", listOf(n.toString()), "must contain at most $n items")

        public fun AtLeastItems(n: Int): Message = Message("validation.atLeastItems", listOf(n.toString()), "must contain at least $n items")

        public fun AtMost(value: Any?): Message = Message("validation.atMost", listOf(value.toString()), "must be at most $value")

        public fun AtLeast(value: Any?): Message = Message("validation.atLeast", listOf(value.toString()), "must be at least $value")

        public fun StartsWith(prefix: String): Message = Message("validation.startsWith", listOf(prefix), "must start with $prefix")

        public fun EndsWith(suffix: String): Message = Message("validation.endsWith", listOf(suffix), "must end with $suffix")

        public fun Contains(substring: String): Message = Message("validation.contains", listOf(substring), "must contain $substring")

        public fun ContainsAll(values: Collection<*>): Message =
            Message(
                "validation.containsAll",
                values.map { it.toString() },
                "must contain all of ${values.joinToString()}",
            )

        public fun OneOf(values: Collection<*>): Message =
            Message(
                "validation.oneOf",
                values.map { it.toString() },
                "must be one of ${values.joinToString()}",
            )

        public fun NoneOf(values: Collection<*>): Message =
            Message(
                "validation.noneOf",
                values.map { it.toString() },
                "must not be one of ${values.joinToString()}",
            )

        public fun Matches(pattern: String): Message = Message("validation.matches", listOf(pattern), "must match $pattern")

        public fun TypeMismatched(
            expected: KClass<*>,
            actual: KClass<*>,
        ): Message = Message(
            "validation.typeMismatched",
            listOf(expected.simpleName.orEmpty(), actual.simpleName.orEmpty()),
            "expected type ${expected.simpleName}, but got ${actual.simpleName}",
        )

        /** Escape hatch — a free-text message with no translation key. The text doubles as the key. */
        public fun Unsafe(text: String): Message = Message(key = text, text = text)
    }
}

public fun interface Translator {
    /** Returns the localized rendering for [key] / [args], or `null` when not in catalogue. */
    public fun translate(
        key: String,
        args: List<String>,
    ): String?
}
