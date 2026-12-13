package fr.coloc.app.ui.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.domain.usecase.AddCourseArticleUseCase
import fr.coloc.app.domain.usecase.AddScannedArticleUseCase
import fr.coloc.app.domain.usecase.CheckoutCoursesUseCase
import fr.coloc.app.domain.usecase.LoadCoursesUseCase
import fr.coloc.app.domain.usecase.LoadExpensesUseCase
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class CoursesViewModel(
    private val loadCourses: LoadCoursesUseCase,
    private val loadExpenses: LoadExpensesUseCase,
    private val addArticle: AddCourseArticleUseCase,
    private val addScannedArticle: AddScannedArticleUseCase,
    private val checkoutCourses: CheckoutCoursesUseCase,
) : ViewModel() {
    private val state = MutableStateFlow(CoursesUiState())
    val uiState = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() = perform {
        coroutineScope {
            val expenses = async { loadExpenses().getOrNull() }
            val articles = loadCourses()
            state.update { it.copy(articles = articles, expenses = expenses.await(), loaded = true) }
        }
    }

    fun refreshExpenses() {
        viewModelScope.launch {
            loadExpenses().getOrNull()?.let { expenses -> state.update { it.copy(expenses = expenses) } }
        }
    }

    fun onAdd(name: String) {
        if (name.isBlank() || !state.value.loaded) return
        perform {
            upsert(addArticle(name.trim()))
        }
    }

    fun onScanned(ean: String) {
        if (ean.isBlank() || !state.value.loaded) return
        perform { upsert(addScannedArticle(ean)) }
    }

    private fun upsert(article: ShoppingArticle) {
        state.update { it.copy(articles = it.articles.filterNot { item -> item.id == article.id } + article) }
    }

    fun onToggle(article: ShoppingArticle) {
        state.update { it.copy(articles = it.articles.map { item -> if (item.id == article.id) item.copy(checked = !item.checked) else item }) }
    }

    fun onCheckout(totalCents: Int, toFridgeIds: List<String>, personal: Boolean = false) {
        val itemIds = state.value.toCheckout.map { it.id }
        if (itemIds.isEmpty() || totalCents <= 0) return
        perform {
            val paid = checkoutCourses(itemIds, totalCents, toFridgeIds, personal).toSet()
            state.update { it.copy(articles = it.articles.filterNot { item -> item.id in paid }) }
            loadExpenses().getOrNull()?.let { expenses -> state.update { it.copy(expenses = expenses) } }
        }
    }

    fun onCycleSort() {
        val entries = CoursesSort.entries
        state.update { it.copy(sort = entries[(it.sort.ordinal + 1) % entries.size]) }
    }

    private fun perform(action: suspend () -> Unit) {
        if (state.value.busy) return
        state.update { it.copy(busy = true, error = null, sessionExpired = false) }
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                state.update { it.copy(error = error.message, sessionExpired = error.status == 401) }
            } catch (error: IOException) {
                state.update { it.copy(error = error.message ?: AppText.get(R.string.error_connection_retry)) }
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
                    app.loadExpensesUseCase,
                    app.addCourseArticleUseCase,
                    app.addScannedArticleUseCase,
                    app.checkoutCoursesUseCase,
                )
            }
        }
    }
}
