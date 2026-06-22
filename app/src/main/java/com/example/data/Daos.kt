package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAll(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: String): User?

    @Query("SELECT COUNT(*) FROM users")
    fun getCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)

    @Update
    suspend fun update(user: User)
}

@Dao
interface CreatorDao {
    @Query("SELECT * FROM creators ORDER BY followersCount DESC")
    fun getAllFlow(): Flow<List<Creator>>

    @Query("SELECT * FROM creators WHERE isApproved = 1 ORDER BY followersCount DESC")
    fun getApprovedFlow(): Flow<List<Creator>>

    @Query("SELECT * FROM creators WHERE id = :id")
    suspend fun getById(id: String): Creator?

    @Query("SELECT * FROM creators WHERE id = :id")
    fun getByIdFlow(id: String): Flow<Creator?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(creator: Creator)

    @Query("UPDATE creators SET followersCount = followersCount + :delta WHERE id = :id")
    suspend fun updateFollowers(id: String, delta: Int)

    @Query("UPDATE creators SET isApproved = 1 WHERE id = :id")
    suspend fun approveCreator(id: String)

    @Delete
    suspend fun delete(creator: Creator)
}

@Dao
interface LivestreamEventDao {
    @Query("SELECT * FROM livestream_events ORDER BY scheduledTime ASC")
    fun getAllFlow(): Flow<List<LivestreamEvent>>

    @Query("SELECT * FROM livestream_events WHERE isLive = 1 ORDER BY viewerCount DESC")
    fun getLiveFlow(): Flow<List<LivestreamEvent>>

    @Query("SELECT * FROM livestream_events WHERE isLive = 0 ORDER BY scheduledTime ASC")
    fun getUpcomingFlow(): Flow<List<LivestreamEvent>>

    @Query("SELECT * FROM livestream_events WHERE creatorId = :creatorId ORDER BY scheduledTime ASC")
    fun getByCreatorFlow(creatorId: String): Flow<List<LivestreamEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: LivestreamEvent)

    @Query("UPDATE livestream_events SET isLive = :isLive WHERE id = :eventId")
    suspend fun updateLiveStatus(eventId: Int, isLive: Boolean)

    @Query("UPDATE livestream_events SET viewerCount = :viewerCount WHERE id = :eventId")
    suspend fun updateViewerCount(eventId: Int, viewerCount: Int)

    @Query("UPDATE livestream_events SET likesCount = likesCount + 1 WHERE id = :eventId")
    suspend fun incrementLikes(eventId: Int)
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM communities ORDER BY membersCount DESC")
    fun getAllFlow(): Flow<List<Community>>

    @Query("SELECT * FROM communities WHERE id = :id")
    suspend fun getById(id: Int): Community?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(community: Community)

    @Query("UPDATE communities SET membersCount = membersCount + 1 WHERE id = :id")
    suspend fun incrementMembers(id: Int)

    @Query("UPDATE communities SET postsCount = postsCount + 1 WHERE id = :id")
    suspend fun incrementPosts(id: Int)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun getByChannelFlow(channelId: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: Message)

    @Query("DELETE FROM messages WHERE channelId = :channelId")
    suspend fun deleteByChannel(channelId: String)
}

@Dao
interface FollowerDao {
    @Query("SELECT * FROM followers WHERE userId = :userId AND creatorId = :creatorId")
    suspend fun getRelation(userId: String, creatorId: String): Follower?

    @Query("SELECT creatorId FROM followers WHERE userId = :userId")
    fun getFollowedCreatorIdsFlow(userId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(follower: Follower)

    @Query("DELETE FROM followers WHERE userId = :userId AND creatorId = :creatorId")
    suspend fun delete(userId: String, creatorId: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: Notification)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM analytics ORDER BY date ASC")
    fun getAllFlow(): Flow<List<Analytics>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(analytics: Analytics)
}
