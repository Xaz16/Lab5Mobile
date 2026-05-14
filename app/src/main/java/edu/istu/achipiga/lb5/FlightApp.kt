package edu.istu.achipiga.lb5

import android.app.Application
import androidx.room.Room
import edu.istu.achipiga.lb5.data.local.AppDatabase
import edu.istu.achipiga.lb5.data.local.SearchPreferences
import edu.istu.achipiga.lb5.data.repository.FlightSearchRepositoryImpl
import edu.istu.achipiga.lb5.domain.repository.FlightSearchRepository

class FlightApp : Application() {

    lateinit var repository: FlightSearchRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "lb5_flight_search.db",
        )
            .createFromAsset("flight_search.db")
            .fallbackToDestructiveMigration()
            .build()
        val prefs = SearchPreferences(applicationContext)
        repository = FlightSearchRepositoryImpl(
            db.airportDao(),
            db.favoriteDao(),
            prefs,
        )
    }
}
