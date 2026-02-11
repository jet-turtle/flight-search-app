package kz.rusmen.flightsearch.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.rusmen.flightsearch.R

@Composable
fun FlightSearchApp(
    viewmodel: FlightSearchViewModel = viewModel(factory = FlightSearchViewModel.factory)
) {
    val uiState by viewmodel.uiState.collectAsState()
    val suggestions by viewmodel.suggestionList.collectAsState()
    val destinations by viewmodel.destinationList.collectAsState()
    val favorites by viewmodel.favoriteList.collectAsState()

    Scaffold(
        topBar = { FlightSearchTopAppBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = 0.75f,
                        stiffness = 200f
                    )
                )
        ) {
            SearchBlock(
                modifier = Modifier.padding(bottom = 4.dp),
                searchQuery = uiState.searchQuery,
                onValueChange = {
                    viewmodel.updateSelectedAirport(null)
                    viewmodel.updateSearchQuery(it)
                },
                onSearch = {}
            )
            if (uiState.searchQuery.isNotBlank() && uiState.selectedAirportUi == null) {
                SuggestionBlock(
                    suggestions = suggestions,
                    onSuggestionClick = { viewmodel.updateSelectedAirport(it) }
                )
            } else if (uiState.selectedAirportUi != null) {
                FlightBlock(
                    departAirport = uiState.selectedAirportUi!!,
                    destinations = destinations,
                    onFavoriteClick = { arriveAirport, isFavorite ->
                        viewmodel.toggleFavorite(uiState.selectedAirportUi!!, arriveAirport, isFavorite)
                    }
                )
            } else {
                FavoriteBlock(
                    favorites = favorites,
                    onFavoriteClick = { favorite -> viewmodel.deleteFavorite(favorite) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchTopAppBar() {
    TopAppBar(
        title = {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = Color.White
                )
            )
        }
    )
}

@Composable
fun SearchBlock(
    searchQuery: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    TextField(
        value = searchQuery,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(52.dp)
            .focusRequester(focusRequester),
        placeholder = {
            Text(
                text = stringResource(R.string.enter_departure_airport),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.outline_search_24),
                contentDescription = null
            )
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = {
                    onValueChange("") // clear text
                    //focusManager.clearFocus() // hide keyboard
                }) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_clear_24),
                        contentDescription = "Clear search"
                    )
                }
            }
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            onSearch()
            focusManager.clearFocus() // hide keyboard after search
        }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFD0DEFF),
            unfocusedContainerColor = Color(0xFFD0DEFF),
            disabledContainerColor = Color.LightGray,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun SuggestionBlock(
    suggestions: List<AirportUi>,
    onSuggestionClick: (AirportUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(suggestions, key = { it.id }) { suggestion ->
            AirportRow(
                airport = suggestion,
                modifier = Modifier
                    .clickable(onClick = {
                        onSuggestionClick(suggestion)
                        focusManager.clearFocus() // hide keyboard after search
                    })
            )
        }
    }
}

@Composable
fun FlightBlock(
    departAirport: AirportUi,
    destinations: List<Pair<AirportUi, Boolean>>,
    onFavoriteClick: (AirportUi, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.flights_from, departAirport.iataCode),
            modifier = Modifier.padding(bottom = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(destinations, key = { it.first.id }) { (arriveAirport, isFavorite) ->
                FlightCard(
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    departAirport = departAirport,
                    arriveAirport = arriveAirport
                )
            }
        }
    }
}

@Composable
fun FlightCard(
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: (AirportUi, Boolean) -> Unit,
    departAirport: AirportUi,
    arriveAirport: AirportUi
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onFavoriteClick(arriveAirport, isFavorite) },
        shape = RoundedCornerShape(topEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.depart),
                    style = MaterialTheme.typography.bodyMedium
                )
                AirportRow(departAirport)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.arrive),
                    style = MaterialTheme.typography.bodyMedium
                )
                AirportRow(arriveAirport)
            }
            Icon(
                painter = painterResource(id = if (isFavorite) R.drawable.star_gold_24 else R.drawable.star_grey_24),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = if (isFavorite) Color(0xFFFFD700) else Color.LightGray
            )
        }
    }
}

@Composable
fun FavoriteBlock(
    favorites: List<FavoriteUi>,
    onFavoriteClick: (FavoriteUi) -> Unit,
    modifier: Modifier = Modifier
) {
    if (favorites.isNotEmpty()) {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.favorite_routes),
                    modifier = Modifier.padding(bottom = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(favorites, key = { it.id }) { favorite ->
                FlightCard(
                    isFavorite = true,
                    onFavoriteClick = { _,_ -> onFavoriteClick(favorite) },
                    departAirport = AirportUi(
                        name = favorite.departureName,
                        iataCode = favorite.departureCode
                    ),
                    arriveAirport = AirportUi(
                        name = favorite.destinationName,
                        iataCode = favorite.destinationCode
                    )
                )
            }
        }
    }
}

@Composable
fun AirportRow(
    airport: AirportUi,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = airport.iataCode,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = airport.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
