package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) : AndroidViewModel(application) {

    // Database and Repository reference
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = AppRepository(database)

    // Current logged-in user profile
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Screen States mapping database reactive flows
    val allCreators: StateFlow<List<Creator>> = repository.allCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedCreators: StateFlow<List<Creator>> = repository.approvedCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveEvents: StateFlow<List<LivestreamEvent>> = repository.liveEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingEvents: StateFlow<List<LivestreamEvent>> = repository.upcomingEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCommunities: StateFlow<List<Community>> = repository.allCommunities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<Notification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnalytics: StateFlow<List<Analytics>> = repository.allAnalytics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Selection States ---
    private val _activeStreamId = MutableStateFlow<Int?>(null)
    val activeStream: StateFlow<LivestreamEvent?> = _activeStreamId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.allEvents.map { list -> list.find { it.id == id } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeMessages: StateFlow<List<Message>> = _activeStreamId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getMessagesByChannel("live_$id")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeCommunityId = MutableStateFlow<Int?>(null)
    val activeCommunity: StateFlow<Community?> = _activeCommunityId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.allCommunities.map { list -> list.find { it.id == id } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _activeCommunityChannel = MutableStateFlow("general")
    val activeCommunityChannel: StateFlow<String> = _activeCommunityChannel.asStateFlow()

    fun selectCommunityChannel(channel: String) {
        _activeCommunityChannel.value = channel
    }

    val activeCommunityMessages: StateFlow<List<Message>> = combine(
        _activeCommunityId,
        _activeCommunityChannel
    ) { id, channel ->
        id to channel
    }.flatMapLatest { (id, channel) ->
        if (id == null) flowOf(emptyList())
        else repository.getMessagesByChannel("community_${id}_$channel")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Map of followed creator IDs for the current user
    val followedCreatorIds: StateFlow<List<String>> = repository.getFollowedCreatorIds("pioneer_me")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated comments list to trigger random chatbot activity in the active stream
    private val chatbotPool = listOf(
        "This is huge for Pi Network! 🚀✨",
        "Hello from Tokyo pioneers! 🇯🇵",
        "Amazing stream quality, so glad to be here!",
        "Wait, can you explain the mainnet deployment again?",
        "Beautiful acoustics Sophia! 😍🎸",
        "Elena, your vector brush is incredible!",
        "Any node hosting recommendations?",
        "Supporting the ecosystem 100%! Pi Live is awesome.",
        "Pi Core Team check this out!",
        "Let's go Pioneers!"
    )

    private val botNames = listOf(
        "DecentralizedPi", "PiExplorer42", "TokyoPioneer", "Lovelace_Pi", "NodeMaster_99",
        "SkyMiner", "CryptoVanguard", "GenesisPi", "KotlinCoder", "AcousticPioneer"
    )

    init {
        // Load default current user on initiation
        viewModelScope.launch {
            repository.getUserById("pioneer_me")?.let {
                _currentUser.value = it
            } ?: run {
                // Pre-seed manually just in case onCreate callback has not finished
                val defaultUser = User(
                    id = "pioneer_me",
                    username = "pi_pioneer_99",
                    displayName = "Pioneer Creator",
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80",
                    isCreator = false
                )
                repository.insertUser(defaultUser)
                _currentUser.value = defaultUser
            }
        }

        // Start active loop for stream viewer count and bot message simulation
        startLiveRoomSimulator()
    }

    // --- Stream room simulations ---
    fun selectActiveStream(eventId: Int?) {
        _activeStreamId.value = eventId
    }

    fun selectActiveCommunity(communityId: Int?) {
        _activeCommunityId.value = communityId
    }

    fun sendMessage(channelId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val sender = _currentUser.value
            val message = Message(
                channelId = channelId,
                senderName = sender?.displayName ?: "Anonymous Pioneer",
                senderAvatar = sender?.avatarUrl ?: "",
                text = text,
                senderId = sender?.id ?: "unknown"
            )
            repository.insertMessage(message)
        }
    }

    fun toggleFollowCreator(creatorId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val list = followedCreatorIds.value
            if (list.contains(creatorId)) {
                repository.unfollowCreator("pioneer_me", creatorId)
            } else {
                repository.followCreator("pioneer_me", creatorId)
                // Add notification
                repository.getCreatorById(creatorId)?.let {
                    repository.insertNotification(
                        Notification(
                            title = "💖 New Follow",
                            message = "You followed ${it.displayName}! You will now receive notifications about their streams.",
                            type = "follow"
                        )
                    )
                }
            }
        }
    }

    fun likeStream(eventId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.incrementLikes(eventId)
        }
    }

    fun getCreatorByIdFlow(id: String): Flow<Creator?> = repository.allCreators
        .map { list -> list.find { it.id == id } }

    // --- Creator application flow ---
    fun submitCreatorApplication(
        username: String,
        displayName: String,
        bio: String,
        country: String,
        category: String,
        proposedSchedule: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // Create pending creator object
            val creator = Creator(
                id = "pioneer_me", // Maps directly to current user ID
                username = username.lowercase().replace(" ", "_"),
                displayName = displayName,
                avatarUrl = _currentUser.value?.avatarUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80",
                bannerColor = "#FF9800",
                bio = bio,
                country = country,
                category = category,
                followersCount = 0,
                followingCount = 0,
                viewsCount = 0,
                likesCount = 0,
                isApproved = false // Requires Admin approval
            )
            repository.insertCreator(creator)

            // Modify user entity to specify that they have applied
            _currentUser.value?.let {
                val updated = it.copy(isCreator = true)
                repository.updateUser(updated)
                _currentUser.value = updated
            }

            // Schedule a simulated livestream event based on chosen schedule
            val livestreamEvent = LivestreamEvent(
                creatorId = "pioneer_me",
                creatorName = displayName,
                creatorAvatar = _currentUser.value?.avatarUrl ?: "",
                title = "🚀 Welcome to my First Pi Stream! ($category) 💻",
                description = "Plan: $bio. Regular streaming schedule: $proposedSchedule.",
                scheduledTime = System.currentTimeMillis() + 48 * 60 * 60 * 1000, // 2 days in future
                category = category,
                viewerCount = 0,
                isLive = false,
                likesCount = 0,
                streamKey = "pioneer_me_masterclass"
            )
            repository.insertEvent(livestreamEvent)

            // Insert system notification
            repository.insertNotification(
                Notification(
                    title = "📝 Application Submitted!",
                    message = "Your creator application as '$displayName' is pending review. Head to the Admin panel to approve it instantly!",
                    type = "application"
                )
            )
        }
    }

    fun scheduleNewLivestreamEvent(title: String, description: String, category: String, scheduledTimeOffsetHours: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val userProfile = _currentUser.value
            val event = LivestreamEvent(
                creatorId = userProfile?.id ?: "unknown",
                creatorName = userProfile?.displayName ?: "Unknown Pioneer",
                creatorAvatar = userProfile?.avatarUrl ?: "",
                title = title,
                description = description,
                scheduledTime = System.currentTimeMillis() + scheduledTimeOffsetHours * 60 * 60 * 1000L,
                category = category,
                viewerCount = 0,
                isLive = false,
                likesCount = 0,
                streamKey = "custom_scheduled_${System.currentTimeMillis()}"
            )
            repository.insertEvent(event)
            repository.insertNotification(
                Notification(
                    title = "📅 Stream Scheduled!",
                    message = "Your stream '$title' is scheduled in the Event Calendar. Remind your community!",
                    type = "calendar"
                )
            )
        }
    }

    fun toggleEventLiveStatus(eventId: Int, goLive: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLiveStatus(eventId, goLive)
            if (goLive) {
                // Set reasonable viewer count
                repository.updateViewerCount(eventId, (50..250).random())
                repository.insertNotification(
                    Notification(
                        title = "🔴 Creator is Live!",
                        message = "A stream has started broadcasting live. Go check it out!",
                        type = "live"
                    )
                )
            } else {
                repository.updateViewerCount(eventId, 0)
            }
        }
    }

    // --- Admin panel functionality ---
    fun adminApproveCreatorApplication(creatorId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.approveCreator(creatorId)
            repository.getCreatorById(creatorId)?.let { creator ->
                repository.insertNotification(
                    Notification(
                        title = "🎉 Application Approved!",
                        message = "Congratulations! Your application as '${creator.displayName}' matches ecosystem compliance. You are now live!",
                        type = "system"
                    )
                )
            }
        }
    }

    fun adminRejectCreatorApplication(creatorId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val creator = repository.getCreatorById(creatorId)
            if (creator != null) {
                repository.deleteCreator(creator)
                // revert isCreator status
                if (creatorId == "pioneer_me") {
                    _currentUser.value?.let {
                        val updated = it.copy(isCreator = false)
                        repository.updateUser(updated)
                        _currentUser.value = updated
                    }
                }
                repository.insertNotification(
                    Notification(
                        title = "⚠️ Creator Application Denied",
                        message = "The application for '${creator.displayName}' was rejected during admin compliance review.",
                        type = "alert"
                    )
                )
            }
        }
    }

    // Moderate/Remove chat comments
    fun clearChatChannel(channelId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearMessagesByChannel(channelId)
            repository.insertNotification(
                Notification(
                    title = "🛡️ Channel Moderated",
                    message = "The discussion stream for $channelId was successfully wiped by moderation command.",
                    type = "security"
                )
            )
        }
    }

    // Mark notifications as read
    fun markNotificationRead(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAsRead(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAllNotificationsAsRead()
        }
    }

    // Periodic simulation loop for chatbot messages and viewer metrics flushes, mimicking realistic interactive media activity
    private fun startLiveRoomSimulator() {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(12000) // Pulse every 12 seconds
                val activeStreamId = _activeStreamId.value
                val isLiveState = activeStream.value?.isLive ?: false

                if (activeStreamId != null && isLiveState) {
                    // 1. Simulate a bot comment with 60% probability
                    if (Math.random() > 0.4) {
                        val botName = botNames.random()
                        val botText = chatbotPool.random()
                        val message = Message(
                            channelId = "live_$activeStreamId",
                            senderName = botName,
                            senderAvatar = "",
                            text = botText,
                            isSystemMessage = false
                        )
                        repository.insertMessage(message)
                    }

                    // 2. Adjust viewership marginally to fluctuate naturally
                    val currentViewerCount = activeStream.value?.viewerCount ?: 100
                    val delta = (-30..35).random()
                    val newViewerCount = (currentViewerCount + delta).coerceAtLeast(15)
                    repository.updateViewerCount(activeStreamId, newViewerCount)
                }

                // Random platform activity simulation
                // Let's add a slight growth of users and community posts in background to make dashboard dynamic!
                if (Math.random() > 0.8) {
                    val activeCommId = _activeCommunityId.value
                    if (activeCommId != null) {
                        val randomPosters = listOf("EduPioneer", "GlobalNode_A", "PiEcosys", "Web3Explorer")
                        val randomText = listOf(
                            "Have you guys checked out the new scheduled stream for tomorrow?",
                            "Yes, global nodes are performing beautifully.",
                            "Excited to participate in the upcoming ecosystem test milestones!",
                            "Pi Live Network is exactly what our global Web3 space was missing!"
                        )
                        repository.insertMessage(
                            Message(
                                channelId = "community_$activeCommId",
                                senderName = randomPosters.random(),
                                senderAvatar = "",
                                text = randomText.random()
                            )
                        )
                    }
                }
            }
        }
    }
}
