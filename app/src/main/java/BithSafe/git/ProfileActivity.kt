package BithSafe.git

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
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
import BithSafe.git.data.models.Evidence
import BithSafe.git.data.models.User
import BithSafe.git.ui.theme.BithSafeTheme
import BithSafe.git.utils.BlockchainUtils
import BithSafe.git.utils.EncryptionUtils
import coil.compose.AsyncImage
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.crypto.SecretKey

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BithSafeTheme {
                ProfileScreen(
                    onNavigateToTrustedContacts = {
                        startActivity(Intent(this, TrustedContactsActivity::class.java))
                    },
                    onNavigateToEditProfile = { userId ->
                        val intent = Intent(this, EditProfileActivity::class.java)
                        intent.putExtra("USER_ID", userId)
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onNavigateToTrustedContacts: () -> Unit, onNavigateToEditProfile: (Int) -> Unit) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val coroutineScope = rememberCoroutineScope()
    val auth = Firebase.auth
    val storage = Firebase.storage

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFAF7B))
    )

    var user by remember { mutableStateOf<User?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) {
        imageUri = it
    }

    LaunchedEffect(Unit) {
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            val userEmail = firebaseUser.email
            if (userEmail != null) {
                user = db.userDao().getUserByEmail(userEmail)
                user?.let {
                    it.profilePhotoUrl?.let { imageUri = Uri.parse(it) }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = Color.White) },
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
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .clickable { launcher.launch("image/*") },
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(id = R.drawable.ic_person),
                            error = painterResource(id = R.drawable.ic_person)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = user?.fullName ?: "", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text(text = user?.phoneNumber ?: "", color = Color.Gray)
                            Text(text = user?.email ?: "", color = Color.Gray)
                        }
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            modifier = Modifier.clickable { user?.let { onNavigateToEditProfile(it.userId) } }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Emergency Medical Info", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        Text(text = "Blood group", modifier = Modifier.weight(1f))
                        Text(text = user?.bloodGroup ?: "", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        Text(text = "Allergies", modifier = Modifier.weight(1f))
                        Text(text = user?.allergies ?: "", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToTrustedContacts() },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Trusted Contacts", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Row {
                        Image(
                            painter = painterResource(id = R.drawable.ic_person),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_person),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_person),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingItem(title = "Notifications", icon = R.drawable.ic_notifications, showSwitch = true)
                    SettingItem(title = "Privacy", icon = R.drawable.ic_privacy)
                    SettingItem(title = "Language", icon = R.drawable.ic_language)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { 
                coroutineScope.launch {
                    val key = EncryptionUtils.generateKey()
                    val evidenceDao = db.evidenceDao()
                    val evidence = Evidence(
                        userId = user!!.userId, 
                        fileName = "test.txt", 
                        fileUri = "", 
                        encryptionKey = Base64.encodeToString(key.encoded, Base64.DEFAULT)
                    )
                    evidenceDao.insert(evidence)

                    val storageRef = storage.reference
                    val fileRef = storageRef.child("evidence/${user!!.userId}/test.txt")

                    val data = "This is a test file".toByteArray()
                    val encryptedData = EncryptionUtils.encrypt(data, key)

                    fileRef.putBytes(encryptedData).await()

                    val block = BlockchainUtils.addBlock("evidence/${user!!.userId}/test.txt")
                    Log.d("BLOCKCHAIN", "Block added: $block")
                }
            }) {
                Text("Upload Evidence")
            }
        }
    }
}

@Composable
fun SettingItem(title: String, icon: Int, showSwitch: Boolean = false) {
    val isChecked = remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painter = painterResource(id = icon), contentDescription = null)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, modifier = Modifier.weight(1f))
        if (showSwitch) {
            Switch(
                checked = isChecked.value,
                onCheckedChange = { isChecked.value = it }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    BithSafeTheme {
        ProfileScreen(onNavigateToTrustedContacts = {}, onNavigateToEditProfile = {})
    }
}
