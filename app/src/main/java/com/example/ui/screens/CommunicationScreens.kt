package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChatMessageEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ChakmaUserEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

// Screen 12: Chat List Screen
@Composable
fun ChatListScreen(
    users: List<ChakmaUserEntity>,
    activeBottomTab: String,
    onTabSelected: (String) -> Unit,
    onChatSelected: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredUsers = users.filter {
        it.fullName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("Chats", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search messages", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    modifier = Modifier.fillMaxWidth().testTag("search_messages_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            items(filteredUsers) { user ->
                Card(
                    onClick = { onChatSelected(user.userId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            name = user.fullName,
                            size = 50.dp,
                            colorHex = user.avatarColorHex,
                            isOnline = user.isOnline
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(user.fullName, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(user.lastActiveTime, color = TextSecondary, fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = when (user.userId) {
                                    "rina_1" -> "Hey! How are you?"
                                    "maya_2" -> "📷 Photo"
                                    "puja_3" -> "Thanks 😊"
                                    "tina_4" -> "🎤 Voice Message"
                                    else -> "Hi there!"
                                },
                                color = TextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// Screen 13: Chat Conversation Screen
@Composable
fun ChatConversationScreen(
    user: ChakmaUserEntity?,
    messages: List<ChatMessageEntity>,
    messageRequestStatus: String? = null, // PENDING, ACCEPTED, DECLINED
    onBackClick: () -> Unit,
    onSendMessage: (String) -> Unit,
    onVoiceCallClick: (String) -> Unit = {},
    onAcceptRequest: (String) -> Unit = {},
    onDeclineRequest: (String) -> Unit = {},
    onPokeBackClick: (ChakmaUserEntity) -> Unit = {},
    onReportUserClick: (ChakmaUserEntity) -> Unit = {},
    onBlockUserClick: (ChakmaUserEntity) -> Unit = {}
) {
    if (user == null) return

    var textInput by remember { mutableStateOf("") }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceRecordDuration by remember { mutableIntStateOf(0) }
    var isEmojiPickerOpen by remember { mutableStateOf(false) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMessageForReaction by remember { mutableStateOf<Long?>(null) }
    var showOptionsMenu by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Filter messages if search is active
    val displayedMessages = if (searchQuery.isNotBlank()) {
        messages.filter { it.text.contains(searchQuery, ignoreCase = true) }
    } else {
        messages
    }

    // Voice record timer simulation
    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceRecordDuration = 0
            while (isRecordingVoice) {
                delay(1000)
                voiceRecordDuration += 1
            }
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = CardBackground,
                tonalElevation = 8.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                        }

                        UserAvatar(
                            name = user.fullName,
                            size = 40.dp,
                            colorHex = user.avatarColorHex,
                            isOnline = user.isOnline
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (user.isOnline) "Online • Typing..." else "Offline • Last seen ${user.lastActiveTime}",
                                color = if (user.isOnline) OnlineGreen else TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        IconButton(onClick = { isSearchOpen = !isSearchOpen }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = TextPrimary)
                        }

                        IconButton(onClick = { onVoiceCallClick(user.userId) }) {
                            Icon(Icons.Default.Phone, contentDescription = "Call", tint = TextPrimary)
                        }

                        Box {
                            IconButton(onClick = { showOptionsMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextPrimary)
                            }
                            DropdownMenu(
                                expanded = showOptionsMenu,
                                onDismissRequest = { showOptionsMenu = false },
                                modifier = Modifier.background(CardBackground)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("👋 Poke ${user.fullName}", color = TextPrimary) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onPokeBackClick(user)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🔇 Mute Notifications", color = TextPrimary) },
                                    onClick = { showOptionsMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("🚩 Report Conversation", color = TextPrimary) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onReportUserClick(user)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🚫 Block User", color = DangerRed) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onBlockUserClick(user)
                                    }
                                )
                            }
                        }
                    }

                    // Search input bar if search active
                    if (isSearchOpen) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search in conversation...", color = TextSecondary) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .testTag("search_chat_input"),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    isSearchOpen = false
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkBackground,
                                unfocusedContainerColor = DarkBackground,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    // Message Request Banner
                    if (messageRequestStatus == "PENDING") {
                        Surface(
                            color = PrimaryPurple.copy(alpha = 0.25f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "📥 Message Request from ${user.fullName}",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { onAcceptRequest(user.userId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryPink),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Accept", fontSize = 11.sp, color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = { onDeclineRequest(user.userId) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Decline", fontSize = 11.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = CardBackground,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column {
                    // Quick Emoji / Sticker Bar
                    if (isEmojiPickerOpen) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkBackground)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val emojis = listOf("👋", "❤️", "🌹", "😊", "💖", "💍", "🔥", "🙏", "😍", "👍", "🎁")
                            items(emojis) { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 24.sp,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            textInput += emoji
                                        }
                                        .padding(6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { isEmojiPickerOpen = !isEmojiPickerOpen }) {
                            Icon(
                                if (isEmojiPickerOpen) Icons.Default.Keyboard else Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = "Emoji",
                                tint = SecondaryPink
                            )
                        }

                        IconButton(onClick = {
                            onSendMessage("📷 [Photo Attachment]")
                        }) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Photo", tint = SecondaryPink)
                        }

                        if (isRecordingVoice) {
                            // Recording Indicator
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(DangerRed.copy(alpha = 0.2f))
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(DangerRed)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Recording... 00:${String.format("%02d", voiceRecordDuration)}",
                                        color = DangerRed,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(onClick = {
                                    isRecordingVoice = false
                                    onSendMessage("🎤 Voice Note (00:${String.format("%02d", voiceRecordDuration)})")
                                }) {
                                    Text("Send", color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                placeholder = { Text("Type a message...", color = TextSecondary, fontSize = 14.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_message_input"),
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = DarkBackground,
                                    unfocusedContainerColor = DarkBackground,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = SecondaryPink
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (isRecordingVoice) {
                                    isRecordingVoice = false
                                    onSendMessage("🎤 Voice Note (00:${String.format("%02d", voiceRecordDuration)})")
                                } else if (textInput.isNotBlank()) {
                                    onSendMessage(textInput)
                                    textInput = ""
                                    coroutineScope.launch {
                                        if (displayedMessages.isNotEmpty()) {
                                            listState.animateScrollToItem(displayedMessages.size - 1)
                                        }
                                    }
                                } else {
                                    isRecordingVoice = true
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(PrimaryPurple, SecondaryPink)))
                        ) {
                            Icon(
                                imageVector = if (textInput.isBlank() && !isRecordingVoice) Icons.Default.Mic else Icons.Default.Send,
                                contentDescription = "Send/Record",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(displayedMessages) { msg ->
                val isMe = msg.senderId == "me"
                val isSelectedForReaction = selectedMessageForReaction == msg.messageId

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                ) {
                    // Reactions Selector if selected
                    if (isSelectedForReaction) {
                        Surface(
                            color = CardBackground,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("❤️", "👍", "😂", "😮", "😢", "🙏").forEach { reactEmoji ->
                                    Text(
                                        text = reactEmoji,
                                        fontSize = 18.sp,
                                        modifier = Modifier.clickable {
                                            selectedMessageForReaction = null
                                            onSendMessage("$reactEmoji to: \"${msg.text}\"")
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        onClick = {
                            selectedMessageForReaction = if (isSelectedForReaction) null else msg.messageId
                        },
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMe) 16.dp else 2.dp,
                            bottomEnd = if (isMe) 2.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) PrimaryPurple else CardBackground
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(msg.text, color = TextPrimary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    msg.timeFormatted,
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                                if (isMe) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("✓✓", color = OnlineGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Screen 14: Notifications Screen
@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    activeBottomTab: String,
    onTabSelected: (String) -> Unit,
    onRespondToProposal: (Long, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onPokeBackClick: (String) -> Unit = {},
    onOpenChatClick: (String) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Proposals", "Messages", "System")

    val filteredList = notifications.filter {
        if (selectedCategory == "All") true else it.category.equals(selectedCategory, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("Notifications", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, color = TextPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SecondaryPink,
                                containerColor = CardBackground
                            )
                        )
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            items(filteredList) { item ->
                val isPokeNotification = item.proposalType == "POKE" || item.title.contains("poked", ignoreCase = true)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isPokeNotification) SecondaryPink.copy(alpha = 0.25f) else PrimaryPurple.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isPokeNotification) "👋" else if (item.category == "Proposals") "❤️" else "💬",
                                    fontSize = 20.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(item.subtitle, color = TextSecondary, fontSize = 13.sp)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(item.timeFormatted, color = TextSecondary, fontSize = 11.sp)
                        }

                        // Interactive Actions for Poke Notifications
                        if (isPokeNotification && item.fromUserId.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = { onPokeBackClick(item.fromUserId) },
                                    modifier = Modifier.height(34.dp).testTag("poke_back_btn_${item.notificationId}"),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Text("👋 Poke Back", fontSize = 11.sp, color = SecondaryPink, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Button(
                                    onClick = { onOpenChatClick(item.fromUserId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                    modifier = Modifier.height(34.dp).testTag("message_poker_btn_${item.notificationId}"),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Text("💬 Message", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Interactive Proposal Acceptance / Rejection Buttons
                        if (item.category == "Proposals" && !isPokeNotification && item.fromUserId.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            if (item.actionStatus == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            onRespondToProposal(
                                                item.notificationId,
                                                item.fromUserId,
                                                item.proposalType,
                                                false
                                            )
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                                        modifier = Modifier.height(36.dp).testTag("reject_proposal_btn_${item.notificationId}")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Decline", fontSize = 12.sp)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            onRespondToProposal(
                                                item.notificationId,
                                                item.fromUserId,
                                                item.proposalType,
                                                true
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryPink),
                                        modifier = Modifier.height(36.dp).testTag("accept_proposal_btn_${item.notificationId}")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Accept", fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            } else {
                                Surface(
                                    color = if (item.actionStatus == "ACCEPTED") OnlineGreen.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(
                                        text = if (item.actionStatus == "ACCEPTED") "Accepted ✓" else "Declined ✕",
                                        color = if (item.actionStatus == "ACCEPTED") OnlineGreen else Color.Red,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
