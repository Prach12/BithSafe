package BithSafe.git.data.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import BithSafe.git.data.models.Evidence

@Dao
interface EvidenceDao {
    @Insert
    suspend fun insertEvidence(evidence: Evidence)

    @Query("SELECT * FROM evidence WHERE userId = :userId")
    suspend fun getEvidenceForUser(userId: Int): List<Evidence>
}
