package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.utils.DequeIterator
import org.koin.core.annotation.Single
import kotlin.collections.iterator

private sealed interface Operation {
    fun apply(value: Long): Long

    class Append(val value: Long) : Operation {
        override fun apply(value: Long): Long = value * 10 + this.value
    }

    class Multiplication(val value: Long) : Operation {
        override fun apply(value: Long): Long = value * this.value
    }

    class Division(val value: Long) : Operation {
        override fun apply(value: Long): Long = value / this.value
    }

    class Replace(val source: Long, val target: Long) : Operation {
        override fun apply(value: Long): Long = value.toString().replace(source.toString(), target.toString()).toLong()
    }

    object ToOctal : Operation {
        override fun apply(value: Long): Long = value.toString(8).toLong()
    }

    object Backspace : Operation {
        override fun apply(value: Long): Long = value / 10
    }
}

@Single
@Day(5, 2026)
class Day5 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec("[9] [*9] [/2] [1->9] [oct] [bksp]", "4268")
    override val spec2: TaskSpec
        get() = TaskSpec("[9] [*9] [/2] [1->9] [oct] [bksp]", "35332647")

    private data class OperationContext(val currentValue: Long, val nextInstruction: Operation)
    private data class OperationContextWithDepth(val currentValue: Long, val nextInstruction: Operation, val depth: Int)

    private fun findNumbersWithInstructions(instructions: List<Operation>, maxDepth: Int): Set<Long> {
        val foundNumbers = mutableSetOf<Long>()
        val queueInstructions: ArrayDeque<OperationContextWithDepth> = ArrayDeque()
        instructions.forEach { queueInstructions.add(OperationContextWithDepth(0, it, 1)) }
        for ((currentValue, instruction, depth) in DequeIterator(queueInstructions)) {
            val nextValue = instruction.apply(currentValue)
            foundNumbers.add(nextValue)
            if (depth < maxDepth) {
                instructions.forEach { queueInstructions.add(OperationContextWithDepth(nextValue, it, depth + 1)) }
            }
        }
        return foundNumbers
    }

    private fun findNumbersWithInstructions4Digits(instructions: List<Operation>): Set<Long> {
        val foundNumbers = mutableSetOf<Long>()
        val queueInstructions: ArrayDeque<OperationContext> = ArrayDeque()
        val visited = mutableSetOf<OperationContext>()
        instructions.forEach { queueInstructions.add(OperationContext(0, it)) }
        for (ctx in DequeIterator(queueInstructions)) {
            val (currentValue, instruction) = ctx
            val nextValue = instruction.apply(currentValue)
            visited.add(ctx)
            if (nextValue <= 9999) {
                foundNumbers.add(nextValue)
                instructions.forEach {
                    val nextContext = OperationContext(nextValue, it)
                    if (nextContext !in visited) {
                        queueInstructions.add(nextContext)
                    }
                }
            }
        }
        return foundNumbers
    }

    private fun parseInstructions(source: String): List<Operation> = source.split(" ")
            .filter { it.startsWith("[") && it.endsWith("]") }
            .map { it.substring(1, it.length - 1) }
            .map {
                if (it == "oct") {
                    return@map Operation.ToOctal
                } else if (it == "bksp") {
                    return@map Operation.Backspace
                } else if (it.startsWith("*")) {
                    return@map Operation.Multiplication(it.substring(1).toLong())
                } else if (it.startsWith("/")) {
                    return@map Operation.Division(it.substring(1).toLong())
                } else {
                    val replaceTokens = it.split("->").map(String::toLong)
                    if (replaceTokens.size == 2) {
                        return@map Operation.Replace(replaceTokens[0], replaceTokens[1])
                    } else {
                        return@map Operation.Append(replaceTokens[0])
                    }
                }
            }

    override fun task1(input: List<String>, params: ParamsMap): String {
        val operations = parseInstructions(input[0])
        return findNumbersWithInstructions(operations, 3).sum().toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val operations = parseInstructions(input[0])
        return findNumbersWithInstructions4Digits(operations).sum().toString()
    }
}