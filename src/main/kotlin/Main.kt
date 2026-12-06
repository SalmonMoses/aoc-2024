package me.salmonmoses

import org.koin.fileProperties
import org.koin.plugin.module.dsl.startKoin

fun main() {
    val koin = startKoin<TaskRunnerModule> {
        fileProperties()
    }.koin

    koin.get<TaskRunner>().runToday()
}