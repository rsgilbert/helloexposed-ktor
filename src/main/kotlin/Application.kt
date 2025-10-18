package net.passioncloud

import io.ktor.server.application.*
import net.passioncloud.model.FakeTaskRepository

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization(FakeTaskRepository())
    configureRouting()
}
