package net.passioncloud.model

import net.passioncloud.db.TaskDao
import net.passioncloud.db.TaskTable
import net.passioncloud.db.daoToModel
import net.passioncloud.db.suspendTransaction
import org.jetbrains.exposed.sql.deleteWhere

class PostgresTaskRepository: TaskRepository {
    override suspend fun allTasks(): List<Task> {
        return suspendTransaction {
            TaskDao.all().map(::daoToModel)
        }
    }

    override suspend fun addTask(task: Task) {
       return suspendTransaction {
           TaskDao.new {
               name = task.name
               description = task.description
               priority = task.priority.toString()
           }
       }
    }

    override suspend fun removeTask(task: Task): Boolean {
        return suspendTransaction {
            val taskDao: TaskDao? = TaskDao.find { TaskTable.name eq task.name }
                .limit(1)
                .firstOrNull()
            if(taskDao == null) {
                 false
            }
            else {
                taskDao.delete()
                true
            }
        }
    }

    override suspend fun taskByName(name: String): Task? {
      return suspendTransaction {
          TaskDao.find {  (TaskTable.name eq name) }.limit(1).map(::daoToModel).firstOrNull()
      }
    }

    override suspend fun tasksByPriority(priority: Priority): List<Task> {
        return suspendTransaction {
            TaskDao.find {(TaskTable.priority eq priority.toString()) }.map (::daoToModel)
        }
    }
}