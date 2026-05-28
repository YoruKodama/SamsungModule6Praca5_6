package com.example.nobelserver.data.repository

import com.example.nobelserver.data.database.UserTable
import com.example.nobelserver.domain.model.User
import com.example.nobelserver.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class UserRepositoryImpl : UserRepository {

    private fun rowToUser(row: ResultRow) = User(
        id = row[UserTable.id].value,
        username = row[UserTable.username],
        role = row[UserTable.role]
    )

    override suspend fun findByUsername(username: String): User? =
        newSuspendedTransaction(Dispatchers.IO) {
            UserTable.selectAll().where { UserTable.username eq username }
                .map { rowToUser(it) }
                .firstOrNull()
        }

    override suspend fun getPasswordHash(username: String): String? =
        newSuspendedTransaction(Dispatchers.IO) {
            UserTable.selectAll().where { UserTable.username eq username }
                .map { it[UserTable.passwordHash] }
                .firstOrNull()
        }

    override suspend fun createUser(username: String, passwordHash: String, role: String): User =
        newSuspendedTransaction(Dispatchers.IO) {
            val id = UserTable.insert {
                it[UserTable.username] = username
                it[UserTable.passwordHash] = passwordHash
                it[UserTable.role] = role
            }[UserTable.id].value
            User(id, username, role)
        }

    override suspend fun findById(id: Int): User? =
        newSuspendedTransaction(Dispatchers.IO) {
            UserTable.selectAll().where { UserTable.id eq id }
                .map { rowToUser(it) }
                .firstOrNull()
        }
}
