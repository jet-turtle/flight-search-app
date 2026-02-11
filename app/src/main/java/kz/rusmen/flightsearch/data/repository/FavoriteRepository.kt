package kz.rusmen.flightsearch.data.repository

import kotlinx.coroutines.flow.Flow
import kz.rusmen.flightsearch.data.entity.Favorite

interface FavoriteRepository {
    fun getAllFavoritesStream(): Flow<List<Favorite>>

    suspend fun insertFavorite(favorite: Favorite)

    suspend fun deleteFavorite(favorite: Favorite)

    suspend fun deleteFavoriteByCodes(departureCode: String, destinationCode: String)
}
