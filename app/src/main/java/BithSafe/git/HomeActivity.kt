package BithSafe.git

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import BithSafe.git.ui.theme.BithSafeTheme

class HomeActivity : ComponentActivity() {

    private val emergencyViewModel: EmergencyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BithSafeTheme {
                HomeScreen(
                    onSosClick = { emergencyViewModel.triggerSOS() },
                    onNavigateToMap = { startActivity(Intent(this, MapActivity::class.java)) },
                    onNavigateToTrustedContacts = { startActivity(Intent(this, TrustedContactsActivity::class.java)) }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onSosClick: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToTrustedContacts: () -> Unit
) {
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFAF7B))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Button(
            onClick = onSosClick,
            modifier = Modifier.size(200.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
        ) {
            Text("SOS", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        // Placeholder for the map preview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Live Map Preview")
            }
        }

        Button(onClick = onNavigateToTrustedContacts) {
            Text("Nearby Trusted Contacts")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeActivityPreview() {
    BithSafeTheme {
        HomeScreen({}, {}, {})
    }
}
