package BithSafe.git

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import BithSafe.git.data.AppDatabase
import BithSafe.git.data.models.TrustedContact
import BithSafe.git.ui.theme.BithSafeTheme
import kotlinx.coroutines.launch

class AddContactActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BithSafeTheme {
                val userId = intent.getIntExtra("USER_ID", -1)
                AddContactScreen(userId = userId) { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactScreen(userId: Int, onContactSaved: () -> Unit) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var autoShareLocation by remember { mutableStateOf(false) }
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFAF7B))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Trusted Contact", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = relation, onValueChange = { relation = it }, label = { Text("Relation") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = autoShareLocation, onCheckedChange = { autoShareLocation = it })
                Text(text = "Make Primary Contact (Auto-Share Location)", color = Color.White)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                coroutineScope.launch {
                    if (userId != -1) {
                        val newContact = TrustedContact(userId = userId, name = name, relation = relation, phoneNumber = phoneNumber, autoShareLocation = autoShareLocation)
                        db.trustedContactDao().insertTrustedContact(newContact)
                        Toast.makeText(context, "Contact saved successfully", Toast.LENGTH_SHORT).show()
                        onContactSaved()
                    } else {
                        Toast.makeText(context, "Could not save contact. User not found.", Toast.LENGTH_SHORT).show()
                    }
                }
            }) {
                Text("Save Contact")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddContactScreenPreview() {
    BithSafeTheme {
        AddContactScreen(userId = 1) {}
    }
}
