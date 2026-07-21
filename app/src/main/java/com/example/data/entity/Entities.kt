package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "Rina Chakma",
    val gender: String = "Female",
    val dateOfBirth: String = "12 Mar 1996",
    val maritalStatus: String = "Widow",
    val village: String = "Diyun",
    val district: String = "Changlang",
    val state: String = "Arunachal Pradesh",
    val country: String = "India (+91)",
    val mobileNumber: String = "98765 43210",
    val education: String = "Graduate",
    val occupation: String = "Teacher",
    val aboutMe: String = "I am a simple, honest and family oriented person. I respect our culture and traditions.",
    val height: String = "5'2\" (157 cm)",
    val profilePhotoUri: String = "",
    val photosJson: String = "",
    val isProfileComplete: Boolean = true
)

@Entity(tableName = "chakma_users")
data class ChakmaUserEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val age: Int,
    val village: String,
    val district: String,
    val state: String,
    val country: String = "India",
    val maritalStatus: String,
    val education: String,
    val occupation: String,
    val matchPercentage: Int,
    val height: String,
    val isVerified: Boolean = true,
    val isOnline: Boolean = true,
    val bio: String,
    val avatarColorHex: String = "#8A2BE2",
    val avatarPhotoUrl: String = "",
    val proposalStatus: String = "NONE", // NONE, FRIEND_SENT, LOVE_SENT, MARRIAGE_SENT, ACCEPTED
    val isMatched: Boolean = false,
    val matchType: String = "", // Friend, Love, Marriage
    val lastActiveTime: String = "09:40 AM"
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val messageId: Long = 0,
    val conversationUserId: String,
    val senderId: String, // "me" or userId
    val text: String,
    val imageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val timeFormatted: String = "09:30 AM",
    val isUnread: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val notificationId: Long = 0,
    val category: String, // Proposals, Messages, System
    val title: String,
    val subtitle: String,
    val fromUserId: String = "",
    val proposalType: String = "Friend", // Friend, Love, Marriage
    val actionStatus: String = "PENDING", // PENDING, ACCEPTED, REJECTED, NONE
    val timestamp: Long = System.currentTimeMillis(),
    val timeFormatted: String = "09:40 AM",
    val isRead: Boolean = false
)

@Entity(tableName = "user_status")
data class UserStatusEntity(
    @PrimaryKey(autoGenerate = true) val statusId: Long = 0,
    val userId: String,
    val userName: String,
    val userAvatarHex: String = "#8A2BE2",
    val statusText: String,
    val bgGradientHex: String = "#8A2BE2",
    val timestamp: Long = System.currentTimeMillis(),
    val timeFormatted: String = "Just now",
    val isSeen: Boolean = false
)
