package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.repository.WidgetsRepository
import kotlinx.coroutines.flow.Flow

internal class ObserveWidgetCardUseCase(private val widgets: WidgetsRepository) {
    operator fun invoke(kind: WidgetKind): Flow<WidgetContent> = widgets.observeCard(kind)
}

internal class ObserveCachedWidgetCardUseCase(private val widgets: WidgetsRepository) {
    operator fun invoke(kind: WidgetKind): Flow<WidgetContent?> = widgets.cachedCard(kind)
}

internal class RefreshWidgetCardUseCase(private val widgets: WidgetsRepository) {
    suspend operator fun invoke(kind: WidgetKind): WidgetContent = widgets.refresh(kind)
}
