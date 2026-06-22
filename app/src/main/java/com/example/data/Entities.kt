package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val isCreator: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creators")
data class Creator(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val bannerColor: String = "#FF9800", // Hex color string
    val bio: String,
    val country: String,
    val category: String,
    val followersCount: Int = 120,
    val followingCount: Int = 45,
    val scheduledEventsCount: Int = 0,
    val isApproved: Boolean = true,
    val viewsCount: Int = 1420,
    val likesCount: Int = 890,
    val customBannerUrl: String? = null
)

@Entity(tableName = "livestream_events")
data class LivestreamEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val creatorId: String,
    val creatorName: String,
    val creatorAvatar: String,
    val title: String,
    val description: String,
    val scheduledTime: Long, // timestamp
    val category: String,
    val viewerCount: Int = 0,
    val isLive: Boolean = false,
    val likesCount: Int = 0,
    val streamKey: String = ""
)

@Entity(tableName = "communities")
data class Community(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val bannerColor: String, // Hex color
    val postsCount: Int = 0,
    val membersCount: Int = 0,
    val category: String = "General"
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: String, // Can be "live_[id]" or "community_[id]"
    val senderName: String,
    val senderAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystemMessage: Boolean = false,
    val senderId: String = ""
)

@Entity(tableName = "followers")
data class Follower(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val creatorId: String
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "info"
)

@Entity(tableName = "analytics")
data class Analytics(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val userGrowth: Int,
    val creatorGrowth: Int,
    val streamCount: Int,
    val engagementRate: Float, // percentage e.g. 5.4f
    val communityActivity: Int // total messages
)
