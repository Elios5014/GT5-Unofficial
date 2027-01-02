# Journal du Stellar Confinement Reactor

Du plus récent au plus ancien. « À valider » : choix de Claude, facile à changer, que R n'a pas encore vu.

## 2027-01-02, version 30 : jouabilité, après le premier essai de R

**Pourquoi les noyaux ne se réglaient pas** : un Fluid Regulator travaille à chaque tick par défaut, donc envoie au moins 20 L/s. L'étoile ne prend que 10 L/s de chaque noyau, donc les trois arrivaient au plafond et le mélange restait à un tiers chacun. Il faut régler le regulator sur 100 ticks.

**Changé**
- Panneau de l'étoile : un écran sombre avec, pour chaque fluide, ce qui arrive et ce que l'étoile veut. Vert : bon. Rouge : pas assez. Doré : trop, donc perdu. Le survol donne le réglage du Fluid Regulator, par exemple « 12 L every 100 ticks ».
- Stellar Control Hatch : trois boutons (Load, Star, Horizon), un écran avec le signal et ce qu'il fait, et seulement le réglage du choix en cours.
- Stellar Sensor Hatch : un écran avec la valeur en grand et un conseil (envoyer plus, moins, ou bon). Les noyaux ont maintenant une lecture en pourcentage du débit voulu, au choix avec le débit en L/s. 100 % est le bon débit. Un capteur de noyau déjà réglé sur la part de l'étoile est à régler de nouveau.
- **À valider** : pendant que l'étoile grandit, un surplus d'Eternity ou de DTR est seulement perdu, il ne la déstabilise plus. Avant, un regulator réglé pour la pleine charge noyait une jeune étoile en une minute environ. Une fois grande, trop de fluide la déstabilise toujours.
- Le panneau donne les débits et les réglages des cinq fluides avant l'allumage, pour la charge choisie. En simulation, ces réglages fixes tiennent une heure les deux étoiles qui ne font que du courant. Un craft ou une fusion change la demande.
- **À valider** : une étoile aux débits très faux se perd en 2 minutes au lieu de 40 s. Lancer les quatre modules de craft à fond demande un tiers de DTR en plus : avec des regulators fixes, il restait 75 s pour réagir, il reste maintenant plus de 3 minutes.
- Automatisation vérifiée en jeu : un regulator en mode conditionnel, avec un Machine Controller cover sur le réservoir, n'envoie que pendant le signal. Deux capteurs (température, pression) et deux regulators réglés 60 % au-dessus du besoin font grandir une étoile complète, à 0 % d'instabilité.

**Corrigé**
- La structure en vol n'était jamais reconnue : à chaque vérification, les modules se posaient puis repartaient, avec deux fois 0,7 s de gel du serveur (trouvé avec SparkNH). Les blocs qui remplacent les modules ne donnaient pas leur métadonnée à StructureLib.
- Poser les modules prenait environ 0,7 s, presque tout en calcul de lumière. Maintenant environ 0,1 s.
- Un module de craft allumé avant l'étoile ne démarrait jamais, car GregTech ne cherche une recette que sur un événement. Les modules et le réacteur cherchent maintenant aussi toutes les 5 s au plus.
- Le terminal du réacteur disait « No valid recipe found » alors que l'étoile produisait. Il dit maintenant qu'elle alimente les crafts ou le réseau.
- Un bloc de dock cassé ou remis est vu sans relancer le contrôleur : vérification toutes les 10 s quand la structure est complète, toutes les 2 s sinon.
- Le message « Shut down … ago » disparaît quand on rallume l'étoile.
- Rendu mesuré avec SparkNH : 90 % du coût du réacteur venait de la grille d'espace-temps. Son maillage a environ trois fois moins de points, pour la même image, et son dessin coûte environ 45 % de moins (mesuré en rendu logiciel, pas sur une vraie carte graphique).
- Les panneaux vus de dos ou à plus de la distance de lecture, et la partie invisible de la grille, ne sont plus dessinés.

**Durée d'une vérification** (médiane sur 200, même machine, structures posées sans leurs hatches) : réacteur 1,4 ms pour 15 600 blocs, DTPF 0,42, SSASS 0,31, BEC 0,26, Forge of the Gods 0,24, Exo-Foundry 0,20, Œil d'Harmonie 0,14. Par bloc c'est comparable, le réacteur est surtout plus grand. Une vérification toutes les 10 s coûte en moyenne 0,007 ms par tick.

