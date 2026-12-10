package me.salmonmoses.geometry.grids

import me.salmonmoses.geometry.Vector2
import me.salmonmoses.utils.cartesianProduct

abstract class BaseGrid<T> : Iterable<Vector2> {
    abstract val height: Int
    abstract val width: Int

    abstract operator fun get(x: Int, y: Int): T
    open operator fun get(point: Vector2): T = get(point.x, point.y)

    open fun tryGet(x: Int, y: Int): T? = if (isValid(x, y)) get(x, y) else null
    open fun tryGet(point: Vector2): T? = if (isValid(point)) get(point) else null

    open fun isValid(x: Int, y: Int): Boolean = x in 0..<width && y in 0..<height

    fun isValid(point: Vector2): Boolean = isValid(point.x, point.y)

    fun row(y: Int): Sequence<T> = (0..<width).asSequence().map { get(it, y) }
    fun rows(): Iterable<Int> = 0..<height

    open fun getNeighbors(x: Int, y: Int): List<Vector2> {
        val neighbors = mutableListOf<Vector2>()
        if (isValid(x + 1, y)) {
            neighbors.add(Vector2(x + 1, y))
        }
        if (isValid(x - 1, y)) {
            neighbors.add(Vector2(x - 1, y))
        }
        if (isValid(x, y + 1)) {
            neighbors.add(Vector2(x, y + 1))
        }
        if (isValid(x, y - 1)) {
            neighbors.add(Vector2(x, y - 1))
        }
        return neighbors
    }

    fun getNeighbors(point: Vector2): List<Vector2> {
        return getNeighbors(point.x, point.y)
    }

    open fun getNeighborsDiagonal(x: Int, y: Int): List<Vector2> {
        val neighbors = mutableListOf<Vector2>()
        (-1..1).forEach { dy ->
            (-1..1).forEach { dx ->
                if (dx != 0 || dy != 0) {
                    val newX = x + dx
                    val newY = y + dy
                    if (isValid(newX, newY)) {
                        neighbors.add(Vector2(newX, newY))
                    }
                }
            }
        }
        return neighbors
    }

    fun getNeighborsDiagonal(point: Vector2): List<Vector2> {
        return getNeighborsDiagonal(point.x, point.y)
    }

    override operator fun iterator(): Iterator<Vector2> =
            (0..<width).cartesianProduct(0..<height).map { (x, y) -> Vector2(x, y) }.iterator()
}