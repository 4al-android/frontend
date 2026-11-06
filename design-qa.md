# Comparaison Figma et Android

Les écrans Accueil et Frigo sont comparés au chargement avec les données de démonstration. Les planches montrent Figma à gauche et l’émulateur Android à droite.

| Écran | Source Figma | Vue complète | Détail |
| --- | --- | --- | --- |
| Accueil clair | [44:1026](https://www.figma.com/design/0OpGvxF1qmVSZn9aaPtsi4/Appli-mobile-sport?node-id=44-1026) | [Écran](docs/design-qa/accueil-clair.png) | [Carte des tâches et raccourcis](docs/design-qa/accueil-focus.png) |
| Frigo clair | [44:1157](https://www.figma.com/design/0OpGvxF1qmVSZn9aaPtsi4/Appli-mobile-sport?node-id=44-1157) | [Écran](docs/design-qa/frigo-clair.png) | [Échéances et quantités](docs/design-qa/frigo-focus.png) |
| Accueil sombre | [44:2591](https://www.figma.com/design/0OpGvxF1qmVSZn9aaPtsi4/Appli-mobile-sport?node-id=44-2591) | [Écran](docs/design-qa/accueil-sombre.png) | |
| Frigo sombre | [44:2722](https://www.figma.com/design/0OpGvxF1qmVSZn9aaPtsi4/Appli-mobile-sport?node-id=44-2722) | [Écran](docs/design-qa/frigo-sombre.png) | |

La maquette mesure 412 × 917 px. L’émulateur Android 37 utilise une fenêtre de 412 × 917 dp à 320 dpi. Les captures Android de 824 × 1 834 px sont ramenées à 412 × 917 px avant la comparaison.

## Vérifications visuelles

- **Typographie et textes.** Manrope, graisses, hiérarchie, libellés et chiffres comparés sur les vues complètes et les détails.
- **Espacement et couleurs.** Marges, fonds, contours, arrondis, barres, badges et navigation comparés dans les deux thèmes capturés.
- **Assets.** Les icônes exportées du Figma sont converties en ressources vectorielles Android et affichées à leur taille de maquette. Les avatars à initiales sont composés en texte.
- **Écarts acceptés.** Android dessine l’heure, les indicateurs et la poignée système. La barre de catégories suit les effectifs réels de la démo, ce qui change légèrement la longueur de ses segments.

## Itérations

- **Accueil, P2 corrigé.** À 360 dp, le raccourci « Dépenses » était tronqué. La rangée passe à la ligne quand nécessaire. Les onglets retrouvent leurs positions de référence à 412 dp. [Avant et après à 360 dp](docs/design-qa/accueil-360dp.png).
- **Frigo, P3 corrigé.** Le récapitulatif était environ 4 dp trop court et la tuile du poulet affichait « B ». La capture finale montre les sections réalignées et l’initiale « P ».

## Vérifications techniques

- L’Accueil compile avec `gradlew.bat :app:assembleDebug`.
- Le Frigo compile et passe les tests avec `gradlew.bat :app:assembleDebug :app:testDebugUnitTest`. Deux tests unitaires réussis.
- Sur émulateur, navigation aller-retour, filtre « À moi », recherche, modification des quantités et ajout local vérifiés.
- Le scan et les destinations hors périmètre restent des éléments visuels.

final result: passed
