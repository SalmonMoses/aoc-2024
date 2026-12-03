package me.salmonmoses.geometry

import me.salmonmoses.utils.cartesianProduct

abstract class BaseGrid<T> : Iterable<Vector2> {
    abstract val height: Int
    abstract val width: Int

    abstract operator fun get(x: Int, y: Int): T
    open operator fun get(point: Vector2): T = get(point.x, point.y)

    open fun isValid(x: Int, y: Int): Boolean = x in 0..<width && y in 0..<height

    fun isValid(point: Vector2): Boolean = isValid(point.x, point.y)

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
            (0..<height).cartesianProduct(0..<width).map { (x, y) -> Vector2(x, y) }.iterator()
}

open class Grid<T>(final override val width: Int, final override val height: Int, init: (Vector2) -> T) :
        BaseGrid<T>() {
    protected val grid = ArrayList<T>(width * height)

    init {
        (0..<height).forEach { y ->
            (0..<width).forEach { x -> grid.add(init(Vector2(x, y))) }
        }
    }

    override operator fun get(x: Int, y: Int): T = grid[y * width + x]

    constructor(gridInit: List<List<T>>) : this(gridInit[0].size, gridInit.size, { gridInit[it.y][it.x] })

    fun getNeighborValues(x: Int, y: Int): List<T> = getNeighbors(x, y).map { this[it.x, it.y] }
    fun getNeighborValues(point: Vector2): List<T> = getNeighbors(point).map { this[it.x, it.y] }

    fun getNeighborValuesDiagonal(x: Int, y: Int): List<T> =
            getNeighborsDiagonal(x, y).map { this[it.x, it.y] }

    fun getNeighborValuesDiagonal(point: Vector2): List<T> =
            getNeighborsDiagonal(point).map { this[it.x, it.y] }
}

class MutableGrid<T>(width: Int, height: Int, init: (Vector2) -> T) : Grid<T>(width, height, init) {
    constructor(gridInit: List<List<T>>) : this(gridInit[0].size, gridInit.size, { gridInit[it.y][it.x] })

    operator fun set(x: Int, y: Int, value: T) {
        grid[y * width + x] = value
    }

    operator fun set(point: Vector2, value: T) {
        grid[point.y * width + point.x] = value
    }

    fun copy(): MutableGrid<T> = MutableGrid(width, height) { this[it.x, it.y] }

    fun copyWith(point: Vector2, overridenValue: T): MutableGrid<T> {
        val copiedGrid = MutableGrid(width, height, { this[it.x, it.y] })
        copiedGrid[point] = overridenValue
        return copiedGrid
    }
}

open class VirtualGrid<T>(
        private val minWidth: Int,
        private val maxWidth: Int,
        private val minHeight: Int,
        private val maxHeight: Int,
        private val elements: Map<Vector2, T>
) : BaseGrid<T?>() {
    override val width: Int
        get() = maxWidth - minWidth
    override val height: Int
        get() = maxHeight - minHeight

    override fun get(x: Int, y: Int): T? = elements[Vector2(x, y)]
    override fun get(point: Vector2): T? = elements[point]
    override fun isValid(x: Int, y: Int): Boolean = x in minWidth..maxWidth && y in minHeight..maxHeight

    operator fun contains(point: Vector2): Boolean = point in elements

    fun values(): Iterable<Pair<Vector2, T>> = elements.map { Pair(it.key, it.value) }
    fun iterateByRows(): Iterable<Pair<Vector2, T>> = elements
            .toSortedMap(Comparator<Vector2> { coord, _ -> coord.y }.thenComparing { coord, _ -> coord.x })
            .map { Pair(it.key, it.value) }
}

class MutableVirtualGrid<T>(
        minWidth: Int,
        maxWidth: Int,
        minHeight: Int,
        maxHeight: Int,
        private val elements: MutableMap<Vector2, T>
) : VirtualGrid<T>(minWidth, minHeight, maxWidth, maxHeight, elements) {
    operator fun set(x: Int, y: Int, value: T) {
        elements[Vector2(x, y)] = value
    }

    operator fun set(point: Vector2, value: T) {
        elements[point] = value
    }

    fun remove(x: Int, y: Int) {
        elements.remove(Vector2(x, y))
    }

    fun remove(point: Vector2) {
        elements.remove(point)
    }
}