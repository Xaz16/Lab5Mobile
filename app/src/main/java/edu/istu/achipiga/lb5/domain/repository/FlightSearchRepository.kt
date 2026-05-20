package edu.istu.achipiga.lb5.domain.repository

import edu.istu.achipiga.lb5.domain.model.Airport
import edu.istu.achipiga.lb5.domain.model.FavoriteRoute
import edu.istu.achipiga.lb5.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun observeAllAirports(): Flow<List<Airport>>

    fun searchAirports(query: String): Flow<List<Airport>>
    fun observeFlightsFrom(departureIata: String): Flow<List<Flight>>
    fun observeFavorites(): Flow<List<FavoriteRoute>>
    suspend fun findAirportForSearchInput(input: String): Airport?
    suspend fun getAirportByIata(iata: String): Airport?
    suspend fun toggleFavorite(departureIata: String, arrivalIata: String)
    suspend fun removeFavoriteById(id: Long)
    fun lastSavedDepartureIata(): Flow<String?>
    suspend fun saveLastDepartureIata(iata: String?)
}
