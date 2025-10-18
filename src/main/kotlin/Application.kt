package net.passioncloud

import io.ktor.server.application.*
import net.passioncloud.model.PostgresTaskRepository

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    val repository = PostgresTaskRepository()
    configureSerialization(repository)
    configureDatabase()
    configureRouting()
}
