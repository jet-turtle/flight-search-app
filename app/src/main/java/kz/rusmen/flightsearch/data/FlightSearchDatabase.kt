package kz.rusmen.flightsearch.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kz.rusmen.flightsearch.data.dao.AirportDao
import kz.rusmen.flightsearch.data.dao.FavoriteDao
import kz.rusmen.flightsearch.data.entity.Airport
import kz.rusmen.flightsearch.data.entity.Favorite

@Database(
    entities = [
        Airport::class,
        Favorite::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FlightSearchDatabase : RoomDatabase() {

    abstract fun airportDao(): AirportDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var Instance: FlightSearchDatabase? = null

        fun getDatabase(context: Context): FlightSearchDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    FlightSearchDatabase::class.java,
                    "flight_search_database"
                )
                    .createFromAsset("flight_search.db")
                    //.fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
