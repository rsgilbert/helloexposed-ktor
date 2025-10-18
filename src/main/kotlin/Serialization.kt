package net.passioncloud

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.util.getOrFail
import net.passioncloud.model.Priority
import net.passioncloud.model.Task
import net.passioncloud.model.TaskRepository

fun Application.configureSerialization(repository: TaskRepository) {
    install(ContentNegotiation) {
        json()
    }
    routing {
        route("/tasks") {
            get {
                val tasks = repository.allTasks()
                call.respond(tasks)
            }

            get("/byName/{taskName}") {
                val taskName = call.parameters.getOrFail("taskName")
                val task = repository.taskByName(taskName)
                if (task == null) {
                    call.respond(HttpStatusCode.NotFound)
                    return@get
                }
                call.respond(task)
            }

            get("/byPriority/{priority}") {
                val priorityString: String = call.parameters.getOrFail<String>("priority")

               try {
                   val priority = Priority.valueOf(priorityString)
                   val tasks = repository.tasksByPriority(priority)
                   call.respond(tasks)
               }
               catch(e: IllegalArgumentException) {
                   call.respond(HttpStatusCode.BadRequest, e.localizedMessage)
               }
            }

            post {
                val task = call.receive<Task>()
                repository.addTask(task)
                call.respond(HttpStatusCode.Created)
            }

            delete("/{taskName}") {
                val taskName = call.parameters.getOrFail<String>("taskName")
                val task = repository.taskByName(taskName)
                if (task != null) {
                    repository.removeTask(task)
                }
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