## 2027-01-02, décisions de R (aucun changement de code)

- 2 x 10^16 EU/t pour l'étoile complète : gardé, « le pack va devoir avancer en quantité d'énergie ».
- Effondrement qui détruit la base : une option, gardée pour plus tard. Rien n'est codé.
- Exquisite Amalgatite : au mixer du BEC seulement, sans recette d'autoclave à côté. Le code le fait déjà.
- La Collapse Anchor remplace le Graviton Shard dans l'Universal Collapser, et nulle part ailleurs. Pas de deuxième recette. Le réacteur est donc obligatoire pour la Stargate, par deux verrous : l'Anchor et l'Horizon (Amalgatite).
- Textes de l'AOI : à revoir.

## 2027-01-02, version 29 : tours 4 et 5 de review façon GTNH

**Corrigé**
- Au redémarrage du serveur, si les docks n'étaient pas chargés, une recette figée continuait à rapporter de l'énergie. L'export ne compte plus que les ticks où la recette avance vraiment.
- Le cœur du palier 1 se met aussi en pause quand ses docks ne sont pas chargés, comme l'étoile.
- Casser un module de craft en plein travail, puis le contrôleur dans la même seconde, pouvait faire planter le serveur.
- Le tooltip dit que l'étoile prend jusqu'à 10 L/s de chaque noyau et que le surplus est perdu.

**Vérifié en jeu** : un cœur du palier 1 à un tiers de sa masse, sur une recette moyenne, envoie 1,4e12 EU/t sur le réseau sans fil. Deuxième contrôleur autour de la même étoile : aucun bloc créé.

## 2027-01-02, version 28 : troisième tour de review façon GTNH, code et équilibrage

Aucune perte, duplication ni plantage trouvé. Le reste était de petites erreurs et des passages difficiles à comprendre.

**Corrigé**
- L'export du palier 1 est compté à chaque tick, et non une fois par seconde : une recette courte ou la fin d'une série rapporte aussi.
- Le batch mode gonflait aussi la charge des modules de craft, donc la demande de DTR.
- Tooltip : 15 minutes de cooldown pour l'étoile complète, et l'effondrement du palier 1 continue jusqu'à ce que le cœur repasse sous 80 %.
- Commentaires et noms que l'agent n'avait pas compris à la première lecture.

**Questions d'équilibrage pour R** (calculées dans le code, pas mesurées)
- Le palier 1 boit 1 200 L/s de SpaceTime pour un cœur plein. D'où vient-il en quantité avant l'Œil d'Harmonie ?
- L'étoile complète boit environ 40 kL/s de DTR et 7,4 kL/s d'Eternity. Combien de DTPF faut-il ?
- Les noyaux d'une étoile demandent environ 1,2 à 1,4 Œil d'Harmonie en continu, surtout pour l'Universium (rang 6 ou plus). L'étoile naine arrive donc à la fin de la progression de l'Œil d'Harmonie, pas au début.
- L'étoile complète donne environ 480 fois la meilleure antimatière connue (4,1e13).

## 2027-01-02, version 27 : deuxième tour de review façon GTNH

Deux nouveaux agents sans contexte. Verdict : changements demandés.

**Corrigé**
- Casser puis remettre un bloc pendant le vol relançait tout de suite un décollage : il y a maintenant une minute d'attente, pour qu'on ne puisse pas faire ramer un serveur.
- Casser le contrôleur sauvait les lots des modules de craft, alors que perdre l'étoile les détruit. Les deux cas sont maintenant pareils.
- L'anneau, la grille et les arcs sont dessinés après l'eau et le verre, qui les recouvraient.
- L'alarme de la salle de contrôle continuait pendant une pause.
- Le tooltip dit ce que chaque module d'ancre ajoute au palier 1. La masse affichée par les capteurs se traduit.

**Pas changé** : un Stellar Control Hatch peut rallumer l'étoile d'un réacteur arrêté au maillet. Le maillet arrête les recettes, pas l'étoile.

## 2027-01-02, version 26 : premier tour de review façon GTNH

Trois agents sans contexte, avec seulement un guide de review tiré des règles et des PR de GTNH. Verdict des trois : changements demandés.

