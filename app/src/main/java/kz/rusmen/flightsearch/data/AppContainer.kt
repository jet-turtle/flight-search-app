package kz.rusmen.flightsearch.data

import android.content.Context
import kz.rusmen.flightsearch.data.repository.AirportRepository
import kz.rusmen.flightsearch.data.repository.FavoriteRepository
import kz.rusmen.flightsearch.data.repository.OfflineAirportRepository
import kz.rusmen.flightsearch.data.repository.OfflineFavoriteRepository

/**
 * App container for Dependency injection.
 */
interface AppContainer {
    val airportRepository: AirportRepository
    val favoriteRepository: FavoriteRepository
}

/**
 * [AppContainer] implementation that provides instance of [OfflineAirportRepository] and [OfflineFavoriteRepository]
 */
class AppDataContainer(private val context: Context) : AppContainer {
    /**
     * Implementation for [AirportRepository] and [FavoriteRepository]
     */
    override val airportRepository: AirportRepository by lazy {
        OfflineAirportRepository(FlightSearchDatabase.getDatabase(context).airportDao())
    }

    override val favoriteRepository: FavoriteRepository by lazy {
        OfflineFavoriteRepository(FlightSearchDatabase.getDatabase(context).favoriteDao())
    }
}
