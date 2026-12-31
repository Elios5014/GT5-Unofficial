# Journal du Stellar Confinement Reactor

Du plus récent au plus ancien. « À valider » : choix de Claude, facile à changer, que R n'a pas encore vu.

## 2026-12-31, version 6 : module de travail du métal

**Fait**
- Nouveau multibloc, le Stellar Metalworking Module (9x7x9). Il s'accroche au bout d'un quai, côté étoile, donc quatre au maximum. L'hologramme du réacteur montre où poser son contrôleur.
- Six procédés, choisis dans le contrôleur : pliage, tréfilage, découpe, tournage, extrusion, forgeage.
- Il ne marche qu'avec l'étoile complète et ne coûte pas d'EU : l'étoile n'exporte rien pendant qu'un module travaille.
- Vitesse de 1000 %, jusqu'à 64 fois plus quand la part de Black Dwarf convient au procédé. La fusion, elle, suit le White Dwarf : il faut donc choisir.
- Il attend si l'étoile ne produit plus, et perd sa recette si elle s'effondre.
- Corrigé : la fusion perdait le bonus de vitesse au-delà d'un lot par tick. Il devient maintenant du parallèle.
- L'icône « découpe » du jeu n'existait pas dans le dépôt, elle est ajoutée.

**À valider**
- Rendement (**validé par R**) : sous 100 %, une partie des produits est perdue. Au-dessus, le module va plus vite au lieu de donner plus de produits. Sinon, recycler les plaques donnerait du métal gratuit.
- Procédés ajoutés à ta liste : tour, extrudeuse, marteau.
- Parts idéales de Black Dwarf : découpe 25 %, tour 30 %, fil 40 %, pliage 45 %, extrusion 50 %, forgeage 55 %.
- 1024 en parallèle par module, et la recette du contrôleur.
- Pas de module de fusion séparé : le réacteur fait déjà la fusion.

## 2026-12-31, version 5 : salle de contrôle

**Fait**
- Les petits écrans muraux sont retirés (retour de R : trop petits, pas symétriques). Deux grandes vitres les remplacent, de chaque côté de l'hologramme : température, coolant et DTR à gauche ; instabilité, masse et rendement à droite, avec les cinq dernières minutes.
- Le bloc Stellar Screen n'existe plus. Dans un réacteur déjà construit, remettre un Stellar Frame Casing à sa place.
- L'alarme sonore de la salle ne se déclenchait jamais. Corrigé.
- Essayé avec Angelica : étoile, hologramme et vitres.
- Spec : décision de R, le réacteur est obligatoire pour finir le pack. L'Universal Collapser demandera 1 Collapse Anchor au lieu du Graviton Shard, donc 4 pour la Stargate. La recette est dans NewHorizonsCoreMod, rien n'est codé ici.

**À valider**
- Progression : la lampe d'Universium demande un émetteur UXV, ce qui repousse l'étoile naine après l'EOH. Les blocs de Strange Matter ne demandent rien de l'Astral Array Fabricator, donc le palier II peut arriver trop tôt. À régler avec la recherche sur la progression.

## 2026-12-31, version 4 : palier II, première partie

**Fait**
- Ancre de Strange Matter sur le quatrième dock : une cage tenue par des griffes, avec trois nouveaux blocs, leurs textures et leurs recettes.
- Avec les quatre ancres, l'étoile devient une étoile complète : 27 masses solaires, jusqu'à 2 x 10^16 EU/t ou 64x de vitesse de fusion.
- Essayé en jeu : 27 masses solaires tenues, 1,7 x 10^16 EU/t exportés, fusion à pleine charge, et redémarrage du serveur avec l'étoile allumée.
- Un condensat de Strange Matter, car l'assembleur du BEC n'accepte que des condensats.

