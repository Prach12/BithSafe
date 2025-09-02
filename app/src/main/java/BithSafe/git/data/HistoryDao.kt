package BithSafe.git.data

import androidx.room.Dao
import androidx.room.Insert
import BithSafe.git.data.models.History

@Dao
interface HistoryDao {
    @Insert
    suspend fun insertHistory(history: History)
}