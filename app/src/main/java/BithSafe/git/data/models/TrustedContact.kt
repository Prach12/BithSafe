package BithSafe.git.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trusted_contacts",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class TrustedContact(
    @PrimaryKey(autoGenerate = true)
    val contactId: Int = 0,
    val userId: Int,
    val name: String,
    val phoneNumber: String,
    val relation: String,
    val photoUrl: String? = null,
    val autoShareLocation: Boolean = false,
    val isActive: Boolean = true
)