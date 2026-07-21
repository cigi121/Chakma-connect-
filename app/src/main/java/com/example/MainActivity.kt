package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.entity.UserProfileEntity
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.ChakmaConnectsTheme
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.PrimaryPurple
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.VoiceCallState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChakmaConnectsTheme {
                val viewModel: MainViewModel = viewModel()
                ChakmaConnectsApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChakmaConnectsApp(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activeBottomTab by viewModel.activeBottomTab.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val matchedUsers by viewModel.matchedUsers.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val selectedUser by viewModel.selectedUser.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val lastProposalType by viewModel.lastProposalType.collectAsStateWithLifecycle()

    // Status Update States
    val allStatuses by viewModel.allStatuses.collectAsStateWithLifecycle()
    val isPostStatusDialogOpen by viewModel.isPostStatusDialogOpen.collectAsStateWithLifecycle()
    val activeViewingStatus by viewModel.activeViewingStatus.collectAsStateWithLifecycle()

    // Voice Call States
    val voiceCallUser by viewModel.voiceCallUser.collectAsStateWithLifecycle()
    val voiceCallState by viewModel.voiceCallState.collectAsStateWithLifecycle()
    val isCallMuted by viewModel.isCallMuted.collectAsStateWithLifecycle()
    val isCallSpeakerOn by viewModel.isCallSpeakerOn.collectAsStateWithLifecycle()
    val callDurationSeconds by viewModel.callDurationSeconds.collectAsStateWithLifecycle()

    // Auth & OTP States
    val authTargetType by viewModel.authTargetType.collectAsStateWithLifecycle()
    val authTargetInput by viewModel.authTargetInput.collectAsStateWithLifecycle()
    val generatedOtpCode by viewModel.generatedOtpCode.collectAsStateWithLifecycle()
    val otpNotificationBanner by viewModel.otpNotificationBanner.collectAsStateWithLifecycle()
    val otpErrorMessage by viewModel.otpErrorMessage.collectAsStateWithLifecycle()

    // Auth, Session & Security States
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isExistingUserDetected by viewModel.isExistingUserDetected.collectAsStateWithLifecycle()
    val otpFormattedPreview by viewModel.otpFormattedPreview.collectAsStateWithLifecycle()

    // Poke, Block, Privacy States
    val blockedUserIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()
    val reportedUserIds by viewModel.reportedUserIds.collectAsStateWithLifecycle()
    val messagePrivacySetting by viewModel.messagePrivacySetting.collectAsStateWithLifecycle()
    val pokePrivacySetting by viewModel.pokePrivacySetting.collectAsStateWithLifecycle()
    val messageRequestStatus by viewModel.messageRequestStatus.collectAsStateWithLifecycle()

    val isFilterSheetOpen by viewModel.isFilterSheetOpen.collectAsStateWithLifecycle()
    val isSideDrawerOpen by viewModel.isSideDrawerOpen.collectAsStateWithLifecycle()
    val isCountryPickerOpen by viewModel.isCountryPickerOpen.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(isSideDrawerOpen) {
        if (isSideDrawerOpen) drawerState.open() else drawerState.close()
    }

    LaunchedEffect(drawerState.isOpen) {
        if (!drawerState.isOpen && isSideDrawerOpen) {
            viewModel.setSideDrawerOpen(false)
        }
    }

    // Back handling
    BackHandler(enabled = currentScreen != AppScreen.DISCOVER && currentScreen != AppScreen.SPLASH) {
        when (currentScreen) {
            AppScreen.WELCOME -> viewModel.navigateTo(AppScreen.SPLASH)
            AppScreen.SIGNUP_MOBILE -> viewModel.navigateTo(AppScreen.WELCOME)
            AppScreen.VERIFY_OTP -> viewModel.navigateTo(AppScreen.SIGNUP_MOBILE)
            AppScreen.PROFILE_STEP_1 -> viewModel.navigateTo(AppScreen.VERIFY_OTP)
            AppScreen.PROFILE_STEP_2 -> viewModel.navigateTo(AppScreen.PROFILE_STEP_1)
            AppScreen.PROFILE_STEP_3 -> viewModel.navigateTo(AppScreen.PROFILE_STEP_2)
            AppScreen.PROFILE_VIEW -> viewModel.navigateTo(AppScreen.DISCOVER)
            AppScreen.PROPOSAL_SENT -> viewModel.navigateTo(AppScreen.MATCHES)
            AppScreen.CHAT_CONVERSATION -> viewModel.navigateTo(AppScreen.CHAT_LIST)
            else -> viewModel.navigateTo(AppScreen.DISCOVER)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentScreen == AppScreen.DISCOVER || currentScreen == AppScreen.MATCHES || currentScreen == AppScreen.CHAT_LIST || currentScreen == AppScreen.NOTIFICATIONS || currentScreen == AppScreen.PROFILE_SETTINGS,
        drawerContent = {
            SideMenuDrawer(
                onNavigate = { tab ->
                    viewModel.selectBottomTab(tab)
                    viewModel.setSideDrawerOpen(false)
                },
                onClose = {
                    viewModel.setSideDrawerOpen(false)
                }
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    AppScreen.SPLASH -> SplashScreen(
                        onSplashFinished = {
                            if (isLoggedIn) {
                                viewModel.navigateTo(AppScreen.DISCOVER)
                            } else {
                                viewModel.navigateTo(AppScreen.WELCOME)
                            }
                        }
                    )

                    AppScreen.WELCOME -> WelcomeScreen(
                        onContinueMobile = { viewModel.navigateTo(AppScreen.SIGNUP_MOBILE) },
                        onContinueGoogle = { viewModel.navigateTo(AppScreen.DISCOVER) },
                        onContinueEmail = { viewModel.navigateTo(AppScreen.SIGNUP_MOBILE) },
                        onLoginClick = { viewModel.navigateTo(AppScreen.SIGNUP_MOBILE) }
                    )

                    AppScreen.SIGNUP_MOBILE -> MobileSignupScreen(
                        selectedCountry = viewModel.selectedCountry.collectAsState().value,
                        onOpenCountryPicker = { viewModel.setCountryPickerOpen(true) },
                        onBackClick = { viewModel.navigateTo(AppScreen.WELCOME) },
                        onSendOtpClick = { targetInput, isEmail ->
                            viewModel.sendOtpToTarget(targetInput, isEmail)
                        }
                    )

                    AppScreen.VERIFY_OTP -> OtpVerificationScreen(
                        targetInput = authTargetInput,
                        isEmail = authTargetType == "EMAIL",
                        generatedOtpCode = generatedOtpCode,
                        errorMessage = otpErrorMessage,
                        isExistingUser = isExistingUserDetected,
                        formattedPreview = otpFormattedPreview,
                        onBackClick = { viewModel.navigateTo(AppScreen.SIGNUP_MOBILE) },
                        onVerifyClick = { enteredCode ->
                            viewModel.verifyEnteredOtp(
                                enteredOtp = enteredCode,
                                onSuccessExisting = { viewModel.navigateTo(AppScreen.DISCOVER) },
                                onSuccessNew = { viewModel.navigateTo(AppScreen.PROFILE_STEP_1) }
                            )
                        },
                        onResendOtpClick = { viewModel.resendOtpCode() }
                    )

                    AppScreen.PROFILE_STEP_1 -> CreateProfileStep1Screen(
                        currentProfile = userProfile,
                        onBackClick = { viewModel.navigateTo(AppScreen.VERIFY_OTP) },
                        onNextClick = { updated ->
                            viewModel.updateProfile { updated }
                            viewModel.navigateTo(AppScreen.PROFILE_STEP_2)
                        }
                    )

                    AppScreen.PROFILE_STEP_2 -> CreateProfileStep2Screen(
                        currentProfile = userProfile,
                        onBackClick = { viewModel.navigateTo(AppScreen.PROFILE_STEP_1) },
                        onNextClick = { updated ->
                            viewModel.updateProfile { updated }
                            viewModel.navigateTo(AppScreen.PROFILE_STEP_3)
                        }
                    )

                    AppScreen.PROFILE_STEP_3 -> CreateProfileStep3PhotosScreen(
                        onBackClick = { viewModel.navigateTo(AppScreen.PROFILE_STEP_2) },
                        onFinishClick = { viewModel.navigateTo(AppScreen.DISCOVER) }
                    )

                    AppScreen.DISCOVER -> DiscoverScreen(
                        users = allUsers,
                        statuses = allStatuses,
                        activeBottomTab = activeBottomTab,
                        onTabSelected = { tab -> viewModel.selectBottomTab(tab) },
                        onUserClick = { userId -> viewModel.openUserProfile(userId) },
                        onOpenDrawer = { viewModel.setSideDrawerOpen(true) },
                        onOpenFilters = { viewModel.setFilterSheetOpen(true) },
                        onAddStatusClick = { viewModel.setPostStatusDialogOpen(true) },
                        onStatusClick = { status -> viewModel.openStatusViewer(status) }
                    )

                    AppScreen.PROFILE_VIEW -> ProfileViewScreen(
                        user = selectedUser,
                        onBackClick = { viewModel.navigateTo(AppScreen.DISCOVER) },
                        onSendProposal = { matchType ->
                            viewModel.sendProposal(matchType)
                        },
                        onSendMessageClick = { userId -> viewModel.openChatWithUser(userId) },
                        onPokeClick = { user -> viewModel.pokeUser(user) },
                        onSendGiftClick = { user, gift -> viewModel.sendGiftToUser(user, gift) },
                        onReportClick = { user, reason -> viewModel.reportUser(user, reason) },
                        onBlockClick = { user ->
                            if (selectedUser?.let { blockedUserIds.contains(it.userId) } == true) {
                                viewModel.unblockUser(user.userId)
                            } else {
                                viewModel.blockUser(user)
                            }
                        },
                        onVoiceCallClick = { userId -> viewModel.startVoiceCall(userId) },
                        isBlocked = selectedUser?.let { blockedUserIds.contains(it.userId) } ?: false
                    )

                    AppScreen.PROPOSAL_SENT -> ProposalSentScreen(
                        proposalType = lastProposalType,
                        onGoToMatches = { viewModel.selectBottomTab("Matches") },
                        onBackToDiscover = { viewModel.selectBottomTab("Discover") }
                    )

                    AppScreen.MATCHES -> MatchesScreen(
                        matchedUsers = matchedUsers,
                        allUsers = allUsers,
                        blockedUserIds = blockedUserIds,
                        activeBottomTab = activeBottomTab,
                        onTabSelected = { tab -> viewModel.selectBottomTab(tab) },
                        onUserClick = { userId -> viewModel.openUserProfile(userId) },
                        onChatClick = { userId -> viewModel.openChatWithUser(userId) },
                        onPokeClick = { user -> viewModel.pokeUser(user) },
                        onSendGiftClick = { user, gift -> viewModel.sendGiftToUser(user, gift) },
                        onSendInterestClick = { user, matchType ->
                            viewModel.openUserProfile(user.userId)
                            viewModel.sendProposal(matchType)
                        }
                    )

                    AppScreen.CHAT_LIST -> ChatListScreen(
                        users = matchedUsers.ifEmpty { allUsers },
                        activeBottomTab = activeBottomTab,
                        onTabSelected = { tab -> viewModel.selectBottomTab(tab) },
                        onChatSelected = { userId -> viewModel.openChatWithUser(userId) }
                    )

                    AppScreen.CHAT_CONVERSATION -> ChatConversationScreen(
                        user = selectedUser,
                        messages = activeMessages,
                        messageRequestStatus = selectedUser?.let { messageRequestStatus[it.userId] } ?: "ACCEPTED",
                        onBackClick = { viewModel.selectBottomTab("Chats") },
                        onSendMessage = { text -> viewModel.sendMessage(text) },
                        onVoiceCallClick = { userId -> viewModel.startVoiceCall(userId) },
                        onAcceptRequest = { userId -> viewModel.acceptMessageRequest(userId) },
                        onDeclineRequest = { userId -> viewModel.declineMessageRequest(userId) },
                        onPokeBackClick = { user -> viewModel.pokeUser(user) },
                        onReportUserClick = { user -> viewModel.reportUser(user, "Inappropriate Chat") },
                        onBlockUserClick = { user -> viewModel.blockUser(user) }
                    )

                    AppScreen.NOTIFICATIONS -> NotificationsScreen(
                        notifications = notifications,
                        activeBottomTab = activeBottomTab,
                        onTabSelected = { tab -> viewModel.selectBottomTab(tab) },
                        onRespondToProposal = { id, fromUserId, pType, accepted ->
                            viewModel.respondToProposal(id, fromUserId, pType, accepted)
                        },
                        onPokeBackClick = { userId ->
                            val targetUser = allUsers.find { it.userId == userId }
                            if (targetUser != null) viewModel.pokeUser(targetUser)
                        },
                        onOpenChatClick = { userId -> viewModel.openChatWithUser(userId) }
                    )

                    AppScreen.PROFILE_SETTINGS -> ProfileAndSettingsScreen(
                        userProfile = userProfile,
                        activeBottomTab = activeBottomTab,
                        onTabSelected = { tab -> viewModel.selectBottomTab(tab) },
                        onEditProfileClick = { viewModel.navigateTo(AppScreen.PROFILE_STEP_1) },
                        onLogoutClick = { viewModel.logoutUser() },
                        pokePrivacy = pokePrivacySetting,
                        messagePrivacy = messagePrivacySetting,
                        onUpdatePokePrivacy = { viewModel.pokePrivacySetting.value = it },
                        onUpdateMessagePrivacy = { viewModel.messagePrivacySetting.value = it }
                    )
                }
            }

            // OTP Pop-up Notification Banner
            otpNotificationBanner?.let { bannerText ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = PrimaryPurple),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .fillMaxWidth()
                        .clickable { viewModel.dismissOtpBanner() }
                        .testTag("otp_notification_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = bannerText,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.dismissOtpBanner() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }

            // Post Status Dialog
            if (isPostStatusDialogOpen) {
                PostStatusDialog(
                    onDismiss = { viewModel.setPostStatusDialogOpen(false) },
                    onPostStatus = { text, bgHex -> viewModel.postStatusUpdate(text, bgHex) }
                )
            }

            // Status Viewer Dialog
            activeViewingStatus?.let { status ->
                StatusViewerDialog(
                    status = status,
                    onDismiss = { viewModel.closeStatusViewer() }
                )
            }

            // Real Time Voice Call Overlay
            if (voiceCallState != VoiceCallState.IDLE && voiceCallUser != null) {
                VoiceCallOverlay(
                    user = voiceCallUser!!,
                    callState = voiceCallState,
                    isMuted = isCallMuted,
                    isSpeakerOn = isCallSpeakerOn,
                    durationSeconds = callDurationSeconds,
                    onToggleMute = { viewModel.toggleCallMute() },
                    onToggleSpeaker = { viewModel.toggleCallSpeaker() },
                    onEndCall = { viewModel.endVoiceCall() }
                )
            }

            // Country Picker Modal Sheet
            if (isCountryPickerOpen) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.setCountryPickerOpen(false) },
                    containerColor = DarkBackground
                ) {
                    CountryCodePickerSheet(
                        onCountrySelected = { country ->
                            viewModel.selectedCountry.value = country
                            viewModel.setCountryPickerOpen(false)
                        },
                        onClose = { viewModel.setCountryPickerOpen(false) }
                    )
                }
            }

            // Filter Sheet Modal
            if (isFilterSheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.setFilterSheetOpen(false) },
                    containerColor = DarkBackground
                ) {
                    SearchFilterSheet(
                        onApplyFilters = { viewModel.setFilterSheetOpen(false) },
                        onResetFilters = { viewModel.updateFilterState { com.example.viewmodel.FilterState() } },
                        onClose = { viewModel.setFilterSheetOpen(false) }
                    )
                }
            }
        }
    }
}
