package kz.rusmen.flightsearch.data.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kz.rusmen.flightsearch.data.entity.Airport

@Dao
interface AirportDao {
    @Query("SELECT * FROM airport " +
            "WHERE LOWER(name) LIKE '%' || :query || '%' " +
            "OR LOWER(iata_code) LIKE '%' || :query || '%' " +
            "ORDER BY passengers DESC")
    fun getAirportsByQuery(query: String): Flow<List<Airport>>

    @Query("SELECT * FROM airport ORDER BY passengers DESC")
    fun getAllAirports(): Flow<List<Airport>>

    @Query("SELECT * FROM airport WHERE id = :id LIMIT 1")
    fun getAirportById(id: Int): Flow<Airport?>

    @Query("SELECT * FROM airport WHERE iata_code = :code LIMIT 1")
    fun getAirportByCode(code: String): Flow<Airport?>
}
