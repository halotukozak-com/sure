@file:Suppress("unused")

package sure

import sure.Message
import kotlin.jvm.JvmName
import kotlin.reflect.KProperty0

context(scope: ValidationScope<T>)
public inline fun <T> check(
    predicate: (T) -> Boolean,
    onError: (T) -> Message,
) {
    if (predicate(scope.value)) scope.raise(onError(scope.value))
}

context(scope: ValidationScope<*>)
public inline fun requireThat(
    condition: Boolean,
    message: () -> Message,
) {
    if (!condition) scope.raise(message())
}

context(scope: ValidationScope<T>)
public fun <T> anyOf(
    vararg rules: ValidationScope<T>.() -> Unit,
    message: () -> Message,
) {
    val v = scope.value
    val anyValid =
        rules.any { rule ->
            val isolated = EphemeralScope(v, scope)
            runScope { isolated.rule() }
            isolated.errors.isEmpty()
        }
    if (!anyValid) scope.raise(message())
}

context(scope: ValidationScope<T>)
public fun <T> not(
    rule: ValidationScope<T>.() -> Unit,
    message: () -> Message,
) {
    val isolated = EphemeralScope(scope.value, scope)
    runScope { isolated.rule() }
    if (isolated.errors.isEmpty()) scope.raise(message())
}

context(_: ValidationScope<String>)
public fun notBlank(): Unit = check({ it.isBlank() }) { Message.NotBlank }

@JvmName("notEmptyString")
context(_: ValidationScope<String>)
public fun notEmpty(): Unit = check({ it.isEmpty() }) { Message.NotEmpty }

context(_: ValidationScope<String>)
public fun hasPrefix(prefix: String): Unit = check({ !it.startsWith(prefix) }) { Message.StartsWith(prefix) }

context(_: ValidationScope<String>)
public fun hasSuffix(suffix: String): Unit = check({ !it.endsWith(suffix) }) { Message.EndsWith(suffix) }

context(_: ValidationScope<String>)
public fun includes(substring: String): Unit = check({ substring !in it }) { Message.Contains(substring) }

context(_: ValidationScope<String>)
public fun lengthIn(range: IntRange): Unit = check({ it.length !in range }) { Message.LengthIn(range) }

context(_: ValidationScope<String>)
public fun maxLength(n: Int): Unit = check({ it.length > n }) { Message.AtMostCharacters(n) }

context(_: ValidationScope<String>)
public fun minLength(n: Int): Unit = check({ it.length < n }) { Message.AtLeastCharacters(n) }

context(_: ValidationScope<String>)
public fun matches(
    regex: Regex,
    message: Message,
): Unit = check({ !regex.matches(it) }) { message }

context(_: ValidationScope<String>)
public fun noLeadingOrTrailingSpace(): Unit =
    check({ it.startsWith(' ') || it.endsWith(' ') }) {
        Message.LeadingOrTrailingSpace
    }

context(_: ValidationScope<String>)
public fun noConsecutiveSpaces(): Unit = check({ "  " in it }) { Message.ConsecutiveSpaces }

context(_: ValidationScope<T>)
public fun <T : Comparable<T>> inRange(range: ClosedRange<T>): Unit = check({ it !in range }) { Message.InRange(range) }

context(_: ValidationScope<T>)
public fun <T : Comparable<T>> min(value: T): Unit = check({ it < value }) { Message.AtLeast(value) }

context(_: ValidationScope<T>)
public fun <T : Comparable<T>> max(value: T): Unit = check({ it > value }) { Message.AtMost(value) }

@JvmName("positiveInt")
context(_: ValidationScope<Int>)
public fun positive(): Unit = check({ it <= 0 }) { Message.Positive }

@JvmName("positiveLong")
context(_: ValidationScope<Long>)
public fun positive(): Unit = check({ it <= 0L }) { Message.Positive }

@JvmName("positiveDouble")
context(_: ValidationScope<Double>)
public fun positive(): Unit = check({ it <= 0.0 }) { Message.Positive }

@JvmName("negativeInt")
context(_: ValidationScope<Int>)
public fun negative(): Unit = check({ it >= 0 }) { Message.Negative }

@JvmName("negativeLong")
context(_: ValidationScope<Long>)
public fun negative(): Unit = check({ it >= 0L }) { Message.Negative }

@JvmName("negativeDouble")
context(_: ValidationScope<Double>)
public fun negative(): Unit = check({ it >= 0.0 }) { Message.Negative }

@JvmName("nonNegativeInt")
context(_: ValidationScope<Int>)
public fun nonNegative(): Unit = check({ it < 0 }) { Message.NonNegative }

@JvmName("nonNegativeLong")
context(_: ValidationScope<Long>)
public fun nonNegative(): Unit = check({ it < 0L }) { Message.NonNegative }

@JvmName("nonNegativeDouble")
context(_: ValidationScope<Double>)
public fun nonNegative(): Unit = check({ it < 0.0 }) { Message.NonNegative }

@JvmName("nonPositiveInt")
context(_: ValidationScope<Int>)
public fun nonPositive(): Unit = check({ it > 0 }) { Message.NonPositive }

@JvmName("nonPositiveLong")
context(_: ValidationScope<Long>)
public fun nonPositive(): Unit = check({ it > 0L }) { Message.NonPositive }

