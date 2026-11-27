package fr.coloc.app.ui.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.domain.usecase.AddCourseArticleUseCase
import fr.coloc.app.domain.usecase.LoadCoursesUseCase
import fr.coloc.app.domain.usecase.ToggleCourseArticleUseCase
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class CoursesUiState(
    val articles: List<ShoppingArticle> = emptyList(),
    val busy: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val sessionExpired: Boolean = false,
)

internal class CoursesViewModel(
    private val loadCourses: LoadCoursesUseCase,
    private val addArticle: AddCourseArticleUseCase,
    private val toggleArticle: ToggleCourseArticleUseCase,
) : ViewModel() {
    private val state = MutableStateFlow(CoursesUiState())
    val uiState = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (state.value.busy) return
        state.update { it.copy(articles = emptyList(), loaded = false) }
        perform {
            val articles = loadCourses()
            state.update { it.copy(articles = articles, loaded = true) }
        }
    }

    fun add(name: String, onAdded: () -> Unit) {
        if (name.isBlank() || !state.value.loaded) return
        perform {
            val article = addArticle(name)
            state.update { it.copy(articles = it.articles.filterNot { item -> item.id == article.id } + article) }
            onAdded()
        }
    }

    fun toggle(article: ShoppingArticle) = perform {
        val updated = toggleArticle(article)
        state.update { it.copy(articles = it.articles.map { item -> if (item.id == updated.id) updated else item }) }
    }

    private fun perform(action: suspend () -> Unit) {
        if (state.value.busy) return
        state.update { it.copy(busy = true, error = null, sessionExpired = false) }
        viewModelScope.launch {
            try {
                action()
            } catch (error: ApiException) {
                state.update {
                    it.copy(
                        error = error.message,
                        sessionExpired = error.status == 401,
                    )
                }
            } catch (error: IOException) {
                state.update { it.copy(error = error.message ?: "Connexion impossible. Réessayez.") }
            } finally {
                state.update { it.copy(busy = false) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                CoursesViewModel(
                    app.loadCoursesUseCase,
                    app.addCourseArticleUseCase,
                    app.toggleCourseArticleUseCase,
                )
            }
        }
    }
}
