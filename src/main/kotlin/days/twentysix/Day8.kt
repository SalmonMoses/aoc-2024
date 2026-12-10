package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import org.koin.core.annotation.Single

@Single
@Day(8, 2026)
class Day8 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec("Seed: abcde\n" +
                "Password start: 60\n" +
                "Password length: 8", "dceacbed")
    override val spec2: TaskSpec
        get() = TaskSpec("Seed: abcde\n" +
                "Password start: 60\n" +
                "Password length: 8", "edebcaac")

    override fun task1(input: List<String>, params: ParamsMap): String {
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toInt() - 1
        val length = input[2].split(": ")[1].toInt()
        val requiredLength = start + length
        var fullPassword = seed
        var nextCopyStart = 0
        var nextCopyLength = 1
        while (fullPassword.length < requiredLength) {
            fullPassword += fullPassword.substring(nextCopyStart, nextCopyStart + nextCopyLength).reversed()
            nextCopyStart++
            nextCopyLength++
        }
        return fullPassword.substring(start, start + length)
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toInt() + 100000000000000 - 1
        val length = input[2].split(": ")[1].toInt()
        val requiredLength = start + length
        var fullPassword = seed
        var nextCopyStart = 0
        var nextCopyLength = 1
        while (fullPassword.length < requiredLength) {
            fullPassword += fullPassword.substring(nextCopyStart, nextCopyStart + nextCopyLength).reversed()
            nextCopyStart++
            nextCopyLength++
        }
        return fullPassword.substring(0, length)
    }
}