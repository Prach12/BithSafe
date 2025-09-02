package BithSafe.git

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import BithSafe.git.data.AppDatabase
import BithSafe.git.data.models.TrustedContact
import BithSafe.git.ui.theme.BithSafeTheme
import kotlinx.coroutines.launch

class TrustedContactsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userId = intent.getIntExtra("USER_ID", -1)
        setContent {
            BithSafeTheme {
                TrustedContactsScreen(
                    onBackPressed = { onBackPressedDispatcher.onBackPressed() },
                    onAddContact = { userId ->
                        val intent = Intent(this, AddContactActivity::class.java)
                        intent.putExtra("USER_ID", userId)
                        startActivity(intent)
                    },
                    userId = userId
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrustedContactsScreen(onBackPressed: () -> Unit, onAddContact: (Int) -> Unit, userId: Int) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val coroutineScope = rememberCoroutineScope()

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFAF7B))
    )

    var contacts by remember { mutableStateOf<List<TrustedContact>>(emptyList()) }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            if(userId != -1) {
                contacts = db.trustedContactDao().getTrustedContactsForUser(userId)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trusted Contacts", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { onAddContact(userId) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Contact", tint = Color.White)
                    }
                },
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
                .padding(16.dp)
        ) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(contacts) {
                    ContactItem(contact = it)
                }
            }
        }
    }
}

@Composable
fun ContactItem(contact: TrustedContact) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_person),
                contentDescription = null,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = contact.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = contact.relation, color = Color.Gray)
                if (contact.autoShareLocation) {
                    Text(text = "Primary Contact", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                }
            }
            IconButton(onClick = { /* Handle call */ }) {
                Icon(Icons.Default.Call, contentDescription = "Call")
            }
            IconButton(onClick = { /* Handle message */ }) {
                Icon(Icons.Default.Message, contentDescription = "Message")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrustedContactsScreenPreview() {
    BithSafeTheme {
        TrustedContactsScreen(onBackPressed = {}, onAddContact = {}, userId = -1)
    }
}