@JvmName("nonPositiveDouble")
context(_: ValidationScope<Double>)
public fun nonPositive(): Unit = check({ it > 0.0 }) { Message.NonPositive }

context(_: ValidationScope<T>)
public fun <T : Any> oneOf(values: Collection<T>): Unit = check({ it !in values }) { Message.OneOf(values) }

context(_: ValidationScope<T>)
public fun <T : Any> noneOf(values: Collection<T>): Unit = check({ it in values }) { Message.NoneOf(values) }

context(_: ValidationScope<List<T>>)
public fun <T : Any> notEmpty(): Unit = check<List<T>>({ it.isEmpty() }) { Message.NotEmpty }

context(_: ValidationScope<List<T>>)
public fun <T : Any> maxSize(n: Int): Unit = check<List<T>>({ it.size > n }) { Message.AtMostItems(n) }

context(_: ValidationScope<List<T>>)
public fun <T : Any> minSize(n: Int): Unit = check<List<T>>({ it.size < n }) { Message.AtLeastItems(n) }

context(_: ValidationScope<List<T>>)
public fun <T : Any> sizeIn(range: IntRange): Unit = check<List<T>>({ it.size !in range }) { Message.InRange(range) }

context(_: ValidationScope<List<T>>)
public fun <T : Any> unique(): Unit = check<List<T>>({ it.size != it.toSet().size }) { Message.Unique }

context(_: ValidationScope<List<T>>)
public fun <T : Any> includesAll(values: Collection<T>): Unit = check<List<T>>({ !it.containsAll(values) }) { Message.ContainsAll(values) }

@JvmName("notEmptyMap")
context(_: ValidationScope<Map<K, V>>)
public fun <K, V> notEmpty(): Unit = check<Map<K, V>>({ it.isEmpty() }) { Message.NotEmpty }

context(scope: ValidationScope<Map<K, V>>)
public inline fun <K, V : Any> eachEntry(
    shortCircuit: Boolean = scope.shortCircuit,
    rule: ValidationScope<V>.(K, V) -> Unit,
) {
    for ((k, v) in scope.value) {
        val entryScope = EntryScope(v, k, scope, shortCircuit)
        runScope { entryScope.rule(k, v) }
    }
}

context(scope: ValidationScope<Map<K, V>>)
public inline fun <K : Any, V> eachKey(
    shortCircuit: Boolean = scope.shortCircuit,
    rule: ValidationScope<K>.(K) -> Unit,
) {
    for (k in scope.value.keys) {
        val entryScope = EntryScope(k, k, scope, shortCircuit)
        runScope { entryScope.rule(k) }
    }
}

context(scope: ValidationScope<Map<K, V>>)
public inline fun <K, V : Any> eachValue(
    shortCircuit: Boolean = scope.shortCircuit,
    rule: ValidationScope<V>.(V) -> Unit,
) {
    for ((k, v) in scope.value) {
        val entryScope = EntryScope(v, k, scope, shortCircuit)
        runScope { entryScope.rule(v) }
    }
}

context(_: ValidationScope<Boolean>)
public fun isTrue(): Unit = check({ !it }) { Message.IsTrue }

context(_: ValidationScope<Boolean>)
public fun isFalse(): Unit = check({ it }) { Message.IsFalse }

context(scope: ValidationScope<*>)
public inline fun <F : Any> field(
    property: KProperty0<F>,
    shortCircuit: Boolean = scope.shortCircuit,
    block: ValidationScope<F>.(F) -> Unit = {},
) {
    val value = property.get()
    val fieldScope = FieldScope(value, property.name, scope, shortCircuit)
    runScope { fieldScope.block(value) }
}

context(scope: ValidationScope<*>)
public inline fun <F : Any> optional(
    property: KProperty0<F?>,
    shortCircuit: Boolean = scope.shortCircuit,
    block: ValidationScope<F>.(F) -> Unit,
) {
    val value = property.get()
    if (value != null) {
        val fieldScope = FieldScope(value, property.name, scope, shortCircuit)
        runScope { fieldScope.block(value) }
    }
}

context(scope: ValidationScope<List<T>>)
public inline fun <T : Any> eachItem(
    shortCircuit: Boolean = scope.shortCircuit,
    rule: ValidationScope<T>.(T) -> Unit,
) {
    scope.value.forEachIndexed { index, item ->
        val itemScope = ItemScope(item, index, scope, shortCircuit)
        runScope { itemScope.rule(item) }
    }
}

context(scope: ValidationScope<*>)
public fun <T : Any> validated(
    property: KProperty0<T>,
    with: Validator<T>,
    shortCircuit: Boolean = scope.shortCircuit,
) {
    val fieldScope = FieldScope(property.get(), property.name, scope, shortCircuit)
    runScope { with.applyRules(fieldScope) }
}

context(scope: ValidationScope<*>)
public fun <T : Any> validatedOptional(
    property: KProperty0<T?>,
    with: Validator<T>,
    shortCircuit: Boolean = scope.shortCircuit,
) {
    val value = property.get()
    if (value != null) {
        val fieldScope = FieldScope(value, property.name, scope, shortCircuit)
        runScope { with.applyRules(fieldScope) }
    }
}
