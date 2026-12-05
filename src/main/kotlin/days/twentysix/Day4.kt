package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import org.koin.core.annotation.Single

@Single
@Day(4, 2026)
class Day4 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "rgbrgbrgbr\n" +
                        "?rv\n" +
                        "o??v???y\n" +
                        "??bg?v??\n" +
                        "??b?????\n" +
                        "???", "16"
        )
    override val spec2: TaskSpec
        get() = TaskSpec("rro??\n" +
                "?g\n" +
                "?g???\n" +
                "??r?????\n" +
                "??g?\n" +
                "??\n" +
                "yy?v?o\n" +
                "???v\n" +
                "b?g??\n" +
                "?y??v?or\n" +
                "????r?o\n" +
                "??\n" +
                "?????\n" +
                "?r??v?r", "16")

    enum class Color {
        Red, Orange, Yellow, Green, Blue, Violet, Any;

        fun equals(other: Color): Boolean = other == this || this == Any || other == Any
    }

    private fun charToColor(c: Char): Color = when (c) {
        'r' -> Color.Red
        'o' -> Color.Orange
        'y' -> Color.Yellow
        'g' -> Color.Green
        'b' -> Color.Blue
        'v' -> Color.Violet
        '?' -> Color.Any
        else -> throw IllegalArgumentException("Invalid color character: $c")
    }

    private fun findShortestInstruction(barcode: List<Color>): Int {
        outer@for (i in 0..barcode.size) {
            val instruction = barcode.subList(0, i + 1).mapIndexed { index, color ->
                if (color != Color.Any) color else {
                    val nextIndex = index + i + 1
                    for (nextIndex in (nextIndex..<barcode.size).step(i + 1)) {
                        if (barcode[nextIndex] != Color.Any) return@mapIndexed barcode[nextIndex]
                    }
                    return@mapIndexed Color.Any
                }
            }
            for (j in (i + 1)..<barcode.size) {
                if (!barcode[j].equals(instruction[j % instruction.size])) {
                    continue@outer
                }
            }
            return i + 1
        }
        return barcode.size
    }

    override fun task1(input: List<String>, params: ParamsMap): String =
            input.map { it.map<Color> { charToColor(it) } }.sumOf { findShortestInstruction(it) }.toString()

    override fun task2(input: List<String>, params: ParamsMap): String =
            findShortestInstruction(input.flatMap { it.map<Color> { charToColor(it) } }).toString()
}