package fr.coloc.app

import android.app.Application
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.onesignal.OneSignal
import com.onesignal.notifications.INotificationClickEvent
import com.onesignal.notifications.INotificationClickListener
import com.onesignal.user.subscriptions.IPushSubscriptionObserver
import com.onesignal.user.subscriptions.PushSubscriptionChangedState
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.shrinkImage
import fr.coloc.app.data.model.AppLanguage
import fr.coloc.app.data.model.PickedFile
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.data.model.resolveNotificationDestination
import fr.coloc.app.data.remote.API_BASE_URL
import fr.coloc.app.data.remote.NetworkAvailability
import fr.coloc.app.data.remote.RealtimeClient
import fr.coloc.app.data.remote.createHttpClient
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.ChatRepository
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.ColocationRepository
import fr.coloc.app.data.repository.CoursesRepository
import fr.coloc.app.data.repository.DeviceRepository
import fr.coloc.app.data.repository.ExpenseRepository
import fr.coloc.app.data.repository.FridgeRepository
import fr.coloc.app.data.repository.MapRepository
import fr.coloc.app.data.repository.NotificationRepository
import fr.coloc.app.data.repository.SettingsRepository
import fr.coloc.app.data.repository.TasksRepository
import fr.coloc.app.data.repository.WidgetsRepository
import fr.coloc.app.domain.usecase.AddCourseArticleUseCase
import fr.coloc.app.domain.usecase.AddFridgeProductUseCase
import fr.coloc.app.domain.usecase.AddScannedArticleUseCase
import fr.coloc.app.domain.usecase.CheckoutCoursesUseCase
import fr.coloc.app.domain.usecase.CompleteTaskUseCase
import fr.coloc.app.domain.usecase.CreateColocationUseCase
import fr.coloc.app.domain.usecase.CreateTaskUseCase
import fr.coloc.app.domain.usecase.DeleteTaskUseCase
import fr.coloc.app.domain.usecase.IsLoggedInUseCase
import fr.coloc.app.domain.usecase.JoinColocationUseCase
import fr.coloc.app.domain.usecase.ListenChatUseCase
import fr.coloc.app.domain.usecase.LoadChatUseCase
import fr.coloc.app.domain.usecase.LoadColocDetailUseCase
import fr.coloc.app.domain.usecase.LoadColocProfileUseCase
import fr.coloc.app.domain.usecase.LoadCoursesUseCase
import fr.coloc.app.domain.usecase.LoadExpensesUseCase
import fr.coloc.app.domain.usecase.LoadHomeFeedUseCase
import fr.coloc.app.domain.usecase.LoadMyHomeUseCase
import fr.coloc.app.domain.usecase.LoadMyProfileUseCase
import fr.coloc.app.domain.usecase.LoadTaskHistoryUseCase
import fr.coloc.app.domain.usecase.LoadTaskMembersUseCase
import fr.coloc.app.domain.usecase.LoadTasksBoardUseCase
import fr.coloc.app.domain.usecase.LoginUseCase
import fr.coloc.app.domain.usecase.LogoutUseCase
import fr.coloc.app.domain.usecase.MarkAllNotificationsReadUseCase
import fr.coloc.app.domain.usecase.MarkNotificationReadUseCase
import fr.coloc.app.domain.usecase.ObserveCachedWidgetCardUseCase
import fr.coloc.app.domain.usecase.ObserveChatUseCase
import fr.coloc.app.domain.usecase.ObserveFridgeUseCase
import fr.coloc.app.domain.usecase.ObserveHomeUseCase
import fr.coloc.app.domain.usecase.ObserveLanguageUseCase
import fr.coloc.app.domain.usecase.ObserveNotificationsUseCase
import fr.coloc.app.domain.usecase.ObserveThemeUseCase
import fr.coloc.app.domain.usecase.RefreshFridgeUseCase
import fr.coloc.app.domain.usecase.RefreshHomeUseCase
import fr.coloc.app.domain.usecase.RefreshNotificationsUseCase
import fr.coloc.app.domain.usecase.RefreshWidgetCardUseCase
import fr.coloc.app.domain.usecase.RegisterAccountUseCase
import fr.coloc.app.domain.usecase.SaveProfileUseCase
import fr.coloc.app.domain.usecase.SearchMapUseCase
import fr.coloc.app.domain.usecase.SearchNeighborhoodsUseCase
import fr.coloc.app.domain.usecase.SendChatMessageUseCase
import fr.coloc.app.domain.usecase.SendTypingUseCase
import fr.coloc.app.domain.usecase.SetLanguageUseCase
import fr.coloc.app.domain.usecase.SetProductQuantityUseCase
import fr.coloc.app.domain.usecase.SetThemeUseCase
import fr.coloc.app.domain.usecase.SettleDebtUseCase
import fr.coloc.app.domain.usecase.SyncOfflineDataUseCase
import fr.coloc.app.domain.usecase.ToggleThanksUseCase
import fr.coloc.app.domain.usecase.UndoTaskUseCase
import fr.coloc.app.domain.usecase.UploadAvatarUseCase
import fr.coloc.app.widget.WidgetRefreshService
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.create

