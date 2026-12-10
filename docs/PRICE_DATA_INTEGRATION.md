# PriceRadar — catalogue multi-enseignes et prix vérifiés

## Objectif produit

PriceRadar vise toutes les catégories de produits en France et une synchronisation cible toutes les heures. L'application ne doit jamais inventer un produit, un prix, une remise, un stock ou une date de mise à jour.

Une offre n'est affichable que si elle provient d'une source autorisée, contient une URL produit exploitable et possède un horodatage de collecte. Les frais de livraison, le vendeur et l'état neuf/reconditionné doivent être séparés du prix affiché.

## État actuel

- L'application Android conserve la recherche et le scan EAN/UPC via Google ML Kit.
- L'identification alimentaire par code-barres utilise Open Food Facts ; cette base identifie des produits et ne fournit pas les prix des enseignes.
- Les prix de démonstration ont été retirés de l'écran : aucun tarif fictif ne doit être présenté comme une offre réelle.
- Aucun flux marchand ni identifiant d'affiliation n'est encore connecté.
- La fréquence horaire est une cible d'orchestration serveur, pas une promesse de fraîcheur si une enseigne ne fournit pas de données à cette cadence.

## Sources et accès nécessaires

| Enseigne / réseau | Source autorisée identifiée | Conditions / limites |
|---|---|---|
| Amazon.fr | Creators API officielle | Inscription Amazon Partenaires, critères d'éligibilité, accès API et identifiants. L'ancienne PA-API 5 est dépréciée. Vérifier les opérations OffersV2 et les conditions d'affichage avant intégration. |
| Cdiscount | Octopia / API Marketplace ou flux affilié autorisé | L'API Octopia documentée est principalement destinée aux vendeurs pour gérer leurs propres fiches et offres. Elle ne constitue pas un accès libre à tout le catalogue concurrent. |
| Fnac | Flux produit via programme d'affiliation Awin | La page Fnac Affiliation indique des flux XML/TXT avec prix, URL, image et description. Accès soumis à acceptation et aux règles du programme. |
| Auchan | Programme partenaire / marketplace / réseau d'affiliation | Les informations publiques décrivent la marketplace et ses vendeurs partenaires ; il faut obtenir un flux ou une API contractuelle donnant explicitement le droit de réutiliser les données en comparateur. |
| BUT | Marketplace / partenaire / réseau d'affiliation | L'accès vendeur ou marketplace n'est pas automatiquement un droit d'extraire le catalogue public pour un comparateur. Demander un flux partenaire ou une autorisation écrite. |
| Darty, Boulanger, Carrefour, E.Leclerc et autres | Flux d'annonceurs via Awin ou contrat direct | N'activer une enseigne que si son programme est disponible pour le compte éditeur et autorise l'usage comparateur dans ses conditions. |

### Documentation de référence

- Amazon Creators API : https://affiliate-program.amazon.com/creatorsapi/docs/
- Migration PA-API vers Creators API : https://affiliate-program.amazon.com/creatorsapi/docs/en-us/migrating-to-creatorsapi-from-paapi
- Cdiscount / Octopia : https://marketplace.cdiscount.com/api/
- Octopia — lecture des offres : https://developer.octopia-io.net/api-reference/offer-management/retrieve-offers/
- Awin — accès aux flux produits : https://success.awin.com/articles/fr/Knowledge/How-can-I-access-a-Product-Feed
- Fnac Affiliation — flux produits : https://www.fnac.com/affiliation/outils
- Auchan — informations légales marketplace : https://www.auchan.fr/informations-legales-marketplace/ep-informations-legales-marketplace
- BUT Marketplace : https://www.but.fr/marketplace-but

## Architecture cible

