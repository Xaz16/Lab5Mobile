package edu.istu.achipiga.lb5.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import edu.istu.achipiga.lb5.data.local.entity.AirportEntity
import edu.istu.achipiga.lb5.data.local.entity.FavoriteEntity

@Database(
    entities = [
        AirportEntity::class,
        FavoriteEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun airportDao(): AirportDao

    abstract fun favoriteDao(): FavoriteDao
}
