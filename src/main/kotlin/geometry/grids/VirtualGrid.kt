package me.salmonmoses.geometry.grids

import me.salmonmoses.geometry.Vector2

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