1. **Android** : recherche par texte, marque, catégorie ou EAN/GTIN ; filtres ; comparateur ; favoris ; alertes.
2. **API PriceRadar** : seule porte d'entrée de l'application. Aucun secret marchand dans l'APK.
3. **Connecteurs serveur** : un adaptateur par programme (Amazon Creators API, flux Awin, flux/API partenaire direct).
4. **Planificateur** : synchronisation incrémentale toutes les heures, en respectant les quotas, fenêtres et conditions de chaque fournisseur. Un connecteur en erreur ne doit pas bloquer les autres.
5. **Base de données** : catalogue canonique, offres, historique des prix, état de synchronisation et journal de provenance.
6. **Alertes** : déclenchées uniquement après confirmation d'une nouvelle offre réelle et d'une baisse vérifiée.

## Contrat de données minimal

### Produit
- `gtin` / EAN / UPC (quand disponible)
- `brand`, `model`, `title`, `category`
- `imageUrl` et `productUrl` selon les droits de la source

### Offre
- `merchant` et `seller` (vendeur réel, pas seulement la marketplace)
- `price`, `currency`, `shippingPrice`, `totalPrice`
- `condition` (neuf, reconditionné, occasion)
- `availability`
- `productUrl`
- `sourceId`, `capturedAt`, `sourceUpdatedAt`
- `regularPrice`, `promotionStart`, `promotionEnd` uniquement si la source les fournit et autorise leur affichage

### Règles de qualité
- Ne jamais comparer des variantes différentes : taille, capacité, couleur, génération et condition doivent correspondre.
- Trier sur le prix total lorsque les frais de livraison sont connus ; sinon signaler clairement qu'ils ne sont pas inclus.
- Une remise n'est calculée que si le prix de référence est fourni par une source autorisée et correctement défini.
- Afficher la date/heure de dernière vérification pour chaque offre.
- Si une source est indisponible ou trop ancienne, afficher « prix non vérifié / données anciennes » ou masquer l'offre ; ne jamais conserver silencieusement un ancien prix comme prix actuel.
- Dédupliquer principalement par GTIN, puis par marque + modèle + variante validée.
- Conserver la provenance et les conditions d'utilisation associées à chaque champ.

## Synchronisation horaire

- Cadence cible : toutes les heures.
- Utiliser les flux incrémentaux / dates de modification quand le fournisseur les propose.
- Respecter les quotas, conditions de cache et délais contractuels ; la fréquence réelle peut être inférieure pour une source qui l'impose.
- Journaliser succès, nombre de produits/offres, durée, erreurs et dernière synchronisation.
- Ne pas créer de tâche horaire vide avant d'avoir au moins un connecteur autorisé et ses identifiants serveur.

## Secrets et déploiement

Les clés API, jetons Awin/Amazon et identifiants marchands doivent être stockés dans les secrets du serveur (ou du gestionnaire de secrets), jamais dans Git, le code Android ou l'APK. Les journaux ne doivent jamais imprimer ces secrets.

Variables à prévoir côté serveur :
- `AMAZON_CREATORS_CREDENTIAL_ID`
- `AMAZON_CREATORS_CREDENTIAL_SECRET`
- `AMAZON_ASSOCIATES_PARTNER_TAG`
- `AWIN_PUBLISHER_ID`
- `AWIN_API_TOKEN`
- secrets propres aux autres partenaires, uniquement après accord et documentation.

## Critères d'acceptation avant publication

- Aucun produit ou prix de démonstration dans les résultats.
- Chaque offre affiche enseigne, vendeur, prix, frais, état, disponibilité, lien et heure de vérification selon les champs fournis.
- Les promotions sont justifiées par les champs officiels du fournisseur.
- Une synchronisation réussie est visible par source, pas seulement un statut global.
- Les erreurs API et quotas n'effacent pas les données historiques ; les offres périmées sont clairement signalées.
- Tests sur plusieurs catégories et codes EAN/GTIN, avec contrôle des variantes et des frais de livraison.

## Blocage restant

Pour passer de cette préparation à des prix réels, il faut obtenir les accès éditeur/partenaire aux flux. En priorité : compte Awin Publisher et annonceurs approuvés (notamment Fnac et les enseignes effectivement proposées dans le compte), accès Amazon Partenaires/Creators API, puis autorisations écrites ou flux directs pour Cdiscount, BUT et Auchan. Sans ces autorisations et identifiants, aucune donnée de prix de ces enseignes ne peut être activée proprement.
