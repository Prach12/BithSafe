package BithSafe.git.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sos_events")
data class SOSEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val activatedAt: Long,
    var cancelled: Boolean = false,
    val locationLat: Double? = null,
    val locationLong: Double? = null,
    val flashlightUsed: Boolean? = null,
    val sirenUsed: Boolean? = null,
    val recordingPath: String? = null,
    val blockchainTxHash: String? = null
)
