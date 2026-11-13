# API Android

Les deux valeurs publiques sont centralisées dans `app/build.gradle.kts` et exposées par `BuildConfig` :

- `API_BASE_URL` : `https://api-android.remythibaut.fr/`.
- `ONESIGNAL_APP_ID` : `1055c0be-8674-42e4-be45-e6a0766f5ebc`.

Contrat : [documentation OpenAPI](https://api-android.remythibaut.fr/docs/).

La connexion utilise un compte existant via `/api/v1/auth/login`. Les jetons restent en mémoire et sont renouvelés via `/auth/refresh` après un refus 401. Fermer le processus nécessite une nouvelle connexion ; l’option « Rester connecté » ne persiste pas encore la session.

La page Courses récupère la colocation active depuis `/me`, charge toutes les pages de `/colocations/{cid}/shopping/items`, et utilise les opérations d’ajout, `check` et `uncheck`. L’ajout crée une pièce ; les quantités et unités existantes sont affichées telles que renvoyées par l’API. Le bouton panier actualise la liste partagée.

Les modifications ne sont affichées qu’après confirmation du serveur. Une erreur d’ajout conserve le nom saisi. Aucun nouvel essai automatique n’est effectué après une erreur réseau de mutation. Une session expirée propose de se reconnecter.

Le SDK OneSignal et l’enregistrement des appareils ne sont pas encore intégrés. L’inscription, l’accueil et le frigo conservent leur fonctionnement de démonstration. Le ticket groupé et le temps réel restent hors de cette intégration.

Validation ciblée : `gradlew.bat :app:testDebugUnitTest --tests fr.coloc.app.data.CoursesApiTest`.