**Corrigé**
- Un contrôleur déplacé avec ses données pouvait recréer ses modules : il ne remet plus que ceux dont les emplacements sont vraiment vides.
- Les modules se posent après 5 minutes sans travail au lieu de 30 secondes, car chaque vol déplace jusqu'à 5 000 blocs.
- Le panneau de l'étoile disait qu'il manquait des noyaux alors qu'une recette tournait. Les modules de craft disaient « attend une étoile » pendant la condensation ou la pause. Chaque cas a son texte.
- Le tooltip du réacteur passe de 44 à 31 lignes. Il donne un seul débit de SpaceTime, 1 200 L/s pour un rendement de 100 %.
- L'objet Collapse Anchor dit à quoi il sert.
- Les tests vérifient la place des quatre docks et de tous les modules, avec le calcul du jeu et non une copie.
- Nombres de casings calculés, recettes de casings raccourcies par une fonction commune.

**Pas changé, et pourquoi**
- La recette d'Exquisite Amalgatite qui passe de l'autoclave au mixer est une décision de R. En PR, elle doit être séparée (`Affects Balance`).

## 2027-01-02, version 25 : corrections de la nuit, après un audit par quatre agents

**Corrigé**
- Le batch mode comptait comme des parallèles en plus. Un cœur presque vide exportait comme un cœur plein. L'export suit maintenant les vrais parallèles, sans l'arrondi à 5 %.
- Un deuxième contrôleur posé autour de la même étoile pouvait refaire apparaître gratuitement les modules en vol. L'étoile retient maintenant son contrôleur.
- Une hatch pleine de noyaux perdait jusqu'à 48 L/s par noyau pour un besoin total de 4,8 L/s. L'étoile prend au plus deux fois ce dont elle a besoin, comme pour les autres fluides qui sont aussi plafonnés.
- Le Universium Light Panel demandait un émetteur UXV, donc du MagMatter, ce qui repoussait l'étoile naine après l'Œil d'Harmonie. Il demande un émetteur UMV, comme les deux autres panneaux de naines.
- Une étoile arrêtée proprement laissait le startup payé à un cœur froid.
- L'effondrement du palier 1 ou d'une étoile naine effaçait les lots en attente des modules de craft, que seule l'étoile complète alimente.
- La charge changée dans le GUI pouvait se perdre à la fermeture du monde. Une clé de texte cassait sur un client en turc.
- Sans shaders, le client ne montrait ni étoile ni modules, sans rien dire. Il explique maintenant comment garder les modules dans les docks.

**Simplifié** : trois parcours de structure en un, outils de formes sortis du fichier généré de 4 900 lignes, trois textures et trois constantes jamais utilisées supprimées.

**Mesuré** : le décollage et l'atterrissage bloquent chacun le serveur environ 0,3 s dans le client de développement. Tout ce temps part dans le calcul de la lumière de Minecraft. À mesurer dans le pack complet.

**À valider**
- L'émetteur UMV, et le plafond des noyaux.

## 2027-01-01, version 24 : le palier 1 produit de l'énergie

**Décidé par R** : environ 1e13 EU/t, à condition de consommer quelque chose ou de fusionner en permanence. Cela remplace la règle « le palier 1 n'exporte rien ».

**Fait**
- L'export se fait seulement pendant les ticks où une recette de fusion tourne, vers le réseau sans fil.
- 1e13 EU/t pour un cœur plein sur les recettes les plus dures, 1e12 sur les plus faciles. Entre les deux, l'export suit la température que la recette demande. Il suit aussi les parallèles, et le rendement jusqu'à 100 %.
- Le cœur consomme donc le combustible de la recette, l'EU des energy hatches et le SpaceTime qui le refroidit.

**À valider**
- L'écart entre recettes faciles et dures. Sans lui, la fusion la moins chère donnerait 1e13 EU/t presque gratuitement.
- Repères : la réaction d'antimatière donne environ 3,8e12 EU/t en UIV et 4,1e13 en UMV. À 1e13 EU/t, le palier 1 rembourse un passage de l'Œil d'Harmonie de rang 0 (3,6e16 EU) en 3 minutes.

## 2027-01-01, NewHorizonsCoreMod : la recette de l'Universal Collapser

