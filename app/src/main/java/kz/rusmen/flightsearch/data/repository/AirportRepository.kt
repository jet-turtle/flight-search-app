package kz.rusmen.flightsearch.data.repository

import kotlinx.coroutines.flow.Flow
import kz.rusmen.flightsearch.data.entity.Airport

interface AirportRepository {
    fun getAirportsByQueryStream(query: String): Flow<List<Airport>>

    fun getAllAirportsStream(): Flow<List<Airport>>

    fun getAirportByIdStream(id: Int): Flow<Airport?>

    fun getAirportByCodeStream(code: String): Flow<Airport?>
}
