package kz.rusmen.flightsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kz.rusmen.flightsearch.ui.FlightSearchApp
import kz.rusmen.flightsearch.ui.FlightSearchViewModel
import kz.rusmen.flightsearch.ui.theme.FlightSearchTheme

class MainActivity : ComponentActivity() {

    private  val viewModel: FlightSearchViewModel by viewModels {
        FlightSearchViewModel.factory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlightSearchTheme {
                FlightSearchApp()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.saveSearchQueryDataStore()
    }
}