**Demandé par R.** Une Collapse Anchor remplace le Graviton Shard dans la recette (`ScriptFoundryRecipes`). Le reste ne change pas. Le changement d'une ligne est sur la branche `claude/collapse-anchor-universal-collapser` du fork NewHorizonsCoreMod. Il doit arriver dans le pack après la version de GT5 qui ajoute la Collapse Anchor. Il compile sur le core mod 2.9.84 contre cette branche. Pas encore vu dans NEI.

## 2027-01-01, version 23 : la température pour le coolant, la pression pour le DTR

**Demandé par R** : lire le coolant par la température, le DTR par une autre grandeur, et gérer les dwarf matters et l'Universium par leur débit, sans la réserve.

**Fait**
- La température d'une étoile allumée dépend enfin du coolant. Avant, seul le White Dwarf la fixait. Elle vaut sa température idéale quand le débit est bon, et le double au plus sans coolant.
- Le White Dwarf fixe la température idéale, de 15 MK à la moitié du maximum, pour que l'étoile ait la place de chauffer.
- Le DTR confine l'étoile : son débit donne la pression du cœur, à 100 % quand il est bon.
- Le capteur lit les deux en pourcentage de l'idéal. Au-dessus de 100 % de température, ouvrir la vanne de coolant. Sous 100 % de pression, ouvrir celle de DTR. C'est le réglage d'origine, et il reste bon quand le mélange change.
- Pour le cœur du palier I, 100 % est la température où le rendement vaut 100 %.
- White Dwarf, Black Dwarf et Universium : débit, et part dans l'étoile.
- Sécurité : instabilité, et temps restant.
- Le contrôleur et les panneaux montrent la température idéale. Le contrôleur montre aussi la pression.

