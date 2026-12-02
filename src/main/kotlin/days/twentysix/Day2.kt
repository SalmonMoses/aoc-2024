package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import org.koin.core.annotation.Single
import kotlin.collections.remove

@Single
@Day(2, 2026)
class Day2 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec("obbvb", "16")
    override val spec2: TaskSpec
        get() = TaskSpec("rybryb", "32")

    val waypoints = listOf('r', 'o', 'y', 'g', 'b', 'v')

    private fun distanceBetweenWaypoints(a: Int, b: Int): Int {
        return if (b <= a) {
            6 - (a - b)
        } else {
            b - a
        }
    }

    override fun task1(input: List<String>, params: ParamsMap): String {
        var totalDistance = 0
        var curPos = 0
        val program = input[0].trim()
        for (nextWaypoint in program) {
            val nextPos = waypoints.indexOf(nextWaypoint)
            totalDistance += distanceBetweenWaypoints(curPos, nextPos)
            curPos = nextPos
        }
        return totalDistance.toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        var curWaypoint = 0
        val lettersInProgram = input[0].groupBy { it }
                .mapValues { it.value.size }
                .toMutableMap()
        var totalDistance = 0
        while (lettersInProgram.isNotEmpty()) {
            var nextWaypoint: Char? = null
            var distanceToTheNextWaypoint = Int.MIN_VALUE
            for ((waypoint, _) in lettersInProgram) {
                val nextPos = waypoints.indexOf(waypoint)
                val distanceToTheWaypoint = distanceBetweenWaypoints(curWaypoint, nextPos)
                if (distanceToTheWaypoint > distanceToTheNextWaypoint) {
                    nextWaypoint = waypoint
                    distanceToTheNextWaypoint = distanceToTheWaypoint
                }
            }
            if (nextWaypoint == null) {
                break
            }
            totalDistance += distanceToTheNextWaypoint
            totalDistance += 6 * (lettersInProgram[nextWaypoint]!! - 1)
            lettersInProgram.remove(nextWaypoint)
            curWaypoint = waypoints.indexOf(nextWaypoint)
        }
        return totalDistance.toString()
    }
}