**À valider**
- La Strange Matter est un carburant fixe, 16 L par cycle, en plus du mélange des trois cœurs.
- Marge de sécurité de 5 à 15 % selon l'Universium, deux fois plus étroite que celle de l'étoile naine.
- Une étoile complète perdue s'éteint pour 15 minutes et ne casse aucun bloc. L'effondrement qui avale la base n'est pas codé : il détruit pour de bon, donc j'attends ton retour.
- Le coolant reste l'Eternity fondue.
- Coût des blocs de l'ancre.

**Pas encore fait** : modules de craft, Horizon Condensate, effondrement, gêne entre plusieurs réacteurs.

## 2026-12-31, version 3 : finitions visuelles et sonores

**Fait**
- La couleur de l'étoile naine suit son mélange : bleu-blanc avec White Dwarf, ambre avec Black Dwarf, violet avec Universium.
- Une étoile instable s'agite, jette des arcs de plasma et fait trembler l'anneau. Un cœur de palier I en surchauffe aussi.
- Une étoile perdue implose puis éclate, au lieu de disparaître d'un coup.
- Un bourdonnement suit l'étoile, et une alarme sonne dans la salle de contrôle en même temps que celle de l'hologramme. Le silencieux du contrôleur coupe les deux.
- Mélangeur du BEC : les deux condensats entrent par les côtés et tournent autour d'un cœur de la couleur du produit.

**À valider**
- Volume des sons : je les ai codés, mais je ne peux pas les écouter.

## 2026-12-31, version 2 : composition de l'étoile et salle de contrôle

**Fait**
- Composition de l'étoile naine : le mélange des trois cœurs remplace le réglage de chaleur. White Dwarf donne la vitesse, Black Dwarf le rendement et l'export, Universium élargit la marge de sécurité.
- Hologramme dans la salle de contrôle : l'étoile, trois jauges, le mélange, et une alarme pendant les 120 dernières secondes avant la perte.
- Écrans muraux (Stellar Screen) : une constante par écran, choisie au tournevis, avec sa courbe des cinq dernières minutes. Ils se posent à hauteur des yeux ou en bas des murs.
- Mélangeur du BEC : il lui faut une Maxwell Gate de chaque côté, chacune réglée sur un seul condensat, et pas le même.
- Une étoile qui attend ses cœurs ne repart plus pour une seconde quand on l'éteint puis la rallume.
- Le panneau n'affiche plus la raison de la dernière perte quand une nouvelle étoile brûle.

**À valider**
- Le mélange se règle par les quantités présentes dans les trois hatches de cœurs, comme le coolant. Trois hatches pleines donnent un tiers de chaque : il faut donc doser les arrivées.
- Les hatches ME sont refusées pour les cœurs : elles proposent tout le stock du réseau, qui fixerait le mélange.
- Un cycle brûle 48 L en tout, chaque cœur entre 20 et 60 %. Chaque cycle renouvelle 5 % de l'étoile.
- White Dwarf idéal : de 25 % pour les fusions faciles à 55 % pour les plus dures. Le bonus de 8x disparaît à 20 points de l'idéal.
- Rendement de 70 à 120 % et export de 60 à 100 % entre 20 et 50 % de Black Dwarf.
- Marge de sécurité de 10 à 30 % entre 20 et 60 % d'Universium.
- Coût de l'écran mural.

## 2026-12-31, version 1 : hatches séparées, mélangeur du BEC, Strange Matter

**Fait**
- Une hatch par fluide : coolant à gauche, DTR à droite, chaque cœur sur le dock de son ancre.
- Plus aucun craft ne démarre en surchauffe, jusqu'au retour sous 80 % de la température maximale.
- Mélangeur du BEC et Strange Matter fondue.

**À valider**
- 16 L de chaque cœur par cycle au lieu de 144 L.
- Pas de craft au-dessus de 70 % d'instabilité sur l'étoile naine.
- Strange Matter : 1 poussière de Black Dwarf Matter, 1 000 L de condensat de Quark Gluon Plasma et 4 lingots de condensat de Cosmic Neutronium donnent 144 L en 60 s, en UXV.
- Coût du mélangeur.
