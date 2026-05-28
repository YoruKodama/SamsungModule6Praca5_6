package com.example.nobelserver.presentation

import com.example.nobelserver.domain.usecase.GetPrizeDetailUseCase
import com.example.nobelserver.domain.usecase.GetPrizesUseCase
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*

class PrizeController(
    private val getPrizesUseCase: GetPrizesUseCase,
    private val getPrizeDetailUseCase: GetPrizeDetailUseCase
) {
    suspend fun getAllPrizes(call: ApplicationCall) {
        val prizes = getPrizesUseCase.execute()
        call.respond(prizes)
    }

    suspend fun getPrizeDetail(call: ApplicationCall) {
        val year = call.parameters["year"] ?: return call.respond(HttpStatusCode.BadRequest)
        val category = call.parameters["category"] ?: return call.respond(HttpStatusCode.BadRequest)
        val prize = getPrizeDetailUseCase.execute(year, category)
        if (prize != null) {
            call.respond(prize)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Prize not found"))
        }
    }

    suspend fun getLaureates(call: ApplicationCall) {
        val year = call.parameters["year"] ?: return call.respond(HttpStatusCode.BadRequest)
        val category = call.parameters["category"] ?: return call.respond(HttpStatusCode.BadRequest)
        val prize = getPrizeDetailUseCase.execute(year, category)
        if (prize != null) {
            call.respond(prize.laureates)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Prize not found"))
        }
    }
}
