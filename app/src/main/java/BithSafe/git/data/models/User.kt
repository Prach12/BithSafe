package BithSafe.git.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val passwordHash: String,
    val gender: String? = null,
    val dateOfBirth: String? = null,
    val safetyStatus: String = "Safe",
    val profilePhotoUrl: String?,
    val bloodGroup: String?,
    val allergies: String?,
    val medicalInfo: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)