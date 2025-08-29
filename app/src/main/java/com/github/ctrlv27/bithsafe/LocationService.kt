package com.github.ctrlv27.bithsafe

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class LocationService : Service() {

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("LocationService", "Service started - Location tracking activated")
        // Implement your location tracking logic here
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("LocationService", "Service created")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("LocationService", "Service destroyed")
    }
}