package me.salmonmoses.geometry

import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.pow

data class Vector2(val x: Int, val y: Int) {
    operator fun plus(delta: Vector2): Vector2 = Vector2(x + delta.x, y + delta.y)

    operator fun minus(delta: Vector2): Vector2 = Vector2(x - delta.x, y - delta.y)

    operator fun times(k: Int): Vector2 = Vector2(x * k, y * k)

    fun rotateClockwise(): Vector2 = Vector2(-y, x)

    fun rotateDiamond(): Vector2 = Vector2(x + y, y - x)

    fun sqrtLength(): Double = x.toDouble().pow(2.0) + y.toDouble().pow(2.0)

    fun sqrtDistance(other: Vector2): Double = (this - other).sqrtLength()

    fun manhattan(other: Vector2): Int = (x - other.x).absoluteValue + (y - other.y).absoluteValue

    fun chebyshev(other: Vector2): Int = max(abs( x - other.x), abs(y - other.y))

    fun midpoint(other: Vector2): Vector2 = Vector2((x - other.x) / 2, (y - other.y) / 2)

    override operator fun equals(other: Any?): Boolean = other is Vector2 && x == other.x && y == other.y

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        return result
    }
}