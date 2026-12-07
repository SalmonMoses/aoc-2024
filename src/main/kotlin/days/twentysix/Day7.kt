package me.salmonmoses.days.twentysix

import me.salmonmoses.days.Day
import me.salmonmoses.days.DayTask
import me.salmonmoses.days.ParamsMap
import me.salmonmoses.days.TaskSpec
import me.salmonmoses.geometry.Vector2L
import org.koin.core.annotation.Single
import kotlin.collections.forEach

@Single
@Day(7, 2026)
class Day7 : DayTask {
    override val spec1: TaskSpec
        get() = TaskSpec(
                "A is at 10606,13707\n" +
                        "B is +17,-161 from A\n" +
                        "C is -91,+60 from D\n" +
                        "E is at 10379,13888\n" +
                        "G is +0,-0 from H\n" +
                        "SHOVEL is between F and C\n" +
                        "F is at 9960,13817\n" +
                        "D is between E and B", "10185,13797"
        )
    override val spec2: TaskSpec?
        get() = null

    fun solvePoint(
            point: String,
            knownPoints: MutableMap<String, Vector2L>,
            pointsBetween: MutableMap<String, Pair<String, String>>,
            relativePositions: MutableMap<String, Pair<String, Vector2L>>
    ): Vector2L? {
        when (point) {
            in knownPoints -> {
                return knownPoints[point]!!
            }

            in pointsBetween -> {
                val a = solvePoint(pointsBetween[point]!!.first, knownPoints, pointsBetween, relativePositions) ?: return null
                val b = solvePoint(pointsBetween[point]!!.second, knownPoints, pointsBetween, relativePositions) ?: return null
                val solved = Vector2L((a.x + b.x) / 2, (a.y + b.y) / 2)
                knownPoints[point] = solved
                return solved
            }

            in relativePositions -> {
                val a = solvePoint(relativePositions[point]!!.first, knownPoints, pointsBetween, relativePositions) ?: return null
                val solved = a + relativePositions[point]!!.second
                knownPoints[point] = solved
                return solved
            }

            else -> {
                return null
            }
        }
    }

    fun solveUnknownFromKnown(
            knownPoints: MutableMap<String, Vector2L>,
            pointsBetween: MutableMap<String, Pair<String, String>>,
            relativePositions: MutableMap<String, Pair<String, Vector2L>>
    ): Map<String, Vector2L> {
        val solvedPoints = mutableMapOf<String, Vector2L>()
        solvedPoints.putAll(knownPoints)
        var hasNewSolvedPoints = false
        do {
            hasNewSolvedPoints = false
            val prevKnownPoints = solvedPoints.toMap()
            prevKnownPoints.forEach { (point, loc) ->
                when (point) {
                    in pointsBetween -> {
                        val solvedA = solvePoint(pointsBetween[point]!!.first, solvedPoints, pointsBetween, relativePositions)
                        if (solvedA == null) {
                            val b = solvePoint(pointsBetween[point]!!.second, solvedPoints, pointsBetween, relativePositions) ?: return@forEach
                            val delta = b - loc
                            hasNewSolvedPoints = pointsBetween[point]!!.first !in solvedPoints
                            solvedPoints[point] = loc - delta
                            return@forEach
                        }

                        val solvedB = solvePoint(pointsBetween[point]!!.second, solvedPoints, pointsBetween, relativePositions)
                        if (solvedB == null) {
                            val a = solvePoint(pointsBetween[point]!!.first, solvedPoints, pointsBetween, relativePositions) ?: return@forEach
                            val delta = loc - a
                            hasNewSolvedPoints = pointsBetween[point]!!.second !in solvedPoints
                            solvedPoints[point] = loc + delta
                            return@forEach
                        }
                    }
                    in relativePositions -> {
                        val (point, delta) = relativePositions[point]!!
                        hasNewSolvedPoints = point !in solvedPoints
                        solvedPoints[point] = loc - delta
                    }
                }
            }
        } while (hasNewSolvedPoints)
        return solvedPoints
    }

    override fun task1(input: List<String>, params: ParamsMap): String {
        val knownPoints = mutableMapOf<String, Vector2L>()
        val pointsBetween = mutableMapOf<String, Pair<String, String>>()
        val relativePositions = mutableMapOf<String, Pair<String, Vector2L>>()
        input.forEach { line ->
            val tokens = line.split(" ")
            val pointName = tokens[0]
            assert(tokens[1] == "is")
            if (tokens[2] == "at") {
                val vector = tokens[3].split(",").map(String::toLong)
                knownPoints[pointName] = Vector2L(vector[0], vector[1])
            } else if (tokens[2] == "between") {
                val point1 = tokens[3]
                val point2 = tokens[5]
                pointsBetween[pointName] = point1 to point2
            } else {
                val delta = tokens[2].split(",").map(String::toLong)
                relativePositions[pointName] = tokens[4] to Vector2L(delta[0], delta[1])
            }
        }
        val shovel = solvePoint("SHOVEL", knownPoints, pointsBetween, relativePositions) ?: return "SHOVEL is unsolvable"
        return "${shovel.x},${shovel.y}"
    }

    override fun task2(input: List<String>, params: ParamsMap): String {
        val knownPoints = mutableMapOf<String, Vector2L>()
        val pointsBetween = mutableMapOf<String, Pair<String, String>>()
        val relativePositions = mutableMapOf<String, Pair<String, Vector2L>>()
        input.forEach { line ->
            val tokens = line.split(" ")
            val pointName = tokens[0]
            assert(tokens[1] == "is")
            if (tokens[2] == "at") {
                val vector = tokens[3].split(",").map(String::toLong)
                knownPoints[pointName] = Vector2L(vector[0], vector[1])
            } else if (tokens[2] == "between") {
                val point1 = tokens[3]
                val point2 = tokens[5]
                pointsBetween[pointName] = point1 to point2
            } else {
                val delta = tokens[2].split(",").map(String::toLong)
                relativePositions[pointName] = tokens[4] to Vector2L(delta[0], delta[1])
            }
        }
        val solvedPoints = solveUnknownFromKnown(knownPoints, pointsBetween, relativePositions).toMutableMap()
        val x = solvePoint("X", solvedPoints, pointsBetween, relativePositions) ?: return "X is unsolvable"
        return "${x.x},${x.y}"
    }
}