class ColocApplication : Application() {
    private val appScope = MainScope()
    private val dataChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val tokenStore by lazy { TokenStore(getSharedPreferences("session", MODE_PRIVATE)) }
    private val database by lazy { ColocDatabase.create(this) }
    private val clearedSession by lazy { MutableStateFlow(tokenStore.session.value) }
    internal val networkAvailability by lazy { NetworkAvailability(this) }
    internal val hasOfflineSession: Boolean get() = tokenStore.hasOfflineSession
    internal val offlineOnlySession get() = tokenStore.offlineOnly

    internal fun enterOfflineSession() = tokenStore.enterOfflineSession()

    private val httpClient by lazy {
        createHttpClient(API_BASE_URL, tokenStore, networkAvailability) { dataChanges.tryEmit(Unit) }
    }
    private val retrofit by lazy { createRetrofit(API_BASE_URL, httpClient) }

    private val realtimeClient by lazy { RealtimeClient(httpClient, API_BASE_URL) }

    private val fridgeRepository by lazy {
        FridgeRepository(retrofit.create(), retrofit.create(), tokenStore, db = database)
    }
    private val colocRepository by lazy {
        ColocRepository(retrofit.create(), retrofit.create(), retrofit.create(), tokenStore, db = database)
    }
    private val notificationRepository by lazy {
        NotificationRepository(retrofit.create(), tokenStore, db = database)
    }
    private val authRepository by lazy {
        AuthRepository(retrofit.create(), retrofit.create(), tokenStore, Build.MODEL, ::pushSubscriptionId, ::readPickedFile)
    }
    private val colocationRepository by lazy { ColocationRepository(retrofit.create(), retrofit.create(), database) }
    private val expenseRepository by lazy { ExpenseRepository(retrofit.create(), retrofit.create()) }
    private val chatRepository by lazy {
        ChatRepository(retrofit.create(), retrofit.create(), retrofit.create(), realtimeClient::events, db = database)
    }
    private val coursesRepository by lazy { CoursesRepository(retrofit.create(), retrofit.create(), database) }
    private val tasksRepository by lazy { TasksRepository(retrofit.create(), retrofit.create(), retrofit.create(), database) }
    private val widgetsRepository by lazy {
        WidgetsRepository(retrofit.create(), retrofit.create(), tokenStore, database)
    }
    private val mapRepository by lazy { MapRepository(retrofit.create(), retrofit.create()) }
    private val settingsRepository by lazy {
        SettingsRepository(
            getSharedPreferences("settings", MODE_PRIVATE), ::applyNightMode, ::applyLanguage, ::currentLanguage,
        )
    }
    private val deviceRepository by lazy { DeviceRepository(retrofit.create(), tokenStore, BuildConfig.VERSION_NAME) }

    // Connexion, inscription et profil
    internal val isLoggedInUseCase by lazy { IsLoggedInUseCase(authRepository) }
    internal val loginUseCase by lazy { LoginUseCase(authRepository) }
    internal val registerAccountUseCase by lazy { RegisterAccountUseCase(authRepository) }
    internal val joinColocationUseCase by lazy { JoinColocationUseCase(colocationRepository) }
    internal val createColocationUseCase by lazy { CreateColocationUseCase(colocationRepository) }
    internal val saveProfileUseCase by lazy { SaveProfileUseCase(colocationRepository, authRepository) }
    internal val loadColocProfileUseCase by lazy { LoadColocProfileUseCase(colocationRepository) }
    internal val logoutUseCase by lazy { LogoutUseCase(authRepository) }
    internal val loadMyProfileUseCase by lazy { LoadMyProfileUseCase(authRepository) }
    internal val uploadAvatarUseCase by lazy { UploadAvatarUseCase(authRepository) }
    internal val observeThemeUseCase by lazy { ObserveThemeUseCase(settingsRepository) }
    internal val setThemeUseCase by lazy { SetThemeUseCase(settingsRepository) }
    internal val observeLanguageUseCase by lazy { ObserveLanguageUseCase(settingsRepository) }
    internal val setLanguageUseCase by lazy { SetLanguageUseCase(settingsRepository) }

