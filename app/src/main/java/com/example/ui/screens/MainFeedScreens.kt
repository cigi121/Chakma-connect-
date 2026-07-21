package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChakmaUserEntity
import com.example.data.entity.UserStatusEntity
import com.example.ui.components.*
import com.example.ui.theme.*

// Screen 8: Discover (All Users)
@Composable
fun DiscoverScreen(
    users: List<ChakmaUserEntity>,
    statuses: List<UserStatusEntity> = emptyList(),
    activeBottomTab: String,
    onTabSelected: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenFilters: () -> Unit,
    onAddStatusClick: () -> Unit = {},
    onStatusClick: (UserStatusEntity) -> Unit = {}
) {
    var activeFilterTab by remember { mutableStateOf("All") }

    val filteredUsers = users.filter { user ->
        if (activeFilterTab == "Verified") user.isVerified else true
    }

    Scaffold(
        topBar = {
            Surface(color = DarkBackground) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Drawer", tint = TextPrimary)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = activeFilterTab == "All",
                            onClick = { activeFilterTab = "All" },
                            label = { Text("All", color = TextPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                containerColor = CardBackground
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = activeFilterTab == "Verified",
                            onClick = { activeFilterTab = "Verified" },
                            label = { Text("Verified", color = TextPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                containerColor = CardBackground
                            )
                        )
                    }

                    IconButton(onClick = onOpenFilters) {
                        Icon(Icons.Default.Tune, contentDescription = "Filters", tint = TextPrimary)
                    }
                }
            }
        },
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
        ) {
            UserStatusesBar(
                statuses = statuses,
                onAddStatusClick = onAddStatusClick,
                onStatusClick = onStatusClick
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(filteredUsers) { user ->
                    UserCardItem(
                        user = user,
                        onClick = { onUserClick(user.userId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun UserCardItem(
    user: ChakmaUserEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_card_${user.userId}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                try { Color(android.graphics.Color.parseColor(user.avatarColorHex)) } catch (e: Exception) { PrimaryPurple },
                                CardBackground
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                UserAvatar(
                    name = user.fullName,
                    size = 70.dp,
                    colorHex = user.avatarColorHex,
                    isOnline = false
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${user.fullName}, ${user.age}",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (user.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedBadge()
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${user.village}, ${user.state}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (user.isOnline) OnlineGreen else TextSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (user.isOnline) "Online" else "Offline",
                        color = if (user.isOnline) OnlineGreen else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// Screen 9: Profile View Screen
@Composable
fun ProfileViewScreen(
    user: ChakmaUserEntity?,
    onBackClick: () -> Unit,
    onSendProposal: (String) -> Unit,
    onSendMessageClick: (String) -> Unit = {},
    onPokeClick: (ChakmaUserEntity) -> Unit = {},
    onSendGiftClick: (ChakmaUserEntity, String) -> Unit = { _, _ -> },
    onReportClick: (ChakmaUserEntity, String) -> Unit = { _, _ -> },
    onBlockClick: (ChakmaUserEntity) -> Unit = {},
    onVoiceCallClick: (String) -> Unit = {},
    isBlocked: Boolean = false
) {
    if (user == null) return

    val scrollState = rememberScrollState()

    var showGiftDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showBlockConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            Surface(
                color = CardBackground,
                tonalElevation = 12.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Primary Bottom Quick Actions: Message & Interest
                    Button(
                        onClick = { onSendMessageClick(user.userId) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_message_btn"),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("💬 Message", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onPokeClick(user) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_poke_btn"),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryPink)
                    ) {
                        Text("👋 Poke", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                try { Color(android.graphics.Color.parseColor(user.avatarColorHex)) } catch (e: Exception) { PrimaryPurple },
                                DarkBackground
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { onVoiceCallClick(user.userId) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrimaryPurple.copy(alpha = 0.8f))
                                .testTag("profile_voice_call_btn")
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = "Voice Call", tint = Color.White)
                        }

                        IconButton(
                            onClick = { showReportDialog = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CardBackground)
                                .testTag("profile_report_icon_btn")
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = "Report", tint = TextSecondary)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    UserAvatar(name = user.fullName, size = 80.dp, colorHex = user.avatarColorHex)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${user.fullName}, ${user.age}",
                            color = TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        VerifiedBadge()
                    }

                    Text(
                        text = "${user.village}, ${user.district}, ${user.state}",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = {},
                            label = { Text(user.occupation, color = TextPrimary) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = CardBackground)
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text(user.education, color = TextPrimary) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = CardBackground)
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text("${user.matchPercentage}% Match", color = SuccessGreen, fontWeight = FontWeight.Bold) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = SuccessGreen.copy(alpha = 0.2f))
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Main Profile Actions Grid (All 6 Primary Actions)
                Text("Interact with ${user.fullName}", color = SecondaryPink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileActionItem("❤️ Interest", PrimaryPurple) { onSendProposal("Friend") }
                            ProfileActionItem("🌹 Gift", SecondaryPink) { showGiftDialog = true }
                            ProfileActionItem("💬 Message", PrimaryPurple) { onSendMessageClick(user.userId) }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileActionItem("👋 Poke", SecondaryPink) { onPokeClick(user) }
                            ProfileActionItem("🚩 Report", Color.LightGray) { showReportDialog = true }
                            ProfileActionItem(
                                if (isBlocked) "✓ Unblock" else "🚫 Block",
                                if (isBlocked) SuccessGreen else Color.Red
                            ) { showBlockConfirmDialog = true }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Send Interest Options Row
                Text("Send Match Proposal", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSendProposal("Friend") },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("❤️ Friend", fontSize = 12.sp, color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = { onSendProposal("Love") },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("💖 Love", fontSize = 12.sp, color = SecondaryPink)
                    }
                    OutlinedButton(
                        onClick = { onSendProposal("Marriage") },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("💍 Marriage", fontSize = 12.sp, color = PrimaryPurple)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("About Me", color = SecondaryPink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = user.bio,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text("Basic Info", color = SecondaryPink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow("Marital Status", user.maritalStatus)
                        HorizontalDivider(color = SurfaceVariantDark, modifier = Modifier.padding(vertical = 8.dp))
                        InfoRow("Height", user.height)
                        HorizontalDivider(color = SurfaceVariantDark, modifier = Modifier.padding(vertical = 8.dp))
                        InfoRow("Village", user.village)
                        HorizontalDivider(color = SurfaceVariantDark, modifier = Modifier.padding(vertical = 8.dp))
                        InfoRow("Occupation", user.occupation)
                    }
                }
            }
        }
    }

    // Gift Dialog
    if (showGiftDialog) {
        var selectedGift by remember { mutableStateOf("Red Rose 🌹") }
        val gifts = listOf("Red Rose 🌹", "Flower Bouquet 💐", "Chakma Shawl 🧣", "Ring 💍", "Heart Box 🎁")

        AlertDialog(
            onDismissRequest = { showGiftDialog = false },
            title = { Text("Send Gift to ${user.fullName}", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Select a virtual gift to express your warmth:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    gifts.forEach { gift ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedGift = gift }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedGift == gift),
                                onClick = { selectedGift = gift },
                                colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(gift, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showGiftDialog = false
                    onSendGiftClick(user, selectedGift)
                }) {
                    Text("Send Gift 🌹", color = SecondaryPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGiftDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }

    // Report Dialog
    if (showReportDialog) {
        var reportReason by remember { mutableStateOf("Spam or Scam") }
        val reasons = listOf("Spam or Scam", "Inappropriate Bio / Photo", "Fake Profile", "Harassment")

        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report ${user.fullName}", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Please select a reason for reporting this profile:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    reasons.forEach { reason ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { reportReason = reason }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (reportReason == reason),
                                onClick = { reportReason = reason },
                                colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(reason, color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    onReportClick(user, reportReason)
                }) {
                    Text("Submit Report", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }

    // Block Confirmation Dialog
    if (showBlockConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showBlockConfirmDialog = false },
            title = { Text(if (isBlocked) "Unblock ${user.fullName}?" else "Block ${user.fullName}?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isBlocked) "They will be able to message or poke you again." else "They will not be able to message you, poke you, or view your profile.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showBlockConfirmDialog = false
                    onBlockClick(user)
                }) {
                    Text(if (isBlocked) "Unblock" else "Block User", color = if (isBlocked) SuccessGreen else DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 14.sp)
        Text(value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Screen 10: Proposal Sent Screen
@Composable
fun ProposalSentScreen(
    proposalType: String,
    onGoToMatches: () -> Unit,
    onBackToDiscover: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing Rose Graphic Box
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(SecondaryPink, PrimaryPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFlorist, // Rose icon
                    contentDescription = "Rose Proposal",
                    tint = TextPrimary,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "$proposalType Proposal Sent!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your proposal has been sent\nsuccessfully.",
                fontSize = 15.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            ChakmaPrimaryButton(
                text = "Go to Matches",
                onClick = onGoToMatches
            )

            Spacer(modifier = Modifier.height(16.dp))

            ChakmaSecondaryButton(
                text = "Back to Discover",
                onClick = onBackToDiscover
            )
        }
    }
}

// Screen 11: Matches Screen with Discover-Style Cards & AI Match Percentage
@Composable
fun MatchesScreen(
    matchedUsers: List<ChakmaUserEntity>,
    allUsers: List<ChakmaUserEntity> = emptyList(),
    blockedUserIds: Set<String> = emptySet(),
    activeBottomTab: String,
    onTabSelected: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onChatClick: (String) -> Unit,
    onPokeClick: (ChakmaUserEntity) -> Unit = {},
    onSendGiftClick: (ChakmaUserEntity, String) -> Unit = { _, _ -> },
    onSendInterestClick: (ChakmaUserEntity, String) -> Unit = { _, _ -> }
) {
    // Base list: if matchedUsers is empty, show all candidate users so matches section is always populated
    val candidates = if (matchedUsers.isNotEmpty()) matchedUsers else allUsers

    // Search and Filter States
    var searchQuery by remember { mutableStateOf("") }
    var selectedMatchCategory by remember { mutableStateOf("All") } // All, Friend, Love, Marriage
    var selectedGender by remember { mutableStateOf("All") } // All, Female, Male
    var verifiedOnly by remember { mutableStateOf(false) }
    var onlineOnly by remember { mutableStateOf(false) }
    var selectedSortOption by remember { mutableStateOf("Highest Match %") }
    var showSortMenu by remember { mutableStateOf(false) }

    // Dialog States for Card Quick Actions
    var activeInterestUser by remember { mutableStateOf<ChakmaUserEntity?>(null) }
    var activeGiftUser by remember { mutableStateOf<ChakmaUserEntity?>(null) }

    val sortOptions = listOf(
        "Highest Match %",
        "Newest Members",
        "Recently Active",
        "Verified First",
        "Age",
        "Alphabetical"
    )

    // Filter Logic
    val filteredList = candidates
        .filter { user -> !blockedUserIds.contains(user.userId) }
        .filter { user ->
            if (searchQuery.isBlank()) true else {
                val q = searchQuery.trim().lowercase()
                user.fullName.lowercase().contains(q) ||
                        user.village.lowercase().contains(q) ||
                        user.district.lowercase().contains(q) ||
                        user.state.lowercase().contains(q) ||
                        user.occupation.lowercase().contains(q) ||
                        user.education.lowercase().contains(q)
            }
        }
        .filter { user ->
            if (selectedMatchCategory == "All") true else user.matchType.equals(selectedMatchCategory, ignoreCase = true)
        }
        .filter { user ->
            if (selectedGender == "All") true else if (selectedGender == "Female") {
                user.maritalStatus.contains("Female", ignoreCase = true) || !user.fullName.contains("Kiran", ignoreCase = true)
            } else true
        }
        .filter { user -> if (verifiedOnly) user.isVerified else true }
        .filter { user -> if (onlineOnly) user.isOnline else true }

    // Sorting Logic
    val sortedList = when (selectedSortOption) {
        "Highest Match %" -> filteredList.sortedByDescending { it.matchPercentage }
        "Newest Members" -> filteredList.sortedByDescending { it.userId }
        "Recently Active" -> filteredList.sortedBy { !it.isOnline }
        "Verified First" -> filteredList.sortedBy { !it.isVerified }
        "Age" -> filteredList.sortedBy { it.age }
        "Alphabetical" -> filteredList.sortedBy { it.fullName }
        else -> filteredList.sortedByDescending { it.matchPercentage }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("AI Matches", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = PrimaryPurple.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "✨ ${sortedList.size} Found",
                                    color = SecondaryPink,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Smart compatibility based on preferences & profile",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    // Sort Dropdown Menu
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Default.Sort, contentDescription = "Sort Matches", tint = SecondaryPink)
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier = Modifier.background(CardBackground)
                        ) {
                            Text(
                                text = "Sort Matches By:",
                                color = SecondaryPink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            sortOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option,
                                            color = if (selectedSortOption == option) SecondaryPink else TextPrimary,
                                            fontWeight = if (selectedSortOption == option) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        selectedSortOption = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search matches by name, village, occupation...", color = TextSecondary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("matches_search_input"),
                    shape = RoundedCornerShape(25.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = CardBackground
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Match Category Tabs ("All", "Friend", "Love", "Marriage")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val categories = listOf("All", "Friend", "Love", "Marriage")
                    items(categories) { category ->
                        val isSelected = selectedMatchCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMatchCategory = category },
                            label = { Text(category, color = if (isSelected) Color.White else TextPrimary, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SecondaryPink,
                                containerColor = CardBackground
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quick Filter Chips (Online, Verified, Gender)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = onlineOnly,
                        onClick = { onlineOnly = !onlineOnly },
                        label = { Text("🟢 Online Now", fontSize = 11.sp, color = TextPrimary) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OnlineGreen.copy(alpha = 0.4f),
                            containerColor = CardBackground
                        )
                    )

                    FilterChip(
                        selected = verifiedOnly,
                        onClick = { verifiedOnly = !verifiedOnly },
                        label = { Text("☑️ Verified Only", fontSize = 11.sp, color = TextPrimary) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple.copy(alpha = 0.4f),
                            containerColor = CardBackground
                        )
                    )
                }
            }
        },
        bottomBar = {
            ChakmaBottomNavigation(
                activeTab = activeBottomTab,
                onTabSelected = onTabSelected
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        if (sortedList.isEmpty()) {
            // Empty State View
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "No Matches",
                        tint = TextSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Matches Found",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We couldn't find any compatible matches with your active filters. Try expanding your search or updating your profile preferences.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            searchQuery = ""
                            selectedMatchCategory = "All"
                            verifiedOnly = false
                            onlineOnly = false
                            selectedGender = "All"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refresh Matches", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Discover-Style Matches Cards Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(1), // Full width Discover-style rich cards for maximum readability and actions
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(sortedList) { user ->
                    MatchDiscoverCardItem(
                        user = user,
                        onCardClick = { onUserClick(user.userId) },
                        onMessageClick = { onChatClick(user.userId) },
                        onPokeClick = { onPokeClick(user) },
                        onGiftClick = { activeGiftUser = user },
                        onInterestClick = { activeInterestUser = user }
                    )
                }
            }
        }
    }

    // Send Interest Dialog
    if (activeInterestUser != null) {
        val user = activeInterestUser!!
        var selectedType by remember { mutableStateOf("Friend") }

        AlertDialog(
            onDismissRequest = { activeInterestUser = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Send Match Proposal", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatar(name = user.fullName, size = 44.dp, colorHex = user.avatarColorHex)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(user.fullName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${user.matchPercentage}% Compatibility Score", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Express your intention to connect:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    val types = listOf(
                        "Friend" to "❤️ Build a genuine friendship",
                        "Love" to "💖 Express your romantic feelings",
                        "Marriage" to "💍 Marriage proposal for life partner"
                    )

                    types.forEach { (type, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedType = type }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = activeInterestUser
                        activeInterestUser = null
                        if (target != null) {
                            onSendInterestClick(target, selectedType)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryPink),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Send Proposal", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeInterestUser = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }

    // Send Gift Dialog
    if (activeGiftUser != null) {
        val user = activeGiftUser!!
        var selectedGift by remember { mutableStateOf("Red Rose 🌹") }
        val gifts = listOf("Red Rose 🌹", "Flower Bouquet 💐", "Chakma Shawl 🧣", "Ring 💍", "Heart Box 🎁")

        AlertDialog(
            onDismissRequest = { activeGiftUser = null },
            title = { Text("Send Gift to ${user.fullName}", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Choose a token of appreciation to send:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    gifts.forEach { gift ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedGift = gift }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedGift == gift,
                                onClick = { selectedGift = gift },
                                colors = RadioButtonDefaults.colors(selectedColor = SecondaryPink)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(gift, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = activeGiftUser
                        activeGiftUser = null
                        if (target != null) {
                            onSendGiftClick(target, selectedGift)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryPink),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Send Gift 🌹", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeGiftUser = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }
}

// Discover-Style Rich Profile Match Card
@Composable
private fun MatchDiscoverCardItem(
    user: ChakmaUserEntity,
    onCardClick: () -> Unit,
    onMessageClick: () -> Unit,
    onPokeClick: () -> Unit,
    onGiftClick: () -> Unit,
    onInterestClick: () -> Unit
) {
    // Match Percentage Color Range Palette
    val matchPercentage = user.matchPercentage
    val (badgeColor, matchLabel) = when {
        matchPercentage >= 90 -> Color(0xFF2ECC71) to "Excellent Match"
        matchPercentage >= 75 -> Color(0xFF3498DB) to "Very Good Match"
        matchPercentage >= 60 -> Color(0xFFF1C40F) to "Good Match"
        else -> Color(0xFF95A5A6) to "Compatible"
    }

    Card(
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${user.userId}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.3f))
    ) {
        Column {
            // Header Image/Avatar Section with Overlaid Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                try { Color(android.graphics.Color.parseColor(user.avatarColorHex)) } catch (e: Exception) { PrimaryPurple },
                                CardBackground
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Large Avatar
                UserAvatar(
                    name = user.fullName,
                    size = 80.dp,
                    colorHex = user.avatarColorHex,
                    isOnline = user.isOnline
                )

                // Top Left: Verification Badge if Verified
                if (user.isVerified) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            VerifiedBadge()
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Verified", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Top Right: AI Compatibility Score Badge
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("❤️", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$matchPercentage% Match",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Bottom Left: Online Status Indicator Pill
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (user.isOnline) OnlineGreen else TextSecondary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (user.isOnline) "Online Now" else "Active ${user.lastActiveTime}",
                            color = if (user.isOnline) OnlineGreen else Color.LightGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Profile Details Body
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${user.fullName}, ${user.age}",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        color = badgeColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = matchLabel,
                            color = badgeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = SecondaryPink,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${user.village}, ${user.district}, ${user.state}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Profession & Education Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = SurfaceVariantDark,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "💼 ${user.occupation}",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = SurfaceVariantDark,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "🎓 ${user.education}",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (user.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "“${user.bio}”",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = SurfaceVariantDark)
                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons Bar (5 Action Buttons on Card)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Interest Button
                    OutlinedButton(
                        onClick = onInterestClick,
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("match_interest_btn_${user.userId}"),
                        shape = RoundedCornerShape(19.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SecondaryPink.copy(alpha = 0.15f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryPink.copy(alpha = 0.5f))
                    ) {
                        Text("❤️ Interest", color = SecondaryPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Message Button
                    OutlinedButton(
                        onClick = onMessageClick,
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("match_message_btn_${user.userId}"),
                        shape = RoundedCornerShape(19.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = PrimaryPurple.copy(alpha = 0.2f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.5f))
                    ) {
                        Text("💬 Message", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Poke Button
                    OutlinedButton(
                        onClick = onPokeClick,
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("match_poke_btn_${user.userId}"),
                        shape = RoundedCornerShape(19.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("👋 Poke", color = TextPrimary, fontSize = 11.sp)
                    }

                    // Gift Button
                    IconButton(
                        onClick = onGiftClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceVariantDark)
                    ) {
                        Text("🌹", fontSize = 14.sp)
                    }

                    // Profile View Button
                    IconButton(
                        onClick = onCardClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PrimaryPurple)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "View Profile", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileActionItem(
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.15f),
        modifier = Modifier.padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (accentColor == Color.LightGray) TextPrimary else accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


