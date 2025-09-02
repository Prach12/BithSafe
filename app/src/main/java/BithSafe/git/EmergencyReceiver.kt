package BithSafe.git

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.telephony.SmsManager
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import BithSafe.git.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EmergencyReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_EMERGENCY = "BithSafe.git.EMERGENCY_ACTION"
    }

    private var audioRecorder: AudioRecorder? = null

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_EMERGENCY -> {
                // User feedback
                Toast.makeText(context, "🚨 Emergency alert received!", Toast.LENGTH_LONG).show()

                // Vibrate
                vibrate(context)

                // Log for debugging
                Log.d("EmergencyReceiver", "Emergency action received!")

                // Start audio recording
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    audioRecorder = AudioRecorder(context)
                    audioRecorder?.startRecording()
                    Log.d("EmergencyReceiver", "Audio recording started")
                } else {
                    Log.w("EmergencyReceiver", "RECORD_AUDIO permission not granted.")
                }

                // Get the first trusted contact and make a call
                CoroutineScope(Dispatchers.IO).launch {
                    val trustedContactDao = AppDatabase.getDatabase(context).trustedContactDao()
                    val contacts = trustedContactDao.getTrustedContactsForUser(1) // Assuming userId is 1
                    if (contacts.isNotEmpty()) {
                        val firstContact = contacts[0]
                        makeEmergencyCall(context, firstContact.phoneNumber)
                    } else {
                        Log.w("EmergencyReceiver", "No trusted contacts found.")
                    }
                }

                sendEmergencySms(context)

                // Log the emergency event
                Log.i("EmergencyReceiver", "Emergency protocol activated at ${System.currentTimeMillis()}")
            }

            else -> {
                Log.w("EmergencyReceiver", "Unknown action: ${intent.action}")
            }
        }
    }

    private fun makeEmergencyCall(context: Context, phoneNumber: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            val callIntent = Intent(Intent.ACTION_CALL)
            callIntent.data = Uri.parse("tel:$phoneNumber")
            callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(callIntent)
                Log.d("EmergencyReceiver", "Emergency call initiated to $phoneNumber")
            } catch (e: SecurityException) {
                Log.e("EmergencyReceiver", "Could not initiate emergency call", e)
            }
        } else {
            Log.w("EmergencyReceiver", "CALL_PHONE permission not granted.")
        }
    }

    private fun sendEmergencySms(context: Context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            val location = LocationService.currentLocation
            val message = if (location != null) {
                "I need help! My current location is: https://www.google.com/maps/search/?api=1&query=${location.latitude},${location.longitude}"
            } else {
                "I need help! Location not available."
            }

            try {
                val smsManager = SmsManager.getDefault()
                // Replace with a real emergency contact number
                val emergencyContact = "555-555-5555"
                smsManager.sendTextMessage(emergencyContact, null, message, null, null)
                Log.d("EmergencyReceiver", "Emergency SMS sent to $emergencyContact")
                Toast.makeText(context, "Emergency SMS sent!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("EmergencyReceiver", "SMS could not be sent.", e)
                Toast.makeText(context, "SMS could not be sent.", Toast.LENGTH_LONG).show()
            }
        } else {
            Log.w("EmergencyReceiver", "SEND_SMS permission not granted.")
            Toast.makeText(context, "SEND_SMS permission not granted.", Toast.LENGTH_LONG).show()
        }
    }

    private fun vibrate(context: Context) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val vibrationEffect = VibrationEffect.createWaveform(longArrayOf(0, 1000, 500, 1000), 0)
                vibrator.vibrate(vibrationEffect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 1000, 500, 1000), 0)
            }
        }
    }
}