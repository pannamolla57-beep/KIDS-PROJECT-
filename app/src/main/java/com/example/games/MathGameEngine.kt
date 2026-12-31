package com.example.games

import com.example.data.AgeGroup
import com.example.data.MathTopic
import kotlin.random.Random

data class MathQuestion(
    val left: Int,
    val right: Int,
    val symbol: String,
    val answer: Int,
    val options: List<Int>,
    val topic: MathTopic,
    val helperHint: String
)

data class CompareQuestion(
    val leftLabel: String,
    val rightLabel: String,
    val leftValue: Int,
    val rightValue: Int,
    val answerSymbol: String // "<", "=", ">"
)

data class PatternQuestion(
    val sequence: List<Int?>, // null represents the missing mystery car
    val missingValue: Int,
    val options: List<Int>,
    val ruleHint: String
)

data class MemoryCardItem(
    val id: Int,
    val pairId: Int,
    val text: String,
    val isEquation: Boolean,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

data class BubbleRoundRule(
    val prompt: String,
    val matcher: (Int) -> Boolean,
    val candidatePool: List<Int>
)

data class GardenQuizQuestion(
    val isFractionMode: Boolean,
    val targetNumerator: Int, // for counting: target count
    val targetDenominator: Int, // for counting: 1
    val options: List<String>,
    val correctOption: String,
    val prompt: String
)

object MathGameEngine {
    private val rng = Random(System.currentTimeMillis())

    fun generateMathQuestRound(
        ageGroup: AgeGroup,
        requestedTopic: MathTopic,
        count: Int = 8
    ): List<MathQuestion> {
        val allowedTopics = when (requestedTopic) {
            MathTopic.MIXED -> when (ageGroup) {
                AgeGroup.AGE_4_6 -> listOf(MathTopic.ADDITION, MathTopic.SUBTRACTION)
                AgeGroup.AGE_7_9 -> listOf(MathTopic.ADDITION, MathTopic.SUBTRACTION, MathTopic.MULTIPLICATION)
                AgeGroup.AGE_10_12 -> listOf(MathTopic.ADDITION, MathTopic.SUBTRACTION, MathTopic.MULTIPLICATION, MathTopic.DIVISION)
            }
            else -> listOf(requestedTopic)
        }
        return List(count) {
            val topic = allowedTopics[rng.nextInt(allowedTopics.size)]
            generateSingleQuestion(ageGroup, topic)
        }
    }

    private fun generateSingleQuestion(ageGroup: AgeGroup, topic: MathTopic): MathQuestion {
        val (a, b, ans, sym, hint) = when (topic) {
            MathTopic.SUBTRACTION -> {
                val max = when (ageGroup) {
                    AgeGroup.AGE_4_6 -> 10
                    AgeGroup.AGE_7_9 -> 24
                    AgeGroup.AGE_10_12 -> 60
                }
                val x = rng.nextInt(2, max + 1)
                val y = rng.nextInt(1, x)
                Quint(x, y, x - y, "−", "Start at $x and count back $y steps.")
            }
            MathTopic.MULTIPLICATION -> {
                val max = when (ageGroup) {
                    AgeGroup.AGE_4_6 -> 4
                    AgeGroup.AGE_7_9 -> 9
                    AgeGroup.AGE_10_12 -> 12
                }
                val x = rng.nextInt(2, max + 1)
                val y = rng.nextInt(2, max + 1)
                Quint(x, y, x * y, "×", "Think of $x equal groups of $y.")
            }
            MathTopic.DIVISION -> {
                val max = when (ageGroup) {
                    AgeGroup.AGE_4_6 -> 3
                    AgeGroup.AGE_7_9 -> 8
                    AgeGroup.AGE_10_12 -> 12
                }
                val divisor = rng.nextInt(2, max + 1)
                val quotient = rng.nextInt(2, max + 1)
                val dividend = divisor * quotient
                Quint(dividend, divisor, quotient, "÷", "How many groups of $divisor fit in $dividend?")
            }
            else -> {
                val max = when (ageGroup) {
                    AgeGroup.AGE_4_6 -> 6
                    AgeGroup.AGE_7_9 -> 18
                    AgeGroup.AGE_10_12 -> 45
                }
                val x = rng.nextInt(1, max + 1)
                val y = rng.nextInt(1, max + 1)
                Quint(x, y, x + y, "+", "Count up $y from $x.")
            }
        }

        val options = buildNumericOptions(ans, min = 0)
        return MathQuestion(
            left = a,
            right = b,
            symbol = sym,
            answer = ans,
            options = options,
            topic = topic,
            helperHint = hint
        )
    }

    fun generateCompareRound(ageGroup: AgeGroup, count: Int = 8): List<CompareQuestion> {
        return List(count) {
            val forceEqual = rng.nextInt(5) == 0
            val (lLabel, lVal, rLabel, rVal) = when (ageGroup) {
                AgeGroup.AGE_4_6 -> {
                    val a = rng.nextInt(1, 15)
                    val b = if (forceEqual) a else rng.nextInt(1, 15)
                    Quad(a.toString(), a, b.toString(), b)
                }
                AgeGroup.AGE_7_9 -> {
                    val a1 = rng.nextInt(2, 12)
                    val a2 = rng.nextInt(1, 10)
                    val sum = a1 + a2
                    val b = if (forceEqual) sum else (sum + rng.nextInt(-5, 6)).coerceAtLeast(1)
                    if (rng.nextBoolean()) {
                        Quad("$a1 + $a2", sum, b.toString(), b)
                    } else {
                        Quad(b.toString(), b, "$a1 + $a2", sum)
                    }
                }
                AgeGroup.AGE_10_12 -> {
                    val m1 = rng.nextInt(2, 9)
                    val m2 = rng.nextInt(2, 9)
                    val prod = m1 * m2
                    val addA = rng.nextInt(4, 25)
                    val addB = if (forceEqual) (prod - addA).coerceAtLeast(0) else rng.nextInt(3, 25)
                    Quad("$m1 × $m2", prod, "$addA + $addB", addA + addB)
                }
            }
            val symbol = when {
                lVal < rVal -> "<"
                lVal > rVal -> ">"
                else -> "="
            }
            CompareQuestion(lLabel, rLabel, lVal, rVal, symbol)
        }
    }

    fun generatePatternRound(ageGroup: AgeGroup, count: Int = 6): List<PatternQuestion> {
        return List(count) {
            val step = when (ageGroup) {
                AgeGroup.AGE_4_6 -> listOf(1, 2, 5)[rng.nextInt(3)]
                AgeGroup.AGE_7_9 -> listOf(2, 3, 4, 5, 10)[rng.nextInt(5)]
                AgeGroup.AGE_10_12 -> listOf(3, 4, 6, 7, 8, 9, -3, -4)[rng.nextInt(8)]
            }
            val start = if (step > 0) {
                rng.nextInt(1, if (ageGroup == AgeGroup.AGE_4_6) 8 else 18)
            } else {
                rng.nextInt(30, 55)
            }
            val fullSeq = List(5) { idx -> start + idx * step }
            val hideIdx = rng.nextInt(1, 5)
            val missing = fullSeq[hideIdx]
            val masked = fullSeq.mapIndexed { idx, v -> if (idx == hideIdx) null else v }
            val hint = if (step > 0) "Each car jumps by +$step" else "Each car drops by ${-step}"
            PatternQuestion(
                sequence = masked,
                missingValue = missing,
                options = buildNumericOptions(missing, min = 0),
                ruleHint = hint
            )
        }
    }

    fun generateMemoryDeck(ageGroup: AgeGroup): List<MemoryCardItem> {
        val pairCount = if (ageGroup == AgeGroup.AGE_4_6) 4 else 6
        val usedAnswers = mutableSetOf<Int>()
        val cards = mutableListOf<MemoryCardItem>()
        var nextId = 0

        repeat(pairCount) { pairIdx ->
            var attempts = 0
            var eqText = ""
            var ans = 0
            while (attempts < 40) {
                attempts++
                when (ageGroup) {
                    AgeGroup.AGE_4_6 -> {
                        val a = rng.nextInt(1, 6)
                        val b = rng.nextInt(1, 6)
                        ans = a + b
                        eqText = "$a + $b"
                    }
                    AgeGroup.AGE_7_9 -> {
                        if (rng.nextBoolean()) {
                            val a = rng.nextInt(2, 12)
                            val b = rng.nextInt(2, 10)
                            ans = a + b
                            eqText = "$a + $b"
                        } else {
                            val a = rng.nextInt(2, 6)
                            val b = rng.nextInt(2, 6)
                            ans = a * b
                            eqText = "$a × $b"
                        }
                    }
                    AgeGroup.AGE_10_12 -> {
                        if (rng.nextBoolean()) {
                            val a = rng.nextInt(3, 12)
                            val b = rng.nextInt(2, 10)
                            ans = a * b
                            eqText = "$a × $b"
                        } else {
                            val d = rng.nextInt(2, 9)
                            val q = rng.nextInt(3, 12)
                            ans = q
                            eqText = "${d * q} ÷ $d"
                        }
                    }
                }
                if (usedAnswers.add(ans)) break
            }
            cards.add(MemoryCardItem(id = nextId++, pairId = pairIdx, text = eqText, isEquation = true))
            cards.add(MemoryCardItem(id = nextId++, pairId = pairIdx, text = ans.toString(), isEquation = false))
        }
        return cards.shuffled(rng)
    }

    fun generateBubbleRule(ageGroup: AgeGroup): BubbleRoundRule {
        return when (ageGroup) {
            AgeGroup.AGE_4_6 -> {
                val rules = listOf(
                    BubbleRoundRule("Pop numbers bigger than 5", { it > 5 }, (1..12).toList()),
                    BubbleRoundRule("Pop even numbers", { it % 2 == 0 }, (1..14).toList()),
                    BubbleRoundRule("Pop numbers smaller than 6", { it < 6 }, (1..12).toList())
                )
                rules[rng.nextInt(rules.size)]
            }
            AgeGroup.AGE_7_9 -> {
                val mult = listOf(2, 3, 4, 5)[rng.nextInt(4)]
                val rules = listOf(
                    BubbleRoundRule("Pop multiples of $mult", { it % mult == 0 }, (2..30).toList()),
                    BubbleRoundRule("Pop odd numbers", { it % 2 != 0 }, (1..25).toList()),
                    BubbleRoundRule("Pop numbers greater than 12", { it > 12 }, (4..24).toList())
                )
                rules[rng.nextInt(rules.size)]
            }
            AgeGroup.AGE_10_12 -> {
                val mult = listOf(3, 4, 6, 7)[rng.nextInt(4)]
                val rules = listOf(
                    BubbleRoundRule("Pop multiples of $mult", { it % mult == 0 }, (6..56).toList()),
                    BubbleRoundRule("Pop prime numbers", { isPrime(it) }, (2..31).toList()),
                    BubbleRoundRule("Pop numbers divisible by 5", { it % 5 == 0 }, (5..50).toList())
                )
                rules[rng.nextInt(rules.size)]
            }
        }
    }

    fun generateGardenQuizRound(ageGroup: AgeGroup, count: Int = 6): List<GardenQuizQuestion> {
        return List(count) {
            if (ageGroup == AgeGroup.AGE_4_6) {
                val flowers = rng.nextInt(3, 12)
                val opts = buildNumericOptions(flowers, min = 1).map { it.toString() }
                GardenQuizQuestion(
                    isFractionMode = false,
                    targetNumerator = flowers,
                    targetDenominator = 1,
                    options = opts,
                    correctOption = flowers.toString(),
                    prompt = "How many blossoms are blooming?"
                )
            } else {
                val denominators = if (ageGroup == AgeGroup.AGE_7_9) listOf(2, 3, 4, 6) else listOf(3, 4, 5, 6, 8)
                val den = denominators[rng.nextInt(denominators.size)]
                val num = rng.nextInt(1, den)
                val correct = "$num/$den"
                val distractors = mutableSetOf(correct)
                var guard = 0
                while (distractors.size < 4 && guard < 40) {
                    guard++
                    val d = denominators[rng.nextInt(denominators.size)]
                    val n = rng.nextInt(1, d)
                    distractors.add("$n/$d")
                }
                GardenQuizQuestion(
                    isFractionMode = true,
                    targetNumerator = num,
                    targetDenominator = den,
                    options = distractors.shuffled(rng),
                    correctOption = correct,
                    prompt = "What fraction of the pie is shaded?"
                )
            }
        }
    }

    private fun buildNumericOptions(correct: Int, min: Int): List<Int> {
        val set = mutableSetOf(correct)
        val deltas = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, -5, 10, -10)
        var attempts = 0
        while (set.size < 4 && attempts < 40) {
            attempts++
            val candidate = correct + deltas[rng.nextInt(deltas.size)]
            if (candidate >= min) set.add(candidate)
        }
        var fallback = maxOf(min, correct + 1)
        while (set.size < 4) {
            set.add(fallback++)
        }
        return set.shuffled(rng)
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        var i = 2
        while (i * i <= n) {
            if (n % i == 0) return false
            i++
        }
        return true
    }

    private data class Quint<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
