package sure

public sealed interface ValidationResult {
    public data object Valid : ValidationResult

    public data class Invalid(val errors: List<ValidationError>) : ValidationResult {
        public constructor(head: ValidationError, vararg t: ValidationError) : this(listOf(head, *t))
    }
}
