package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.geometry.Vector2
import me.salmonmoses.geometry.grids.Grid
import me.salmonmoses.utils.DequeIterator
import org.koin.core.annotation.Single

@Single
@Day(10, 2026)
class Day10 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec("###################\n" +
                "#@#...#@....#@....#\n" +
                "#.#.#.#.###.#.#####\n" +
                "#...#.#.#.#.#.#...#\n" +
                "#.#####.#.#.#.#.#.#\n" +
                "#....S#...#S#...#S#\n" +
                "###################\n" +
                "\n" +
                "#########################\n" +
                "#@..#.#@....#@..#.#@....#\n" +
                "#.###.#.#####.#.#.#####.#\n" +
                "#.....#.#...#.#.#.#.#...#\n" +
                "#####.#.#.###.###.#.#.###\n" +
                "#....S#....S#....S#....S#\n" +
                "#########################\n" +
                "\n" +
                "#########################\n" +
                "#@..#...#@....#.#@......#\n" +
                "#.#.#.#.#.#####.#.#.#####\n" +
                "#.#...#.#.#.....#.#.....#\n" +
                "#.#######.#.###.#.#####.#\n" +
                "#...#...#.#...#.#.#...#.#\n" +
                "#.#.#.###.###.#.#.###.#.#\n" +
                "#.#....S#.....#S#...#..S#\n" +
                "#########################", "48384")
    override val spec2: TaskSpec?
        get() = null

    data class Map(val grid: Grid<Boolean>, val robots: List<Vector2>, val shelters: List<Vector2>)

    fun parseMap(lines: List<String>): Map {
        val robots = mutableListOf<Vector2>()
        val shelters = mutableListOf<Vector2>()
        val grid = Grid(lines.mapIndexed { y, line -> line.mapIndexed { x, c ->
            when (c) {
                '#' -> false
                '@' -> {
                    robots.add(Vector2(x, y))
                    true
                }
                'S' -> {
                    shelters.add(Vector2(x, y))
                    true
                }
                else -> true
            }
        } })
        return Map(grid, robots, shelters)
    }

    fun traceRobot(robot: Int, map: Map): Long {
        val grid = map.grid
        val frontier = ArrayDeque<Pair<Vector2, Long>>()
        val cameFrom = mutableMapOf(
                map.robots[robot] to Pair(map.robots[robot], 0L)
        )
        frontier.add(Pair(map.robots[robot], 0L))
        for ((next, currentDistance) in DequeIterator(frontier)) {
            if (currentDistance > cameFrom[next]!!.second) continue
            val nextDistance = currentDistance + 1
            grid.getNeighbors(next).forEach {
                if (!grid[it]) return@forEach
                if (it !in cameFrom || cameFrom[it]!!.second > nextDistance) {
                    cameFrom[it] = Pair(next, nextDistance)
                    frontier.add(Pair(it, nextDistance))
                }
            }
        }
        return cameFrom[map.shelters[robot]]!!.second
    }

    fun traceMap(map: Map): Long = List(map.robots.size) { id -> traceRobot(id, map) }.sum()

    fun traceMap2(map: Map): Long {
        val robotDistances = List(map.robots.size) { id -> traceRobot(id, map) }
        assert(robotDistances.all { it % 2L == 0L })
        val maxDistance = robotDistances.max()
        return maxDistance
    }

    override fun task1(input: List<String>, params: ParamsMap): String {
        var mapStart = 0
        var i = 0
        val maps = mutableListOf<Map>()
        while (i < input.size) {
            if (input[i].isBlank()) {
                maps.add(parseMap(input.subList(mapStart, i)))
                mapStart = i + 1
                i = mapStart
            }
            i++
        }
        maps.add(parseMap(input.subList(mapStart, i)))
        return maps.map { traceMap(it) }
                .fold(1L, { a, b -> a * b })
                .toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        var mapStart = 0
        var i = 0
        val maps = mutableListOf<Map>()
        while (i < input.size) {
            if (input[i].isBlank()) {
                maps.add(parseMap(input.subList(mapStart, i)))
                mapStart = i + 1
                i = mapStart
            }
            i++
        }
        maps.add(parseMap(input.subList(mapStart, i)))
        return maps.map { traceMap2(it) }
                .fold(1L, { a, b -> a * b })
                .toString()
    }
}