package com.github.ctrlv27.bithsafe

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class EmergencyReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_EMERGENCY = "com.github.ctrlv27.bithsafe.EMERGENCY_ACTION"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_EMERGENCY -> {
                // User feedback
                Toast.makeText(context, "🚨 Emergency alert received!", Toast.LENGTH_LONG).show()

                // Log for debugging
                Log.d("EmergencyReceiver", "Emergency action received!")

                // 👉 Here you can:
                // - Send SMS to emergency contacts
                // - Trigger a loud alarm
                // - Make emergency call
                makeEmergencyCall(context)

                // Log the emergency event
                Log.i("EmergencyReceiver", "Emergency protocol activated at ${System.currentTimeMillis()}")
            }

            else -> {
                Log.w("EmergencyReceiver", "Unknown action: ${intent.action}")
            }
        }
    }

    private fun makeEmergencyCall(context: Context) {
        // This will be implemented later
        Log.d("EmergencyReceiver", "Emergency call would be made here")

        // Example: You can trigger a call to emergency number
        // val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:112"))
        // context.startActivity(callIntent)
    }
}