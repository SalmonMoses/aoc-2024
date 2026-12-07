package me.salmonmoses.geometry

import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.pow

data class Vector2L(val x: Long, val y: Long) {
    operator fun plus(delta: Vector2L): Vector2L = Vector2L(x + delta.x, y + delta.y)

    operator fun minus(delta: Vector2L): Vector2L = Vector2L(x - delta.x, y - delta.y)

    operator fun times(k: Long): Vector2L = Vector2L(x * k, y * k)

    fun rotateClockwise(): Vector2L = Vector2L(-y, x)

    fun rotateDiamond(): Vector2L = Vector2L(x + y, y - x)

    fun sqrtLength(): Double = x.toDouble().pow(2.0) + y.toDouble().pow(2.0)

    fun sqrtDistance(other: Vector2L): Double = (this - other).sqrtLength()

    fun manhattan(other: Vector2L): Long = (x - other.x).absoluteValue + (y - other.y).absoluteValue

    fun chebyshev(other: Vector2L): Long = max(abs( x - other.x), abs(y - other.y))

    fun midpoint(other: Vector2L): Vector2L = Vector2L((x - other.x) / 2, (y - other.y) / 2)

    override operator fun equals(other: Any?): Boolean = other is Vector2L && x == other.x && y == other.y

    override fun hashCode(): Int {
        var result = x.toInt()
        result = 31 * result + y.toInt()
        return result
    }
}