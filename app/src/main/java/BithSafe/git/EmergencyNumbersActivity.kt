package BithSafe.git

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import BithSafe.git.ui.theme.BithSafeTheme
import com.google.android.gms.location.LocationServices
import java.util.Locale

data class EmergencyContact(
    val state: String,
    val police: String,
    val fire: String,
    val ambulance: String,
    val womenHelpline: String
)

class EmergencyNumbersActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BithSafeTheme {
                EmergencyNumbersScreen()
            }
        }
    }
}

@Composable
fun EmergencyNumbersScreen() {
    val context = LocalContext.current
    var currentState by remember { mutableStateOf<String?>(null) }
    val emergencyContacts = remember {
        listOf(
            EmergencyContact("National Women Helpline", "", "", "", "181"),
            EmergencyContact("Andhra Pradesh", "100", "101", "108", "1091"),
            EmergencyContact("Arunachal Pradesh", "100", "101", "108", "1091"),
            EmergencyContact("Assam", "100", "101", "108", "1091"),
            EmergencyContact("Bihar", "100", "101", "108", "1091"),
            EmergencyContact("Chhattisgarh", "100", "101", "108", "1091"),
            EmergencyContact("Goa", "100", "101", "108", "1091"),
            EmergencyContact("Gujarat", "100", "101", "108", "1091"),
            EmergencyContact("Haryana", "112", "101", "108", "1091"),
            EmergencyContact("Himachal Pradesh", "112", "101", "108", "1091"),
            EmergencyContact("Jharkhand", "100", "101", "108", "1091"),
            EmergencyContact("Karnataka", "112", "101", "108", "1091"),
            EmergencyContact("Kerala", "112", "101", "108", "1091"),
            EmergencyContact("Madhya Pradesh", "100", "101", "108", "1091"),
            EmergencyContact("Maharashtra", "112", "101", "108", "1091"),
            EmergencyContact("Manipur", "100", "101", "108", "1091"),
            EmergencyContact("Meghalaya", "100", "101", "108", "1091"),
            EmergencyContact("Mizoram", "100", "101", "108", "1091"),
            EmergencyContact("Nagaland", "100", "101", "108", "1091"),
            EmergencyContact("Odisha", "100", "101", "108", "1091"),
            EmergencyContact("Punjab", "112", "101", "108", "1091"),
            EmergencyContact("Rajasthan", "100", "101", "108", "1091"),
            EmergencyContact("Sikkim", "100", "101", "108", "1091"),
            EmergencyContact("Tamil Nadu", "112", "101", "108", "1091"),
            EmergencyContact("Telangana", "100", "101", "108", "1091"),
            EmergencyContact("Tripura", "100", "101", "108", "1091"),
            EmergencyContact("Uttar Pradesh", "112", "101", "108", "1091"),
            EmergencyContact("Uttarakhand", "112", "101", "108", "1091"),
            EmergencyContact("West Bengal", "100", "101", "108", "1091"),
            EmergencyContact("Andaman and Nicobar Islands", "100", "101", "108", "1091"),
            EmergencyContact("Chandigarh", "112", "101", "108", "1091"),
            EmergencyContact("Dadra and Nagar Haveli and Daman and Diu", "112", "101", "108", "1091"),
            EmergencyContact("Delhi", "112", "101", "108", "1091"),
            EmergencyContact("Jammu and Kashmir", "112", "101", "108", "1091"),
            EmergencyContact("Ladakh", "112", "101", "108", "1091"),
            EmergencyContact("Lakshadweep", "100", "101", "108", "1091"),
            EmergencyContact("Puducherry", "112", "101", "108", "1091")
        )
    }
    val sortedContacts = remember(currentState) {
        if (currentState != null) {
            emergencyContacts.sortedBy { it.state != currentState }
        } else {
            emergencyContacts
        }
    }

    LaunchedEffect(Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                            if (addresses.isNotEmpty()) {
                                currentState = addresses[0].adminArea
                            }
                        }
                    } else {
                        try {
                            @Suppress("DEPRECATION")
                            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                            if (addresses?.isNotEmpty() == true) {
                                currentState = addresses[0].adminArea
                            }
                        } catch (e: Exception) {
                            // Handle exception
                        }
                    }
                }
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("National & State Emergency Numbers", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
        }
        items(sortedContacts) { contact ->
            Text(contact.state, fontWeight = if (contact.state == currentState) FontWeight.ExtraBold else FontWeight.Bold)
            if (contact.police.isNotEmpty()) {
                Text("Police: ${contact.police}", modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.police}"))) })
            }
            if (contact.fire.isNotEmpty()) {
                Text("Fire: ${contact.fire}", modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.fire}"))) })
            }
            if (contact.ambulance.isNotEmpty()) {
                Text("Ambulance: ${contact.ambulance}", modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.ambulance}"))) })
            }
            if (contact.womenHelpline.isNotEmpty()) {
                Text("Women Helpline: ${contact.womenHelpline}", modifier = Modifier
                    .padding(top = 4.dp, bottom = 8.dp)
                    .clickable { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.womenHelpline}"))) })
            }
            Divider()
        }
    }
}