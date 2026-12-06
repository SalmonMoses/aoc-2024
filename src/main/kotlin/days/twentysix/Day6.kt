package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.geometry.Vector2
import me.salmonmoses.geometry.grids.Grid
import me.salmonmoses.geometry.grids.MutableGrid
import me.salmonmoses.utils.DequeIterator
import org.koin.core.annotation.Single
import kotlin.math.max
import kotlin.math.min

@Single
@Day(6, 2026)
class Day6 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "7-8\n" +
                        "6-9,8\n" +
                        "1-4,6\n" +
                        "5-7,6,2\n" +
                        "9-2,4\n" +
                        "3-1\n" +
                        "8-3", "6"
        )
    override val spec2: TaskSpec?
        get() = TaskSpec(
                "7-8\n" +
                        "6-9,8\n" +
                        "1-4,6\n" +
                        "5-7,6,2\n" +
                        "9-2,4\n" +
                        "3-1\n" +
                        "8-3", "12,22",
                mapOf(
                        "first" to Vector2(11, 20),
                        "second" to Vector2(10, 22),
                        "third" to Vector2(12, 20),
                        "target" to 6
                )
        )

    fun distance(from: Int, to: Int, adjacency: Grid<Boolean>): Int {
        val visited: MutableMap<Int, Int> = mutableMapOf()
        val frontier: ArrayDeque<Pair<Int, Int>> = ArrayDeque()
        frontier.add(from to 0)
        for ((point, distance) in DequeIterator(frontier)) {
            val newDistance = distance + 1
            for (neighbor in 0..<adjacency.width) {
                val prevDistance = visited[neighbor] ?: Int.MAX_VALUE
                if (adjacency[point, neighbor] && newDistance < prevDistance) {
                    frontier.add(neighbor to newDistance)
                    visited[neighbor] = newDistance
                }
            }
        }
        return visited[to] ?: Int.MAX_VALUE
    }

    fun findOnDistance(source: Int, distance: Int, adjacency: Grid<Boolean>): List<Int> {
        val visited: MutableMap<Int, Int> = mutableMapOf()
        val frontier: ArrayDeque<Pair<Int, Int>> = ArrayDeque()
        frontier.add(source to 0)
        for ((point, distance) in DequeIterator(frontier)) {
            val newDistance = distance + 1
            if (newDistance > distance) continue
            for (neighbor in 0..<adjacency.width) {
                val prevDistance = visited[neighbor] ?: Int.MAX_VALUE
                if (adjacency[point, neighbor] && newDistance < prevDistance) {
                    frontier.add(neighbor to newDistance)
                    visited[neighbor] = newDistance
                }
            }
        }
        return visited.filter { it.value <= distance }.keys.toList()
    }

    fun trilaterate(points: Map<Vector2, Int>): Vector2 {
        val rotated = points.mapKeys { it.key.rotateDiamond() }
        val umin = rotated.maxOf { it.key.x - it.value }
        val umax = rotated.minOf { it.key.x + it.value }
        val vmin = rotated.maxOf { it.key.y - it.value }
        val vmax = rotated.minOf { it.key.y + it.value }
        if (umin > umax || vmin > vmax) {
            throw IllegalArgumentException("$umin is greater than $umax or $vmin is greater than $vmax")
        }
        val solutions = mutableListOf<Vector2>()
        for (v in vmin..vmax) {
            for (u in umin..umax) {
                if ((u - v) % 2 != 0) continue
                val uv = Vector2(u, v)
                if (rotated.all { it.value == uv.chebyshev(it.key) }) {
                    solutions.add(Vector2(u, v))
                }
            }
        }
        val (u, v) = solutions[0]
        return Vector2((u - v) / 2, (u + v) / 2)
    }

    fun findAdditionalPoint(points: List<Pair<Vector2, Int>>, adjacency: Grid<Boolean>): Pair<Vector2, Int> {
        return Vector2(0, 0) to 0
    }

    override fun task1(input: List<String>, params: ParamsMap): String {
        val graph = input.associate {
            val halves = it.split("-")
            (halves[0].toInt() - 1) to halves[1].split(",").map { it.toInt() - 1 }.toMutableSet()
        }.toMutableMap()
        val size = graph.keys.max()
        val grid = MutableGrid<Boolean>(size + 1, size + 1, { false })
        graph.forEach { (from, to) ->
            to.forEach {
                grid[from, it] = true
                grid[it, from] = true
            }
        }
        val corners = grid.rows().filter { y -> grid.row(y).count { it } == 2 }
        val front = ArrayDeque(corners)
        val visited = mutableSetOf<Int>()
        for (next in DequeIterator(front)) {
            if (visited.contains(next)) continue
            var hasNotVisited = false
            visited.add(next)
            for (neighbor in 0..<grid.width) {
                if (grid[next, neighbor] && !visited.contains(neighbor)) {
                    hasNotVisited = true
                    front.add(neighbor)
                }
            }
            if (!hasNotVisited) {
                return (next + 1).toString()
            }
        }
        return ""
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val graph = input.associate {
            val halves = it.split("-")
            (halves[0].toInt() - 1) to halves[1].split(",").map { it.toInt() - 1 }.toMutableSet()
        }.toMutableMap()
        val size = graph.keys.max()
        val grid = MutableGrid(size + 1, size + 1, { false })
        graph.forEach { (from, to) ->
            to.forEach {
                grid[from, it] = true
                grid[it, from] = true
            }
        }
        val first = params["first"] as? Vector2 ?: Vector2(47, 30)
        val second = params["second"] as? Vector2 ?: Vector2(29, 59)
        val third = params["third"] as? Vector2 ?: Vector2(56, 35)
        val target = params["target"] as? Int ?: 2025
        val distance1 = distance(0, target, grid)
        val distance2 = distance(1, target, grid)
        val distance3 = distance(2, target, grid)
        val (additionalPoint, additionalIndex) = findAdditionalPoint(listOf(first to 0, second to 1, third to 2), grid)
        if (additionalIndex == target) {
            return "${additionalPoint.x},${additionalPoint.y}"
        }
        val distanceToAdditionalPoint = distance(additionalIndex, target, grid)
        val result = trilaterate(
                mapOf(
                        first to distance1,
                        second to distance2,
                        third to distance3,
                        additionalPoint to distanceToAdditionalPoint
                )
        )
        return "${result.x},${result.y}"
    }
}