package sure

public sealed interface ValidationError {
    public val message: Message

    public data class Field(
        val path: String,
        override val message: Message,
    ) : ValidationError {
        override fun toString(): String = "$path: $message"
    }

    public data class Element(
        val path: String,
        val index: Int,
        override val message: Message,
    ) : ValidationError {
        override fun toString(): String = "$path[$index]: $message"
    }

    public data class Root(
        override val message: Message,
    ) : ValidationError {
        override fun toString(): String = message.toString()
    }
}
