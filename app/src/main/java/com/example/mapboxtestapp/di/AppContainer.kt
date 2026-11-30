package com.example.mapboxtestapp.di

import android.content.Context
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.local.AppDatabase
import com.example.mapboxtestapp.data.local.AvatarStore
import com.example.mapboxtestapp.data.local.NotificationLocationStore
import com.example.mapboxtestapp.data.local.NotificationSettingsStore
import com.example.mapboxtestapp.data.local.PendingPhotoStore
import com.example.mapboxtestapp.data.local.PermissionPromptStore
import com.example.mapboxtestapp.data.local.TokenStore
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.NotificationLogDao
import com.example.mapboxtestapp.data.local.dao.OutboxDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.dao.UserDao
import com.example.mapboxtestapp.data.remote.ApiClient
import com.example.mapboxtestapp.data.remote.PlaceSearchClient
import com.example.mapboxtestapp.data.repository.AuthRepository
import com.example.mapboxtestapp.data.repository.AuthRepositoryImpl
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.data.repository.FoodRepositoryImpl
import com.example.mapboxtestapp.data.repository.VolunteerRepository
import com.example.mapboxtestapp.data.repository.VolunteerRepositoryImpl
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.data.sync.FeedSyncer
import com.example.mapboxtestapp.data.sync.NotificationLifecycle
import com.example.mapboxtestapp.data.sync.NotificationPoller
import com.example.mapboxtestapp.data.sync.NotificationScheduler
import com.example.mapboxtestapp.data.sync.OutboxProcessor
import com.example.mapboxtestapp.data.sync.OutboxScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object AppContainer {
    private lateinit var appContext: Context
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val tokenStore: TokenStore by lazy { TokenStore(appContext) }

    val database: AppDatabase by lazy { AppDatabase.build(appContext) }

    val listingDao: ListingDao by lazy { database.listingDao() }

    val userDao: UserDao by lazy { database.userDao() }

    val syncStateDao: SyncStateDao by lazy { database.syncStateDao() }

    val outboxDao: OutboxDao by lazy { database.outboxDao() }

    val notificationLogDao: NotificationLogDao by lazy { database.notificationLogDao() }

    val photoStore: PendingPhotoStore by lazy { PendingPhotoStore(appContext) }

    val avatarStore: AvatarStore by lazy { AvatarStore(appContext) }

    val notificationSettingsStore: NotificationSettingsStore by lazy {
        NotificationSettingsStore(appContext)
    }

    val notificationLocationStore: NotificationLocationStore by lazy {
        NotificationLocationStore(appContext)
    }

    val permissionPromptStore: PermissionPromptStore by lazy {
        PermissionPromptStore(appContext)
    }

    val authRepository: AuthRepository by lazy { AuthRepositoryImpl() }

    val sessionRepository: SessionRepository by lazy {
        SessionRepository(
            authRepository = authRepository,
            tokenStore = tokenStore,
            userDao = userDao,
            notificationLifecycle = notificationLifecycle,
        )
    }

    val feedSyncer: FeedSyncer by lazy {
        FeedSyncer(
            api = ApiClient.foodApi,
            listingDao = listingDao,
            syncStateDao = syncStateDao,
        )
    }

    val outboxProcessor: OutboxProcessor by lazy {
        OutboxProcessor(
            api = ApiClient.foodApi,
            listingDao = listingDao,
            outboxDao = outboxDao,
            photoStore = photoStore,
            gson = ApiClient.gson,
        )
    }

    val outboxScheduler: OutboxScheduler by lazy {
        OutboxScheduler(
            context = appContext,
            processor = outboxProcessor,
        )
    }

    val notificationScheduler: NotificationScheduler by lazy {
        NotificationScheduler(
            context = appContext,
            settingsStore = notificationSettingsStore,
        )
    }

    val notificationPoller: NotificationPoller by lazy {
        NotificationPoller(
            api = ApiClient.foodApi,
            syncStateDao = syncStateDao,
            notificationLogDao = notificationLogDao,
        )
    }

    val notificationLifecycle: NotificationLifecycle by lazy {
        NotificationLifecycle(
            scheduler = notificationScheduler,
            notificationLogDao = notificationLogDao,
            syncStateDao = syncStateDao,
            settingsStore = notificationSettingsStore,
            locationStore = notificationLocationStore,
        )
    }

    val foodRepository: FoodRepository by lazy {
        FoodRepositoryImpl(
            database = database,
            listingDao = listingDao,
            outboxDao = outboxDao,
            syncStateDao = syncStateDao,
            feedSyncer = feedSyncer,
            photoStore = photoStore,
            outboxScheduler = outboxScheduler,
            gson = ApiClient.gson,
        )
    }

    val volunteerRepository: VolunteerRepository by lazy { VolunteerRepositoryImpl() }

    val placeSearchClient: PlaceSearchClient by lazy {
        PlaceSearchClient(
            httpClient = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build(),
            accessToken = appContext.getString(R.string.mapbox_access_token),
        )
    }

    fun init(context: Context) {
        if (::appContext.isInitialized) return

        appContext = context.applicationContext

        ApiClient.tokenProvider = { tokenStore.token() }
        ApiClient.onUnauthorized = { sessionRepository.onUnauthorized() }

        appScope.launch { sessionRepository.restore() }

        outboxScheduler.flushNow()

        if (notificationSettingsStore.settings().enabled) {
            notificationScheduler.schedule()
            notificationScheduler.runNow()
        }
    }
}
