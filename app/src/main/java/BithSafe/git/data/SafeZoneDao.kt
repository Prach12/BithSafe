package BithSafe.git.data

import androidx.room.Dao
import androidx.room.Insert
import BithSafe.git.data.models.SafeZone

@Dao
interface SafeZoneDao {
    @Insert
    suspend fun insertSafeZone(safeZone: SafeZone)
}