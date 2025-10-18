package net.passioncloud.db

import kotlinx.coroutines.Dispatchers
import net.passioncloud.model.Priority
import net.passioncloud.model.Task
import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

object TaskTable : IntIdTable("task") {
    val name = varchar("name", 100)
    val description = varchar("description", 200)
    val priority = varchar("priority", 20)
}

class TaskDao(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<TaskDao>(TaskTable)


    var name by TaskTable.name
    var description by TaskTable.description
    var priority by TaskTable.priority
}


suspend fun <T> suspendTransaction(block: Transaction.() -> T): T {
    return newSuspendedTransaction(Dispatchers.IO, statement = block)
}


fun daoToModel(dao: TaskDao) = Task(dao.name, dao.description, Priority.valueOf(dao.priority))