package fr.coloc.app

import android.app.Application
import android.os.Build
import com.onesignal.OneSignal
import com.onesignal.user.subscriptions.IPushSubscriptionObserver
import com.onesignal.user.subscriptions.PushSubscriptionChangedState
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.API_BASE_URL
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
import fr.coloc.app.data.repository.NotificationRepository
import fr.coloc.app.data.repository.WidgetsRepository
import fr.coloc.app.widget.WidgetRefreshService
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import retrofit2.create

class ColocApplication : Application() {
    private val appScope = MainScope()
    private val tokenStore by lazy { TokenStore(getSharedPreferences("session", MODE_PRIVATE)) }
    private val httpClient by lazy { createHttpClient(API_BASE_URL, tokenStore) }
    private val retrofit by lazy { createRetrofit(API_BASE_URL, httpClient) }

    internal val realtimeClient by lazy { RealtimeClient(httpClient, API_BASE_URL) }

    internal val fridgeRepository by lazy {
        FridgeRepository(retrofit.create(), retrofit.create(), tokenStore)
    }
    internal val colocRepository by lazy {
        ColocRepository(retrofit.create(), retrofit.create(), retrofit.create(), tokenStore)
    }
    internal val notificationRepository by lazy {
        NotificationRepository(retrofit.create(), tokenStore)
    }
    internal val authRepository by lazy {
        AuthRepository(retrofit.create(), retrofit.create(), tokenStore, Build.MODEL, ::pushSubscriptionId)
    }
    internal val colocationRepository by lazy { ColocationRepository(retrofit.create()) }
    internal val expenseRepository by lazy { ExpenseRepository(retrofit.create(), retrofit.create(), retrofit.create()) }
    internal val chatRepository by lazy { ChatRepository(retrofit.create(), retrofit.create(), retrofit.create(), realtimeClient::events) }
    internal val coursesRepository by lazy { CoursesRepository(retrofit.create(), retrofit.create()) }
    private val widgetDatabase by lazy {
        androidx.room.Room.databaseBuilder(this, fr.coloc.app.data.local.WidgetDatabase::class.java, "widgets.db").build()
    }
    internal val widgetsRepository by lazy {
        WidgetsRepository(retrofit.create(), retrofit.create(), tokenStore, widgetDatabase.cards())
    }
    private val deviceRepository by lazy { DeviceRepository(retrofit.create(), tokenStore, BuildConfig.VERSION_NAME) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch(start = CoroutineStart.UNDISPATCHED) {
            tokenStore.session.drop(1).collect { WidgetRefreshService.refreshInstalled(this@ColocApplication) }
        }
        OneSignal.initWithContext(this, BuildConfig.ONESIGNAL_APP_ID)
        // L'identifiant d'abonnement arrive (ou change) de façon asynchrone : on le renvoie au serveur
        // à chaque fois, ainsi qu'au démarrage pour une session déjà ouverte.
        OneSignal.User.pushSubscription.addObserver(object : IPushSubscriptionObserver {
            override fun onPushSubscriptionChange(state: PushSubscriptionChangedState) {
                registerDevice(state.current.id)
            }
        })
        pushSubscriptionId()?.let(::registerDevice)
    }

    private fun pushSubscriptionId(): String? = OneSignal.User.pushSubscription.id.takeIf { it.isNotBlank() }

    private fun registerDevice(id: String) {
        if (id.isBlank()) return
        appScope.launch { deviceRepository.register(id) }
    }
}
