package fr.coloc.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.domain.usecase.LoadHomeFeedUseCase
import fr.coloc.app.domain.usecase.ObserveHomeUseCase
import fr.coloc.app.domain.usecase.RefreshHomeUseCase
import fr.coloc.app.domain.usecase.ToggleThanksUseCase
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class HomeViewModel(
    private val observeHome: ObserveHomeUseCase,
    private val refreshHome: RefreshHomeUseCase,
    private val loadHomeFeed: LoadHomeFeedUseCase,
    private val toggleThanks: ToggleThanksUseCase,
) : ViewModel() {

    private val headerFlow = combine(
        observeHome.userName,
        combine(observeHome.userInitials, observeHome.userPhoto, ::Pair),
        observeHome.greetingDate,
        observeHome.unreadMessages,
        observeHome.unreadNotifications,
    ) { name, avatar, date, unreadMsg, unreadNotif ->
        HeaderSnapshot(name, avatar.first, avatar.second, date, unreadMsg, unreadNotif)
    }

    private val tasksFlow = combine(
        observeHome.contributions,
        observeHome.tasksSummary,
        observeHome.weekStartDate,
    ) { contributions, summary, weekStart ->
        Triple(contributions, summary, weekStart)
    }

    val uiState: StateFlow<HomeUiState> =
        combine(headerFlow, tasksFlow, observeHome.feed) { header, tasks, feed ->
            val today = header.date ?: LocalDate.now()
            homeUiState(
                userName = header.name,
                userInitials = header.initials,
                userPhoto = header.photo,
                contributions = tasks.first,
                feed = feed,
                today = today,
                weekDate = tasks.third ?: today,
                tasksSummary = tasks.second,
                unreadMessages = header.unreadMessages,
                unreadNotifications = header.unreadNotifications,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            buildInitialState(),
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshHome()
        }
    }

    fun onOpenFullFeed() {
        viewModelScope.launch {
            loadHomeFeed()
        }
    }

    fun onThanks(eventId: String? = null) {
        viewModelScope.launch {
            toggleThanks(eventId)
        }
    }

    private fun buildInitialState(): HomeUiState {
        val today = observeHome.greetingDate.value ?: LocalDate.now()
        return homeUiState(
            userName = observeHome.userName.value,
            userInitials = observeHome.userInitials.value,
            userPhoto = observeHome.userPhoto.value,
            contributions = observeHome.contributions.value,
            feed = observeHome.feed.value,
            today = today,
            weekDate = observeHome.weekStartDate.value ?: today,
            tasksSummary = observeHome.tasksSummary.value,
            unreadMessages = observeHome.unreadMessages.value,
            unreadNotifications = observeHome.unreadNotifications.value,
        )
    }

    private data class HeaderSnapshot(
        val name: String,
        val initials: String,
        val photo: String?,
        val date: LocalDate?,
        val unreadMessages: Int,
        val unreadNotifications: Int,
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                HomeViewModel(
                    app.observeHomeUseCase,
                    app.refreshHomeUseCase,
                    app.loadHomeFeedUseCase,
                    app.toggleThanksUseCase,
                )
            }
        }
    }
}
