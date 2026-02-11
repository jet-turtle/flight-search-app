package kz.rusmen.flightsearch.ui

import kz.rusmen.flightsearch.data.entity.Airport
import kz.rusmen.flightsearch.data.entity.Favorite

data class FlightSearchUiState(
    val searchQuery: String = "",
    val selectedAirportUi: AirportUi? = null,
    val airportList: List<AirportUi> = emptyList(),
    val favoriteList: List<FavoriteUi> = emptyList()
)

data class AirportUi(
    val id: Int = 0,
    val name: String = "",
    val iataCode: String = "",
    val passengers: Int = 0
)

data class FavoriteUi(
    val id: Int = 0,
    val departureName: String = "",
    val departureCode: String = "",
    val destinationName: String = "",
    val destinationCode: String = ""
)

fun Airport.toAirportUi() = AirportUi(
    id = id,
    name = name,
    iataCode = iataCode,
    passengers = passengers
)

fun Favorite.toFavoriteUi(allAirports: List<Airport>) = FavoriteUi(
    id = id,
    departureName = allAirports.find { it.iataCode == departureCode }?.name ?: "",
    departureCode = departureCode,
    destinationName = allAirports.find { it.iataCode == destinationCode }?.name ?: "",
    destinationCode = destinationCode
)
