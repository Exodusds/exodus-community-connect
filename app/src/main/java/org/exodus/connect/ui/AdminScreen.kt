package org.exodus.connect.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import org.exodus.connect.data.Event
import org.exodus.connect.data.EventRepository
import java.util.Calendar

/** Staff area: sign in (Firebase mode), then add, edit, delete and mark events live. */
@Composable
fun AdminScreen(repo: EventRepository, onBack: () -> Unit) {
    var signedIn by remember {
        mutableStateOf(repo.requiresStaffLogin && FirebaseAuth.getInstance().currentUser != null)
    }
    Scaffold(
        containerColor = Cream,
        topBar = {
            Surface(color = Navy) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back to events", tint = Color.White)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("STAFF ONLY", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text("Manage events", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    }
                    if (signedIn && repo.requiresStaffLogin) {
                        TextButton(onClick = { FirebaseAuth.getInstance().signOut(); signedIn = false }) {
                            Text("Sign out", color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            if (signedIn) Manager(repo)
            else if (repo.requiresStaffLogin) Login { signedIn = true }
            else PasswordGate { signedIn = true }
        }
    }
}

/** Demo mode (no Firebase): one shared staff password. Change STAFF_PASSWORD below before sharing the app. */
private const val STAFF_PASSWORD = "2580"

@Composable
private fun PasswordGate(onSuccess: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Enter the staff password", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            password, { password = it; error = null }, label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        error?.let { Text(it, color = LiveRed, style = MaterialTheme.typography.bodyLarge) }
        Button(
            onClick = { if (password == STAFF_PASSWORD) onSuccess() else error = "Wrong password. Please try again." },
            enabled = password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) { Text("Sign in", style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun Login(onSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Sign in with your staff account", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            email, { email = it }, label = { Text("Email") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            password, { password = it }, label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        error?.let { Text(it, color = LiveRed, style = MaterialTheme.typography.bodyLarge) }
        Button(
            onClick = {
                busy = true; error = null
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { t ->
                        busy = false
                        if (t.isSuccessful) onSuccess() else error = "Could not sign in. Check your email and password."
                    }
            },
            enabled = !busy && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) { Text(if (busy) "Signing in…" else "Sign in", style = MaterialTheme.typography.labelLarge) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Manager(repo: EventRepository) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val events by remember(repo) { repo.events() }.collectAsState(initial = emptyList())
    var form by remember { mutableStateOf(blankEvent()) }
    var message by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf<Event?>(null) }

    fun pickDate() {
        val c = Calendar.getInstance().apply { timeInMillis = form.startMillis }
        DatePickerDialog(ctx, { _, y, m, d ->
            val n = Calendar.getInstance().apply { timeInMillis = form.startMillis; set(y, m, d) }
            form = form.copy(startMillis = n.timeInMillis)
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    fun pickTime() {
        val c = Calendar.getInstance().apply { timeInMillis = form.startMillis }
        TimePickerDialog(ctx, { _, h, min ->
            val n = Calendar.getInstance().apply {
                timeInMillis = form.startMillis
                set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, min); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            form = form.copy(startMillis = n.timeInMillis)
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
    }

    fun setStatus(e: Event, status: String) {
        scope.launch {
            try {
                // Only one event is featured as "Happening Now".
                if (status == Event.STATUS_LIVE) {
                    events.filter { it.isLive && it.id != e.id }.forEach { repo.save(it.copy(status = Event.STATUS_ENDED)) }
                }
                repo.save(e.copy(status = status))
            } catch (ex: Exception) {
                message = "Could not update: ${ex.message}"
            }
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (form.id.isBlank()) "Add an event" else "Edit event", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(form.title, { form = form.copy(title = it) }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { pickDate() }, modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text(java.text.SimpleDateFormat("EEE d MMM", java.util.Locale.getDefault()).format(form.startMillis)) }
                        OutlinedButton(
                            onClick = { pickTime() }, modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text(java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(form.startMillis)) }
                    }
                    OutlinedTextField(form.location, { form = form.copy(location = it) }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(form.address, { form = form.copy(address = it) }, label = { Text("Street address (for directions)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Category", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Event.CATEGORIES.forEach { c ->
                            FilterChip(
                                selected = form.category == c, onClick = { form = form.copy(category = c) },
                                label = { Text(c, fontSize = 16.sp) }, modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(form.photoUrl, { form = form.copy(photoUrl = it) }, label = { Text("Photo link (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(form.description, { form = form.copy(description = it) }, label = { Text("Details (optional)") }, modifier = Modifier.fillMaxWidth())
                    message?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = Navy) }
                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    repo.save(form)
                                    message = "Saved. The community has been notified."
                                    form = blankEvent()
                                } catch (ex: Exception) {
                                    message = "Could not save: ${ex.message}"
                                }
                            }
                        },
                        enabled = form.title.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy)
                    ) { Text(if (form.id.isBlank()) "Save and notify community" else "Save changes", style = MaterialTheme.typography.labelLarge) }
                    if (form.id.isNotBlank()) {
                        TextButton(onClick = { form = blankEvent() }) { Text("Cancel editing", fontSize = 16.sp) }
                    }
                }
            }
        }
        item { Text("ALL EVENTS", color = Navy, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
        items(events.sortedBy { it.status == Event.STATUS_ENDED }, key = { it.id }) { e ->
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(e.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        Text(
                            e.status.replaceFirstChar { it.uppercase() },
                            color = if (e.isLive) Color.White else Navy, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(if (e.isLive) Navy else Color(0xFFF5F5F4), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(e.whenText(), style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (e.isLive) {
                            OutlinedButton({ setStatus(e, Event.STATUS_ENDED) }, Modifier.heightIn(min = 48.dp)) { Text("End live", color = LiveRed) }
                        } else {
                            OutlinedButton({ setStatus(e, Event.STATUS_LIVE) }, Modifier.heightIn(min = 48.dp)) { Text("Mark as live", color = LiveRed) }
                        }
                        if (e.status == Event.STATUS_ENDED) {
                            OutlinedButton({ setStatus(e, Event.STATUS_UPCOMING) }, Modifier.heightIn(min = 48.dp)) { Text("Reopen") }
                        }
                        OutlinedButton({ form = e; message = null }, Modifier.heightIn(min = 48.dp)) { Text("Edit") }
                        TextButton({ deleting = e }, Modifier.heightIn(min = 48.dp)) { Text("Delete", color = LiveRed) }
                    }
                }
            }
        }
    }

    deleting?.let { e ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete this event?") },
            text = { Text("${e.title} will be removed for everyone.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try { repo.delete(e.id) } catch (ex: Exception) { message = "Could not delete: ${ex.message}" }
                    }
                    deleting = null
                }) { Text("Delete", color = LiveRed) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep") } }
        )
    }
}

private fun blankEvent() = Event(startMillis = System.currentTimeMillis() + 24 * 60 * 60 * 1000L)
