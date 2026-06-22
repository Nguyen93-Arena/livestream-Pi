package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Creator::class,
        LivestreamEvent::class,
        Community::class,
        Message::class,
        Follower::class,
        Notification::class,
        Analytics::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun creatorDao(): CreatorDao
    abstract fun livestreamEventDao(): LivestreamEventDao
    abstract fun communityDao(): CommunityDao
    abstract fun messageDao(): MessageDao
    abstract fun followerDao(): FollowerDao
    abstract fun notificationDao(): NotificationDao
    abstract fun analyticsDao(): AnalyticsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pi_live_network_db"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            // 1. Seed Current User
            db.userDao().insert(
                User(
                    id = "pioneer_me",
                    username = "pi_pioneer_99",
                    displayName = "Pioneer Creator",
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80",
                    isCreator = false
                )
            )

            // Seed other user entries for creators
            db.userDao().insert(User("creator_alex", "alex_pimaster", "Alex PiMaster", "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=200&q=80", true))
            db.userDao().insert(User("creator_sophia", "sophia_stark", "Sophia Stark", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80", true))
            db.userDao().insert(User("creator_elena", "elena_live", "Elena Streamer", "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=200&q=80", true))
            db.userDao().insert(User("creator_david", "david_tech", "David Blockchain", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80", true))

            // 2. Seed Creators
            db.creatorDao().insert(
                Creator(
                    id = "creator_alex",
                    username = "alex_pimaster",
                    displayName = "Alex PiMaster",
                    avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=200&q=80",
                    bannerColor = "#673AB7",
                    bio = "Teaching pioneers how to secure their nodes and build amazing decentralized Apps on Pi Network. Streaming weekly masterclasses.",
                    country = "United States",
                    category = "Tech & Education",
                    followersCount = 24500,
                    followingCount = 143,
                    viewsCount = 125000,
                    likesCount = 48000
                )
            )

            db.creatorDao().insert(
                Creator(
                    id = "creator_sophia",
                    username = "sophia_stark",
                    displayName = "Sophia Stark",
                    avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80",
                    bannerColor = "#E91E63",
                    bio = "Acoustic singer, loop enthusiast, and proud web3 vanguard. Join me for weekly live sessions, music chat, and community voting!",
                    country = "Germany",
                    category = "Entertainment",
                    followersCount = 18200,
                    followingCount = 290,
                    viewsCount = 98000,
                    likesCount = 37200
                )
            )

            db.creatorDao().insert(
                Creator(
                    id = "creator_elena",
                    username = "elena_live",
                    displayName = "Elena Streamer",
                    avatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=200&q=80",
                    bannerColor = "#9C27B0",
                    bio = "Web3 artist, retro streamer, and positive-vibe warrior from Vietnam. Let's chat, doodle, and talk about creator economies!",
                    country = "Vietnam",
                    category = "Gaming & Chat",
                    followersCount = 31800,
                    followingCount = 412,
                    viewsCount = 205000,
                    likesCount = 91000
                )
            )

            db.creatorDao().insert(
                Creator(
                    id = "creator_david",
                    username = "david_tech",
                    displayName = "David Blockchain",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80",
                    bannerColor = "#009688",
                    bio = "Deep dives into crypto scalability, tokenomics structure, and microtransaction systems in emerging markets.",
                    country = "Nigeria",
                    category = "Finance",
                    followersCount = 9120,
                    followingCount = 65,
                    viewsCount = 41000,
                    likesCount = 15300
                )
            )

            // 3. Seed LivestreamEvents (both Simulated Live now and Upcoming Scheduled)
            db.livestreamEventDao().insert(
                LivestreamEvent(
                    id = 1,
                    creatorId = "creator_sophia",
                    creatorName = "Sophia Stark",
                    creatorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80",
                    title = "✨ Acoustic Jam & Sunday Sunset Covers 🎸",
                    description = "Take a breath, relax, and request your favorite tracks. Talking about the power of global decentralized creator models in Pi ecosystem.",
                    scheduledTime = System.currentTimeMillis() - 15 * 60 * 1000, // started 15m ago
                    category = "Entertainment",
                    viewerCount = 1254,
                    isLive = true,
                    likesCount = 8904,
                    streamKey = "live_sophia_stark_sunday"
                )
            )

            db.livestreamEventDao().insert(
                LivestreamEvent(
                    id = 2,
                    creatorId = "creator_elena",
                    creatorName = "Elena Streamer",
                    creatorAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=200&q=80",
                    title = "Drawing Cyberpunk Avatars with Pioneers 🎨🎮",
                    description = "Creating custom vector avatars for my core followers today! Join stream, comment your username, and let's craft some digital art.",
                    scheduledTime = System.currentTimeMillis() - 5 * 60 * 1000, // started 5m ago
                    category = "Gaming & Chat",
                    viewerCount = 842,
                    isLive = true,
                    likesCount = 4322,
                    streamKey = "live_elena_cyber_art"
                )
            )

            db.livestreamEventDao().insert(
                LivestreamEvent(
                    id = 3,
                    creatorId = "creator_alex",
                    creatorName = "Alex PiMaster",
                    creatorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=200&q=80",
                    title = "Pi Node Troubleshooting & Security Checklist 💻🔒",
                    description = "A comprehensive live workshop explaining ports, docker troubleshooting, secure backup keys, and maintaining continuous live uptime.",
                    scheduledTime = System.currentTimeMillis() + 4 * 60 * 60 * 1000, // 4 hours in future
                    category = "Tech & Education",
                    viewerCount = 0,
                    isLive = false,
                    likesCount = 412,
                    streamKey = "upcoming_alex_node_class"
                )
            )

            db.livestreamEventDao().insert(
                LivestreamEvent(
                    id = 4,
                    creatorId = "creator_david",
                    creatorName = "David Blockchain",
                    creatorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80",
                    title = "Empowering Creators in Africa using Pi Utility 🌍💡",
                    description = "Analyzing real-world utility of decentralised transactions, gas fees, global streaming monetization obstacles, and future open doors.",
                    scheduledTime = System.currentTimeMillis() + 24 * 60 * 60 * 1000, // 1 day in future
                    category = "Finance",
                    viewerCount = 0,
                    isLive = false,
                    likesCount = 203,
                    streamKey = "upcoming_david_africa_utility"
                )
            )

            // 4. Seed Communities
            db.communityDao().insert(
                Community(
                    id = 1,
                    name = "Pi Core Pioneers",
                    description = "The main hub for pioneers discussing core network updates, node metrics, decentralized ecosystem developments, and local meetups.",
                    bannerColor = "#3F51B5",
                    postsCount = 849,
                    membersCount = 14205,
                    category = "Core Protocol"
                )
            )

            db.communityDao().insert(
                Community(
                    id = 2,
                    name = "Creator Studio Hackers",
                    description = "Share setups, obs configurations, dynamic lighting techniques, and collaborate with other live stream developers inside the Pi community.",
                    bannerColor = "#00BCD4",
                    postsCount = 241,
                    membersCount = 3840,
                    category = "Creator Support"
                )
            )

            db.communityDao().insert(
                Community(
                    id = 3,
                    name = "The Music & Lounge Club",
                    description = "Pioneers with musical skills! Post your short cover videos, share acoustic lyrics, and schedule jam collaborations or radio rooms.",
                    bannerColor = "#E91E63",
                    postsCount = 194,
                    membersCount = 5621,
                    category = "Entertainment"
                )
            )

            // 5. Seed Chat Messages for Sophia Stark's stream (id 1)
            db.messageDao().insert(Message(channelId = "live_1", senderName = "PiMinerHero", senderAvatar = "", text = "OMG Sophia! Sunset covers are the absolute best! 🌄", timestamp = System.currentTimeMillis() - 100000))
            db.messageDao().insert(Message(channelId = "live_1", senderName = "Web3Vanguard", senderAvatar = "", text = "Greetings from Jakarta, Indonesia! Love the sound quality.", timestamp = System.currentTimeMillis() - 80000))
            db.messageDao().insert(Message(channelId = "live_1", senderName = "AlphaPioneer", senderAvatar = "", text = "Can you play 'Stand By Me' acoustic next? 🙏", timestamp = System.currentTimeMillis() - 60000))
            db.messageDao().insert(Message(channelId = "live_1", senderName = "Sophia Stark", senderAvatar = "", text = "Welcome in guys! Sure AlphaPioneer, that's next on my queue. Gifting and sub portals coming very soon. Stay ready!", timestamp = System.currentTimeMillis() - 40000, isSystemMessage = false, senderId = "creator_sophia"))
            db.messageDao().insert(Message(channelId = "live_1", senderName = "System Bot", senderAvatar = "", text = "Pi Live Network reminder: Future Pi Utility and real-time donations are disabled during current Beta testing.", timestamp = System.currentTimeMillis() - 20000, isSystemMessage = true))

            // Seed Chat Messages for Elena's stream (id 2)
            db.messageDao().insert(Message(channelId = "live_2", senderName = "NeoPioneer", senderAvatar = "", text = "Draw a cyberpunk cat with gold glasses! 🐱✨", timestamp = System.currentTimeMillis() - 50000))
            db.messageDao().insert(Message(channelId = "live_2", senderName = "GamerOne", senderAvatar = "", text = "This stream is so crisp. Beautiful artwork Elena!", timestamp = System.currentTimeMillis() - 30000))
            db.messageDao().insert(Message(channelId = "live_2", senderName = "Elena Streamer", senderAvatar = "", text = "Haha yes NeoPioneer, drawing that right now! Thank you guys for joining the feed.", timestamp = System.currentTimeMillis() - 10000, senderId = "creator_elena"))

            // Seed main community discussion posts (community_1)
            db.messageDao().insert(Message(channelId = "community_1", senderName = "CoreHelper", senderAvatar = "", text = "Pioneers, ensure your Pi Node is updated to build compatibility. Check your docker container metrics.", timestamp = System.currentTimeMillis() - 15 * 60000))
            db.messageDao().insert(Message(channelId = "community_1", senderName = "Pioneer_913", senderAvatar = "", text = "My node has been running 100% since Sunday. The performance metrics are great. Global decentralization!", timestamp = System.currentTimeMillis() - 10 * 60000))
            db.messageDao().insert(Message(channelId = "community_1", senderName = "Decentralizer", senderAvatar = "", text = "This creator application flow is amazing. Can't wait to start streaming technical tutorials here.", timestamp = System.currentTimeMillis() - 5 * 60000))

            // 6. Seed Notifications
            db.notificationDao().insert(
                Notification(
                    title = "🚀 Welcome to Pi Live Network!",
                    message = "Discover global Web3 creators, join community boards, watch real-time simulations, and schedule upcoming livestreams.",
                    timestamp = System.currentTimeMillis() - 30 * 60 * 1000,
                    type = "welcome"
                )
            )
            db.notificationDao().insert(
                Notification(
                    title = "📢 Creator Mode Ready",
                    message = "Ready to build your community? Click 'Become a Creator' at the top, fill the application and start scheduling live sessions!",
                    timestamp = System.currentTimeMillis() - 10 * 60 * 1000,
                    type = "system"
                )
            )

            // 7. Seed Analytics (Past 7 days)
            db.analyticsDao().insert(Analytics(date = "2026-06-15", userGrowth = 420, creatorGrowth = 4, streamCount = 8, engagementRate = 4.2f, communityActivity = 430))
            db.analyticsDao().insert(Analytics(date = "2026-06-16", userGrowth = 680, creatorGrowth = 8, streamCount = 11, engagementRate = 4.5f, communityActivity = 690))
            db.analyticsDao().insert(Analytics(date = "2026-06-17", userGrowth = 980, creatorGrowth = 12, streamCount = 15, engagementRate = 4.9f, communityActivity = 920))
            db.analyticsDao().insert(Analytics(date = "2026-06-18", userGrowth = 1350, creatorGrowth = 15, streamCount = 20, engagementRate = 5.2f, communityActivity = 1230))
            db.analyticsDao().insert(Analytics(date = "2026-06-19", userGrowth = 1820, creatorGrowth = 22, streamCount = 26, engagementRate = 5.6f, communityActivity = 1540))
            db.analyticsDao().insert(Analytics(date = "2026-06-20", userGrowth = 2390, creatorGrowth = 28, streamCount = 31, engagementRate = 6.1f, communityActivity = 1980))
            db.analyticsDao().insert(Analytics(date = "2026-06-21", userGrowth = 3105, creatorGrowth = 36, streamCount = 38, engagementRate = 6.7f, communityActivity = 2640))
        }
    }
}