    // Accueil
    internal val observeHomeUseCase by lazy { ObserveHomeUseCase(colocRepository) }
    internal val refreshHomeUseCase by lazy { RefreshHomeUseCase(colocRepository) }
    internal val loadHomeFeedUseCase by lazy { LoadHomeFeedUseCase(colocRepository) }
    internal val toggleThanksUseCase by lazy { ToggleThanksUseCase(colocRepository) }

    // Frigo
    internal val observeFridgeUseCase by lazy { ObserveFridgeUseCase(fridgeRepository) }
    internal val refreshFridgeUseCase by lazy { RefreshFridgeUseCase(fridgeRepository) }
    internal val setProductQuantityUseCase by lazy { SetProductQuantityUseCase(fridgeRepository) }
    internal val addFridgeProductUseCase by lazy { AddFridgeProductUseCase(fridgeRepository) }

    // Dépenses
    internal val loadExpensesUseCase by lazy { LoadExpensesUseCase(expenseRepository) }
    internal val settleDebtUseCase by lazy { SettleDebtUseCase(expenseRepository) }

    // Courses
    internal val loadCoursesUseCase by lazy { LoadCoursesUseCase(coursesRepository) }
    internal val addCourseArticleUseCase by lazy { AddCourseArticleUseCase(coursesRepository) }
    internal val addScannedArticleUseCase by lazy { AddScannedArticleUseCase(coursesRepository) }
    internal val checkoutCoursesUseCase by lazy { CheckoutCoursesUseCase(coursesRepository) }

    // Tâches
    internal val loadTasksBoardUseCase by lazy { LoadTasksBoardUseCase(tasksRepository) }
    internal val loadTaskMembersUseCase by lazy { LoadTaskMembersUseCase(tasksRepository) }
    internal val loadTaskHistoryUseCase by lazy { LoadTaskHistoryUseCase(tasksRepository) }
    internal val createTaskUseCase by lazy { CreateTaskUseCase(tasksRepository) }
    internal val completeTaskUseCase by lazy { CompleteTaskUseCase(tasksRepository) }
    internal val undoTaskUseCase by lazy { UndoTaskUseCase(tasksRepository) }
    internal val deleteTaskUseCase by lazy { DeleteTaskUseCase(tasksRepository) }

    // Messagerie
    internal val observeChatUseCase by lazy { ObserveChatUseCase(chatRepository) }
    internal val loadChatUseCase by lazy { LoadChatUseCase(chatRepository) }
    internal val listenChatUseCase by lazy { ListenChatUseCase(chatRepository) }
    internal val sendChatMessageUseCase by lazy { SendChatMessageUseCase(chatRepository) }
    internal val sendTypingUseCase by lazy { SendTypingUseCase(chatRepository) }

    // Notifications
    internal val observeNotificationsUseCase by lazy { ObserveNotificationsUseCase(notificationRepository) }
    internal val refreshNotificationsUseCase by lazy { RefreshNotificationsUseCase(notificationRepository) }
    internal val markNotificationReadUseCase by lazy { MarkNotificationReadUseCase(notificationRepository) }
    internal val markAllNotificationsReadUseCase by lazy { MarkAllNotificationsReadUseCase(notificationRepository) }

    // Widgets
    internal val observeCachedWidgetCardUseCase by lazy { ObserveCachedWidgetCardUseCase(widgetsRepository) }
    internal val refreshWidgetCardUseCase by lazy { RefreshWidgetCardUseCase(widgetsRepository) }

    internal val syncOfflineDataUseCase by lazy {
        SyncOfflineDataUseCase(
            colocRepository, fridgeRepository, coursesRepository, tasksRepository,
            colocationRepository, chatRepository, notificationRepository,
        )
    }

