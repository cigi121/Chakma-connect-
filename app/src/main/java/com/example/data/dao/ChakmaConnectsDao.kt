package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChakmaConnectsDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    // Community Users
    @Query("SELECT * FROM chakma_users")
    fun getAllUsers(): Flow<List<ChakmaUserEntity>>

    @Query("SELECT * FROM chakma_users WHERE userId = :id LIMIT 1")
    suspend fun getUserById(id: String): ChakmaUserEntity?

    @Query("SELECT * FROM chakma_users WHERE userId = :id LIMIT 1")
    fun getUserByIdFlow(id: String): Flow<ChakmaUserEntity?>

    @Query("SELECT * FROM chakma_users WHERE isMatched = 1")
    fun getMatchedUsers(): Flow<List<ChakmaUserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<ChakmaUserEntity>)

    @Update
    suspend fun updateUser(user: ChakmaUserEntity)

    @Query("UPDATE chakma_users SET proposalStatus = :status, isMatched = :isMatched, matchType = :matchType WHERE userId = :userId")
    suspend fun updateProposalStatus(userId: String, status: String, isMatched: Boolean, matchType: String)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE conversationUserId = :userId ORDER BY timestamp ASC")
    fun getMessagesForUser(userId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE conversationUserId = :userId")
    suspend fun clearChat(userId: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE notificationId = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET actionStatus = :actionStatus WHERE notificationId = :id")
    suspend fun updateNotificationActionStatus(id: Long, actionStatus: String)

    // User Statuses
    @Query("SELECT * FROM user_status ORDER BY timestamp DESC")
    fun getAllStatuses(): Flow<List<UserStatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: UserStatusEntity)
}
