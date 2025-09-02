package BithSafe.git.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import BithSafe.git.data.models.TrustedContact

@Dao
interface TrustedContactDao {
    @Insert
    suspend fun insertTrustedContact(trustedContact: TrustedContact)

    @Query("SELECT * FROM trusted_contacts WHERE userId = :userId")
    suspend fun getTrustedContactsForUser(userId: Int): List<TrustedContact>
}