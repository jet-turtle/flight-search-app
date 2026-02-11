package kz.rusmen.flightsearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Query
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.rusmen.flightsearch.FlightSearchApplication
import kz.rusmen.flightsearch.data.entity.Favorite
import kz.rusmen.flightsearch.data.repository.AirportRepository
import kz.rusmen.flightsearch.data.repository.FavoriteRepository
import kz.rusmen.flightsearch.data.repository.UserPreferencesRepository

class FlightSearchViewModel(
    private val airportRepository: AirportRepository,
    private val favoriteRepository: FavoriteRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FlightSearchUiState())
    val uiState = _uiState.asStateFlow()

    init {
        userPreferencesRepository.searchQuery
            .take(1)
            .onEach { savedQuery ->
                _uiState.update { it.copy(searchQuery = savedQuery) }
            }.launchIn(viewModelScope)
    }

//    val searchQuery: StateFlow<String> = userPreferencesRepository.searchQuery
//        .stateIn(
//            scope = viewModelScope,
//            started = SharingStarted.WhileSubscribed(5_000),
//            initialValue = ""
//        )

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun saveSearchQueryDataStore() {
        viewModelScope.launch {
            userPreferencesRepository.saveQueryPreference(_uiState.value.searchQuery)
        }
    }

    fun updateSelectedAirport(airport: AirportUi?) {
        _uiState.update { it.copy(
            selectedAirportUi = airport,
            searchQuery = airport?.iataCode ?: ""
        ) }
    }

    fun deleteFavorite(favorite: FavoriteUi) {
        viewModelScope.launch {
            favoriteRepository.deleteFavoriteByCodes(favorite.departureCode, favorite.destinationCode)
        }
    }

    fun toggleFavorite(depart: AirportUi, arrive: AirportUi, isCurrentlyFavorite: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyFavorite) {
                favoriteRepository.deleteFavoriteByCodes(depart.iataCode, arrive.iataCode)
            } else {
                favoriteRepository.insertFavorite(
                    Favorite(
                        id = 0,
                        departureCode = depart.iataCode,
                        destinationCode = arrive.iataCode
                    )
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val suggestionList: StateFlow<List<AirportUi>> = _uiState
        .map { it.searchQuery }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                airportRepository.getAirportsByQueryStream(query)
                    .map { list -> list.map { it.toAirportUi() } }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allAirportList: StateFlow<List<AirportUi>> = airportRepository.getAllAirportsStream()
        .map { list -> list.map { it.toAirportUi() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val destinationList: StateFlow<List<Pair<AirportUi, Boolean>>> = _uiState
        .map { it.selectedAirportUi }
        .distinctUntilChanged()
        .flatMapLatest { selectedAirport ->
            if (selectedAirport == null) {
                flowOf(emptyList())
            } else {
                allAirportList.combine(favoriteRepository.getAllFavoritesStream()) { airports, favorites ->
                    airports
                        .filter { it.id != selectedAirport.id }
                        .map { airport ->
                            val isFavorite = favorites.any {
                                it.departureCode == selectedAirport.iataCode &&
                                        it.destinationCode == airport.iataCode
                            }
                            airport to isFavorite
                        }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val favoriteList: StateFlow<List<FavoriteUi>> = favoriteRepository.getAllFavoritesStream()
        .combine(airportRepository.getAllAirportsStream()) { favorites, airports ->
            favorites.map { it.toFavoriteUi(airports) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    companion object {
        val factory : ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FlightSearchApplication)
                val airportRepository = application.container.airportRepository
                val favoriteRepository = application.container.favoriteRepository
                val userPreferencesRepository = application.userPreferencesRepository
                FlightSearchViewModel(
                    airportRepository = airportRepository,
                    favoriteRepository = favoriteRepository,
                    userPreferencesRepository = userPreferencesRepository
                )
            }
        }
    }
}
