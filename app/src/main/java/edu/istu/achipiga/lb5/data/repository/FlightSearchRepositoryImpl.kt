package edu.istu.achipiga.lb5.data.repository

import edu.istu.achipiga.lb5.data.local.AirportDao
import edu.istu.achipiga.lb5.data.local.FavoriteDao
import edu.istu.achipiga.lb5.data.local.SearchPreferences
import edu.istu.achipiga.lb5.data.local.entity.AirportEntity
import edu.istu.achipiga.lb5.data.local.entity.FavoriteEntity
import edu.istu.achipiga.lb5.domain.model.Airport
import edu.istu.achipiga.lb5.domain.model.FavoriteRoute
import edu.istu.achipiga.lb5.domain.model.Flight
import edu.istu.achipiga.lb5.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FlightSearchRepositoryImpl(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao,
    private val searchPreferences: SearchPreferences,
) : FlightSearchRepository {

    override fun observeAllAirports(): Flow<List<Airport>> {
        return airportDao.observeAllAirports().map { list -> list.map { it.toDomain() } }
    }

    override fun searchAirports(query: String): Flow<List<Airport>> {
        val q = sanitize(query)
        if (q.isBlank()) {
            return flowOf(emptyList())
        }
        return airportDao.observeAirportSearch(q).map { list -> list.map { it.toDomain() } }
    }

    override fun observeFlightsFrom(departureIata: String): Flow<List<Flight>> {
        return airportDao.observeFlightsFrom(departureIata).map { rows ->
            rows.map { row ->
                Flight(
                    departureAirportId = row.departureAirportId,
                    arrivalAirportId = row.arrivalAirportId,
                    departureIata = row.departureIata,
                    departureName = row.departureName,
                    arrivalIata = row.arrivalIata,
                    arrivalName = row.arrivalName,
                    flightNumber = row.flightNumber,
                    isFavorite = row.isFavorite != 0,
                )
            }
        }
    }

    override fun observeFavorites(): Flow<List<FavoriteRoute>> {
        return favoriteDao.observeAll().map { list ->
            list.map { FavoriteRoute(it.id, it.departureCode, it.destinationCode) }
        }
    }

    override suspend fun findAirportForSearchInput(input: String): Airport? {
        val t = input.trim()
        if (t.isEmpty()) return null

        val beforeDelimiter = t.split(Regex("""\s*[—–\-]\s*""")).firstOrNull()?.trim().orEmpty()
        val headIata = beforeDelimiter.take(3)
        if (headIata.length == 3 && headIata.all { it.isLetter() }) {
            airportDao.getByIata(headIata)?.let { return it.toDomain() }
        }

        val firstWord = t.split(Regex("\\s+")).firstOrNull().orEmpty()
        if (firstWord.length >= 3) {
            val maybeIata = firstWord.take(3)
            if (maybeIata.all { it.isLetter() }) {
                airportDao.getByIata(maybeIata)?.let { return it.toDomain() }
            }
        }

        return airportDao.searchFirst(sanitize(t))?.toDomain()
    }

    override suspend fun getAirportByIata(iata: String): Airport? {
        return airportDao.getByIata(iata.trim())?.toDomain()
    }

    override suspend fun toggleFavorite(departureIata: String, arrivalIata: String) {
        val dep = departureIata.trim()
        val arr = arrivalIata.trim()
        if (favoriteDao.countByRoute(dep, arr) > 0) {
            favoriteDao.deleteByRoute(dep, arr)
        } else {
            favoriteDao.insert(FavoriteEntity(departureCode = dep, destinationCode = arr))
        }
    }

    override suspend fun removeFavoriteById(id: Long) {
        favoriteDao.deleteById(id)
    }

    override fun lastSavedDepartureIata(): Flow<String?> = searchPreferences.lastSavedDepartureIata()

    override suspend fun saveLastDepartureIata(iata: String?) {
        searchPreferences.saveLastDepartureIata(iata)
    }

    private fun sanitize(raw: String): String {
        return raw.replace("%", "").replace("_", "")
    }

    private fun AirportEntity.toDomain() = Airport(
        id = id,
        name = name,
        iataCode = iataCode,
        passengers = passengers,
    )
}
