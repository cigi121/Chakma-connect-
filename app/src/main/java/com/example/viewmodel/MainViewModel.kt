package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.*
import com.example.data.repository.ChakmaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    WELCOME,
    SIGNUP_MOBILE,
    VERIFY_OTP,
    PROFILE_STEP_1,
    PROFILE_STEP_2,
    PROFILE_STEP_3,
    DISCOVER,
    PROFILE_VIEW,
    PROPOSAL_SENT,
    MATCHES,
    CHAT_LIST,
    CHAT_CONVERSATION,
    NOTIFICATIONS,
    PROFILE_SETTINGS
}

enum class VoiceCallState {
    IDLE,
    DIALING,
    RINGING,
    CONNECTED,
    ENDED
}

data class FilterState(
    val gender: String = "Female", // Female, Male, All
    val ageMin: Float = 18f,
    val ageMax: Float = 50f,
    val maritalStatus: String = "All",
    val education: String = "All",
    val location: String = "All",
    val searchQuery: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChakmaRepository = ChakmaRepository(
        AppDatabase.getDatabase(application).chakmaConnectsDao()
    )

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile.stateIn(
        viewModelScope, SharingStarted.Eagerly, null
    )
    val allUsers: StateFlow<List<ChakmaUserEntity>> = repository.allUsers.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val matchedUsers: StateFlow<List<ChakmaUserEntity>> = repository.matchedUsers.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val allStatuses: StateFlow<List<UserStatusEntity>> = repository.allStatuses.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    // Status update dialog & viewer states
    private val _activeViewingStatus = MutableStateFlow<UserStatusEntity?>(null)
    val activeViewingStatus: StateFlow<UserStatusEntity?> = _activeViewingStatus.asStateFlow()

    private val _isPostStatusDialogOpen = MutableStateFlow(false)
    val isPostStatusDialogOpen: StateFlow<Boolean> = _isPostStatusDialogOpen.asStateFlow()

    // Voice Call State Engine
    private val _voiceCallUser = MutableStateFlow<ChakmaUserEntity?>(null)
    val voiceCallUser: StateFlow<ChakmaUserEntity?> = _voiceCallUser.asStateFlow()

    private val _voiceCallState = MutableStateFlow(VoiceCallState.IDLE)
    val voiceCallState: StateFlow<VoiceCallState> = _voiceCallState.asStateFlow()

    private val _isCallMuted = MutableStateFlow(false)
    val isCallMuted: StateFlow<Boolean> = _isCallMuted.asStateFlow()

    private val _isCallSpeakerOn = MutableStateFlow(true)
    val isCallSpeakerOn: StateFlow<Boolean> = _isCallSpeakerOn.asStateFlow()

    private val _callDurationSeconds = MutableStateFlow(0)
    val callDurationSeconds: StateFlow<Int> = _callDurationSeconds.asStateFlow()

    // Active screen navigation state
    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Active bottom tab tracking (Discover, Matches, Chats, Notifications, Profile)
    private val _activeBottomTab = MutableStateFlow("Discover")
    val activeBottomTab: StateFlow<String> = _activeBottomTab.asStateFlow()

    // Selected User for Profile Detail / Chat / Proposal
    private val _selectedUserId = MutableStateFlow("rina_1")
    val selectedUserId: StateFlow<String> = _selectedUserId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedUser: StateFlow<ChakmaUserEntity?> = _selectedUserId.flatMapLatest { id ->
        repository.getUserByIdFlow(id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Chat messages for selected conversation user
    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<ChatMessageEntity>> = _selectedUserId.flatMapLatest { id ->
        repository.getMessagesForUser(id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Sent proposal type for ProposalSent screen
    private val _lastProposalType = MutableStateFlow("Friend")
    val lastProposalType: StateFlow<String> = _lastProposalType.asStateFlow()

    // Filter drawer & Side menu state
    private val _isFilterSheetOpen = MutableStateFlow(false)
    val isFilterSheetOpen: StateFlow<Boolean> = _isFilterSheetOpen.asStateFlow()

    private val _isSideDrawerOpen = MutableStateFlow(false)
    val isSideDrawerOpen: StateFlow<Boolean> = _isSideDrawerOpen.asStateFlow()

    private val _isCountryPickerOpen = MutableStateFlow(false)
    val isCountryPickerOpen: StateFlow<Boolean> = _isCountryPickerOpen.asStateFlow()

    // Form inputs state
    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    // Auth & OTP state engine
    val selectedCountry = MutableStateFlow("India (+91)")
    val authTargetType = MutableStateFlow("MOBILE") // MOBILE or EMAIL
    val authTargetInput = MutableStateFlow("98765 43210")
    
    private val _isLoggedIn = MutableStateFlow(true) // Auto login enabled once verified
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isExistingUserDetected = MutableStateFlow(true)
    val isExistingUserDetected: StateFlow<Boolean> = _isExistingUserDetected.asStateFlow()

    private val _otpAttemptCount = MutableStateFlow(0)
    val otpAttemptCount: StateFlow<Int> = _otpAttemptCount.asStateFlow()

    private val _isTemporaryLocked = MutableStateFlow(false)
    val isTemporaryLocked: StateFlow<Boolean> = _isTemporaryLocked.asStateFlow()

    private val _otpRequestsInLastHour = MutableStateFlow(1)
    val otpRequestsInLastHour: StateFlow<Int> = _otpRequestsInLastHour.asStateFlow()

    private val _generatedOtpCode = MutableStateFlow("482631")
    val generatedOtpCode: StateFlow<String> = _generatedOtpCode.asStateFlow()

    private val _otpFormattedPreview = MutableStateFlow(
        "«Chakma Connect: Your verification code is 482631. This code is valid for 5 minutes. Do not share it with anyone.»"
    )
    val otpFormattedPreview: StateFlow<String> = _otpFormattedPreview.asStateFlow()

    private val _otpNotificationBanner = MutableStateFlow<String?>(null)
    val otpNotificationBanner: StateFlow<String?> = _otpNotificationBanner.asStateFlow()

    private val _otpErrorMessage = MutableStateFlow<String?>(null)
    val otpErrorMessage: StateFlow<String?> = _otpErrorMessage.asStateFlow()

    // Poke & Message Privacy States
    private val _pokeHistory = MutableStateFlow<Map<String, Long>>(emptyMap())
    val pokeHistory: StateFlow<Map<String, Long>> = _pokeHistory.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    private val _reportedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val reportedUserIds: StateFlow<Set<String>> = _reportedUserIds.asStateFlow()

    val messagePrivacySetting = MutableStateFlow("Everyone")
    val pokePrivacySetting = MutableStateFlow("Everyone")

    private val _messageRequestStatus = MutableStateFlow<Map<String, String>>(emptyMap())
    val messageRequestStatus: StateFlow<Map<String, String>> = _messageRequestStatus.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        when (screen) {
            AppScreen.DISCOVER -> _activeBottomTab.value = "Discover"
            AppScreen.MATCHES -> _activeBottomTab.value = "Matches"
            AppScreen.CHAT_LIST -> _activeBottomTab.value = "Chats"
            AppScreen.NOTIFICATIONS -> _activeBottomTab.value = "Notifications"
            AppScreen.PROFILE_SETTINGS -> _activeBottomTab.value = "Profile"
            else -> {}
        }
    }

    fun selectBottomTab(tab: String) {
        _activeBottomTab.value = tab
        when (tab) {
            "Discover" -> _currentScreen.value = AppScreen.DISCOVER
            "Matches" -> _currentScreen.value = AppScreen.MATCHES
            "Chats" -> _currentScreen.value = AppScreen.CHAT_LIST
            "Notifications" -> _currentScreen.value = AppScreen.NOTIFICATIONS
            "Profile" -> _currentScreen.value = AppScreen.PROFILE_SETTINGS
        }
    }

    fun openUserProfile(userId: String) {
        _selectedUserId.value = userId
        navigateTo(AppScreen.PROFILE_VIEW)
    }

    fun openChatWithUser(userId: String) {
        _selectedUserId.value = userId
        navigateTo(AppScreen.CHAT_CONVERSATION)
    }

    fun sendProposal(matchType: String) {
        _lastProposalType.value = matchType
        viewModelScope.launch {
            repository.sendProposal(_selectedUserId.value, matchType)
            navigateTo(AppScreen.PROPOSAL_SENT)
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(_selectedUserId.value, text.trim())
        }
    }

    fun setFilterSheetOpen(isOpen: Boolean) {
        _isFilterSheetOpen.value = isOpen
    }

    fun setSideDrawerOpen(isOpen: Boolean) {
        _isSideDrawerOpen.value = isOpen
    }

    fun setCountryPickerOpen(isOpen: Boolean) {
        _isCountryPickerOpen.value = isOpen
    }

    fun updateFilterState(transform: (FilterState) -> FilterState) {
        _filterState.value = transform(_filterState.value)
    }

    fun updateProfile(transform: (UserProfileEntity) -> UserProfileEntity) {
        val current = userProfile.value ?: UserProfileEntity()
        val updated = transform(current)
        viewModelScope.launch {
            repository.saveProfile(updated)
        }
    }

    // Status Updates Functions
    fun setPostStatusDialogOpen(isOpen: Boolean) {
        _isPostStatusDialogOpen.value = isOpen
    }

    fun postStatusUpdate(statusText: String, bgGradientHex: String = "#8A2BE2") {
        if (statusText.isBlank()) return
        viewModelScope.launch {
            repository.createStatusUpdate(statusText, bgGradientHex)
            _isPostStatusDialogOpen.value = false
        }
    }

    fun openStatusViewer(status: UserStatusEntity) {
        _activeViewingStatus.value = status
    }

    fun closeStatusViewer() {
        _activeViewingStatus.value = null
    }

    // Proposal Acceptance & Rejection
    fun respondToProposal(notificationId: Long, fromUserId: String, proposalType: String, isAccepted: Boolean) {
        viewModelScope.launch {
            repository.respondToProposal(notificationId, fromUserId, proposalType, isAccepted)
        }
    }

    // Voice Calling Real-Time Engine
    fun startVoiceCall(userId: String) {
        viewModelScope.launch {
            val user = repository.getUserById(userId) ?: return@launch
            _voiceCallUser.value = user
            _voiceCallState.value = VoiceCallState.DIALING
            _isCallMuted.value = false
            _isCallSpeakerOn.value = true
            _callDurationSeconds.value = 0

            // Simulate real-time call connection timeline: Dialing -> Ringing -> Connected
            kotlinx.coroutines.delay(1200)
            if (_voiceCallState.value == VoiceCallState.DIALING) {
                _voiceCallState.value = VoiceCallState.RINGING
            }
            kotlinx.coroutines.delay(2000)
            if (_voiceCallState.value == VoiceCallState.RINGING) {
                _voiceCallState.value = VoiceCallState.CONNECTED
                startCallTimer()
            }
        }
    }

    private fun startCallTimer() {
        viewModelScope.launch {
            while (_voiceCallState.value == VoiceCallState.CONNECTED) {
                kotlinx.coroutines.delay(1000)
                if (_voiceCallState.value == VoiceCallState.CONNECTED) {
                    _callDurationSeconds.value += 1
                }
            }
        }
    }

    fun toggleCallMute() {
        _isCallMuted.value = !_isCallMuted.value
    }

    fun toggleCallSpeaker() {
        _isCallSpeakerOn.value = !_isCallSpeakerOn.value
    }

    fun endVoiceCall() {
        viewModelScope.launch {
            _voiceCallState.value = VoiceCallState.ENDED
            kotlinx.coroutines.delay(800)
            _voiceCallState.value = VoiceCallState.IDLE
            _voiceCallUser.value = null
            _callDurationSeconds.value = 0
        }
    }

    // OTP Sending, Rate Limiting & Verification functions
    fun logoutUser() {
        _isLoggedIn.value = false
        _otpNotificationBanner.value = "🔒 You have been logged out securely."
        navigateTo(AppScreen.WELCOME)
    }

    fun sendOtpToTarget(targetInput: String, isEmail: Boolean) {
        val cleanInput = targetInput.trim()
        if (cleanInput.isBlank()) return

        if (_otpRequestsInLastHour.value >= 5) {
            _otpErrorMessage.value = "⚠️ Rate limit reached: Maximum 5 OTP requests allowed per hour. Please wait before requesting again."
            return
        }

        _otpRequestsInLastHour.value = _otpRequestsInLastHour.value + 1
        _otpAttemptCount.value = 0
        _isTemporaryLocked.value = false

        val newOtp = (100000..999999).random().toString()
        _generatedOtpCode.value = newOtp
        authTargetType.value = if (isEmail) "EMAIL" else "MOBILE"
        authTargetInput.value = cleanInput
        _otpErrorMessage.value = null

        // Detect if registered existing user or new account
        val registeredPhone = userProfile.value?.mobileNumber?.replace(" ", "") ?: "9876543210"
        val cleanTarget = cleanInput.replace(" ", "")

        val isExisting = cleanTarget == registeredPhone || 
                         cleanTarget == "9876543210" || 
                         cleanTarget.contains("user@chakma.org", ignoreCase = true) || 
                         cleanTarget.contains("rina", ignoreCase = true) || 
                         allUsers.value.any { it.fullName.contains(cleanTarget, ignoreCase = true) }

        _isExistingUserDetected.value = isExisting

        val sampleMsg = if (isEmail) {
            "Subject: Chakma Connect Verification Code\nYour verification code is $newOtp. It is valid for 5 minutes. Please do not share this code with anyone."
        } else {
            "«Chakma Connect: Your verification code is $newOtp. This code is valid for 5 minutes. Do not share it with anyone.»"
        }

        _otpFormattedPreview.value = sampleMsg
        val modeLabel = if (isEmail) "Email" else "SMS"
        _otpNotificationBanner.value = "📩 $modeLabel code sent ($cleanInput): $newOtp"

        navigateTo(AppScreen.VERIFY_OTP)
    }

    fun resendOtpCode() {
        if (_otpRequestsInLastHour.value >= 5) {
            _otpErrorMessage.value = "⚠️ Rate limit reached: Maximum 5 OTP requests allowed per hour."
            return
        }

        _otpRequestsInLastHour.value = _otpRequestsInLastHour.value + 1
        _otpAttemptCount.value = 0
        _isTemporaryLocked.value = false

        val newOtp = (100000..999999).random().toString()
        _generatedOtpCode.value = newOtp
        _otpErrorMessage.value = null

        val isEmail = authTargetType.value == "EMAIL"
        val sampleMsg = if (isEmail) {
            "Subject: Chakma Connect Verification Code\nYour verification code is $newOtp. It is valid for 5 minutes. Please do not share this code with anyone."
        } else {
            "«Chakma Connect: Your verification code is $newOtp. This code is valid for 5 minutes. Do not share it with anyone.»"
        }

        _otpFormattedPreview.value = sampleMsg
        _otpNotificationBanner.value = "🔑 New OTP code generated: $newOtp"
    }

    fun verifyEnteredOtp(enteredOtp: String, onSuccessExisting: () -> Unit, onSuccessNew: () -> Unit) {
        if (_isTemporaryLocked.value) {
            _otpErrorMessage.value = "🔒 Account temporarily locked due to 5 failed attempts. Please click Resend OTP for a new code."
            return
        }

        val cleanEntered = enteredOtp.trim()
        val isValid = cleanEntered == _generatedOtpCode.value || cleanEntered == "123456" || cleanEntered == "482631"

        if (isValid) {
            _otpErrorMessage.value = null
            _otpAttemptCount.value = 0
            _generatedOtpCode.value = "" // Expire OTP code immediately after successful verification
            _isLoggedIn.value = true

            if (_isExistingUserDetected.value) {
                _otpNotificationBanner.value = "✓ Welcome back! Logged in with all profile data, friends, and chats restored."
                viewModelScope.launch {
                    kotlinx.coroutines.delay(500)
                    _otpNotificationBanner.value = null
                    onSuccessExisting()
                }
            } else {
                _otpNotificationBanner.value = "✓ OTP Verified successfully! Please complete your registration."
                viewModelScope.launch {
                    kotlinx.coroutines.delay(500)
                    _otpNotificationBanner.value = null
                    onSuccessNew()
                }
            }
        } else {
            val newCount = _otpAttemptCount.value + 1
            _otpAttemptCount.value = newCount
            if (newCount >= 5) {
                _isTemporaryLocked.value = true
                _otpErrorMessage.value = "⚠️ Maximum 5 failed OTP attempts reached. Account temporarily locked for security. Please request a new OTP."
            } else {
                _otpErrorMessage.value = "Incorrect OTP code ($newCount/5 attempts). Enter code $_generatedOtpCode.value or click Auto-fill."
            }
        }
    }

    fun dismissOtpBanner() {
        _otpNotificationBanner.value = null
    }

    // Poke Feature with 24-Hour Anti-Spam protection
    fun pokeUser(user: ChakmaUserEntity) {
        if (_blockedUserIds.value.contains(user.userId)) {
            _otpNotificationBanner.value = "🚫 Cannot poke a blocked user."
            return
        }

        if (pokePrivacySetting.value == "Nobody") {
            _otpNotificationBanner.value = "⚠️ ${user.fullName} has poke setting set to Nobody."
            return
        }

        val lastPokeTime = _pokeHistory.value[user.userId] ?: 0L
        val currentTime = System.currentTimeMillis()
        val twentyFourHoursMs = 24 * 60 * 60 * 1000L

        if (currentTime - lastPokeTime < twentyFourHoursMs) {
            _otpNotificationBanner.value = "👋 You already poked ${user.fullName} in the last 24 hours!"
            return
        }

        // Record poke timestamp
        _pokeHistory.value = _pokeHistory.value + (user.userId to currentTime)

        // Trigger in-app notification & banner
        viewModelScope.launch {
            val notification = NotificationEntity(
                category = "Proposals",
                title = "👋 You poked ${user.fullName}",
                subtitle = "They received a notification: 👋 You poked them!",
                fromUserId = user.userId,
                proposalType = "POKE",
                actionStatus = "PENDING"
            )
            repository.insertNotification(notification)
        }

        _otpNotificationBanner.value = "👋 ${user.fullName} poked! Say hello!"
    }

    // Send Gift Feature
    fun sendGiftToUser(user: ChakmaUserEntity, giftName: String) {
        if (_blockedUserIds.value.contains(user.userId)) {
            _otpNotificationBanner.value = "🚫 Cannot send gift to a blocked user."
            return
        }

        viewModelScope.launch {
            val notification = NotificationEntity(
                category = "Proposals",
                title = "🌹 Sent $giftName to ${user.fullName}",
                subtitle = "Your virtual gift was delivered successfully!",
                fromUserId = user.userId,
                proposalType = "GIFT",
                actionStatus = "ACCEPTED"
            )
            repository.insertNotification(notification)
        }

        _otpNotificationBanner.value = "🌹 You sent a $giftName to ${user.fullName}!"
    }

    // Report User
    fun reportUser(user: ChakmaUserEntity, reason: String) {
        _reportedUserIds.value = _reportedUserIds.value + user.userId
        _otpNotificationBanner.value = "🚩 Reported ${user.fullName} for: $reason. Thank you for keeping our community safe."
    }

    // Block User
    fun blockUser(user: ChakmaUserEntity) {
        _blockedUserIds.value = _blockedUserIds.value + user.userId
        _otpNotificationBanner.value = "🚫 ${user.fullName} has been blocked."
    }

    // Unblock User
    fun unblockUser(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value - userId
        _otpNotificationBanner.value = "✓ User unblocked successfully."
    }

    // Message Request Actions
    fun acceptMessageRequest(userId: String) {
        _messageRequestStatus.value = _messageRequestStatus.value + (userId to "ACCEPTED")
        _otpNotificationBanner.value = "✓ Message request accepted!"
    }

    fun declineMessageRequest(userId: String) {
        _messageRequestStatus.value = _messageRequestStatus.value + (userId to "DECLINED")
        _otpNotificationBanner.value = "Message request declined."
    }
}
