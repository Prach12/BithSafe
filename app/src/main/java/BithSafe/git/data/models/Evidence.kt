package BithSafe.git.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evidence")
data class Evidence(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val fileName: String,
    val fileUri: String,
    val encryptionKey: String
)
