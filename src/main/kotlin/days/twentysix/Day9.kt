package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.geometry.Vector2
import me.salmonmoses.geometry.grids.Grid
import me.salmonmoses.geometry.grids.MutableGrid
import org.koin.core.annotation.Single

@Single
@Day(9, 2026)
class Day9 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "..........\n" +
                        ".|.F..|...\n" +
                        "..|....-..\n" +
                        "...L.F-..J\n" +
                        "L...#...-.\n" +
                        ".....-...|\n" +
                        "..7#L..|..\n" +
                        "|.........\n" +
                        "..||..-.-.\n" +
                        "..........", "1853455", mapOf("print" to true)
        )
    override val spec2: TaskSpec?
        get() = TaskSpec("..........\n" +
                ".|.F..|...\n" +
                "..|....-..\n" +
                "...L.F-..J\n" +
                "L...#...-.\n" +
                ".....-...|\n" +
                "..7#L..|..\n" +
                "|.........\n" +
                "..||..-.-.\n" +
                "..........", "2663193", mapOf("print" to true))

    val up = Vector2(0, -1)
    val down = Vector2(0, 1)
    val left = Vector2(-1, 0)
    val right = Vector2(1, 0)

    enum class Trace(val cost: Long, val char: Char) {
        Obstruction(0, '#'),
        Vertical(2, '|'),
        Horizontal(3, '-'),
        BottomRight(5, 'F'),
        BottomLeft(7, '7'),
        TopRight(11, 'L'),
        TopLeft(13, 'J')
    }

    val rules = mapOf(
            Trace.Vertical to listOf(up, down),
            Trace.Horizontal to listOf(left, right),
            Trace.BottomRight to listOf(down, right),
            Trace.BottomLeft to listOf(down, left),
            Trace.TopRight to listOf(up, right),
            Trace.TopLeft to listOf(up, left)
    )

    val canNotBeVertical = setOf(Trace.Horizontal, Trace.Obstruction)
    val canNotBeHorizontal = setOf(Trace.Vertical, Trace.Obstruction)

    fun charToTrace(c: Char): List<Trace> = when (c) {
        '#' -> listOf(Trace.Obstruction)
        '.' -> listOf(
                Trace.Vertical,
                Trace.Horizontal,
                Trace.BottomLeft,
                Trace.BottomRight,
                Trace.TopLeft,
                Trace.TopRight
        )

        '|' -> listOf(Trace.Vertical)
        '-' -> listOf(Trace.Horizontal)
        'L' -> listOf(Trace.TopRight)
        'J' -> listOf(Trace.TopLeft)
        '7' -> listOf(Trace.BottomLeft)
        'F' -> listOf(Trace.BottomRight)
        else -> throw IllegalArgumentException("unknown trace char $c")
    }

    fun canMove(from: Vector2, delta: Vector2, grid: MutableGrid<List<Trace>>): Boolean {
        val to = from + delta
        if (!grid.isValid(from) || !grid.isValid(to)) return false
        val targetTraces = grid[to]
        if (targetTraces.size > 1) return true
        return when (targetTraces.single()) {
            Trace.Obstruction -> false
            Trace.Vertical -> delta == Vector2(0, 1) || delta == Vector2(0, -1)
            Trace.Horizontal -> delta == Vector2(1, 0) || delta == Vector2(-1, 0)
            Trace.BottomLeft -> delta == Vector2(1, 0) || delta == Vector2(0, -1)
            Trace.BottomRight -> delta == Vector2(-1, 0) || delta == Vector2(0, -1)
            Trace.TopLeft -> delta == Vector2(1, 0) || delta == Vector2(0, 1)
            Trace.TopRight -> delta == Vector2(-1, 0) || delta == Vector2(0, 1)
        }
    }

    fun canMoveStrictly(from: Vector2, delta: Vector2, grid: MutableGrid<List<Trace>>): Boolean {
        val to = from + delta
        if (!grid.isValid(from) || !grid.isValid(to)) return false
        val targetTraces = grid[to]
        if (targetTraces.size > 1) return false
        return when (targetTraces.single()) {
            Trace.Obstruction -> false
            Trace.Vertical -> delta == Vector2(0, 1) || delta == Vector2(0, -1)
            Trace.Horizontal -> delta == Vector2(1, 0) || delta == Vector2(-1, 0)
            Trace.BottomLeft -> delta == Vector2(1, 0) || delta == Vector2(0, -1)
            Trace.BottomRight -> delta == Vector2(-1, 0) || delta == Vector2(0, -1)
            Trace.TopLeft -> delta == Vector2(1, 0) || delta == Vector2(0, 1)
            Trace.TopRight -> delta == Vector2(-1, 0) || delta == Vector2(0, 1)
        }
    }

    override fun task1(input: List<String>, params: ParamsMap): String {
        val grid = MutableGrid(input.map { it.map(::charToTrace) })
        do {
            var foundNew = false
            grid.forEach { pos ->
                val possibilities = grid[pos]
                if (possibilities.size <= 1) {
                    return@forEach
                }

                val oldSize = possibilities.size
                grid[pos] = possibilities.filter { rules[it]!!.all { dir -> canMove(pos, dir, grid) } }
                foundNew = foundNew || oldSize != grid[pos].size

                val closePossibility =
                        possibilities.firstOrNull { rules[it]!!.all { dir -> canMoveStrictly(pos, dir, grid) } }
                if (closePossibility != null) {
                    grid[pos] = listOf(closePossibility)
                    foundNew = true
                }
            }
        } while (foundNew)

        if (params["print"] == true) {
            for (y in 0..<grid.height) {
                for (x in 0..<grid.width) {
                    if (grid[Vector2(x, y)].size == 1) {
                        print(grid[Vector2(x, y)].single().char)
                    } else {
                        print('.')
                    }
                }
                println()
            }
        }

        return grid.sumOf { if (grid[it].size == 1) grid[it].single().cost * (1 + it.y + it.x * 1000) else 0 }
                .toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val grid = MutableGrid(input.map { it.map(::charToTrace) })
        do {
            var foundNew = false
            grid.forEach { pos ->
                val possibilities = grid[pos]
                if (possibilities.size <= 1) {
                    return@forEach
                }

                val oldSize = possibilities.size
                grid[pos] = possibilities.filter { rules[it]!!.all { dir -> canMove(pos, dir, grid) } }
                foundNew = foundNew || oldSize != grid[pos].size

                val closePossibility =
                        possibilities.firstOrNull { rules[it]!!.all { dir -> canMoveStrictly(pos, dir, grid) } }
                if (closePossibility != null) {
                    grid[pos] = listOf(closePossibility)
                    foundNew = true
                }
            }
        } while (foundNew)

        if (params["print"] == true) {
            for (y in 0..<grid.height) {
                for (x in 0..<grid.width) {
                    if (grid[Vector2(x, y)].size == 1) {
                        print(grid[Vector2(x, y)].single().char)
                    } else {
                        print('.')
                    }
                }
                println()
            }
        }

        return grid.sumOf { if (grid[it].size == 1) grid[it].single().cost * (1 + it.y + it.x * 1000) else 0 }
                .toString()
    }
}