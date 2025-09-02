package BithSafe.git.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "incident_reports",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class IncidentReport(
    @PrimaryKey(autoGenerate = true)
    val reportId: Int = 0,
    val userId: Int,
    val incidentType: String,
    val description: String,
    val locationLat: Double,
    val locationLong: Double,
    val mediaPath: String?,
    val status: String,
    val isAnonymous: Boolean = false,
    val submittedAt: Long,
    val blockchainTxHash: String?
)