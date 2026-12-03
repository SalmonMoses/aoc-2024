package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.geometry.Grid
import me.salmonmoses.geometry.Vector2
import me.salmonmoses.geometry.VirtualGrid
import org.koin.core.annotation.Single

@Single
@Day(3, 2026)
class Day3 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "#.#.#\n" +
                        ".....\n" +
                        "#.#.#\n" +
                        ".....\n" +
                        "#.#.#", "5"
        )
    override val spec2: TaskSpec
        get() = TaskSpec(
                "#.###\n" +
                        ".##.#\n" +
                        "##.##\n" +
                        ".#.#.\n" +
                        ".##.#", "5"
        )

    override fun task1(input: List<String>, params: ParamsMap): String {
        val grid = Grid(input.map { it.map { it == '#' } })
        var squares = 0
        for (y in 0..<grid.height) {
            for (x in 0..<grid.width) {
                if (grid[x, y]) {
                    for (nextX in (x + 1)..<grid.width) {
                        if (grid[nextX, y]) {
                            val size = nextX - x
                            val nextY = y + size
                            if (nextY >= grid.height) {
                                break
                            }
                            if (grid[x, nextY] && grid[x + size, nextY]) {
                                squares++
                            }
                        }
                    }
                }
            }
        }
        return squares.toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val grid = Grid(input.map { it.map { it == '#' } })
        val trees = grid.filter { grid[it] }.toList()
        var squares = 0
        for ((i, topLeft) in trees.withIndex()) {
            val remainingTrees = trees.drop(i + 1).filter { it.y >= topLeft.y && it.x > topLeft.x }
            for (topRight in remainingTrees) {
                val size = topRight - topLeft
                val rotatedSize = size.rotateClockwise()
                val bottomLeft = topLeft + rotatedSize
                val bottomRight = bottomLeft + size
                if (grid.isValid(bottomLeft) && grid.isValid(bottomRight) && grid[bottomLeft] && grid[bottomRight]) {
                    squares++
                }
            }
        }
        return squares.toString()
    }
}