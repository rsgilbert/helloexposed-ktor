package net.passioncloud

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.server.testing.*
import net.passioncloud.model.FakeTaskRepository
import net.passioncloud.model.Task
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import io.ktor.serialization.kotlinx.json.json
import net.passioncloud.model.Priority

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application {
            module()
        }
        client.get("/").apply {
            assertEquals(HttpStatusCode.OK, status)
        }
    }

    @Test
    fun tasksCanBeFoundByPriority() = testApplication {
        val repository = FakeTaskRepository()

        application {
            configureSerialization(repository)
            configureRouting()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.get("/tasks/byPriority/Low")
        val results = response.body<List<Task>>()

        assertEquals(HttpStatusCode.OK, response.status)

        val expectedTaskNames = repository.tasksByPriority(Priority.Low).map(Task::name)
        val actualTaskNames = results.map(Task::name)

        assertContentEquals(expectedTaskNames, actualTaskNames)

    }


    @Test
    fun invalidPriorityProduces400() = testApplication {
        application {
            val repository = FakeTaskRepository()
            configureSerialization(repository)
            configureRouting()
        }

        val response = client.get("/tasks/byPriority/Omega")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun unusedPriorityProducesEmptyList() = testApplication {
        val repository = FakeTaskRepository()

        application {
            configureSerialization(repository)
            configureRouting()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.get("/tasks/byPriority/Medium")
        val results = response.body<List<Task>>()

        assertEquals(HttpStatusCode.OK, response.status)

        val expectedTaskNames = listOf<String>()
        val actualTaskNames = results.map(Task::name)

        assertContentEquals(expectedTaskNames, actualTaskNames)
    }

    @Test
    fun newTaskCanBeAdded() = testApplication {
        val repository = FakeTaskRepository()
        application {
            configureRouting()
            configureSerialization(repository)
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val testTask = Task("test", "test", Priority.Low)
        val taskCountBefore = repository.allTasks().size
        client.post("/tasks") {
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody(testTask)
        }
        assertEquals(testTask, repository.taskByName("test"))
        assertEquals(taskCountBefore+1, repository.allTasks().size)
    }


    @Test
    fun taskCanBeRemoved() = testApplication {
        val repository = FakeTaskRepository()
        application {
            configureRouting()
            configureSerialization(repository)
        }

        val client = createClient {
        }
        val taskCountBefore = repository.allTasks().size
        client.delete ("/tasks/breakfast")
        assertEquals(taskCountBefore-1, repository.allTasks().size)
    }
}
