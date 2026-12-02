package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.repository.CoursesRepository

internal class LoadCoursesUseCase(private val courses: CoursesRepository) {
    suspend operator fun invoke(): List<ShoppingArticle> = courses.load()
}

internal class AddCourseArticleUseCase(private val courses: CoursesRepository) {
    suspend operator fun invoke(name: String): ShoppingArticle = courses.add(name)
}

internal class ToggleCourseArticleUseCase(private val courses: CoursesRepository) {
    suspend operator fun invoke(article: ShoppingArticle): ShoppingArticle = courses.toggle(article)
}

internal class AddScannedArticleUseCase(private val courses: CoursesRepository) {
    suspend operator fun invoke(ean: String): ShoppingArticle = courses.addByBarcode(ean)
}

internal class CheckoutCoursesUseCase(private val courses: CoursesRepository) {
    suspend operator fun invoke(itemIds: List<String>, totalCents: Int, toFridgeIds: List<String>): List<String> =
        courses.checkout(itemIds, totalCents, toFridgeIds)
}
