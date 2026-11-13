package fr.coloc.app

import android.app.Application
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.FridgeRepository
import fr.coloc.app.data.repository.CoursesRepository
import fr.coloc.app.data.remote.ApiClient

class ColocApplication : Application() {
    internal val fridgeRepository = FridgeRepository()
    internal val colocRepository = ColocRepository()
    private val api = ApiClient()
    internal val authRepository = AuthRepository(api)
    internal val coursesRepository = CoursesRepository(api)
}
