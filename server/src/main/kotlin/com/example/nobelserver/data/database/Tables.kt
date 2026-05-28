package com.example.nobelserver.data.database

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.Table

object UserTable : IntIdTable("users") {
    val username = varchar("username", 100).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 50).default("user")
}

object PrizeTable : IntIdTable("prizes") {
    val awardYear = varchar("award_year", 10)
    val category = varchar("category", 100)
    val motivation = text("motivation").nullable()
}

object LaureateTable : IntIdTable("laureates") {
    val prizeId = integer("prize_id")
    val fullName = varchar("full_name", 255)
    val portion = varchar("portion", 10)
    val motivation = text("motivation")
    val portraitUrl = varchar("portrait_url", 500)
}

object UserPrizeTable : Table("user_prizes") {
    val userId = integer("user_id")
    val prizeId = integer("prize_id")
    val addedAt = long("added_at")
    override val primaryKey = PrimaryKey(userId, prizeId)
}
