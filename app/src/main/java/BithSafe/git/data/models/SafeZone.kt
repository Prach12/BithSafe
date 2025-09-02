package BithSafe.git.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "safe_zones")
data class SafeZone(
    @PrimaryKey(autoGenerate = true)
    val zoneId: Int = 0,
    val name: String,
    val type: String,
    val address: String,
    val contactNumber: String,
    val latitude: Double,
    val longitude: Double,
    val isOpen24x7: Boolean,
    val openNow: Boolean
)