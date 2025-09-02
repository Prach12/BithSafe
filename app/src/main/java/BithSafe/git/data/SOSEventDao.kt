package BithSafe.git.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import BithSafe.git.data.models.SOSEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface SOSEventDao {
    @Insert
    suspend fun insert(sosEvent: SOSEvent)

    @Query("SELECT * FROM sos_events WHERE userId = :userId ORDER BY activatedAt DESC")
    fun getSOSEventsForUser(userId: Int): Flow<List<SOSEvent>>
}
