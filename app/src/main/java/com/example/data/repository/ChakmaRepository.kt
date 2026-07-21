package com.example.data.repository

import com.example.data.dao.ChakmaConnectsDao
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

class ChakmaRepository(private val dao: ChakmaConnectsDao) {

    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()
    val allUsers: Flow<List<ChakmaUserEntity>> = dao.getAllUsers()
    val matchedUsers: Flow<List<ChakmaUserEntity>> = dao.getMatchedUsers()
    val notifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
    val allStatuses: Flow<List<UserStatusEntity>> = dao.getAllStatuses()

    fun getMessagesForUser(userId: String): Flow<List<ChatMessageEntity>> {
        return dao.getMessagesForUser(userId)
    }

    fun getUserByIdFlow(userId: String): Flow<ChakmaUserEntity?> {
        return dao.getUserByIdFlow(userId)
    }

    suspend fun getUserById(userId: String): ChakmaUserEntity? {
        return dao.getUserById(userId)
    }

    suspend fun insertNotification(notification: NotificationEntity) {
        dao.insertNotification(notification)
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.insertOrUpdateProfile(profile)
    }

    suspend fun sendProposal(userId: String, matchType: String) {
        val user = dao.getUserById(userId) ?: return
        val status = when (matchType) {
            "Friend" -> "FRIEND_SENT"
            "Love" -> "LOVE_SENT"
            "Marriage" -> "MARRIAGE_SENT"
            else -> "FRIEND_SENT"
        }
        dao.updateProposalStatus(userId, status, isMatched = true, matchType = matchType)

        // Add a notification for sent proposal
        dao.insertNotification(
            NotificationEntity(
                category = "Proposals",
                title = "${user.fullName} proposal sent",
                subtitle = "You sent a $matchType proposal to ${user.fullName}",
                fromUserId = userId,
                timeFormatted = "Just now"
            )
        )
    }

    suspend fun sendMessage(userId: String, text: String, imageUrl: String = "") {
        val msg = ChatMessageEntity(
            conversationUserId = userId,
            senderId = "me",
            text = text,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis(),
            timeFormatted = "Just now"
        )
        dao.insertMessage(msg)
    }

    suspend fun createStatusUpdate(statusText: String, bgGradientHex: String = "#8A2BE2") {
        val status = UserStatusEntity(
            userId = "me",
            userName = "My Status",
            userAvatarHex = "#FF2E84",
            statusText = statusText,
            bgGradientHex = bgGradientHex,
            timestamp = System.currentTimeMillis(),
            timeFormatted = "Just now"
        )
        dao.insertStatus(status)
    }

    suspend fun respondToProposal(notificationId: Long, fromUserId: String, proposalType: String, isAccepted: Boolean) {
        val action = if (isAccepted) "ACCEPTED" else "REJECTED"
        dao.updateNotificationActionStatus(notificationId, action)

        val user = dao.getUserById(fromUserId)
        val userName = user?.fullName ?: "Member"

        if (isAccepted) {
            dao.updateProposalStatus(fromUserId, "ACCEPTED", isMatched = true, matchType = proposalType)
            dao.insertNotification(
                NotificationEntity(
                    category = "Proposals",
                    title = "Proposal Accepted! 🎉",
                    subtitle = "You accepted $userName's $proposalType proposal. You can now chat freely!",
                    fromUserId = fromUserId,
                    proposalType = proposalType,
                    actionStatus = "ACCEPTED",
                    timeFormatted = "Just now"
                )
            )
        } else {
            dao.updateProposalStatus(fromUserId, "REJECTED", isMatched = false, matchType = "")
            dao.insertNotification(
                NotificationEntity(
                    category = "Proposals",
                    title = "Proposal Declined",
                    subtitle = "You declined $userName's $proposalType proposal.",
                    fromUserId = fromUserId,
                    proposalType = proposalType,
                    actionStatus = "REJECTED",
                    timeFormatted = "Just now"
                )
            )
        }
    }

