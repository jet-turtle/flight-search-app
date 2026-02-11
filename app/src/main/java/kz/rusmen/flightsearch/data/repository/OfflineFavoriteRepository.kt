package kz.rusmen.flightsearch.data.repository

import kotlinx.coroutines.flow.Flow
import kz.rusmen.flightsearch.data.dao.FavoriteDao
import kz.rusmen.flightsearch.data.entity.Favorite

class OfflineFavoriteRepository(private val favoriteDao: FavoriteDao) : FavoriteRepository {
    override fun getAllFavoritesStream(): Flow<List<Favorite>> = favoriteDao.getAllFavorites()

    override suspend fun insertFavorite(favorite: Favorite) = favoriteDao.insertFavorite(favorite)

    override suspend fun deleteFavorite(favorite: Favorite) = favoriteDao.deleteFavorite(favorite)

    override suspend fun deleteFavoriteByCodes(departureCode: String, destinationCode: String) =
        favoriteDao.deleteFavoriteByCodes(departureCode, destinationCode)
}
