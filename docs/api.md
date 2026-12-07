# API Android

Les deux valeurs publiques sont centralisées dans `app/build.gradle.kts` et exposées par `BuildConfig` :

- `API_BASE_URL` : `https://api-android.remythibaut.fr/`.
- `ONESIGNAL_APP_ID` : `1055c0be-8674-42e4-be45-e6a0766f5ebc`.

Contrat : [documentation OpenAPI](https://api-android.remythibaut.fr/docs/).

La connexion, l’inscription, les courses, le frigo et l’accueil utilisent le même client Retrofit et le même `TokenStore`. Les jetons sont renouvelés via `/auth/refresh` après un refus 401. L’option « Rester connecté » conserve les jetons après fermeture du processus. Après une première connexion, l’application conserve aussi un identifiant local et les réponses GET dans Room pour ouvrir les données déjà consultées en lecture seule hors connexion, même si les jetons ne sont pas conservés. Une déconnexion explicite efface cette session locale et son cache, puis révoque le refresh token lorsqu’il est disponible.

### Courses
La page Courses récupère la colocation active depuis `/me`, charge toutes les pages de `/colocations/{cid}/shopping/items`, et utilise les opérations d’ajout, `check`, `uncheck`, suppression, transfert vers frigo et checkout. L’ajout crée une pièce ; les quantités et unités existantes sont affichées telles que renvoyées par l’API. Le bouton panier actualise la liste partagée.

### Frigo
Le frigo consomme `/colocations/{cid}/fridge/items` (paginé), `/fridge/summary`, `/fridge/expiring`, ainsi que l'ajout (`POST /fridge/items`), l'ajustement de quantité (`POST /fridge/items/{id}/adjust`), la consommation (`POST /fridge/items/{id}/consume`), la suppression (`DELETE /fridge/items/{id}`) et le restockage vers la liste de courses (`POST /fridge/items/{id}/restock`). Une bascule transparente sur les données de démonstration est assurée si l'utilisateur n'est pas connecté.

### Accueil
L'écran d'accueil consomme l'agrégat `/colocations/{cid}/home` (salutation, badges, tâches hebdomadaires par membre, alertes du frigo, fil d'activité) ainsi que les réactions du fil `/colocations/{cid}/feed/{id}/reactions` (dire merci / retirer son merci).

Validation ciblée :
- Courses : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.CoursesApiTest`.
- Frigo : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.FridgeApiTest`.
- Accueil : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.HomeApiTest`.
- Notifications : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.NotificationsApiTest`.
