package com.example.centinel.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.R.attr.maxLines
import android.R.attr.textColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.surfaceColorAtElevation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.GreenToggle
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedDelete
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

//@Composable
//fun SettingsScreen(){
//    Box (modifier = Modifier
//        .fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ){
//        Text(
//            text = "Settings Screen",
//            style = MaterialTheme.typography.headlineLarge
//        )
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        // avoid extra bottom inset padding that could make the bar feel taller
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.headlineLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = chromeColor,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(16.dp))

                    // Change Theme
                    TopBoxLabel(label = "Change Theme")
                    SettingToggleCard(
                        label = "Dark Mode",
                        icon = Icons.Outlined.ModeNight
                    )

                    // Use Screen Lock
                    TopBoxLabel(label = "Use Screen Lock")
                    SettingToggleCard(
                        label = "Passcode",
                        icon = Icons.Outlined.Lock
                    )

                    // Set Reminder
                    TopBoxLabel(label = "Set Reminder")
                    SettingToggleCard(
                        label = "9PM, Daily",
                        icon = Icons.Outlined.NotificationsActive
                    )

                    // Change Nickname
                    TopBoxLabel(label = "Change Nickname")
                    SettingNavCard(
                        label = "John",
                        icon = Icons.Outlined.AccountCircle,
                        onClick = { /* TODO: navigate to change nickname */ }
                    )

                    // Change Default Wallet
                    TopBoxLabel(label = "Change Default Wallet")
                    SettingNavCard(
                        label = "GCash",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        onClick = { /* TODO: navigate to choose wallet */ }
                    )

                    // Change Main Currency
                    TopBoxLabel(label = "Change Main Currency")
                    SettingNavCard(
                        label = "PHP",
                        icon = Icons.Outlined.AttachMoney,
                        onClick = { /* TODO: navigate to currency picker */ }
                    )

                    // Manage Categories
                    TopBoxLabel(label = "Manage Categories")
                    SettingNavCard(
                        label = "Categories",
                        icon = Icons.Outlined.Category,
                        onClick = { /* TODO: navigate to categories */ }
                    )

                    // Manage Templates
                    TopBoxLabel(label = "Manage Templates")
                    SettingNavCard(
                        label = "Templates",
                        icon = Icons.Outlined.NoteAdd,
                        onClick = { /* TODO: navigate to templates */ }
                    )

                    // Export Data
                    TopBoxLabel(label = "Export Data")
                    SettingNavCard(
                        label = "Backup",
                        icon = Icons.Outlined.Backup,
                        onClick = { /* TODO: navigate to backup/export */ }
                    )

                    Spacer(Modifier.height(2.dp))

                    // Delete Account
                    DeleteButton(
                        text = "Delete Account",
                        onClick = { /* TODO: confirm delete */ }
                    )

                    Spacer(Modifier.height(72.dp))
                }
            }
        }
    }

}