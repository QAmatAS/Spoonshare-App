package com.example.mapboxtestapp.di

import android.content.Context
import com.example.mapboxtestapp.data.local.AppDatabase
import com.example.mapboxtestapp.data.local.AvatarStore
import com.example.mapboxtestapp.data.local.PendingPhotoStore
import com.example.mapboxtestapp.data.local.TokenStore
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.OutboxDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.dao.UserDao
import com.example.mapboxtestapp.data.remote.ApiClient
import com.example.mapboxtestapp.data.repository.AuthRepository
import com.example.mapboxtestapp.data.repository.AuthRepositoryImpl
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.data.repository.FoodRepositoryImpl
import com.example.mapboxtestapp.data.repository.VolunteerRepository
import com.example.mapboxtestapp.data.repository.VolunteerRepositoryImpl
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.data.sync.FeedSyncer
import com.example.mapboxtestapp.data.sync.OutboxProcessor
import com.example.mapboxtestapp.data.sync.OutboxScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Minimal manual dependency container.
 *
 * [init] is called once from `SpoonShareApp` (and defensively from the outbox worker)
 * before any screen or background job runs, so the session restore and the outbox flush
 * start immediately.
 */
object AppContainer {

    private lateinit var appContext: Context
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // --- local storage -----------------------------------------------------

    val tokenStore: TokenStore by lazy { TokenStore(appContext) }

    val database: AppDatabase by lazy { AppDatabase.build(appContext) }

    val listingDao: ListingDao by lazy { database.listingDao() }

    val userDao: UserDao by lazy { database.userDao() }

    val syncStateDao: SyncStateDao by lazy { database.syncStateDao() }

    val outboxDao: OutboxDao by lazy { database.outboxDao() }

    val photoStore: PendingPhotoStore by lazy { PendingPhotoStore(appContext) }

    val avatarStore: AvatarStore by lazy { AvatarStore(appContext) }

    // --- data layer --------------------------------------------------------

    val authRepository: AuthRepository by lazy { AuthRepositoryImpl() }

    val sessionRepository: SessionRepository by lazy {
        SessionRepository(
            authRepository = authRepository,
            tokenStore = tokenStore,
            userDao = userDao,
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

    fun init(context: Context) {
        if (::appContext.isInitialized) return

        appContext = context.applicationContext

        // Wire the network layer to the session layer, in both directions.
        ApiClient.tokenProvider = { tokenStore.token() }
        ApiClient.onUnauthorized = { sessionRepository.onUnauthorized() }

        appScope.launch { sessionRepository.restore() }

        // Drain anything left from a previous process, then keep retrying while offline.
        outboxScheduler.flushNow()
    }
}
