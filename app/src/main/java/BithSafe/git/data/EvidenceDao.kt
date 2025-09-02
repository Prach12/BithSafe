package BithSafe.git.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import BithSafe.git.data.models.Evidence

@Dao
interface EvidenceDao {
    @Insert
    suspend fun insert(evidence: Evidence)

    @Query("SELECT * FROM evidence WHERE userId = :userId")
    suspend fun getEvidenceForUser(userId: Int): List<Evidence>

    @Query("DELETE FROM evidence WHERE id = :evidenceId")
    suspend fun delete(evidenceId: Int)
}