    suspend fun seedInitialDataIfEmpty() {
        // Seed Profile if empty
        val currentProfile = dao.getUserProfile()
        dao.insertOrUpdateProfile(
            UserProfileEntity(
                id = 1,
                fullName = "Rina Chakma",
                gender = "Female",
                dateOfBirth = "12 Mar 1996",
                maritalStatus = "Widow",
                village = "Diyun",
                district = "Changlang",
                state = "Arunachal Pradesh",
                country = "India (+91)",
                mobileNumber = "98765 43210",
                education = "Graduate",
                occupation = "Teacher",
                aboutMe = "I am a simple, honest and family oriented person. I respect our culture and traditions.",
                height = "5'2\" (157 cm)",
                isProfileComplete = true
            )
        )

        // Seed Users
        val users = listOf(
            ChakmaUserEntity(
                userId = "rina_1",
                fullName = "Rina Chakma",
                age = 28,
                village = "Diyun",
                district = "Changlang",
                state = "Arunachal Pradesh",
                country = "India",
                maritalStatus = "Widow",
                education = "Graduate",
                occupation = "Teacher",
                matchPercentage = 92,
                height = "5'2\" (157 cm)",
                isVerified = true,
                isOnline = true,
                bio = "I am a simple, honest and family oriented person. I respect our culture and traditions.",
                avatarColorHex = "#8A2BE2",
                proposalStatus = "FRIEND_SENT",
                isMatched = true,
                matchType = "Friend",
                lastActiveTime = "09:40 AM"
            ),
            ChakmaUserEntity(
                userId = "maya_2",
                fullName = "Maya Chakma",
                age = 24,
                village = "Lamka",
                district = "Churachandpur",
                state = "Manipur",
                country = "India",
                maritalStatus = "Never Married",
                education = "Post Graduate",
                occupation = "Software Engineer",
                matchPercentage = 88,
                height = "5'4\" (162 cm)",
                isVerified = true,
                isOnline = true,
                bio = "Tech enthusiast & traditional weave collector. Love traveling and reading books.",
                avatarColorHex = "#FF2E84",
                proposalStatus = "FRIEND_SENT",
                isMatched = true,
                matchType = "Friend",
                lastActiveTime = "09:30 AM"
            ),
            ChakmaUserEntity(
                userId = "puja_3",
                fullName = "Puja Chakma",
                age = 26,
                village = "Aizawl",
                district = "Aizawl",
                state = "Mizoram",
                country = "India",
                maritalStatus = "Never Married",
                education = "Graduate",
                occupation = "Nurse",
                matchPercentage = 95,
                height = "5'3\" (160 cm)",
                isVerified = true,
                isOnline = true,
                bio = "Compassionate nurse who loves classical Chakma music and community volunteering.",
                avatarColorHex = "#9B59B6",
                proposalStatus = "LOVE_SENT",
                isMatched = true,
                matchType = "Love",
                lastActiveTime = "Yesterday"
            ),
            ChakmaUserEntity(
                userId = "tina_4",
                fullName = "Tina Chakma",
                age = 29,
                village = "Shillong",
                district = "East Khasi Hills",
                state = "Meghalaya",
                country = "India",
                maritalStatus = "Divorced",
                education = "Graduate",
                occupation = "Entrepreneur",
                matchPercentage = 85,
                height = "5'1\" (155 cm)",
                isVerified = true,
                isOnline = false,
                bio = "Building my own handicraft store. Passionate about cultural preservation.",
                avatarColorHex = "#3498DB",
                proposalStatus = "MARRIAGE_SENT",
                isMatched = true,
                matchType = "Marriage",
                lastActiveTime = "Yesterday"
            ),
            ChakmaUserEntity(
                userId = "niha_5",
                fullName = "Niha Chakma",
                age = 27,
                village = "Dhola",
                district = "Tinsukia",
                state = "Assam",
                country = "India",
                maritalStatus = "Never Married",
                education = "Graduate",
                occupation = "Graphic Designer",
                matchPercentage = 90,
                height = "5'5\" (165 cm)",
                isVerified = true,
                isOnline = true,
                bio = "Digital artist & foodie. Passionate about visual storytelling.",
                avatarColorHex = "#E67E22",
                proposalStatus = "NONE",
                isMatched = true,
                matchType = "Friend",
                lastActiveTime = "2 Days Ago"
            ),
            ChakmaUserEntity(
                userId = "anita_6",
                fullName = "Anita Chakma",
                age = 23,
                village = "Bengaluru",
                district = "Bengaluru Urban",
                state = "Karnataka",
                country = "India",
                maritalStatus = "Never Married",
                education = "Graduate",
                occupation = "Student",
                matchPercentage = 82,
                height = "5'2\" (157 cm)",
                isVerified = true,
                isOnline = false,
                bio = "Final year student. Exploring new cultures and Chakma language literature.",
                avatarColorHex = "#1ABC9C",
                proposalStatus = "NONE",
                isMatched = false,
                matchType = "",
                lastActiveTime = "Offline"
            )
        )
        dao.insertUsers(users)

        // Seed Initial Messages for Rina Chakma
        val messagesRina = listOf(
            ChatMessageEntity(
                conversationUserId = "rina_1",
                senderId = "rina_1",
                text = "Hi, how are you?",
                timestamp = System.currentTimeMillis() - 600000,
                timeFormatted = "09:30 AM"
            ),
            ChatMessageEntity(
                conversationUserId = "rina_1",
                senderId = "me",
                text = "I'm good, thank you!",
                timestamp = System.currentTimeMillis() - 500000,
                timeFormatted = "09:30 AM"
            ),
            ChatMessageEntity(
                conversationUserId = "rina_1",
                senderId = "rina_1",
                text = "Where are you from?",
                timestamp = System.currentTimeMillis() - 400000,
                timeFormatted = "09:31 AM"
            ),
            ChatMessageEntity(
                conversationUserId = "rina_1",
                senderId = "me",
                text = "I'm from Diyun, Changlang.",
                timestamp = System.currentTimeMillis() - 300000,
                timeFormatted = "09:31 AM"
            ),
            ChatMessageEntity(
                conversationUserId = "rina_1",
                senderId = "rina_1",
                text = "That's great! 😊",
                timestamp = System.currentTimeMillis() - 200000,
                timeFormatted = "09:35 AM"
            )
        )
        for (m in messagesRina) dao.insertMessage(m)

        // Seed Initial Notifications matching screen 14
        val initialNotifications = listOf(
            NotificationEntity(
                category = "Proposals",
                title = "Rina Chakma",
                subtitle = "sent you a Love proposal",
                fromUserId = "rina_1",
                proposalType = "Love",
                actionStatus = "PENDING",
                timeFormatted = "09:40 AM"
            ),
            NotificationEntity(
                category = "Proposals",
                title = "Maya Chakma",
                subtitle = "sent you a Friend proposal",
                fromUserId = "maya_2",
                proposalType = "Friend",
                actionStatus = "PENDING",
                timeFormatted = "09:20 AM"
            ),
            NotificationEntity(
                category = "Messages",
                title = "Puja Chakma",
                subtitle = "sent you a message",
                fromUserId = "puja_3",
                timeFormatted = "Yesterday"
            ),
            NotificationEntity(
                category = "System",
                title = "New user registered",
                subtitle = "Review and verify",
                fromUserId = "",
                timeFormatted = "Yesterday"
            ),
            NotificationEntity(
                category = "System",
                title = "Community Announcement",
                subtitle = "New culture program on 25 May 2025.",
                fromUserId = "",
                timeFormatted = "2 Days Ago"
            )
        )
        for (n in initialNotifications) dao.insertNotification(n)

        // Seed Initial User Statuses
        val initialStatuses = listOf(
            UserStatusEntity(
                userId = "maya_2",
                userName = "Maya Chakma",
                userAvatarHex = "#FF2E84",
                statusText = "Preparing traditional Bizu weaving patterns! 🌸✨",
                bgGradientHex = "#FF2E84",
                timeFormatted = "2h ago"
            ),
            UserStatusEntity(
                userId = "puja_3",
                userName = "Puja Chakma",
                userAvatarHex = "#9B59B6",
                statusText = "Beautiful peaceful morning in Aizawl hills 🌿☕",
                bgGradientHex = "#9B59B6",
                timeFormatted = "4h ago"
            ),
            UserStatusEntity(
                userId = "rina_1",
                userName = "Rina Chakma",
                userAvatarHex = "#8A2BE2",
                statusText = "Teaching primary school students traditional songs today 🎶📚",
                bgGradientHex = "#8A2BE2",
                timeFormatted = "6h ago"
            ),
            UserStatusEntity(
                userId = "tina_4",
                userName = "Tina Chakma",
                userAvatarHex = "#3498DB",
                statusText = "New handloom products launched in store! 🛍️🧶",
                bgGradientHex = "#3498DB",
                timeFormatted = "12h ago"
            )
        )
        for (s in initialStatuses) dao.insertStatus(s)
    }
}
