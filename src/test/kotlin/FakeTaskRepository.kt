package net.passioncloud

import net.passioncloud.model.Priority
import net.passioncloud.model.Task
import net.passioncloud.model.TaskRepository

class FakeTaskRepository : TaskRepository {

    private val tasks = mutableListOf<Task>(
        Task("cleaning", "Cleaning the house", Priority.Low),
        Task("gardening", "Planting a flower", Priority.Low),
        Task("breakfast", "Taking breakfast", Priority.High),
        Task("lunch", "Having lunch", Priority.Vital),
        Task("sleeping", "Sleeping at night", Priority.Vital)

    )


    override suspend fun allTasks(): List<Task> {
        return tasks
    }

    override suspend fun addTask(task: Task) {
        if (taskByName(task.name) != null) {
            throw IllegalStateException("Task ${task.name} already exists")
        }
        tasks.add(task)
    }

    override suspend fun removeTask(task: Task): Boolean {
        return tasks.removeIf { it.name == task.name }
    }

    override suspend fun taskByName(name: String): Task? {
        return tasks.find { it.name == name }
    }

    override suspend fun tasksByPriority(priority: Priority): List<Task> {
        return tasks.filter { it.priority == priority }
    }
}