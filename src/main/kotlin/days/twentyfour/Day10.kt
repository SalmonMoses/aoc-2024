package me.salmonmoses.days.twentyfour

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.utils.DequeIterator
import me.salmonmoses.geometry.grids.Grid
import me.salmonmoses.geometry.Vector2
import org.koin.core.annotation.Single

@Single
@Day(10, 2024)
class Day10 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "89010123\n" +
                        "78121874\n" +
                        "87430965\n" +
                        "96549874\n" +
                        "45678903\n" +
                        "32019012\n" +
                        "01329801\n" +
                        "10456732", "36"
        )
    override val spec2: TaskSpec
        get() = TaskSpec(
                "89010123\n" +
                        "78121874\n" +
                        "87430965\n" +
                        "96549874\n" +
                        "45678903\n" +
                        "32019012\n" +
                        "01329801\n" +
                        "10456732", "81"
        )

    private fun traceTrailToNine(start: Vector2, grid: Grid<Int>): Int {
        if (!grid.isValid(start) || grid[start] != 0) {
            return 0
        }

        var visitedNines = 0
        val frontier = ArrayDeque<Vector2>()
        val visited = mutableSetOf<Vector2>()
        frontier.addLast(start)
        for (current in DequeIterator(frontier)) {
            if (current in visited) {
                continue
            }
            visited.add(current)

            if (grid[current] == 9) {
                visitedNines++
            } else {
                val neighbors = grid.getNeighbors(current)
                neighbors.filter { it !in visited && grid[it] - grid[current] == 1 }.forEach { frontier.addLast(it) }
            }
        }
        return visitedNines
    }

    private fun traceTrailNumber(start: Vector2, grid: Grid<Int>): Int {
        if (!grid.isValid(start) || grid[start] != 0) {
            return 0
        }

        var trails = 1
        val frontier = ArrayDeque<Vector2>()
        frontier.addLast(start)
        for (current in DequeIterator(frontier)) {
            if (grid[current] != 9) {
                val neighbors = grid.getNeighbors(current)
                val nextSlopes = neighbors.filter { grid[it] - grid[current] == 1 }
                trails += nextSlopes.size - 1
                nextSlopes.forEach { frontier.addLast(it) }
            }
        }
        return trails
    }

    override fun task1(input: List<String>, params: ParamsMap): String {
        val gridList = input.map { row -> row.split("").filterNot { it.isBlank() }.map(String::toInt) }
        val grid = Grid(gridList)
        return grid.filter { grid[it] == 0 }.sumOf { traceTrailToNine(it, grid) }.toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val gridList = input.map { row -> row.split("").filterNot { it.isBlank() }.map(String::toInt) }
        val grid = Grid(gridList)
        return grid.filter { grid[it] == 0 }.sumOf { traceTrailNumber(it, grid) }.toString()
    }
}