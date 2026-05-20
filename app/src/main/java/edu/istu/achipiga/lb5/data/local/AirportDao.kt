package edu.istu.achipiga.lb5.data.local

import androidx.room.Dao
import androidx.room.Query
import edu.istu.achipiga.lb5.data.local.entity.AirportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    @Query("SELECT * FROM airport ORDER BY passengers DESC")
    fun observeAllAirports(): Flow<List<AirportEntity>>

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%' COLLATE NOCASE
           OR name LIKE '%' || :query || '%' COLLATE NOCASE
        ORDER BY passengers DESC
        """,
    )
    fun observeAirportSearch(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE UPPER(iata_code) = UPPER(:iata) LIMIT 1")
    suspend fun getByIata(iata: String): AirportEntity?

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%' COLLATE NOCASE
           OR name LIKE '%' || :query || '%' COLLATE NOCASE
        ORDER BY passengers DESC
        LIMIT 1
        """,
    )
    suspend fun searchFirst(query: String): AirportEntity?

    @Query(
        """
        SELECT
            a1.id AS departureAirportId,
            a2.id AS arrivalAirportId,
            a1.iata_code AS departureIata,
            a1.name AS departureName,
            a2.iata_code AS arrivalIata,
            a2.name AS arrivalName,
            (a1.iata_code || '-' || a2.iata_code) AS flightNumber,
            CASE WHEN f.id IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM airport a1
        INNER JOIN airport a2 ON a1.id != a2.id
        LEFT JOIN favorite f ON f.departure_code = a1.iata_code AND f.destination_code = a2.iata_code
        WHERE a1.iata_code = :departureIata
        ORDER BY a2.passengers DESC
        """,
    )
    fun observeFlightsFrom(departureIata: String): Flow<List<FlightRow>>
}
