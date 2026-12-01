package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import org.koin.core.annotation.Single

@Single
@Day(1, 2026)
class Day1 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "57\n" +
                        "57\n" +
                        "55\n" +
                        "57\n" +
                        "76\n" +
                        "78\n" +
                        "57\n" +
                        "45\n" +
                        "43\n" +
                        "78\n" +
                        "43\n" +
                        "76\n" +
                        "43\n" +
                        "78\n" +
                        "57\n" +
                        "45\n" +
                        "57\n" +
                        "76\n" +
                        "43\n" +
                        "43\n" +
                        "76", "186276"
        )
    override val spec2: TaskSpec?
        get() = TaskSpec(
                "57\n" +
                        "57\n" +
                        "55\n" +
                        "57\n" +
                        "76\n" +
                        "78\n" +
                        "57\n" +
                        "45\n" +
                        "43\n" +
                        "78\n" +
                        "43\n" +
                        "76\n" +
                        "43\n" +
                        "78\n" +
                        "57\n" +
                        "45\n" +
                        "57\n" +
                        "76\n" +
                        "43\n" +
                        "43\n" +
                        "76", "193050"
        )

    private inline fun <T, R : Comparable<R>> Iterable<T>.sortedBy(ascending: Boolean, crossinline selector: (T) -> R?): List<T> {
        return if (ascending) sortedWith(compareBy(selector)) else sortedWith(compareByDescending(selector))
    }

    fun task(input: List<String>, ascending: Boolean): String = input.map { it.toInt() }
            .groupBy { it }
            .mapValues { it.value.size }
            .toList()
            .sortedBy(ascending = ascending) { it.second }
            .take(3)
            .map { it.first }
            .fold(1) { acc, pair -> acc * pair }
            .toString()

    override fun task1(input: List<String>, params: ParamsMap): String = task(input, ascending = false)

    override fun task2(input: List<String>, params: ParamsMap): String = task(input, ascending = true)
}