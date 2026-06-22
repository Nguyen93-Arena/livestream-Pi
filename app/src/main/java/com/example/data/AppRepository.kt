package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AppRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val creatorDao = db.creatorDao()
    private val livestreamEventDao = db.livestreamEventDao()
    private val communityDao = db.communityDao()
    private val messageDao = db.messageDao()
    private val followerDao = db.followerDao()
    private val notificationDao = db.notificationDao()
    private val analyticsDao = db.analyticsDao()

    // --- Users ---
    val allUsers: Flow<List<User>> = userDao.getAll()
    suspend fun getUserById(id: String): User? = userDao.getById(id)
    suspend fun insertUser(user: User) = userDao.insert(user)
    suspend fun updateUser(user: User) = userDao.update(user)
    fun getUserCountFlow(): Flow<Int> = userDao.getCountFlow()

    // --- Creators ---
    val allCreators: Flow<List<Creator>> = creatorDao.getAllFlow()
    val approvedCreators: Flow<List<Creator>> = creatorDao.getApprovedFlow()
    fun getCreatorByIdFlow(id: String): Flow<Creator?> = creatorDao.getByIdFlow(id)
    suspend fun getCreatorById(id: String): Creator? = creatorDao.getById(id)
    suspend fun insertCreator(creator: Creator) = creatorDao.insert(creator)
    suspend fun approveCreator(id: String) = creatorDao.approveCreator(id)
    suspend fun deleteCreator(creator: Creator) = creatorDao.delete(creator)

    // --- Livestream Events ---
    val allEvents: Flow<List<LivestreamEvent>> = livestreamEventDao.getAllFlow()
    val liveEvents: Flow<List<LivestreamEvent>> = livestreamEventDao.getLiveFlow()
    val upcomingEvents: Flow<List<LivestreamEvent>> = livestreamEventDao.getUpcomingFlow()
    fun getEventsByCreator(creatorId: String): Flow<List<LivestreamEvent>> = livestreamEventDao.getByCreatorFlow(creatorId)
    suspend fun insertEvent(event: LivestreamEvent) = livestreamEventDao.insert(event)
    suspend fun updateLiveStatus(eventId: Int, isLive: Boolean) = livestreamEventDao.updateLiveStatus(eventId, isLive)
    suspend fun updateViewerCount(eventId: Int, viewerCount: Int) = livestreamEventDao.updateViewerCount(eventId, viewerCount)
    suspend fun incrementLikes(eventId: Int) = livestreamEventDao.incrementLikes(eventId)

    // --- Communities ---
    val allCommunities: Flow<List<Community>> = communityDao.getAllFlow()
    suspend fun getCommunityById(id: Int): Community? = communityDao.getById(id)
    suspend fun insertCommunity(community: Community) = communityDao.insert(community)
    suspend fun incrementCommunityMembers(id: Int) = communityDao.incrementMembers(id)
    suspend fun incrementCommunityPosts(id: Int) = communityDao.incrementPosts(id)

    // --- Messages ---
    fun getMessagesByChannel(channelId: String): Flow<List<Message>> = messageDao.getByChannelFlow(channelId)
    suspend fun insertMessage(message: Message) {
        messageDao.insert(message)
        // If it was posted to a community channel, update community post count
        if (message.channelId.startsWith("community_")) {
            val communityId = message.channelId.removePrefix("community_").toIntOrNull()
            if (communityId != null) {
                communityDao.incrementPosts(communityId)
            }
        }
    }
    suspend fun clearMessagesByChannel(channelId: String) = messageDao.deleteByChannel(channelId)

    // --- Followers ---
    suspend fun isFollowing(userId: String, creatorId: String): Boolean {
        return followerDao.getRelation(userId, creatorId) != null
    }

    fun getFollowedCreatorIds(userId: String): Flow<List<String>> = followerDao.getFollowedCreatorIdsFlow(userId)

    suspend fun followCreator(userId: String, creatorId: String) {
        val existing = followerDao.getRelation(userId, creatorId)
        if (existing == null) {
            followerDao.insert(Follower(userId = userId, creatorId = creatorId))
            creatorDao.updateFollowers(creatorId, 1)
        }
    }

    suspend fun unfollowCreator(userId: String, creatorId: String) {
        val existing = followerDao.getRelation(userId, creatorId)
        if (existing != null) {
            followerDao.delete(userId, creatorId)
            creatorDao.updateFollowers(creatorId, -1)
        }
    }

    // --- Notifications ---
    val allNotifications: Flow<List<Notification>> = notificationDao.getAllFlow()
    suspend fun insertNotification(notification: Notification) = notificationDao.insert(notification)
    suspend fun markAsRead(id: Int) = notificationDao.markAsRead(id)
    suspend fun markAllNotificationsAsRead() = notificationDao.markAllAsRead()

    // --- Analytics ---
    val allAnalytics: Flow<List<Analytics>> = analyticsDao.getAllFlow()
    suspend fun insertAnalytics(analytics: Analytics) = analyticsDao.insert(analytics)
}
