package fr.coloc.app

import android.app.Application
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.FridgeRepository

/** Conteneur des dépendances partagées par les ViewModels (injection manuelle). */
class ColocApplication : Application() {
    internal val fridgeRepository = FridgeRepository()
    internal val colocRepository = ColocRepository()
}
