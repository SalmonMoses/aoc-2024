package me.salmonmoses.geometry.grids

import me.salmonmoses.geometry.Vector2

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