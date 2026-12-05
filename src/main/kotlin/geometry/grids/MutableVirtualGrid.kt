package me.salmonmoses.geometry.grids

import me.salmonmoses.geometry.Vector2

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