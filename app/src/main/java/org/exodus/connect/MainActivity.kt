package org.exodus.connect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.exodus.connect.ui.AdminScreen
import org.exodus.connect.ui.ConnectTheme
import org.exodus.connect.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as ConnectApp
        setContent {
            ConnectTheme {
                var staff by remember { mutableStateOf(false) }
                BackHandler(enabled = staff) { staff = false }
                if (staff) {
                    AdminScreen(repo = app.repo, onBack = { staff = false })
                } else {
                    HomeScreen(repo = app.repo, prefs = app.prefs, onStaff = { staff = true })
                }
            }
        }
    }
}
