package sure

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class NumericAndMapChecksTest {
    private fun <T : Any> ValidationResult.isValidFor(valid: T) = assertEquals(ValidationResult.Valid, this, "for $valid")

    @Test
    fun `sign checks work on Long`() {
        Validator<Long>(shortCircuit = false) { negative() }.validate(-1L).isValidFor(-1L)
        Validator<Long>(shortCircuit = false) { nonNegative() }.validate(0L).isValidFor(0L)
        Validator<Long>(shortCircuit = false) { nonPositive() }.validate(0L).isValidFor(0L)
        assertIs<ValidationResult.Invalid>(Validator<Long>(shortCircuit = false) { negative() }.validate(0L))
        assertIs<ValidationResult.Invalid>(Validator<Long>(shortCircuit = false) { nonNegative() }.validate(-1L))
        assertIs<ValidationResult.Invalid>(Validator<Long>(shortCircuit = false) { nonPositive() }.validate(1L))
    }

    @Test
    fun `sign checks work on Double`() {
        Validator<Double>(shortCircuit = false) { negative() }.validate(-1.0).isValidFor(-1.0)
        Validator<Double>(shortCircuit = false) { nonNegative() }.validate(0.0).isValidFor(0.0)
        Validator<Double>(shortCircuit = false) { nonPositive() }.validate(0.0).isValidFor(0.0)
        assertIs<ValidationResult.Invalid>(Validator<Double>(shortCircuit = false) { negative() }.validate(0.0))
        assertIs<ValidationResult.Invalid>(Validator<Double>(shortCircuit = false) { nonNegative() }.validate(-1.0))
        assertIs<ValidationResult.Invalid>(Validator<Double>(shortCircuit = false) { nonPositive() }.validate(1.0))
    }

    @Test
    fun `sizeIn bounds the size of a list`() {
        val v = Validator<List<Int>>(shortCircuit = false) { sizeIn(1..2) }
        assertEquals(ValidationResult.Valid, v.validate(listOf(1)))
        assertIs<ValidationResult.Invalid>(v.validate(emptyList<Int>()))
    }

    @Test
    fun `failFast reports only the first error`() {
        val v =
            Validator<Int>(shortCircuit = false) {
                positive()
                positive()
            }
        val result = v.failFast().validate(-1)
        assertIs<ValidationResult.Invalid>(result)
        assertEquals(1, result.errors.size)
    }

    @Test
    fun `a nullable validator accepts null and still checks values`() {
        val v =
            Validator<Int>(shortCircuit = false) {
                positive()
            }.nullable()
        assertEquals(ValidationResult.Valid, v.validate(null))
        assertIs<ValidationResult.Invalid>(v.validate(-1))
    }
}
