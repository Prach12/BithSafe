package BithSafe.git

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import BithSafe.git.data.AppDatabase
import BithSafe.git.data.models.SOSEvent
import kotlinx.coroutines.launch

class EmergencyViewModel(application: Application) : AndroidViewModel(application) {

    private val sosEventDao = AppDatabase.getDatabase(application).sosEventDao()

    fun triggerSOS() {
        // Get the application context
        val context = getApplication<Application>().applicationContext

        // Get location
        val location = LocationService.currentLocation

        // Create the SOSEvent
        val sosEvent = SOSEvent(
            userId = 1, // Placeholder for actual user ID
            activatedAt = System.currentTimeMillis(),
            locationLat = location?.latitude,
            locationLong = location?.longitude
        )

        // Save the event to the local database
        viewModelScope.launch {
            sosEventDao.insert(sosEvent)
            // Optionally, show a toast message that the event was recorded
            Toast.makeText(context, "SOS event recorded.", Toast.LENGTH_SHORT).show()
        }

        // Also trigger the existing alert functionality
        sendEmergencyAlert(context, "Emergency! I need help at:")
    }

    fun sendEmergencyAlert(context: Context, message: String) {
        val location = LocationService.currentLocation
        val fullMessage = if (location != null) {
            // Create a clickable Google Maps link for the recipient
            "$message https://www.google.com/maps/search/?api=1&query=${location.latitude},${location.longitude}"
        } else {
            "$message Location not available"
        }

        // Make a phone call to an emergency number
        val callIntent = Intent(Intent.ACTION_CALL).apply {
            data = Uri.parse("tel:112") // Standard emergency number in many regions
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            // Add NEW_TASK_FLAG because we are calling from a non-Activity context
            callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(callIntent)
        }

        // Send an SMS to a trusted contact
        try {
            // IMPORTANT: This should be replaced with a real emergency contact number from user settings
            val trustedContactNumber = "555-555-5555" // Placeholder
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(trustedContactNumber, null, fullMessage, null, null)
            Toast.makeText(context, "Emergency SMS sent!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "SMS could not be sent.", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }

        Toast.makeText(context, "Emergency alert activated!", Toast.LENGTH_LONG).show()
    }
}
