package com.example.nobelserver.data.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        val config = HikariConfig().apply {
            jdbcUrl = "jdbc:postgresql://ep-empty-rain-apyoy8wi-pooler.c-7.us-east-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require"
            driverClassName = "org.postgresql.Driver"
            username = "neondb_owner"
            password = "npg_S8B4XQGiVLdb"
            maximumPoolSize = 10
            minimumIdle = 2
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        }
        Database.connect(HikariDataSource(config))
        transaction {
            SchemaUtils.createMissingTablesAndColumns(
                UserTable, PrizeTable, LaureateTable, UserPrizeTable
            )
        }
    }
}
