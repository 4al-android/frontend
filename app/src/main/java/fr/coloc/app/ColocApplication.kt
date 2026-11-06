package fr.coloc.app

import android.app.Application
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.FridgeRepository

class ColocApplication : Application() {
    internal val fridgeRepository = FridgeRepository()
    internal val colocRepository = ColocRepository()
    internal val authRepository = AuthRepository()
}
