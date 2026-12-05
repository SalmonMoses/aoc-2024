package me.salmonmoses.geometry.grids

import me.salmonmoses.geometry.Vector2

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