    internal val searchMapUseCase by lazy { SearchMapUseCase(mapRepository) }
    internal val loadColocDetailUseCase by lazy { LoadColocDetailUseCase(mapRepository) }
    internal val searchNeighborhoodsUseCase by lazy { SearchNeighborhoodsUseCase(mapRepository) }
    internal val loadMyHomeUseCase by lazy { LoadMyHomeUseCase(mapRepository) }

    private val _pendingNotificationPage = MutableStateFlow<String?>(null)
    internal val pendingNotificationPage: StateFlow<String?> = _pendingNotificationPage.asStateFlow()

    internal fun consumePendingNotificationPage() {
        _pendingNotificationPage.value = null
    }

    override fun onCreate() {
        super.onCreate()
        AppText.resolver = object : StringResolver {
            override val locale: Locale get() = localizedResources().configuration.locales[0]
            override fun get(id: Int, args: Array<out Any>): String = localizedResources().getString(id, *args)
        }
        settingsRepository.restore()
        appScope.launch(start = CoroutineStart.UNDISPATCHED) {
            var previousSession = tokenStore.session.value
            tokenStore.session.drop(1).collect { session ->
                val expiredSession = previousSession
                if (expiredSession != null && expiredSession != session) {
                    withContext(Dispatchers.IO) { database.clearAllTables() }
                }
                previousSession = session
                clearedSession.value = session
                WidgetRefreshService.refreshInstalled(this@ColocApplication)
            }
        }
        appScope.launch {
            combine(networkAvailability.isOnline, clearedSession, tokenStore.offlineOnly) { online, session, offlineOnly ->
                session.takeIf { online && !offlineOnly && tokenStore.isLoggedIn }
            }.distinctUntilChanged().filterNotNull().collect { syncOfflineDataUseCase() }
        }
        appScope.launch {
            dataChanges.collect {
                launch { refreshHomeUseCase() }
                WidgetRefreshService.refreshNow(this@ColocApplication)
            }
        }
        appScope.launch(Dispatchers.IO) {
            WidgetRefreshService.registerPreviews(this@ColocApplication)
        }
        OneSignal.initWithContext(this, BuildConfig.ONESIGNAL_APP_ID)
        OneSignal.Notifications.addClickListener(object : INotificationClickListener {
            override fun onClick(event: INotificationClickEvent) {
                resolveNotificationDestination(
                    additionalData = event.notification.additionalData,
                    launchUrl = event.notification.launchURL,
                )?.let { _pendingNotificationPage.value = it }
            }
        })
        // L'identifiant d'abonnement arrive (ou change) de façon asynchrone : on le renvoie au serveur
        // à chaque fois, ainsi qu'au démarrage pour une session déjà ouverte.
        OneSignal.User.pushSubscription.addObserver(object : IPushSubscriptionObserver {
            override fun onPushSubscriptionChange(state: PushSubscriptionChangedState) {
                registerDevice(state.current.id)
            }
        })
        pushSubscriptionId()?.let(::registerDevice)
    }

    internal fun refreshWidgets() {
        appScope.launch { WidgetRefreshService.refreshNow(this@ColocApplication) }
    }

    private fun applyNightMode(mode: ThemeMode) = AppCompatDelegate.setDefaultNightMode(
        when (mode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        },
    )

    private val localizedResources = ConcurrentHashMap<String, Resources>()

    private fun localizedResources(): Resources {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (tags.isEmpty()) return resources
        return localizedResources.getOrPut(tags) {
            val config = Configuration(resources.configuration).apply { setLocales(LocaleList.forLanguageTags(tags)) }
            createConfigurationContext(config).resources
        }
    }

    private fun applyLanguage(language: AppLanguage) =
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))

    private fun currentLanguage(): AppLanguage {
        val language = AppCompatDelegate.getApplicationLocales()[0]?.language ?: Locale.getDefault().language
        return AppLanguage.entries.find { it.tag == language } ?: AppLanguage.FR
    }

    private suspend fun readPickedFile(uri: String): PickedFile? = withContext(Dispatchers.IO) {
        val parsed = Uri.parse(uri)
        contentResolver.openInputStream(parsed)?.use { it.readBytes() }
            ?.let(::shrinkImage)
            ?.let { PickedFile(it, "image/jpeg") }
    }

    private fun pushSubscriptionId(): String? = OneSignal.User.pushSubscription.id.takeIf { it.isNotBlank() }

    private fun registerDevice(id: String) {
        if (id.isBlank()) return
        appScope.launch { deviceRepository.register(id) }
    }
}
