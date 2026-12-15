# Coloc

Coloc est une application Android pour gérer une colocation au quotidien : frigo partagé,
liste de courses, tâches ménagères, dépenses communes, messagerie de groupe et carte des
colocations. Elle est écrite à 100 % en Kotlin et son interface est 100 % Jetpack Compose.

L'application s'appuie sur une API REST hébergée :
`https://api-android.remythibaut.fr/` ([documentation OpenAPI](https://api-android.remythibaut.fr/docs/)).

---

## Sommaire

1. [Fonctionnalités](#fonctionnalités)
2. [Installation](#installation)
3. [Lancement](#lancement)
4. [Tests et couverture](#tests-et-couverture)
5. [Architecture](#architecture)
6. [Choix techniques](#choix-techniques)
7. [Organisation du code](#organisation-du-code)
8. [Organisation Git](#organisation-git)

---

## Fonctionnalités

### Compte et colocation

- **Connexion** par e-mail et mot de passe, avec l'option « se souvenir de moi ».
- **Inscription** : création du compte, choix d'une photo de profil, puis création d'une
  colocation ou adhésion à une colocation existante avec un code d'invitation.
- **Accès hors connexion** depuis l'écran de connexion, pour consulter les données déjà
  enregistrées sans réseau.

### Écrans

| Écran             | Ce qu'on peut y faire                                                                                                                                                                                                                 |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Accueil**       | Date et numéro de semaine, avancement des tâches de la coloc, part de chaque membre, fil d'activité (avec remerciements), accès rapide à la carte, à « Ma coloc » et aux dépenses. Pastilles de messages et de notifications non lus. |
| **Frigo**         | Inventaire partagé : recherche, filtres (tout, commun, à moi), tri, ajout d'un produit, modification des quantités, produits bientôt périmés et stock bas.                                                                            |
| **Courses**       | Liste partagée : ajout manuel ou par **scan de code-barres** (pas très au point), cocher les articles, tri, passage en caisse qui transfère les achats vers le frigo.                                                                 |
| **Tâches**        | Tâches de la semaine (toutes ou les miennes) et historique paginé. Création avec attribution, validation, annulation, suppression, série de semaines et statistiques.                                                                 |
| **Dépenses**      | Solde de chaque membre, remboursements suggérés, règlement d'une dette.                                                                                                                                                               |
| **Messagerie**    | Chat de la colocation en **temps réel** (WebSocket) : messages, modifications, suppressions, vu des messages, indicateur de saisie.                                                                                                   |
| **Carte**         | Colocations proches sur une carte Mapbox, recherche de quartier ou de ville, position de l'utilisateur, fiche détaillée d'une colocation.                                                                                             |
| **Notifications** | Historique des notifications push, catégories, « tout marquer comme lu ». Un clic ouvre l'écran concerné.                                                                                                                             |
| **Ma coloc**      | Nom, adresse, code d'invitation, statistiques et membres (chambre, présence, photo).                                                                                                                                                  |
| **Profil**        | Photo de profil, choix du thème (clair, sombre ou système) et de la langue (français ou anglais), widgets, déconnexion.                                                                                                               |

### Widgets d'écran d'accueil

Sept widgets Glance : tâches de la semaine, prochaine tâche, présence des membres, courses,
messages, frigo et dépenses. Ils s'ajoutent depuis le profil ou depuis le lanceur du téléphone,
et restent lisibles hors connexion.

### Notifications push

Les notifications sont envoyées par OneSignal (tâche attribuée, nouveau message, produit qui
périme, dépense ajoutée…). Les préférences de notification se choisissent à l'inscription.

### Mode hors connexion

Dès que l'appareil est en ligne, l'application synchronise toutes les données dans une base
Room locale. Sans réseau, chaque écran relit cette base. Un bandeau « Mode hors connexion ·
lecture seule » s'affiche alors et les actions d'écriture sont masquées.

---

## Installation

### Prérequis

| Outil          | Version                                                             |
| -------------- | ------------------------------------------------------------------- |
| Android Studio | version récente compatible AGP 9.5                                  |
| JDK            | 17 ou plus (celui fourni avec Android Studio convient)              |
| Gradle         | 9.8, téléchargé automatiquement par le wrapper                      |
| Android        | appareil ou émulateur en Android 8.0 (API 26) ou plus, cible API 37 |

### Récupérer le projet

```powershell
git clone git@github.com:4al-android/frontend.git
cd frontend
```

### Configuration

Aucune clé n'est à saisir :

- l'URL de l'API et l'identifiant OneSignal sont définis dans `app/build.gradle.kts`
  (`buildConfigField`) ;
- le jeton public Mapbox se trouve dans `app/src/main/res/values/mapbox_access_token.xml` ;
- le SDK Android est repéré par Android Studio, qui crée `local.properties` (fichier non versionné).

Le scan de code-barres utilise Google Play Services : il faut un appareil ou un émulateur
avec le Play Store.

---

## Lancement

### Depuis Android Studio

1. **File › Open** puis choisir le dossier `frontend`.
2. Attendre la synchronisation Gradle.
3. Choisir un appareil et lancer la configuration **app** (▶).

### En ligne de commande

Installer et lancer sur l'appareil branché :

```powershell
.\gradlew.bat :app:installDebug
```

Produire seulement l'APK, dans `app/build/outputs/apk/debug/app-debug.apk` :

```powershell
.\gradlew.bat :app:assembleDebug
```

Sous macOS ou Linux, utiliser `./gradlew` au lieu de `.\gradlew.bat`.

### Premier démarrage

1. Créer un compte depuis l'écran d'inscription.
2. Créer une colocation, ou rejoindre celle d'un colocataire avec son code d'invitation
   (affiché dans « Ma coloc »).
3. Accepter les notifications et la localisation (pour la carte) si on le souhaite.

---

## Tests et couverture

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Plus de 320 tests unitaires JUnit tournent sur la JVM, sans appareil :

- **ViewModels** (Mockito) : états produits et réactions aux évènements ;
- **Repositories** : API simulée avec MockWebServer, pagination, erreurs, mode hors connexion ;
- **Fonctions de calcul d'UiState** : filtres, tris, regroupements, libellés ;
- **Réseau** : authentification, renouvellement des jetons, blocage hors connexion ;
- **Base Room** : base en mémoire sous Robolectric, relecture hors connexion, effacement en cascade ;
- **Interface** : rendu Robolectric des previews Compose en clair et en sombre, navigation, widgets Glance.

Pour générer le rapport de couverture JaCoCo :

```powershell
.\gradlew.bat :app:createDebugUnitTestCoverageReport
```

Le rapport est produit dans `app/build/reports/coverage/test/debug/index.html`. Une copie est
versionnée dans `coverage/index.html`. La couverture dépasse 80 %, pour un minimum demandé de 50 %.

Avant une pull request :

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

---

## Architecture

L'application suit le modèle **MVVM** :

```
View (Compose) ──observe──► ViewModel ──► UseCase ──► Repository ──► API Retrofit / Room
       ◄──── UiState (StateFlow) ────┘
       ───── évènements (clics) ────►
```

- **View** : chaque écran est découpé en deux composables.
  - `XxxScreen(viewModel)` collecte l'état avec `collectAsStateWithLifecycle()` et branche
    les callbacks.
  - `XxxContent(state, onXxx…)` est sans état : il ne dépend que de l'UiState et de lambdas,
    ce qui le rend prévisualisable et testable.
- **ViewModel** : expose un unique `uiState: StateFlow<XxxUiState>` et des fonctions `onXxx()`.
  Il ne référence ni `Context` ni vue.
- **UiState** : data class immuable, accompagnée d'une fonction pure de calcul testable sans Android.
- **UseCase** (`domain/usecase`) : une classe par action métier (`CheckoutCoursesUseCase`,
  `CompleteTaskUseCase`, `SyncOfflineDataUseCase`…). Les ViewModels ne dépendent que des
  use cases dont ils ont besoin.
- **Repository** : seule porte d'accès aux données. Il appelle l'API, écrit dans Room et
  bascule sur Room quand le serveur est injoignable.

---

## Choix techniques

| Sujet                | Choix                                                                         | Pourquoi                                                                                                                                                                                                                                                                                                                                        |
| -------------------- | ----------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Langage et UI        | Kotlin, Jetpack Compose, Material 3                                           | Approche déclarative recommandée par Google, previews, pas de XML d'interface.                                                                                                                                                                                                                                                                  |
| Injection            | Manuelle dans `ColocApplication`, transmise aux ViewModels par leur `Factory` | Un seul module : Hilt aurait ajouté de la configuration et du temps de build sans réel gain.                                                                                                                                                                                                                                                    |
| Navigation           | Navigation Compose                                                            | Routes déclarées dans `Destination`, ouverture directe d'un écran depuis une notification.                                                                                                                                                                                                                                                      |
| Réseau               | Retrofit, OkHttp, kotlinx.serialization                                       | Standard Android. kotlinx.serialization évite la réflexion et gère le `snake_case` par une stratégie de nommage.                                                                                                                                                                                                                                |
| Erreurs réseau       | `apiCall { … }` retourne un `Result`                                          | Les erreurs réseau, HTTP et de format sont converties en un seul type d'exception, simple à afficher.                                                                                                                                                                                                                                           |
| Authentification     | Intercepteur et `Authenticator` OkHttp                                        | Le jeton est ajouté à chaque requête et renouvelé automatiquement après une réponse 401.                                                                                                                                                                                                                                                        |
| Base locale          | Room, une table par domaine                                                   | `colocations`, `members`, `fridge_items`, `shopping_items`, `tasks`, `messages`, `message_reads`, `notifications`. Clés étrangères en cascade vers la colocation active : changer de coloc efface ses données. Les tables stockent les valeurs brutes de l'API et les libellés sont calculés à l'affichage, ce qui permet de changer de langue. |
| Hors connexion       | Synchronisation au retour du réseau et repli sur Room                         | Tous les écrans sont lisibles même s'ils n'ont jamais été ouverts. Un intercepteur refuse les écritures sans contacter le serveur. Un `CompositionLocal` masque les boutons d'action.                                                                                                                                                           |
| Temps réel           | WebSocket OkHttp, en réception seule                                          | Toutes les écritures passent par REST, plus simple à rejouer et à tester. Les messages reçus sont enregistrés dans Room, l'indicateur de saisie reste en mémoire.                                                                                                                                                                               |
| Images               | Coil 3                                                                        | Chargement asynchrone et cache des photos de profil.                                                                                                                                                                                                                                                                                            |
| Carte                | Mapbox Maps Compose                                                           | Carte vectorielle personnalisable et intégration Compose native.                                                                                                                                                                                                                                                                                |
| Code-barres          | ML Kit Code Scanner (Play Services)                                           | Interface de scan fournie par Google, sans permission caméra à demander.                                                                                                                                                                                                                                                                        |
| Notifications push   | OneSignal                                                                     | Envoi depuis le backend sans gérer Firebase directement.                                                                                                                                                                                                                                                                                        |
| Widgets              | Glance                                                                        | Widgets écrits en Compose et rafraîchis par un service.                                                                                                                                                                                                                                                                                         |
| Thème                | `ColocTheme` (clair, sombre, système)                                         | Palette Coloc et `MaterialTheme.colorScheme`, sans couleur en dur dans les écrans. Les previews `@PagePreviews` affichent chaque écran dans les deux thèmes.                                                                                                                                                                                    |
| Langues              | Ressources `values` (FR) et `values-en` (EN), choix dans l'appli              | `generateLocaleConfig` active aussi le choix de langue par appli d'Android 13.                                                                                                                                                                                                                                                                  |
| Performances Compose | UiState immuables, `List` non mutées, références `viewModel::onXxx`           | Moins de recompositions inutiles. Les calculs coûteux sont faits dans le ViewModel.                                                                                                                                                                                                                                                             |
| Tests                | JUnit, Mockito, MockWebServer, Robolectric, JaCoCo                            | Tests rapides sur la JVM, y compris Room et le rendu Compose, sans émulateur.                                                                                                                                                                                                                                                                   |

---

## Organisation du code

```
app/src/main/java/fr/coloc/app/
├── ColocApplication.kt     création des dépendances, synchronisation, session
├── MainActivity.kt         point d'entrée, thème, langue
├── navigation/             graphe de navigation et destinations
├── domain/usecase/         un use case par action métier
├── data/
│   ├── model/              modèles métier (sans dépendance Android)
│   ├── local/              Room (entités, DAO, base), stockage des jetons
│   ├── remote/             Retrofit (API, DTO), client HTTP, WebSocket
│   └── repository/         un repository par domaine
├── ui/
│   ├── <écran>/            XxxScreen, XxxViewModel, XxxUiState et sous-composants
│   ├── components/         composants réutilisables
│   └── theme/              couleurs, typographie, ColocTheme
└── widget/                 widgets Glance
```

Les tests se trouvent dans `app/src/test/…`, dans les mêmes packages que le code testé.

---

## Organisation Git

- `main` est la branche stable. Elle ne reçoit des changements que par **pull request** relue
  par un membre de l'équipe.
- Chaque fonctionnalité est développée sur sa propre branche : `feature/…`, `fix/…` ou `refactor/…`.
- Les commits suivent **Conventional Commits**, en français : `feat(fridge): …`,
  `fix(home): …`, `test: …`, etc.
