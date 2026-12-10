# PriceRadar — Android natif (Kotlin)

Projet Android natif utilisant Kotlin, Jetpack Compose et Material 3.
Identifiant Android : `com.priceradar.app`
Version : `1.0.0` — Android minimum : 7.0 (API 24).

## Compiler automatiquement l'APK

Le workflow GitHub Actions `.github/workflows/build-apk.yml` compile un APK debug à chaque push sur `main`, ou manuellement depuis l'onglet Actions.

1. Ouvrir l'onglet **Actions** du dépôt.
2. Sélectionner **Build PriceRadar APK**.
3. Ouvrir le dernier lancement terminé avec succès.
4. Dans **Artifacts**, télécharger `PriceRadar-debug-APK`.
5. Extraire `app-debug.apk` et le transférer sur le téléphone Android.

## Fonctionnalités du prototype
- Interface Android native Jetpack Compose.
- Recherche locale parmi les produits de démonstration.
- Filtres par catégorie.
- Favoris en mémoire pendant la session.
- Comparaison d'offres et calcul du prix avec livraison.
- Interface d'information pour la future fonction d'alerte.

## Important
Les produits, marchands, prix et tendances affichés sont des exemples fictifs. L'application ne récupère pas encore les prix en direct, ne passe aucune commande et n'envoie pas de notifications réelles. Les favoris ne sont pas sauvegardés après fermeture.

Avant publication commerciale, il faudra intégrer des sources de prix autorisées, un backend sécurisé, la persistance, les alertes, les liens marchands et les documents légaux. Ne pas présenter les prix de démonstration comme des offres réelles.
