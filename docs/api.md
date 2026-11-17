# API Android

Les deux valeurs publiques sont centralisées dans `app/build.gradle.kts` et exposées par `BuildConfig` :

- `API_BASE_URL` : `https://api-android.remythibaut.fr/`.
- `ONESIGNAL_APP_ID` : `1055c0be-8674-42e4-be45-e6a0766f5ebc`.

Contrat : [documentation OpenAPI](https://api-android.remythibaut.fr/docs/).

La connexion, l’inscription et les courses utilisent le même client Retrofit et le même `TokenStore`. Les jetons sont renouvelés via `/auth/refresh` après un refus 401. L’option « Rester connecté » permet de conserver la session après fermeture du processus ; la déconnexion la supprime et révoque le refresh token.

La page Courses récupère la colocation active depuis `/me`, charge toutes les pages de `/colocations/{cid}/shopping/items`, et utilise les opérations d’ajout, `check` et `uncheck`. L’ajout crée une pièce ; les quantités et unités existantes sont affichées telles que renvoyées par l’API. Le bouton panier actualise la liste partagée.

Les modifications ne sont affichées qu’après confirmation du serveur. Une erreur d’ajout conserve le nom saisi. Une session expirée propose de se reconnecter.

Le SDK OneSignal et l’enregistrement des appareils ne sont pas encore intégrés. Le centre de notifications consomme les endpoints `/me/notifications`, `/me/notifications/unread-count`, `/me/notifications/{id}/read` et `/me/notifications/read-all` avec bascule automatique sur les données de démonstration hors connexion. L’accueil et le frigo conservent leur fonctionnement de démonstration. Le ticket groupé et le temps réel restent hors de cette intégration.

Validation ciblée :
- Courses : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.CoursesApiTest`.
- Notifications : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.NotificationsApiTest`.
