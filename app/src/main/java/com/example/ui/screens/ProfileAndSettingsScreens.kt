package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.UserProfileEntity
import com.example.ui.components.*
import com.example.ui.theme.*

// Screen 15: Profile & Settings Screen
@Composable
fun ProfileAndSettingsScreen(
    userProfile: UserProfileEntity?,
    activeBottomTab: String,
    onTabSelected: (String) -> Unit,
    onEditProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    pokePrivacy: String = "Everyone",
    messagePrivacy: String = "Everyone",
    onUpdatePokePrivacy: (String) -> Unit = {},
    onUpdateMessagePrivacy: (String) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            ChakmaBottomNavigation(
                activeTab = activeBottomTab,
                onTabSelected = onTabSelected
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("Profile & Settings", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            // User Header Card
            Card(
                onClick = onEditProfileClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(name = userProfile?.fullName ?: "Rina Chakma", size = 60.dp, showBorder = true)

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(userProfile?.fullName ?: "Rina Chakma", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("View & Edit Profile", color = SecondaryPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Settings Options List
            SettingsMenuItem("Edit Profile", Icons.Outlined.Edit, onClick = onEditProfileClick)
            SettingsMenuItem("My Photos", Icons.Outlined.PhotoLibrary)
            SettingsMenuItem("Account Settings", Icons.Outlined.ManageAccounts)
            SettingsMenuItem("Privacy Settings (Pokes & Messages)", Icons.Outlined.Lock, onClick = { showPrivacyDialog = true })
            SettingsMenuItem("Blocked Users", Icons.Outlined.Block)
            SettingsMenuItem("Help & Support", Icons.Outlined.HelpOutline)
            SettingsMenuItem("Invite Friends", Icons.Outlined.GroupAdd)

            Spacer(modifier = Modifier.height(12.dp))

            // Logout Option
            Card(
                onClick = onLogoutClick,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = DangerRed)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Logout", color = DangerRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showPrivacyDialog) {
        var tempPoke by remember { mutableStateOf(pokePrivacy) }
        var tempMsg by remember { mutableStateOf(messagePrivacy) }

        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Who can poke you?", color = SecondaryPink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    listOf("Everyone", "Matches Only", "Nobody").forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempPoke = opt }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (tempPoke == opt),
                                onClick = { tempPoke = opt },
                                colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(opt, color = TextPrimary, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Who can send messages?", color = PrimaryPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    listOf("Everyone", "Matches Only").forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempMsg = opt }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (tempMsg == opt),
                                onClick = { tempMsg = opt },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(opt, color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showPrivacyDialog = false
                    onUpdatePokePrivacy(tempPoke)
                    onUpdateMessagePrivacy(tempMsg)
                }) {
                    Text("Save Settings", color = SecondaryPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }
}

@Composable
private fun SettingsMenuItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = SecondaryPink, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(14.dp))
                Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        }
    }
}

// Screen 16: Search & Filters Sheet
@Composable
fun SearchFilterSheet(
    onApplyFilters: () -> Unit,
    onResetFilters: () -> Unit,
    onClose: () -> Unit
) {
    var gender by remember { mutableStateOf("Female") }
    var ageMin by remember { mutableStateOf(18f) }
    var ageMax by remember { mutableStateOf(50f) }
    var maritalStatus by remember { mutableStateOf("All") }
    var education by remember { mutableStateOf("All") }
    var location by remember { mutableStateOf("All") }

    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Search & Filters", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onResetFilters) {
                    Text("Reset", color = SecondaryPink, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Looking For", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = gender == "Male",
                        onClick = { gender = "Male" },
                        colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                    )
                    Text("Male", color = TextPrimary)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = gender == "Female",
                        onClick = { gender = "Female" },
                        colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                    )
                    Text("Female", color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Age Range: ${ageMin.toInt()} - ${ageMax.toInt()}", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))

            RangeSlider(
                value = ageMin..ageMax,
                onValueChange = { range ->
                    ageMin = range.start
                    ageMax = range.endInclusive
                },
                valueRange = 18f..60f,
                colors = SliderDefaults.colors(
                    thumbColor = SecondaryPink,
                    activeTrackColor = PrimaryPurple,
                    inactiveTrackColor = CardBackground
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Marital Status", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = maritalStatus,
                onValueChange = { maritalStatus = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Education", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = education,
                onValueChange = { education = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Location", color = TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            ChakmaPrimaryButton(
                text = "Apply Filters",
                onClick = onApplyFilters
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// Screen 17: Side Menu Drawer
@Composable
fun SideMenuDrawer(
    onNavigate: (String) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxHeight().width(280.dp),
        color = CardBackground
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Spacer(modifier = Modifier.height(30.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                LotusLogo(size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Chakma Connects", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Connecting Worldwide", color = SecondaryPink, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
            HorizontalDivider(color = SurfaceVariantDark)
            Spacer(modifier = Modifier.height(16.dp))

            DrawerMenuItem("Discover", Icons.Default.Search) { onNavigate("Discover") }
            DrawerMenuItem("Matches", Icons.Default.Favorite) { onNavigate("Matches") }
            DrawerMenuItem("Chats", Icons.Default.Chat) { onNavigate("Chats") }
            DrawerMenuItem("Notifications", Icons.Default.Notifications) { onNavigate("Notifications") }
            DrawerMenuItem("Search", Icons.Default.Tune) { onNavigate("Search") }
            DrawerMenuItem("My Profile", Icons.Default.Person) { onNavigate("Profile") }
            DrawerMenuItem("Settings", Icons.Default.Settings) { onNavigate("Profile") }
            DrawerMenuItem("Invite Friends", Icons.Default.GroupAdd) { onClose() }
            DrawerMenuItem("Help & Support", Icons.Default.HelpOutline) { onClose() }
        }
    }
}

@Composable
private fun DrawerMenuItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = SecondaryPink, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
