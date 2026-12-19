package org.exodus.connect.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.exodus.connect.R
import org.exodus.connect.data.Event
import org.exodus.connect.data.EventRepository
import org.exodus.connect.data.PrefsStore
import org.exodus.connect.notify.ReminderScheduler
import org.exodus.connect.util.Intents

@Composable
fun HomeScreen(repo: EventRepository, prefs: PrefsStore, onStaff: () -> Unit) {
    val events by remember(repo) { repo.events() }.collectAsState(initial = emptyList())
    val ctx = LocalContext.current
    val live = events.firstOrNull { it.isLive }
    val upcoming = events.filter { it.status == Event.STATUS_UPCOMING }.sortedBy { it.startMillis }
    var sheetEvent by remember { mutableStateOf<Event?>(null) }
    var prefsOpen by remember { mutableStateOf(true) }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Scaffold(
        containerColor = Cream,
        topBar = { Header(onBell = { Intents.notificationSettings(ctx) }) },
        bottomBar = { PrefsBar(prefs, prefsOpen) { prefsOpen = it } }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { SectionLabel("HAPPENING NOW", LiveRed, dot = true) }
            item {
                if (live != null) LiveCard(live) { sheetEvent = live }
                else EmptyCard("Nothing is live right now. See what's coming up below.")
            }
            item { SectionLabel("UPCOMING EVENTS", Navy) }
            if (upcoming.isEmpty()) item { EmptyCard("No upcoming events yet. Check back soon.") }
            items(upcoming, key = { it.id }) { e -> UpcomingCard(e) { sheetEvent = e } }
            item { TextButton(onClick = onStaff) { Text("Staff sign-in", fontSize = 12.sp) } }
        }
    }

    sheetEvent?.let { EventSheet(it, prefs) { sheetEvent = null } }
}

@Composable
private fun Header(onBell: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Image(
                    painterResource(R.drawable.exodus_wordmark),
                    contentDescription = "Exodus Disability Services",
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier.width(140.dp).height(42.dp)
                )
                Text("Connecting Our Community • Events & Updates", fontSize = 12.sp, color = Ink)
            }
            Box {
                IconButton(
                    onClick = onBell,
                    modifier = Modifier.size(44.dp).border(1.dp, Color(0xFFD6D3CD), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notification preferences", tint = Ink)
                }
                Box(Modifier.align(Alignment.TopEnd).size(12.dp).background(Blue, CircleShape).border(2.dp, Color.White, CircleShape))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, color: Color, dot: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (dot) {
            Box(Modifier.size(10.dp).background(color, CircleShape))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = color, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Pill(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Text(
        text, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold,
        modifier = modifier.background(bg, CircleShape).padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = Navy, modifier = Modifier.size(22.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = InkSoft)
    }
}

@Composable
private fun BigButton(text: String, filled: Boolean, onClick: () -> Unit, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    val content: @Composable () -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
    val mod = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    if (filled) {
        Button(onClick, mod, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Navy)) { content() }
    } else {
        OutlinedButton(onClick, mod, shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(2.dp, Navy)) {
            content()
        }
    }
}

@Composable
private fun EmptyCard(text: String) {
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Text(text, Modifier.padding(20.dp), style = MaterialTheme.typography.bodyLarge, color = InkSoft)
    }
}

@Composable
private fun LiveCard(e: Event, onAdd: () -> Unit) {
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xFFFDF6EE), Color(0xFFFDF6EE))),
                RoundedCornerShape(16.dp)
            )
            .border(1.5.dp, Ochre, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("HAPPENING NOW", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ochre)
                Text(e.title, fontSize = 15.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Text(e.whenText(), fontSize = 11.5.sp, color = Ink)
                Row(
                    Modifier.background(Color(0xFFE3EDE7), RoundedCornerShape(999.dp)).padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(7.dp).background(Green, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text("Active Now", fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = Green)
                }
                Text(e.location, fontSize = 11.5.sp, color = Ink)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.background(Color(0xFF181818), RoundedCornerShape(999.dp)).padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).background(Ochre, CircleShape))
                    Spacer(Modifier.width(5.dp))
                    Text("LIVE", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                if (e.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = e.photoUrl, contentDescription = "Photo for ${e.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.width(143.dp).height(96.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        }
        OutlinedButton(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Ink, contentColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Ink)
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add to Calendar & Set Reminder", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
        }
        TextButton(
            onClick = { Intents.directions(ctx, e) },
            modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 44.dp)
        ) {
            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp), tint = Green)
            Spacer(Modifier.width(6.dp))
            Text("Get Directions & Details", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = Green)
        }
    }
}

@Composable
private fun UpcomingCard(e: Event, onAdd: () -> Unit) {
    val (bg, fg) = when (e.category) {
        "Social & Food" -> Color(0xFFE3EDE7) to Green
        "Community & Worship" -> Color(0xFFFAE8D4) to Color(0xFF8F4F12)
        else -> Color(0xFFF5F5F4) to Color(0xFF222426)
    }
    Column(
        Modifier.fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFE7E5E4), RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClickLabel = "Open details") { onAdd() }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(e.whenText(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Rust)
        Text(e.title, fontSize = 15.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Place, contentDescription = null, tint = Green, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(e.location, fontSize = 11.5.sp, color = InkSoft)
        }
        Text(
            e.category, fontSize = 10.5.sp, color = fg,
            modifier = Modifier.background(bg, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 4.dp)
        )
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).heightIn(min = 44.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue)
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add to Calendar & Set Reminder", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrefsBar(prefs: PrefsStore, open: Boolean, onOpen: (Boolean) -> Unit) {
    Surface(color = CreamBar, shadowElevation = 8.dp) {
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Receive Notifications:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically)
            )
            CheckCell("New Events", prefs.newEvents) { prefs.updateNewEvents(it) }
            CheckCell("Event Reminders", prefs.reminders) { prefs.updateReminders(it) }
            CheckCell("Instant Alerts", prefs.instantAlerts) { prefs.updateInstantAlerts(it) }
        }
    }
}

@Composable
private fun CheckCell(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.heightIn(min = 48.dp).toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = Teal))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 9.sp, color = Ink)
    }
}

/** Details + "Add to Calendar & Set Reminder" flow. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventSheet(e: Event, prefs: PrefsStore, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var mins by remember { mutableIntStateOf(60) }
    val options = listOf(15 to "15 minutes before", 60 to "1 hour before", 1440 to "1 day before")

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(e.title, style = MaterialTheme.typography.headlineSmall)
            InfoRow(Icons.Default.DateRange, e.whenText())
            InfoRow(Icons.Default.Place, listOf(e.location, e.address).filter { it.isNotBlank() }.joinToString(", "))
            if (e.description.isNotBlank()) Text(e.description, style = MaterialTheme.typography.bodyLarge)

            Text("Remind me", style = MaterialTheme.typography.titleMedium)
            options.forEach { (value, label) ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .selectable(selected = mins == value, role = Role.RadioButton) { mins = value },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = mins == value, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                }
            }

            BigButton("Add to Calendar & Set Reminder", filled = true, onClick = {
                Intents.addToCalendar(ctx, e)
                val scheduled = ReminderScheduler.schedule(ctx, e, mins)
                val msg = when {
                    !scheduled -> "That reminder time has already passed."
                    !prefs.reminders -> "Reminder saved, but Event Reminders is switched off in your preferences."
                    else -> "Reminder set."
                }
                Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
                onDismiss()
            }, icon = Icons.Default.DateRange)
            BigButton("Get Directions", filled = false, onClick = { Intents.directions(ctx, e) }, icon = Icons.Default.Send)
        }
    }
}
