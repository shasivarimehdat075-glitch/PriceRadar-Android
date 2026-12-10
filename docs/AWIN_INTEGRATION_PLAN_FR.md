# PriceRadar — plan d'intégration Awin (France)

## Situation au 10 décembre 2026

Le compte Awin Publisher PriceRadar (publisher ID `3183970`) est connecté. Les candidatures suivantes ont été envoyées depuis l'interface Awin et sont affichées « Validation en attente » :

| Programme | ID annonceur | État |
|---|---:|---|
| Cdiscount FR | 6948 | Validation en attente |
| Fnac FR | 12665 | Validation en attente |
| Darty FR | 7735 | Validation en attente |
| E.Leclerc FR | 15135 | Validation en attente |
| RueDuCommerce FR | 6901 | Validation en attente |

Ces états ne constituent pas une approbation. Aucun flux produit, identifiant d'affiliation ou droit d'accès à un catalogue n'est considéré comme actif à ce stade.

## Objectif

Construire une intégration qui n'affiche que des offres réellement reçues d'une source autorisée, avec leur provenance et leur date de collecte. Ne jamais fabriquer de prix, de promotions, de disponibilité ou de frais de livraison.

## Architecture recommandée

```
Application Android (Jetpack Compose)
        |
        | HTTPS — API PriceRadar uniquement
        v
Backend PriceRadar
  |       |         |
  |       |         +-- API de recherche / comparaison
  |       +------------ Base catalogue + offres + historique
  +-------------------- Orchestrateur de synchronisation
                           |
                           +-- Adaptateur Awin / flux marchand
                           +-- Adaptateurs directs autorisés
                           +-- Contrôles qualité et déduplication
```

L'application Android ne doit contenir ni jeton Awin, ni clé d'API marchand. Les secrets restent côté serveur dans un gestionnaire de secrets ou des variables d'environnement sécurisées.

## Ordre de réalisation

### Phase 1 — Préparation (possible avant acceptation)
- Définir les modèles canoniques Produit, Offre et Source.
- Définir les états de fraîcheur et de provenance.
- Préparer les écrans Android pour distinguer « prix vérifié », « données anciennes » et « aucun prix disponible ».
- Préparer des tests avec données synthétiques clairement marquées comme tests, jamais affichées comme prix réels.

### Phase 2 — Accès partenaires
Pour chaque annonceur :
1. Attendre l'approbation dans Awin.
2. Relire les conditions du programme et confirmer explicitement que l'usage comparateur est permis.
3. Vérifier si un flux produit est disponible pour le compte et quelles sont ses conditions d'utilisation, de cache et de rafraîchissement.
4. Vérifier les champs disponibles (EAN/GTIN, titre, marque, variante, prix, frais, disponibilité, URL, image).
5. N'activer le connecteur qu'après validation de ces points.

L'autorisation d'utiliser un comparateur dans les conditions du programme ne garantit pas, à elle seule, qu'un flux produit ou une API est fourni.

### Phase 3 — Import et comparaison
- Importer les flux côté serveur et conserver la source de chaque champ.
- Normaliser les devises, prix et frais de livraison.
- Dédupliquer en priorité par GTIN/EAN/UPC ; sinon utiliser marque + modèle + variante validée.
- Ne pas comparer des variantes différentes (capacité, taille, couleur, génération, état).
- Comparer le prix total lorsque les frais de livraison sont connus ; sinon afficher clairement qu'ils ne sont pas inclus.
- Conserver un historique horodaté des prix observés.

### Phase 4 — Actualisation et surveillance
- Une synchronisation horaire est une cible, pas une promesse universelle.
- Respecter les quotas, limites de cache et fréquences imposées par chaque partenaire.
- Une panne d'un partenaire ne doit pas bloquer les autres.
- Enregistrer pour chaque exécution : début/fin, résultat, nombre d'articles/offres, erreurs et dernière collecte réussie.
- Masquer ou signaler les offres trop anciennes ; ne jamais présenter silencieusement un ancien prix comme actuel.

## Modèle de données minimal

### Product
- `id` interne
- `gtin` nullable
- `brand`, `model`, `title`, `category`
- attributs de variante nécessaires à la comparaison

### Offer
- `id`, `productId`
- `merchantProgramId`, `merchantName`, `sellerName`
- `priceAmount`, `currency`
- `shippingAmount` nullable, `totalAmount` nullable
- `condition` (new/refurbished/used) nullable
- `availability` nullable
- `productUrl`
- `sourceCapturedAt`, `importedAt`
- `sourceRecordId` ou identifiant de provenance

### SyncRun
- `sourceId`, `startedAt`, `finishedAt`
- `status`, `itemsRead`, `offersAccepted`, `errorSummary`

## Règles d'affichage

- Afficher le prix uniquement s'il provient d'une source autorisée et horodatée.
- Afficher l'enseigne et, si fourni, le vendeur marketplace réel.
- Distinguer prix article, frais de livraison et total.
- Afficher la date/heure de dernière vérification.
- Une promotion ou un prix barré n'est affiché que si la source fournit un prix de référence et autorise son utilisation.
- Si une donnée obligatoire manque ou si l'offre est trop ancienne, masquer le prix ou signaler clairement son ancienneté.
- Les données Open Food Facts servent à identifier des produits alimentaires ; elles ne constituent pas une source de prix des enseignes.

## Prochaine action concrète

Attendre les décisions Awin. Dès qu'un programme passe en accepté, vérifier dans l'espace annonceur l'accès au flux produit et ses conditions. Le premier connecteur sera implémenté uniquement à partir de la documentation et d'un échantillon de flux réellement accessibles au compte PriceRadar.
