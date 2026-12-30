# Condenseur de matiere primordiale

**Statut :** proposition de design, non implementee. **Palier :** UXV, apres l'Astral Array Fabricator.

## Role

Transformer les produits de la filiere de l'Eye of Harmony en Primordial Matter avec une latence faible et previsible. Le Condenseur specialise une seule recette du Transcendent Plasma Mixer (TPM) : il ne remplace ni l'Eye of Harmony ni le TPM generaliste. Pas de nouveau fluide, de mecanique aleatoire ou de bonus de rendement.

## Progression

L'Astral Array Fabricator est deja fabrique au palier UXV dans le BEC et augmente le parallelisme de l'Eye of Harmony. La fabrication du controleur dans le BEC consomme **un Fabricator en plus de celui utilise dans l'Eye of Harmony**. Aucun lien entre machines ni verification d'un succes de quete : le composant consomme constitue le verrou de progression. Le Condenseur ne produit aucun composant requis pour sa propre construction.

| Recette de construction proposee | Valeur initiale |
| --- | --- |
| Machine | BEC, `TierEU.RECIPE_UXV` |
| Intrants solides | 1 Astral Array Fabricator, 1 Transcendent Plasma Mixer, 16 Reinforced Temporal Structure Casings, 16 Reinforced Spatial Structure Casings |
| Fluide | 144 000 mB de Boundless Cosmic Solder entangled |
| Sortie | 1 controleur |
| Duree | 12 000 ticks (10 min a 20 TPS) |

Les exigences de nanites du BEC et le cout de construction restent a calibrer avant implementation. Ne pas ajouter de recherche ou de recette de secours.

## Structure

Cube creux de **5 x 5 x 5**, controleur au centre de la face avant. Quatre Fluid Input Hatches, un Fluid Output Hatch et un Maintenance Hatch obligatoires. Les six hatches remplacent des casings au centre des faces laterales ou arriere : sur chaque face, seul le carre interieur de 3 x 3 est eligible. Les autres emplacements de l'enveloppe (91 blocs) sont des Reinforced Temporal Structure Casings. Les 27 blocs du volume interieur restent vides.

Alimentation exclusivement via le reseau d'energie sans fil du proprietaire, comme le TPM. Ni Energy Hatch ni Dynamo Hatch. Les entrees et la sortie doivent pouvoir contenir au moins un lot complet. Les rotations horizontales sont autorisees ; une coque incomplete, une hatch en trop ou une hatch mal placee ne forme pas la structure.

## Cycle de production

| Parametre | Par lot |
| --- | --- |
| Intrants | 1 000 mB de Raw Star Matter, 1 000 mB de SpaceTime fondu, 1 000 mB de Space fondu, 1 000 mB de DTR |
| Sortie | 1 000 mB de Primordial Matter |
| Energie sans fil | 200 000 000 000 EU debites une fois au demarrage |
| Duree | 25 ticks (1,25 s a 20 TPS) |
| Parallelisme / overclock | 1 lot a la fois, ni overclock ni batch mode |

Reference TPM : circuit 24, 100 ticks a 2 000 000 000 EU/t. Le Condenseur conserve la recette et les EU par lot, mais est quatre fois plus rapide qu'un lot TPM pris isolement (800 contre 200 mB/s a 20 TPS). Il ne pretend pas battre le TPM en parallele. Aucun circuit n'est requis : le controleur n'a qu'une seule recette. L'ecran indique la recette, le debit d'energie par lot et la cause d'attente.

Ne rien consommer si un intrant, l'energie ou la place en sortie manque au demarrage. Si la sortie se remplit en cours de cycle, conserver le produit en attente sans relancer de lot ni debiter a nouveau. Persister le lot et sa progression au dechargement du chunk ; si la structure devient invalide, suspendre puis reprendre apres reformation. Utiliser des entiers 64 bits ou `BigInteger` pour le calcul et le debit d'energie. Avant implementation, verifier que la sequence de debit et de consommation peut respecter ces garanties avec les outils existants.

## Criteres de validation

- BEC : sans Fabricator, la recette du controleur ne demarre pas. L'Eye of Harmony, ses recettes et le TPM restent inchanges.
- Structure : la coque et les six hatches valides passent dans les quatre orientations ; un bloc manquant, une hatch supplementaire ou un bloc dans la cavite echoue.
- Lot nominal : comparer intrants, produit, duree et energie au tableau. A 200 000 000 000 EU disponibles, le lot demarre ; avec 1 EU de moins, rien n'est consomme.
- Resilience : remplir la sortie en cours de lot, decharger/recharger le chunk, invalider puis reformer la structure. Pour chaque cas, verifier qu'un lot paye livre exactement une sortie et qu'il n'y a pas de double debit.
- Equilibrage : mesurer la latence et le debit soutenu face au TPM avec 1 puis 4 paralleles. Si le premier avantage ne justifie pas le cout de construction, revoir le cout avant de changer les ratios de recette.

## References dans le depot

- [BECRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECRecipes.java) : recette UXV de l'Astral Array Fabricator.
- [MTEEyeOfHarmony.java](../src/main/java/tectech/thing/metaTileEntity/multi/MTEEyeOfHarmony.java) : installation du Fabricator et calcul du parallelisme.
- [TranscendentPlasmaMixerRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/TranscendentPlasmaMixerRecipes.java) : recette de Primordial Matter.
- [MTETranscendentPlasmaMixer.java](../src/main/java/gregtech/common/tileentities/machines/multi/MTETranscendentPlasmaMixer.java) : alimentation sans fil et parallelisme du TPM.