**La réserve de 480 L disparaît** (R : « il faut surtout que l'étoile mette du temps à atteindre un stade critique »)
- L'étoile ne stocke plus rien. Sa masse suit ce que ses débits nourrissent : avec la moitié des débits, elle rétrécit à un peu plus de la moitié.
- Une livraison toutes les 10 secondes suffit pour garder une étoile pleine.
- Un cœur coupé se ressent tout de suite : l'étoile rétrécit, puis ne produit plus, puis devient lentement instable à sa masse minimale.
- Simulation, tous les cœurs coupés à pleine charge : état critique (70 %) après 5 min 20 s pour la naine et 11 min 40 s pour l'étoile complète. Perte après 8 min 20 s et 14 min 40 s.
- Remettre les débits la fait repartir. L'éteindre proprement reste possible.

Une vanne et un capteur par fluide suffisent toujours, à pleine charge : l'instabilité reste sous 4 % pour la naine et sous 35 % pour l'étoile complète (simulation d'une heure).

**À valider**
- Une étoile privée d'un cœur finit par être perdue. Avant, elle attendait sans fin à sa masse minimale.
- Les 10 minutes de dérive à la masse minimale.
- Un capteur déjà posé sur une grandeur retirée revient à la température.

## 2027-01-01, version 22 : deux boutons par catégorie

**Demandé par R** : garder les icônes du capteur, mais avec moins de choix sous chacune.

**Fait**
- Coolant et DTR : manque, ou trop.
- White Dwarf, Black Dwarf et Universium : part dans l'étoile, réserve.
- Étoile : allumée, prête à allumer.
- Sécurité : instabilité, température.
- Les autres grandeurs ne pilotent plus la redstone. Les scanners et les ordinateurs les lisent toujours toutes.

**À valider**
- Un capteur déjà posé sur une grandeur retirée revient à « Needs more coolant ».
- L'écart au mélange idéal d'une recette ne sort plus en redstone.

## 2027-01-01, version 21 : le capteur se règle avec des boutons

**Demandé par R** : la liste de 13 lignes était trop longue. Un bouton pour le type de matière, puis le reste.

**Fait**
- Une rangée de sept icônes : coolant, DTR, White Dwarf, Black Dwarf, Universium, l'étoile et la sécurité.
- Chaque icône ouvre quatre boutons au plus. Seule la grandeur choisie montre sa valeur et son réglage.
- Regarder une autre icône ne change pas le signal. Seul un clic sur une grandeur le change, et remet ses réglages d'origine.
- 27 grandeurs peuvent piloter la redstone au lieu de 13 : s'ajoutent les stocks, les écarts du coolant et de la DTR, le débit, la part et la réserve de chaque cœur, et la température.
- Les capteurs déjà posés gardent leurs réglages.

## 2027-01-01, version 20 : le mélange suit les débits

**Décidé par R** : doser White Dwarf, Black Dwarf et Universium par le débit de chaque cœur, comme le coolant. Avant, le mélange suivait les quantités qui attendaient dans les hatches.

**Fait**
- La part d'un cœur est la part de son débit dans le total des trois, entre 20 et 60 %. Par exemple 2,2, 1,4 et 1,2 L/s donnent 45, 30 et 25 %.
- L'étoile prend tout ce qui arrive, jusqu'à 48 L par seconde et par cœur, et garde jusqu'à 480 L de chacun. Ce qui dépasse est perdu. Elle brûle toujours 4,8 L/s en tout à pleine charge.
- Une livraison en retard de quelques secondes n'arrête plus la production.
- Le panneau de l'étoile montre pour chaque cœur sa part actuelle, celle où mènent les débits, et au survol le débit reçu et ce que l'étoile brûle.
- Trois grandeurs de plus pour les scanners et les ordinateurs : le débit de chaque cœur.

**À valider**
- La réserve de 480 L et la perte du surplus.
- Une étoile déjà construite dont les hatches sont pleines les vide : limiter les arrivées avec des régulateurs avant la mise à jour.

## 2027-01-01, version 19 : sensor simplifié

**Demandé par R** : « Trop complexe non ? » Quatre agents ont défendu chacun leur vision (débutant, automatiseur, mainteneur, minimaliste) et un juge en game design a tranché.

**Fait**
- L'écran du Stellar Sensor n'a plus d'onglets : une seule liste de 13 lignes, celles qu'un joueur câble vraiment. Une phrase au survol explique chacune.
- Il s'ouvre sur « Needs more coolant », prêt à ouvrir une vanne sans aucun réglage.
- Chaque grandeur a une limite par défaut utile. Avant, elle partait du minimum et le signal restait allumé.
- Deux modes clairs : « On / off » au-dessus ou en dessous d'une limite, ou « 0 to 15 » entre deux valeurs.
- Les 53 grandeurs restent lisibles par les ordinateurs. Les scanners les donnent aussi, sans celles qui n'ont pas de valeur ni les alertes éteintes.

**À valider**
- Les 40 autres grandeurs, comme la vitesse de chaque module, ne commandent plus la redstone.

## 2027-01-01, version 18 : toutes les grandeurs lisibles par les hatches

**Demandé par R** : les hatches doivent permettre de lire toutes les grandeurs de la machine.

**Fait**
- La Stellar Sensor Hatch lit 53 grandeurs au lieu de 15, dans leurs vraies unités et non plus en pourcentage : alertes, étoile, débits et stocks, mélange, production et vitesse de chaque module de craft.
- Son écran les range en cinq onglets, avec leur valeur en direct. On en choisit une pour le signal de redstone.
- Le signal part au-dessus d'une limite, ou monte de 0 à 15 entre deux limites, dans l'unité de la grandeur. Sans valeur à lire, il est nul.
- Une seule hatch donne les 53 valeurs d'un coup aux scanners portables et aux ordinateurs. Waila montre la grandeur choisie et le signal.
- Ses réglages se copient au data stick.
- Le signal reste stable pendant le rechargement du monde, et s'éteint si le réacteur ne répond plus.

**À valider**
- Les sensors déjà posés sont à régler de nouveau : leurs seuils étaient en pourcentage.

## 2027-01-01, version 17 : supports intégrés aux docks, arcs d'énergie, grille plus calme

**Demandé par R** : intégrer les supports des modules de craft au design de départ, montrer l'énergie qui va de l'étoile au module, et une grille d'espace-temps moins envahissante.

**Fait**
- Le berceau séparé disparaît. Chaque dock se prolonge vers l'étoile par une proue, au niveau de son pont. Le module s'encastre dans un creux éclairé, entre deux postes symétriques qui portent les hatches et le panneau.
- Un arc de plasma descend de l'étoile sur chaque module qui travaille, dans la couleur de l'étoile, plus lumineux quand le module va plus vite. Il s'éteint avec le craft et passe sous les orbites.
- Grille : lignes deux à trois fois moins lumineuses, qui s'effacent près de l'œil. Le réglage pour la couper reste là.
- Un module de craft ne peut plus être posé en miroir : l'arc raterait son sommet.

**À valider**
- La proue, l'arc et la grille.
- Un dock demande environ 510 Stellar Keel Casings de plus.
- Pour un réacteur déjà posé : éteindre l'étoile avant la mise à jour, retirer les anciens berceaux, reconstruire l'avant des docks et les modules.

## 2027-01-01, version 16 : structures ouvertes, casings en dwarf matter

**Décidé par R** : la scie du pack n'inspire que le shader. Structures B, machines ouvertes dans les casings du pack, en version fin de jeu.

**Fait**
- Six structures ouvertes sur une base de 11 x 11, sans verre, chacune avec sa silhouette : deux joues pour la plieuse, un grand cerceau pour la tréfileuse, un demi-cercle sur la scie, une poupée ronde pour le tour, un canon pour l'extrudeuse, une tour pour la forge.
- Six nouveaux casings « Dwarf-Clad » : celui de chaque machine du pack, blindé de White et Black Dwarf Matter. Recette BEC : 64 casings de la machine, 16 plaques de chaque matière, 8 blindages, pour 64 casings.

**À valider**
- L'aspect et le prix des six casings.
- Les modules déjà posés sont à reconstruire.

## 2027-01-01, version 15 : modules de craft dans le style GTNH

**Demandé par R** : de vrais multiblocs, comme la scie du pack (Industrial Cutting Factory), avec le shader dedans. Le socle commun et les outils flottants de la version 14 sont retirés.

**Fait**
- Six structures, 11 de large et 7 de profondeur, chacune avec le casing de la machine du pack qui fait le même métier, une cage en verre et des frame boxes en White Dwarf Matter.
- L'outil tourne dans la cage : métal en pixels de 1/16 de bloc, pièce orange seulement quand le module travaille, presque immobile sinon.
- Les hatches vont dans n'importe quel casing du module.
- Essayé en jeu : les six modules formés, une vraie recette finie dans chacun. Pas essayé : construction en survie, multijoueur.

**À valider**
- Les six formes, et les frame boxes en White Dwarf Matter.
- Les modules déjà posés sont à reconstruire, deux blocs plus loin de l'étoile et un bloc plus bas pour le contrôleur.

## 2027-01-01, version 14 : orbites inclinées, postes de dock, outils de lumière

**Décidé par R** : quatre berceaux au choix, ancre de Strange Matter « Trois quarks ». La boîte noire, l'alarme de condensation et l'usure de l'étoile par les crafts sont abandonnées.

**Fait**
- Chaque module a sa propre orbite, inclinée de 17 à 27 degrés. L'étoile monte de 16 blocs pour qu'aucun ne frôle les docks. Un test vérifie que deux modules ne s'approchent jamais à moins de 20 blocs.
- L'orbite montre l'erreur du mélange : le module White Dwarf ou Black Dwarf traîne s'il manque de son cœur, et prend de l'avance s'il y en a trop, jusqu'à 30 degrés.
- L'hologramme montre le mélange idéal de la fusion en cours et du craft choisi dans les réglages de l'étoile, avec le bonus actuel et le meilleur possible. Nouvelle lecture du Stellar Sensor : l'écart au mélange du craft, 50 % quand il est idéal.
- Horizon Matter : 50 à 100 % du débit selon l'Universium, de 20 à 50 % du mélange. Le Black Dwarf n'y compte plus.
- Étoile allumée : le rendement de la fusion ne dépasse plus 100 %, le surplus accélère le craft, comme dans les modules. Le palier I garde ses 120 %.
- Un poste à l'extérieur de chaque dock, à côté du berceau : hatches du cœur de son module, hatches de contrôle, capteurs, et un panneau qui montre ce que le module donne à l'étoile. Les hatches de la salle de contrôle restent utilisables.
- Modules de craft : un socle bas de 11 x 11 x 3, le même pour les six, et au-dessus l'outil de chaque métier animé par un shader. Il travaille quand le module travaille.

**À valider**
- Les formes des six outils, et le socle commun.
- Une étoile allumée avant la mise à jour doit être éteinte avant : elle change de hauteur. Les anciens modules de craft sont à reconstruire.
- Sans shaders, l'outil n'est pas dessiné.

## 2027-01-01, version 13 : hatches, six modules de craft, nouvelle ancre

**Fait** (demandes de R)
- Hatches : toutes dans la salle de contrôle, à hauteur de main. Mur gauche : DTR et coolant. Mur droit : une colonne par cœur. Un panneau au-dessus de chaque zone dit ce qui arrive et ce qui manque. Il n'y a plus de hatch sur les quais.
- Modules de craft : six modules, chacun son contrôleur, sa forme et sa recette (Bending, Wiremill, Cutting, Lathe, Extruder, Forge). Chaque quai a un berceau éclairé, côté étoile, pour en poser un.
- Ancre de Strange Matter redessinée : trois nacelles blanches autour d'une épine, le vert réduit au cœur.
- Stellar Sensor Hatch : liste des 14 mesures avec leur valeur en direct. Stellar Control Hatch : l'effet du signal reçu est écrit. Contrôleur : une ligne par berceau.
- Relecture par un agent indépendant : six petites corrections, aucun plantage trouvé.
- Essayé en jeu : structure complète, toutes les zones, les six modules formés, un craft terminé dans chacun. Pas essayé : construction en survie, multijoueur.

**Pour un réacteur déjà posé**
- Déplacer les hatches des cœurs des quais vers le mur droit, et construire les berceaux. L'ancienne ancre de Strange Matter est à refaire.
- L'ancien Metalworking Module devient un Bending Module, avec une nouvelle forme.

**À valider**
- Quatre berceaux pour six modules, au choix du joueur, doublons permis.
- Prix de chaque module : la moitié de l'ancien, plus la pièce UXV de sa machine.
- L'ancre « Trois quarks », préférée aux deux autres propositions.

## 2026-12-31, version 12 : fusion après un rallumage

**Corrigé**
- Une étoile perdue éteignait le réacteur. La Stellar Control Hatch la rallumait, mais la fusion restait arrêtée. Elle repart maintenant avec l'étoile, si elle était en marche avant la perte. Essayé en jeu.
- Un module de métal qui perd sa recette attend la prochaine étoile au lieu de s'éteindre. Pas essayé en jeu.

## 2026-12-31, version 11 : branches séparées

**Fait** (demande de R : préparer des branches, un plan de travail, l'AOI et les PR)
- Sept branches empilées sur le fork, une par fonctionnalité : `stellar/1-condensate-mixer` à `stellar/7-horizon`. La septième donne le même code que cette branche, sans `docs/`.
- L'ordre des choix de la Stellar Control Hatch a changé. Une hatch déjà posée peut avoir ses choix Star et Condensing inversés : à vérifier dans son interface.
- Formules inutilisées retirées de `StellarTier`. Aucun effet en jeu.

## 2026-12-31, version 10 : fiabilité

**Fait**
- Pendant le vol, des blocs invisibles gardent la place des modules dans les quais. Ils sont enregistrés avec leur chunk : même si le contrôleur oublie le vol après un plantage, les modules reviennent. Personne ne peut plus construire dans un quai pendant le vol.
- Une étoile allumée se met en pause, avec ses crafts, quand ses quais ne sont pas chargés. La structure n'est plus jugée incomplète pour cette raison, et la masse ne saute plus après un rechargement.
- Casser le contrôleur compte comme la perte d'une étoile allumée. L'objet garde le temps d'attente.
- Essayé en jeu : oubli du vol simulé, départ puis retour du joueur, perte et atterrissage. Pas essayé : un vrai plantage, et la pose d'un contrôleur qui garde son attente.

**À valider** (choix d'équilibrage de Claude)
- Le bonus de vitesse des crafts dépend de la charge : aucun à 0 %, x8 à 50 %, x64 à 100 % pour l'étoile complète au mélange idéal. Avant, une étoile au ralenti craftait aussi vite qu'à pleine charge pour 1/19 683 de l'énergie.

## 2026-12-31, version 9 : automatisation

**Fait** (demande de R : lire et modifier les grandeurs de l'étoile de l'extérieur, sur le modèle du BEC)
- Nouvelle Stellar Control Hatch, calquée sur la hatch de contrôle des I/O Nodes du BEC. Un signal de redstone pilote un réglage au choix : la charge (proportionnelle au signal), l'allumage ou la condensation. Une data stick copie ses réglages.
- Le signal l'emporte sur l'interface. Quand il s'arrête, l'étoile s'éteint proprement ou la condensation cesse, et la charge garde sa dernière valeur. Une hatch qui n'a jamais eu de signal ne touche à rien.
- Tant que le signal d'allumage est là, l'étoile se rallume seule dès qu'elle est prête, même après une perte.
- La Stellar Sensor Hatch lit huit choses de plus : prête à allumer, coolant, DTR, masse, les trois parts du mélange, rendement. Elle peut sortir un signal analogique de 0 à 15.
- Essayé en jeu : charge, allumage, extinction, condensation, sortie analogique. Pas essayé : le rallumage après une perte, la data stick et la fabrication de la hatch.

**À valider**
- Recette de la Stellar Control Hatch, au BEC en 60 s (UMV) : 1 Stellar Sensor Hatch, 1 Emitter UMV, 1 circuit UMV.
- Le mélange et les débits se pilotent toujours par les fluides envoyés, pas par la hatch (**décidé par R** pour les débits).
- OpenComputers : un pilote dédié à l'étoile serait dans un autre dépôt. Sa redstone peut déjà piloter ces hatches.

## 2026-12-31, version 8 : ergonomie

**Fait** (demande de R : harmoniser avec le reste du pack)
- « Star Controls » s'ouvre par un engrenage à côté du panneau d'énergie, comme sur les autres multiblocs. Les réglages sont en haut, les mesures en dessous, et rien ne s'affiche sans étoile.
- Une infobulle explique chaque réglage et chaque mesure. Celles des deux débits donnent la zone sûre en L/s.
- Le terminal du contrôleur montre d'abord la sortie et l'instabilité.
- Débits en L/s au lieu de mB/t (**demandé par R**), comme la plupart des machines du pack. L'énergie reste en EU/t.
- Stellar Sensor Hatch : la mesure se choisit dans son interface. Le tournevis marche toujours. Le seuil n'apparaît que pour l'instabilité.
- L'infobulle du contrôleur tient sur une page.
- L'ancien prototype est supprimé (**demandé par R**) : blocs, commande `/stellardemo`, shaders et tests. Il reste sur la branche `stellar/local-prototype`. Un monde de test où ces blocs sont posés les perdra.

## 2026-12-31, version 7 : Horizon et formes métastables

**Fait**
- Règle de R : un condensat n'existe que dans le stockage du BEC et ne se solidifie jamais. Hors du BEC, la Strange Matter et l'Horizon circulent en fluides métastables ordinaires (**validé par R**). Ils ne se dégradent pas avec le temps.
- Strange Matter : le mélangeur la sort en fluide métastable, qui remplace l'ancienne forme fondue. La 4e ancre la prend par sa hatch habituelle.
- Horizon : l'étoile complète peut produire de l'Horizon métastable à la place de l'export et des crafts. Le générateur du BEC le change en condensat.
- Le réglage « Condense Horizon Matter » du panneau de l'étoile apparaît avec un Condensation Core dans l'emplacement du contrôleur.
- Rien n'est perdu si la hatch de sortie est pleine : l'étoile attend, sans exporter.
- Recettes validées par R, au mélangeur : Collapse Anchor et Amalgatite Exquisite. La recette de l'autoclave est retirée.
- Essayé en jeu : 210 L d'Horizon pour 21 L de Strange Matter, export nul, hatch pleine, une Amalgatite Exquisite fabriquée, recette du Collapse Anchor lancée. Pas essayé : la fabrication du Condensation Core, et le blocage des crafts pendant la production.

**À valider**
- Condensation Core, au BEC en 1 h (UXV) : 24 Astral Array Fabricators (**fixé par R**), 64 Field Generators UXV, 32 Strange Matter Vent Casings, 64 Perfected Electrogravitic Valves, 16 Field Manipulators de rang 4 ; 9 216 L de condensat de Strange Matter, de MHDCSM et d'Eternity, 64 000 L de Boundless Cosmic Solder. Il n'est pas consommé.
- Débit : 40 L/s à pleine charge, comme l'export. 1 L de Strange Matter donne 10 L d'Horizon.
- Générateur du BEC : 100 L d'Horizon en 180 s à 4x UXV, comme la Strange Matter.
- Le Collapse Anchor n'a pas encore d'usage dans GT5 : la recette de l'Universal Collapser est dans NewHorizonsCoreMod.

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
- Strange Matter : 1 poussière de Black Dwarf Matter, 1 000 L de condensat de Quark Gluon Plasma et 576 L de condensat de Cosmic Neutronium donnent 144 L en 60 s, en UXV.
- Coût du mélangeur.
