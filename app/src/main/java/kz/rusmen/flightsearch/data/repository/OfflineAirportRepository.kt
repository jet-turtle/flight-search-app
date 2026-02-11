package kz.rusmen.flightsearch.data.repository

import kotlinx.coroutines.flow.Flow
import kz.rusmen.flightsearch.data.dao.AirportDao
import kz.rusmen.flightsearch.data.entity.Airport

class OfflineAirportRepository(private val airportDao: AirportDao) : AirportRepository {
    override fun getAirportsByQueryStream(query: String): Flow<List<Airport>> = airportDao.getAirportsByQuery(query)

    override fun getAllAirportsStream(): Flow<List<Airport>> = airportDao.getAllAirports()

    override fun getAirportByIdStream(id: Int): Flow<Airport?> = airportDao.getAirportById(id)

    override fun getAirportByCodeStream(code: String): Flow<Airport?> = airportDao.getAirportByCode(code)
}
