package edu.istu.achipiga.lb5.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import edu.istu.achipiga.lb5.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite ORDER BY id DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Insert
    suspend fun insert(entity: FavoriteEntity): Long

    @Query("DELETE FROM favorite WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM favorite WHERE departure_code = :dep AND destination_code = :dest")
    suspend fun deleteByRoute(dep: String, dest: String): Int

    @Query("SELECT COUNT(*) FROM favorite WHERE departure_code = :dep AND destination_code = :dest")
    suspend fun countByRoute(dep: String, dest: String): Int
}
