package com.example.nobelserver.data.repository

import com.example.nobelserver.data.database.LaureateTable
import com.example.nobelserver.data.database.PrizeTable
import com.example.nobelserver.data.database.UserPrizeTable
import com.example.nobelserver.domain.model.Laureate
import com.example.nobelserver.domain.model.Prize
import com.example.nobelserver.domain.repository.PrizeRepository
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class PrizeRepositoryImpl : PrizeRepository {

    private fun rowToPrize(row: ResultRow) = Prize(
        id = row[PrizeTable.id].value,
        awardYear = row[PrizeTable.awardYear],
        category = row[PrizeTable.category],
        motivation = row[PrizeTable.motivation]
    )

    private fun rowToLaureate(row: ResultRow) = Laureate(
        id = row[LaureateTable.id].value,
        prizeId = row[LaureateTable.prizeId],
        fullName = row[LaureateTable.fullName],
        portion = row[LaureateTable.portion],
        motivation = row[LaureateTable.motivation],
        portraitUrl = row[LaureateTable.portraitUrl]
    )

    override suspend fun getAllPrizes(): List<Prize> =
        newSuspendedTransaction(Dispatchers.IO) {
            val prizes = PrizeTable.selectAll().map { rowToPrize(it) }
            prizes.map { prize ->
                val laureates = LaureateTable.selectAll()
                    .where { LaureateTable.prizeId eq prize.id }
                    .map { rowToLaureate(it) }
                prize.copy(laureates = laureates)
            }
        }

    override suspend fun getPrize(year: String, category: String): Prize? =
        newSuspendedTransaction(Dispatchers.IO) {
            val prize = PrizeTable.selectAll()
                .where { (PrizeTable.awardYear eq year) and (PrizeTable.category eq category) }
                .map { rowToPrize(it) }
                .firstOrNull() ?: return@newSuspendedTransaction null
            val laureates = LaureateTable.selectAll()
                .where { LaureateTable.prizeId eq prize.id }
                .map { rowToLaureate(it) }
            prize.copy(laureates = laureates)
        }

    override suspend fun getLaureates(prizeId: Int): List<Laureate> =
        newSuspendedTransaction(Dispatchers.IO) {
            LaureateTable.selectAll()
                .where { LaureateTable.prizeId eq prizeId }
                .map { rowToLaureate(it) }
        }

    override suspend fun getUserFavorites(userId: Int): List<Prize> =
        newSuspendedTransaction(Dispatchers.IO) {
            val prizeIds = UserPrizeTable.selectAll()
                .where { UserPrizeTable.userId eq userId }
                .map { it[UserPrizeTable.prizeId] }
            prizeIds.mapNotNull { prizeId ->
                val prize = PrizeTable.selectAll()
                    .where { PrizeTable.id eq prizeId }
                    .map { rowToPrize(it) }
                    .firstOrNull() ?: return@mapNotNull null
                val laureates = LaureateTable.selectAll()
                    .where { LaureateTable.prizeId eq prize.id }
                    .map { rowToLaureate(it) }
                prize.copy(laureates = laureates)
            }
        }

    override suspend fun addFavorite(userId: Int, prizeId: Int): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            val exists = UserPrizeTable.selectAll()
                .where { (UserPrizeTable.userId eq userId) and (UserPrizeTable.prizeId eq prizeId) }
                .count() > 0
            if (!exists) {
                UserPrizeTable.insert {
                    it[UserPrizeTable.userId] = userId
                    it[UserPrizeTable.prizeId] = prizeId
                    it[addedAt] = System.currentTimeMillis()
                }
            }
            true
        }

    override suspend fun removeFavorite(userId: Int, prizeId: Int): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            UserPrizeTable.deleteWhere {
                Op.build { (UserPrizeTable.userId eq userId) and (UserPrizeTable.prizeId eq prizeId) }
            }
            true
        }

    override suspend fun seedData() {
        newSuspendedTransaction(Dispatchers.IO) {
            if (PrizeTable.selectAll().count() > 0) return@newSuspendedTransaction

            val seedPrizes = listOf(
                Triple("2024", "physics", "for foundational discoveries and inventions that enable machine learning with artificial neural networks"),
                Triple("2024", "chemistry", "for computational protein design and protein structure prediction"),
                Triple("2024", "medicine", "for the discovery of microRNA and its role in post-transcriptional gene regulation"),
                Triple("2024", "literature", "who with courage and clinical acuity reveals the abyss beneath everyday life"),
                Triple("2024", "peace", "for its efforts to achieve a world free of nuclear weapons and for demonstrating through witness testimony that nuclear weapons can never be used again"),
                Triple("2024", "economics", "for studies on how institutions are formed and affect prosperity"),
                Triple("2023", "physics", "for experimental methods that generate attosecond pulses of light for the study of electron dynamics in matter"),
                Triple("2023", "chemistry", "for the discovery and synthesis of quantum dots"),
                Triple("2023", "medicine", "for discoveries concerning nucleoside base modifications that enabled the development of effective mRNA vaccines against COVID-19"),
                Triple("2023", "literature", "who in a new form expresses the inexpressible"),
                Triple("2023", "peace", "for her fight for freedom and rights of women in Iran"),
                Triple("2023", "economics", "for having advanced our understanding of women's labour market outcomes"),
                Triple("2022", "physics", "for experiments with entangled photons, establishing the violation of Bell inequalities and pioneering quantum information science"),
                Triple("2022", "chemistry", "for the development of click chemistry and bioorthogonal chemistry"),
                Triple("2022", "medicine", "for his discoveries concerning the genomes of extinct hominins and human evolution"),
                Triple("2022", "literature", "for his uncompromising and compassionate penetration of the consequences of colonialism and the fate of the refugee in the gulf between cultures and continents"),
                Triple("2022", "peace", "for their outstanding efforts to document war crimes, uphold human rights and defend the principles of truth and justice in Russia, Ukraine and Belarus")
            )

            val laureateData = mapOf(
                Pair("2024", "physics") to listOf(
                    Triple("John J. Hopfield", "1/2", ""),
                    Triple("Geoffrey E. Hinton", "1/2", "")
                ),
                Pair("2024", "chemistry") to listOf(
                    Triple("David Baker", "1/2", "for computational protein design"),
                    Triple("Demis Hassabis", "1/4", "for protein structure prediction"),
                    Triple("John M. Jumper", "1/4", "for protein structure prediction")
                ),
                Pair("2024", "medicine") to listOf(
                    Triple("Victor Ambros", "1/2", ""),
                    Triple("Gary Ruvkun", "1/2", "")
                ),
                Pair("2024", "literature") to listOf(Triple("Han Kang", "1/1", "")),
                Pair("2024", "peace") to listOf(Triple("Nihon Hidankyo", "1/1", "")),
                Pair("2024", "economics") to listOf(
                    Triple("Daron Acemoglu", "1/3", ""),
                    Triple("Simon Johnson", "1/3", ""),
                    Triple("James A. Robinson", "1/3", "")
                ),
                Pair("2023", "physics") to listOf(
                    Triple("Pierre Agostini", "1/3", ""),
                    Triple("Ferenc Krausz", "1/3", ""),
                    Triple("Anne L'Huillier", "1/3", "")
                ),
                Pair("2023", "chemistry") to listOf(
                    Triple("Moungi G. Bawendi", "1/3", ""),
                    Triple("Louis E. Brus", "1/3", ""),
                    Triple("Alexei I. Ekimov", "1/3", "")
                ),
                Pair("2023", "medicine") to listOf(
                    Triple("Katalin Karikó", "1/2", ""),
                    Triple("Drew Weissman", "1/2", "")
                ),
                Pair("2023", "literature") to listOf(Triple("Jon Fosse", "1/1", "")),
                Pair("2023", "peace") to listOf(Triple("Narges Mohammadi", "1/1", "")),
                Pair("2023", "economics") to listOf(Triple("Claudia Goldin", "1/1", "")),
                Pair("2022", "physics") to listOf(
                    Triple("Alain Aspect", "1/3", ""),
                    Triple("John F. Clauser", "1/3", ""),
                    Triple("Anton Zeilinger", "1/3", "")
                ),
                Pair("2022", "chemistry") to listOf(
                    Triple("Carolyn R. Bertozzi", "1/3", ""),
                    Triple("Morten Meldal", "1/3", ""),
                    Triple("K. Barry Sharpless", "1/3", "")
                ),
                Pair("2022", "medicine") to listOf(Triple("Svante Pääbo", "1/1", "")),
                Pair("2022", "literature") to listOf(Triple("Annie Ernaux", "1/1", "")),
                Pair("2022", "peace") to listOf(
                    Triple("Ales Bialiatski", "1/3", ""),
                    Triple("Memorial", "1/3", ""),
                    Triple("Center for Civil Liberties", "1/3", "")
                )
            )

            for ((year, category, motivation) in seedPrizes) {
                val prizeId = PrizeTable.insert {
                    it[PrizeTable.awardYear] = year
                    it[PrizeTable.category] = category
                    it[PrizeTable.motivation] = motivation
                }[PrizeTable.id].value

                val key = Pair(year, category)
                laureateData[key]?.forEach { (name, portion, mot) ->
                    LaureateTable.insert {
                        it[LaureateTable.prizeId] = prizeId
                        it[fullName] = name
                        it[LaureateTable.portion] = portion
                        it[LaureateTable.motivation] = mot
                        it[portraitUrl] = ""
                    }
                }
            }
        }
    }
}
