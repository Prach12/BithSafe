package BithSafe.git.data

import androidx.room.Dao
import androidx.room.Insert
import BithSafe.git.data.models.IncidentReport

@Dao
interface IncidentReportDao {
    @Insert
    suspend fun insertIncidentReport(incidentReport: IncidentReport)
}