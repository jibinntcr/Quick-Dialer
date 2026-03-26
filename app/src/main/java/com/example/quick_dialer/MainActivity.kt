@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.quick_dialer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.quick_dialer.ui.theme.QuickDialerTheme

data class Contact(val name: String, val phoneNumber: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickDialerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { TopAppBar(title = { Text("Quick Dialer") }) }
                ) { innerPadding ->
                    QuickDialerScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    // Professional implementation using ContentResolver and a URI [cite: 140, 144, 154]
    fun fetchContacts(): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val cursor = contentResolver.query(uri, null, null, null, null)

        cursor?.use {
            val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (it.moveToNext()) {
                contacts.add(Contact(it.getString(nameIdx) ?: "No Name", it.getString(numIdx) ?: ""))
            }
        }
        return contacts
    }
}

@Composable
fun QuickDialerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as MainActivity

    val sampleContacts = listOf(
        Contact("Jibin", "9496839168"),
        Contact("Muneer K H", "9745450618"),
        Contact("YVK", "12345678"),
        Contact("Jabbal Sir", "994059390")
    )

    var deviceContacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) deviceContacts = activity.fetchContacts()
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            deviceContacts = activity.fetchContacts()
        } else {
            launcher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        items(sampleContacts + deviceContacts) { contact ->
            ContactCard(contact) {
                // Usage: Initiate a call intent using the data fetched from the provider [cite: 215]
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${contact.phoneNumber}")
                }
                context.startActivity(intent)
            }
        }
    }
}

@Composable
fun ContactCard(contact: Contact, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text(contact.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                Text(contact.phoneNumber, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.Default.Phone, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
        }
    }
}