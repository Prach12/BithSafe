package BithSafe.git.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import BithSafe.git.data.models.Evidence
import BithSafe.git.data.models.SOSEvent
import BithSafe.git.data.models.TrustedContact
import BithSafe.git.data.models.User

@Database(entities = [User::class, Evidence::class, TrustedContact::class, SOSEvent::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun evidenceDao(): EvidenceDao
    abstract fun trustedContactDao(): TrustedContactDao
    abstract fun sosEventDao(): SOSEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bithsafe_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
