package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.utils.countBy
import org.koin.core.annotation.Single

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
        var totalRounds = 0
        var curPos = 0
        val program = input[0].trim().map(waypoints::indexOf)
        for (nextPos in program) {
            if (nextPos <= curPos) {
                totalRounds++
            }
            curPos = nextPos
        }
        return (totalRounds * 6 + curPos).toString()
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        var curWaypoint = 0
        val lettersInProgram = input[0].asIterable()
                .map(waypoints::indexOf)
                .countBy { it }
                .toMutableMap()
        var totalDistance = 0
        while (lettersInProgram.isNotEmpty()) {
            var nextWaypoint: Int? = null
            var distanceToTheNextWaypoint = Int.MIN_VALUE
            for ((waypoint, _) in lettersInProgram) {
                val distanceToTheWaypoint = distanceBetweenWaypoints(curWaypoint, waypoint)
                if (distanceToTheWaypoint > distanceToTheNextWaypoint) {
                    nextWaypoint = waypoint
                    distanceToTheNextWaypoint = distanceToTheWaypoint
                }
            }
            totalDistance += distanceToTheNextWaypoint
            totalDistance += 6 * (lettersInProgram[nextWaypoint]!! - 1)
            lettersInProgram.remove(nextWaypoint)
            curWaypoint = nextWaypoint!!
        }
        return totalDistance.toString()
    }
}