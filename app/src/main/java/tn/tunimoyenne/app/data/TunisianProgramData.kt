package tn.tunimoyenne.app.data

import tn.tunimoyenne.app.model.ProgramLesson
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.SubjectProgram
import tn.tunimoyenne.app.model.Term
import tn.tunimoyenne.app.model.YearLevel

/**
 * Official-style Tunisian high school yearly pedagogical progression
 * (Programme scolaire / التوزيع البيداغوجي) organized by Year, Section, Trimester, and Subject.
 * Each lesson includes a short study summary in the language of the lesson itself
 * (Arabic for Arabe / Pensée Islamique, English for Anglais, French for other subjects).
 */
object TunisianProgramData {

    private data class LessonSeed(
        val title: String,
        val subtitle: String,
        val summary: String,
        val isRtl: Boolean = false
    )

    private data class TrimesterPlan(
        val t1: List<LessonSeed>,
        val t2: List<LessonSeed>,
        val t3: List<LessonSeed>
    ) {
        fun forTerm(term: Term): List<LessonSeed> = when (term) {
            Term.T1 -> t1
            Term.T2 -> t2
            Term.T3 -> t3
            else -> t1 + t2 + t3
        }
    }

    private fun fr(title: String, subtitle: String, summary: String) =
        LessonSeed(title, subtitle, summary, isRtl = false)

    private fun en(title: String, subtitle: String, summary: String) =
        LessonSeed(title, subtitle, summary, isRtl = false)

    private fun ar(title: String, subtitle: String, summary: String) =
        LessonSeed(title, subtitle, summary, isRtl = true)

    // ==================== 1ÈRE ANNÉE (TRONC COMMUN) ====================
    private val maths1 = TrimesterPlan(
        t1 = listOf(
            fr("Activités numériques I (N, Z, D, Q, R)", "Calculs, puissances, racines carrées", "Ce chapitre présente les grands ensembles de nombres et leurs règles de calcul. Tu y maîtrises les puissances entières, l'écriture scientifique, les valeurs absolues et la simplification des racines carrées pour poser des bases solides au lycée."),
            fr("Activités algébriques", "Développement, factorisation, identités remarquables", "Tu apprends à transformer des expressions littérales à l'aide de la distributivité et des trois identités remarquables. L'objectif est de savoir développer, réduire et surtout factoriser rapidement pour résoudre des équations."),
            fr("Angles et triangles", "Angles inscrits, isométrie des triangles", "On étudie les propriétés des angles inscrits et au centre dans un cercle ainsi que les trois cas d'isométrie des triangles. Ces outils servent à démontrer des égalités de longueurs, d'angles et de droites."),
            fr("Théorème de Thalès", "Direct, réciproque et applications", "Le théorème de Thalès permet de calculer des longueurs dans une configuration de droites parallèles et sécantes. Sa réciproque sert à prouver que deux droites sont parallèles grâce aux rapports de proportionnalité.")
        ),
        t2 = listOf(
            fr("Équations et inéquations du 1er degré", "Résolution algébrique et problèmes", "Tu résous des équations et inéquations simples ainsi que des équations produit nul. L'accent est mis sur la représentation des solutions sur une droite graduée et la mise en équation de problèmes concrets."),
            fr("Vecteurs et translations", "Somme vectorielle, colinéarité, repère", "Ce cours introduit la notion de vecteur (direction, sens, norme) et la relation de Chasles. Dans un repère du plan, tu utilises les coordonnées vectorielles pour prouver l'alignement, le parallélisme ou trouver le milieu d'un segment."),
            fr("Trigonométrie dans le triangle rectangle", "Cosinus, sinus, tangente", "Tu relies les angles aigus d'un triangle rectangle aux rapports entre ses côtés grâce à cos, sin et tan. Les identités cos²(x)+sin²(x)=1 et les valeurs remarquables permettent de résoudre des problèmes de géométrie et de physique."),
            fr("Statistiques", "Effectifs, fréquences, moyenne, médiane", "On apprend à organiser une série de données en tableaux et diagrammes. Tu calcules et interprètes la moyenne pondérée, la médiane, l'étendue et les fréquences cumulées.")
        ),
        t3 = listOf(
            fr("Fonctions linéaires et affines", "Représentation graphique, variations", "Les fonctions f(x)=ax et f(x)=ax+b décrivent des situations de proportionnalité et d'évolution constante. Tu identifies le coefficient directeur (pente), l'ordonnée à l'origine et le signe de la fonction."),
            fr("Systèmes de deux équations", "Substitution, combinaison, interprétation", "Tu résous des systèmes linéaires 2×2 par substitution et combinaison linéaire. Géométriquement, la solution correspond aux coordonnées du point d'intersection de deux droites."),
            fr("Droites et cercles dans le plan", "Positions relatives, équations simples", "On étudie la position relative d'une droite et d'un cercle (tangente, sécante, disjointe) ainsi que les équations cartésiennes simples. Ce chapitre relie algèbre et géométrie analytique."),
            fr("Géométrie dans l'espace", "Solides usuels, aires et volumes", "Tu calcules les aires latérales, totales et les volumes des solides classiques (prisme, pyramide, cylindre, cône, sphère) tout en visualisant les sections planes.")
        )
    )

    private val phys1 = TrimesterPlan(
        t1 = listOf(
            fr("Le circuit électrique simple", "Courant, intensité, tension, dipôles", "Tu découvres le sens conventionnel du courant, la mesure de l'intensité à l'ampèremètre (en série) et de la tension au voltmètre (en dérivation), ainsi que les lois d'additivité et d'unicité."),
            fr("La loi d'Ohm & associations de résistors", "Série, dérivation, mesures", "La loi U = R·I relie tension et intensité aux bornes d'un résistor. Tu apprends à calculer la résistance équivalente d'associations en série et en parallèle."),
            fr("Mélanges et corps purs", "Techniques de séparation", "On distingue les mélanges homogènes et hétérogènes des corps purs. Tu étudies les méthodes physiques de séparation comme la filtration, la décantation et la distillation."),
            fr("États physiques et changements d'état", "Température et pression", "Ce chapitre explique les propriétés des solides, liquides et gaz ainsi que les paliers de température lors de la fusion, la vaporisation ou la solidification d'un corps pur.")
        ),
        t2 = listOf(
            fr("Les forces et le poids", "Représentation vectorielle, équilibre", "Une force se modélise par un vecteur (point d'application, direction, sens, valeur en Newton). Tu étudies la relation P = m·g et les conditions d'équilibre d'un corps soumis à deux forces."),
            fr("La pression et la poussée d'Archimède", "Liquides et gaz", "La pression P = F/S explique pourquoi certains objets s'enfoncent ou flottent. Tu calcules la poussée d'Archimède exercée par un fluide sur un corps immergé."),
            fr("Atome, molécule et corps simple/composé", "Symboles et formules chimiques", "Tu découvres la structure de la matière à l'échelle microscopique : symboles des atomes, formules des molécules et distinction entre corps simple et corps composé."),
            fr("Réaction chimique et conservation", "Équation bilan équilibrée", "Lors d'une transformation chimique, les atomes se réarrangent mais se conservent (loi de Lavoisier). Tu apprends à écrire et équilibrer une équation chimique.")
        ),
        t3 = listOf(
            fr("Optique géométrique", "Propagation rectiligne, ombres, réflexion", "Dans un milieu transparent et homogène, la lumière se propage en ligne droite. Tu traces les rayons lumineux pour expliquer les ombres, les éclipses et les lois de la réflexion sur un miroir."),
            fr("Réfraction de la lumière", "Loi de Descartes, dispersion", "Quand la lumière change de milieu, elle est déviée selon la loi de Descartes. Tu comprends l'indice de réfraction, la réflexion totale et la décomposition de la lumière blanche par un prisme."),
            fr("Solutions aqueuses", "Soluté, solvant, concentration massique", "On étudie la dissolution des espèces chimiques dans l'eau, la saturation et la concentration massique C = m/V, ainsi que la dilution d'une solution mère."),
            fr("Acides, bases et pH", "Indicateurs colorés, neutralisation", "L'échelle de pH permet de classer les solutions en acides (pH < 7), neutres (pH = 7) et basiques (pH > 7). Tu découvres les indicateurs colorés et les précautions de manipulation.")
        )
    )

    private val svt1 = TrimesterPlan(
        t1 = listOf(
            fr("L'eau dans la nature et son cycle", "Ressources et préservation", "Tu explores les réservoirs d'eau sur Terre, les étapes du cycle naturel (évaporation, condensation, précipitations, ruissellement) et les enjeux d'une gestion durable de l'eau en Tunisie."),
            fr("Écologie et milieux de vie", "Interactions êtres vivants / milieu", "Ce chapitre présente les composantes biotiques et abiotiques d'un écosystème et montre comment le climat, le sol et l'eau influencent la répartition des êtres vivants.")
        ),
        t2 = listOf(
            fr("Chaînes et réseaux alimentaires", "Flux de matière et d'énergie", "Tu identifies producteurs, consommateurs et décomposeurs dans une chaîne trophique et comprends l'équilibre dynamique des réseaux alimentaires."),
            fr("La cellule, unité de vie", "Cellule animale et végétale", "L'observation au microscope révèle que tout être vivant est formé de cellules (membrane, cytoplasme, noyau). On compare les particularités de la cellule végétale (paroi, chloroplastes) et animale.")
        ),
        t3 = listOf(
            fr("La nutrition chez les végétaux", "Photosynthèse et échanges gazeux", "Les plantes vertes fabriquent leur matière organique à partir d'eau, de sels minéraux, de CO₂ et de lumière : c'est la photosynthèse, indispensable à la vie sur Terre."),
            fr("Protection de l'environnement", "Pollution et équilibres écologiques", "Tu analyses les causes et effets des pollutions de l'air, de l'eau et des sols ainsi que les solutions concrètes de recyclage et de préservation de la biodiversité.")
        )
    )

    private val info1 = TrimesterPlan(
        t1 = listOf(
            fr("Système informatique & OS", "Matériel, logiciels, gestion de fichiers", "Découverte de l'architecture de base d'un ordinateur (CPU, RAM, périphériques) et du rôle du système d'exploitation pour organiser dossiers, fichiers et applications."),
            fr("Traitement de texte avancé", "Mise en forme, tableaux, publipostage", "Maîtrise des outils professionnels de rédaction : styles, en-têtes/pieds de page, tableaux structurés, sommaire automatique et publipostage.")
        ),
        t2 = listOf(
            fr("Tableur (Excel / Calc)", "Formules, fonctions usuelles, graphiques", "Tu automatises des calculs grâce aux références relatives/absolues et aux fonctions SOMME, MOYENNE, MIN, MAX et SI, puis tu représentes les données par des graphiques clairs."),
            fr("Initiation à la logique & algorithmes", "Variables, entrées/sorties, séquences", "Premiers pas dans la pensée algorithmique : analyser un problème, définir entrées/traitement/sorties, typer les variables et écrire des séquences logiques.")
        ),
        t3 = listOf(
            fr("Structures conditionnelles & itératives", "Si/Alors, Pour, Tant Que", "Tu rends tes algorithmes dynamiques grâce aux tests conditionnels et aux boucles qui permettent de répéter automatiquement une série d'instructions."),
            fr("Initiation à la programmation / Web", "HTML simple & bonnes pratiques numériques", "Traduction de tes premiers algorithmes en code simple et création d'une page web basique, tout en adoptant de bons réflexes de cybersécurité.")
        )
    )

    private val tech1 = TrimesterPlan(
        t1 = listOf(
            fr("Analyse fonctionnelle des systèmes", "Besoin, fonctions de service", "Tu apprends à exprimer le besoin auquel répond un objet technique (diagramme bête à cornes) et à recenser ses fonctions principales et de contrainte (diagramme pieuvre)."),
            fr("Représentation graphique", "Perspective cavalière, projections orthogonales", "Lecture et tracé de plans techniques normalisés : vues de face, de dessus et de gauche, échelles et cotation simple.")
        ),
        t2 = listOf(
            fr("Systèmes combinatoires", "Fonctions logiques, tables de vérité", "Introduction à l'algèbre de Boole : portes ET, OU, NON, tables de vérité et schémas logiques permettant d'automatiser une décision."),
            fr("Circuits électriques & composants", "Diode, transistor, capteurs simples", "Découverte des composants électroniques usuels et de leur rôle dans la commande et la protection d'un circuit.")
        ),
        t3 = listOf(
            fr("Matériaux et procédés", "Propriétés mécaniques et choix des matériaux", "Comparaison des métaux, plastiques et composites selon leur résistance, leur coût et leur recyclabilité pour choisir le matériau adapté."),
            fr("Projet technique intégré", "Conception et validation d'un mini-système", "Mise en pratique de toutes les notions de l'année à travers la réalisation et le test d'un prototype simple.")
        )
    )

    // ==================== 2ÈME ANNÉE ====================
    private val maths2Sci = TrimesterPlan(
        t1 = listOf(
            fr("Calcul dans R & valeurs absolues", "Intervalles, encadrements, radicaux", "Approfondissement des inégalités, encadrements et valeurs absolues |x − a|, interprétées comme des distances sur la droite réelle."),
            fr("Polynômes et fonctions rationnelles", "Racines, factorisation, signe", "Tu étudies le degré, les racines et la division euclidienne d'un polynôme afin de dresser rapidement des tableaux de signe."),
            fr("Vecteurs et repérage", "Base, déterminant, colinéarité", "Le déterminant de deux vecteurs offre un test immédiat de colinéarité pour étudier l'alignement de points et le parallélisme de droites."),
            fr("Angles orientés et trigonométrie", "Cercle trigonométrique, relations", "Passage des angles géométriques aux angles orientés en radians sur le cercle trigonométrique, avec les formules de symétrie et d'addition.")
        ),
        t2 = listOf(
            fr("Équations & inéquations du 2nd degré", "Discriminant, somme et produit", "Maîtrise complète de ax²+bx+c=0 via le discriminant Δ, la forme canonique, le signe du trinôme et les relations entre racines (somme et produit)."),
            fr("Homothéties & rotations", "Propriétés et constructions géométriques", "Ces transformations conservent les angles et multiplient ou conservent les longueurs. Elles facilitent la résolution de problèmes de géométrie plane."),
            fr("Produit scalaire dans le plan", "Orthogonalité, Al-Kashi", "Le produit scalaire u·v sert à tester l'orthogonalité et calculer des longueurs et angles dans n'importe quel triangle grâce au théorème d'Al-Kashi."),
            fr("Généralités sur les fonctions", "Parité, monotonie, extremums", "Étude du domaine de définition, de la parité (symétries de la courbe), des majorants/minorants et du sens de variation.")
        ),
        t3 = listOf(
            fr("Fonctions de référence", "x², 1/x, √x et fonctions associées", "Connaissance parfaite des courbes, variations et propriétés des fonctions carré, inverse et racine carrée pour tracer des courbes plus complexes."),
            fr("Suites numériques (introduction)", "Suites arithmétiques et géométriques", "Découverte des suites définies par formule explicite ou récurrence, avec les formules du terme général et de la somme de termes consécutifs."),
            fr("Droites et cercles analytiques", "Équations cartésiennes, tangentes", "Tu détermines l'équation d'une droite (vecteur normal/directeur), d'un cercle et la distance d'un point à une droite."),
            fr("Statistiques & probabilités simples", "Dispersion, arbre de choix", "Calcul de la variance et de l'écart-type, puis premiers calculs de probabilités sur des expériences aléatoires simples.")
        )
    )

    private val maths2Eco = TrimesterPlan(
        t1 = listOf(
            fr("Calculs numériques et pourcentages", "Taux d'évolution, indices simples", "Maîtrise des augmentations/baisses en pourcentage, des coefficients multiplicateurs et des indices économiques indispensables en économie et gestion."),
            fr("Équations et inéquations du 1er/2nd degré", "Applications économiques", "Résolution de trinômes et d'inéquations du second degré appliqués au calcul du point mort, des coûts et du chiffre d'affaires."),
            fr("Séries statistiques à une variable", "Moyenne, écart-type, quartiles", "Synthèse d'une enquête statistique grâce aux indicateurs de tendance centrale et de dispersion, illustrés par des histogrammes et boîtes à moustaches.")
        ),
        t2 = listOf(
            fr("Systèmes linéaires", "Résolution et programmation linéaire", "Utilisation des systèmes et demi-plans graphiques pour déterminer la zone réalisable d'un problème de production."),
            fr("Fonctions usuelles", "Affines, polynômes, homographiques", "Lecture et tracé des courbes représentant l'offre, la demande, le coût total et le profit d'une entreprise."),
            fr("Suites arithmétiques & géométriques", "Intérêts simples et composés", "Les suites modélisent l'évolution d'un capital placé à intérêts simples (arithmétique) ou composés (géométrique).")
        ),
        t3 = listOf(
            fr("Dérivation (initiation)", "Nombre dérivé, sens de variation", "Comprendre le taux de variation instantané d'une fonction et utiliser le signe de la dérivée pour repérer les maximums et minimums."),
            fr("Problèmes d'optimisation", "Coût marginal, profit maximal", "Application directe de la dérivation pour déterminer la quantité produite qui minimise un coût ou maximise un bénéfice."),
            fr("Notions de probabilités", "Événements, équiprobabilité", "Vocabulaire des événements, réunion, intersection, événement contraire et calcul de probabilités dans des cas simples.")
        )
    )

    private val maths2Let = TrimesterPlan(
        t1 = listOf(
            fr("Pourcentages et proportions", "Applications de la vie courante", "Calcul de taux, remises, évolutions et proportions afin de savoir lire et vérifier les chiffres rencontrés dans les médias et la vie quotidienne."),
            fr("Équations du 1er degré", "Mise en équation de problèmes", "Méthode claire pour traduire un énoncé en équation simple et interpréter la solution trouvée.")
        ),
        t2 = listOf(
            fr("Statistiques descriptives", "Tableaux, diagrammes, moyenne, médiane", "Organisation et interprétation de tableaux de données, diagrammes circulaires ou en bâtons, moyenne et médiane."),
            fr("Fonctions affines", "Représentation et lecture graphique", "Savoir tracer une droite, lire une image ou un antécédent et comparer deux tarifs ou évolutions linéaires.")
        ),
        t3 = listOf(
            fr("Systèmes simples", "Méthode graphique et algébrique", "Résolution de petits systèmes à deux inconnues et vérification graphique par intersection de droites."),
            fr("Dénombrement et hasard", "Premières notions de probabilités", "Apprendre à lister les issues possibles d'une expérience simple et calculer la probabilité d'un événement.")
        )
    )

    private val phys2Sci = TrimesterPlan(
        t1 = listOf(
            fr("Mouvement et vitesse", "Rectiligne uniforme et varié", "Étude de la relativité du mouvement, des vecteurs vitesse moyenne et instantanée et des diagrammes horaires."),
            fr("Forces et principe d'inertie", "Équilibre d'un solide", "Analyse des actions mécaniques exercées sur un solide et application de la première loi de Newton (équilibre de translation et rotation)."),
            fr("L'élément chimique & classification", "Tableau périodique simplifié", "Découverte des protons, neutrons, électrons, isotopes et règles de remplissage des couches électroniques pour situer un élément dans le tableau."),
            fr("La mole et la quantité de matière", "Masse molaire, volume molaire", "La mole est l'unité de comptage des chimistes (n = m/M = V/Vm). Indispensable pour tous les calculs stœchiométriques.")
        ),
        t2 = listOf(
            fr("Travail et puissance mécaniques", "Forces constantes, rendement", "Calcul du travail W = F·AB·cos(α) (moteur, résistant ou nul) et de la puissance P = W/t d'un système mécanique."),
            fr("Électricité : dipôles passifs/actifs", "Générateur, loi de Pouillet", "Étude des caractéristiques I–U d'un générateur (E, r) et d'un récepteur, et calcul du courant dans un circuit fermé via la loi de Pouillet."),
            fr("Solutions électrolytiques", "Dissolution, concentration molaire", "Comprendre comment les ions assurent la conduction du courant dans l'eau et calculer les concentrations molaires des espèces dissoutes."),
            fr("Réactions acide-base", "Couple acide/base, dosages simples", "Définition selon Brønsted (échange de proton H⁺), écriture des demi-équations et principe du dosage acido-basique.")
        ),
        t3 = listOf(
            fr("Optique : lentilles minces", "Construction d'images, grandissement", "Les trois rayons particuliers d'une lentille convergente ou divergente permettent de localiser, qualifier et calculer la taille d'une image."),
            fr("Champ magnétique & forces électromagnétiques", "Aimants, bobines, Laplace", "Visualisation des lignes de champ magnétique créées par un aimant ou un solénoïde, et calcul de la force de Laplace sur un conducteur."),
            fr("Chimie organique : hydrocarbures", "Alcanes, alcènes, nomenclature", "Apprendre à nommer les molécules carbonées simples et distinguer les réactions de substitution (alcanes) et d'addition (alcènes)."),
            fr("Réactions d'oxydoréduction", "Transfert d'électrons, piles simples", "Identification de l'oxydant et du réducteur dans un couple redox, équilibrage des réactions et fonctionnement d'une pile électrochimique.")
        )
    )

    private val svt2Sci = TrimesterPlan(
        t1 = listOf(
            fr("La nutrition humaine", "Besoins énergétiques, équilibre alimentaire", "Étude des nutriments (glucides, lipides, protides, vitamines, minéraux), du calcul des apports énergétiques et des maladies nutritionnelles."),
            fr("Digestion et absorption", "Enzymes digestives et villosités", "Transformation mécanique et chimique des aliments tout au long du tube digestif et passage des nutriments dans le sang au niveau de l'intestin grêle.")
        ),
        t2 = listOf(
            fr("Respiration et circulation", "Échanges gazeux, cœur et sang", "Trajet de l'air jusqu'aux alvéoles pulmonaires, double circulation sanguine et adaptation cardio-respiratoire à l'effort."),
            fr("Excrétion urinaire", "Rôle du rein et homéostasie", "Comment les néphrons filtrent le sang pour éliminer les déchets azotés et maintenir constant l'équilibre hydrominéral du milieu intérieur.")
        ),
        t3 = listOf(
            fr("La reproduction chez les végétaux", "Pollinisation, fécondation, germination", "Cycle de vie des plantes à fleurs : structure de la fleur, fécondation, formation du fruit/graine et conditions de germination."),
            fr("Écosystèmes et biodiversité", "Protection des ressources naturelles", "Analyse des menaces pesant sur la biodiversité tunisienne et mondiale et des mesures de conservation durable.")
        )
    )

    private val info2 = TrimesterPlan(
        t1 = listOf(
            fr("Représentation de l'information", "Binaire, octal, hexadécimal, codage", "Conversion entre bases numériques, codage ASCII/Unicode des caractères et notion de pixel et taille d'une image ou d'un son."),
            fr("Structures de contrôle avancées", "Choix multiples, boucles imbriquées", "Combiner les structures Selon/Faire, Pour, Tant Que et Répéter pour traiter des problèmes algorithmiques plus structurés.")
        ),
        t2 = listOf(
            fr("Tableaux et chaînes de caractères", "Parcours, recherche, tri simple", "Manipulation des listes indexées et textes : recherche d'un élément, comptage, concaténation, inversion et détection de palindrome."),
            fr("Sous-programmes (initiation)", "Fonctions et procédures", "Découper un grand problème en sous-programmes réutilisables pour rendre le code lisible, modulaire et facile à déboguer.")
        ),
        t3 = listOf(
            fr("Développement Web (HTML / CSS)", "Structuration et mise en page", "Créer des pages web modernes et propres en séparant le contenu structuré (HTML5) de la présentation visuelle (CSS3)."),
            fr("Mini-projet de programmation", "Conception, codage et test", "Réalisation d'une application complète combinant algorithmique, interface simple et jeu de tests.")
        )
    )

    private val eco2 = TrimesterPlan(
        t1 = listOf(
            fr("Les besoins et les biens économiques", "Classification, rareté, choix", "Comprendre le problème économique fondamental : des besoins illimités face à des ressources rares nécessitant des choix rationnels."),
            fr("Les agents économiques", "Ménages, entreprises, État, banques", "Rôle de chaque secteur institutionnel et représentation des flux réels et monétaires dans le circuit économique.")
        ),
        t2 = listOf(
            fr("La production et les facteurs", "Travail, capital, productivité", "Combinaison des facteurs de production pour créer de la valeur ajoutée et mesurer l'efficacité grâce à la productivité."),
            fr("Le marché et la formation des prix", "Offre, demande, équilibre", "Comment la confrontation entre l'offre et la demande détermine le prix et la quantité d'équilibre sur un marché concurrentiel.")
        ),
        t3 = listOf(
            fr("La monnaie et le financement", "Fonctions de la monnaie, crédit", "Les trois fonctions de la monnaie (échange, mesure, réserve) et le rôle des banques dans le financement de l'économie."),
            fr("La consommation et l'épargne", "Revenu disponible, propensions", "Partage du revenu des ménages entre consommation et épargne selon le niveau de vie, les prix et les taux d'intérêt.")
        )
    )

    private val gestion2 = TrimesterPlan(
        t1 = listOf(
            fr("L'entreprise et son environnement", "Classification, objectifs, partenaires", "Découverte des différents types d'entreprises (taille, forme juridique, secteur) et de leurs relations avec clients, fournisseurs et État."),
            fr("Le patrimoine et le bilan", "Actif, passif, capitaux propres", "Apprendre à photographier la situation patrimoniale d'une entreprise à un instant donné en respectant l'égalité Actif = Passif.")
        ),
        t2 = listOf(
            fr("Les flux économiques & comptes", "Partie double, journal, grand livre", "Maîtrise du principe fondamental Débit = Crédit pour enregistrer chaque opération comptable dans le journal et le grand livre."),
            fr("Opérations d'achat et de vente", "Facturation, réductions, TVA", "Calcul et comptabilisation des factures comportant remises, rabais, escomptes, transport et TVA.")
        ),
        t3 = listOf(
            fr("Les règlements et la trésorerie", "Espèces, chèques, effets de commerce", "Suivi des encaissements et décaissements (caisse, banque, lettre de change et billet à ordre) pour éviter les impayés."),
            fr("Le résultat et la balance", "Détermination du bénéfice/perte", "Vérification des comptes via la balance et calcul du résultat net de l'exercice (Produits − Charges).")
        )
    )

    // ==================== 3ÈME ANNÉE ====================
    private val maths3Sci = TrimesterPlan(
        t1 = listOf(
            fr("Généralités et continuité des fonctions", "Limites finies/infinies, asymptotes", "Maîtrise des calculs de limites, levées de formes indéterminées, asymptotes et du théorème des valeurs intermédiaires."),
            fr("Dérivation et applications", "Tangentes, extremums, théorème de Rolle", "Calcul précis des dérivées usuelles et composées pour déterminer les variations, les tangentes et les extremums locaux."),
            fr("Étude de fonctions", "Polynômes, rationnelles, irrationnelles", "Méthodologie complète pour étudier une fonction de A à Z et tracer soigneusement sa courbe représentative."),
            fr("Angles orientés et trigonométrie", "Formules d'addition et duplication", "Résolution d'équations et inéquations trigonométriques à l'aide des formules de transformation et du cercle trigonométrique.")
        ),
        t2 = listOf(
            fr("Suites réelles", "Monotonie, convergence, suites récurrentes", "Raisonnement par récurrence, majoration/minoration et théorèmes de convergence monotone ou d'encadrement (gendarmes)."),
            fr("Nombres complexes (Maths)", "Forme algébrique, module, argument", "Découverte de i tel que i²=−1, calcul dans C, conjugaison, module, argument et représentation géométrique dans le plan complexe."),
            fr("Produit scalaire & géométrie analytique", "Applications métriques dans le plan", "Utilisation du produit scalaire pour caractériser les lignes de niveau, cercles, médiatrices et projections orthogonales."),
            fr("Dénombrement", "Arrangements, permutations, combinaisons", "Apprendre à compter avec rigueur (avec/sans ordre, avec/sans répétition) à l'aide des factorielles et coefficients binomiaux.")
        ),
        t3 = listOf(
            fr("Probabilités", "Espaces finis, variables aléatoires simples", "Probabilités conditionnelles, indépendance, formule des probabilités totales et calcul d'espérance et de variance."),
            fr("Espace : vecteurs, droites et plans", "Parallélisme et orthogonalité", "Repérage dans l'espace 3D, base, vecteurs coplanaires et étude de l'intersection de droites et de plans."),
            fr("Isométries / Similitudes (Maths)", "Transformations planes", "Étude des translations, rotations, réflexions et homothéties comme outils puissants de démonstration géométrique."),
            fr("Statistiques à deux variables", "Nuage de points, ajustement affine", "Mesure de la corrélation entre deux grandeurs et calcul de la droite de régression linéaire pour faire des prévisions.")
        )
    )

    private val maths3Tech = TrimesterPlan(
        t1 = listOf(
            fr("Limites et continuité", "Interprétation graphique", "Calcul des limites usuelles et repérage des asymptotes horizontales, verticales et obliques sur une courbe."),
            fr("Dérivation et sens de variation", "Applications physiques/techniques", "Utilisation de la dérivée pour modéliser vitesse, pente et optimisation de paramètres techniques."),
            fr("Étude de fonctions usuelles", "Branches infinies, courbes", "Plan d'étude rigoureux : domaine, parité, limites, dérivée, tableau de variation et tracé.")
        ),
        t2 = listOf(
            fr("Trigonométrie et nombres complexes", "Forme exponentielle et applications élec.", "Les complexes sous forme trigonométrique/exponentielle facilitent l'étude des signaux sinusoïdaux en électricité."),
            fr("Suites numériques", "Arithmétiques, géométriques, limites", "Étude de la monotonie, de la récurrence et de la convergence des suites usuelles."),
            fr("Primitives (introduction)", "Calculs directs", "Reconnaître les primitives de fonctions polynômes, puissances et trigonométriques de base.")
        ),
        t3 = listOf(
            fr("Géométrie dans l'espace", "Produit scalaire, plans, distances", "Applications du produit scalaire en 3D : équation de plan, orthogonalité et distance d'un point à un plan."),
            fr("Probabilités et statistiques", "Loi binomiale, moyenne, variance", "Modélisation d'expériences répétées indépendantes et interprétation des paramètres statistiques."),
            fr("Fonction logarithme (approche)", "Propriétés algébriques", "Première approche de ln(x) et de ses propriétés de transformation de produits en sommes.")
        )
    )

    private val maths3Eco = TrimesterPlan(
        t1 = listOf(
            fr("Statistiques à deux variables", "Covariance, droite de régression", "Représentation par nuage de points, calcul du point moyen, de la covariance et ajustement affine par la méthode des moindres carrés."),
            fr("Limites et continuité", "Fonctions économiques", "Maîtrise des limites et de la continuité sur les fonctions de coût, de recette et de demande.")
        ),
        t2 = listOf(
            fr("Dérivation et élasticité", "Coût marginal, recette marginale", "Interprétation économique du nombre dérivé : calcul du coût marginal et de l'élasticité-prix de la demande."),
            fr("Étude de fonctions & optimisation", "Applications à la gestion", "Dresser le tableau de variation d'une fonction de profit ou de coût moyen pour trouver l'optimum économique.")
        ),
        t3 = listOf(
            fr("Suites et mathématiques financières", "Annuités, capitalisation, actualisation", "Calculs d'intérêts composés, de valeur acquise et de remboursement d'emprunts grâce aux suites géométriques."),
            fr("Probabilités conditionnelles", "Arbre pondéré, indépendance", "Utiliser les arbres pondérés pour calculer P(A∩B), la probabilité totale et résoudre des problèmes de décision.")
        )
    )

    private val phys3Sci = TrimesterPlan(
        t1 = listOf(
            fr("Cinématique du point", "Trajectoire, vitesse, accélération", "Description du mouvement à l'aide des vecteurs position, vitesse et accélération dans un repère cartésien ou de Frenet."),
            fr("Dynamique : lois de Newton", "Applications sur plan et chute libre", "Le théorème du centre d'inertie (ΣF = m·a) permet de prévoir la trajectoire et le temps de parcours d'un mobile."),
            fr("Réactions acide-base & pH", "Acides forts/faibles, titrages", "Calcul du pH, avancement d'une réaction et suivi d'un titrage acido-basique jusqu'à l'équivalence."),
            fr("Oxydoréduction", "Couples redox, équilibres", "Prévoir le sens spontané d'une réaction d'oxydoréduction et réaliser des dosages redox précis.")
        ),
        t2 = listOf(
            fr("Travail, énergie cinétique & potentielle", "Conservation de l'énergie mécanique", "Application du théorème de l'énergie cinétique et de la conservation ou variation de l'énergie mécanique avec ou sans frottements."),
            fr("Champs électrique et magnétique", "Interaction électrostatique, condensateur", "Étude de la loi de Coulomb, du champ uniforme entre deux armatures et du mouvement d'une particule chargée."),
            fr("Cinétique chimique", "Facteurs cinétiques, vitesse de réaction", "Influence de la température, des concentrations et des catalyseurs sur la rapidité d'une transformation chimique."),
            fr("Chimie organique : fonctions oxygénées", "Alcools, aldéhydes, cétones, acides", "Reconnaissance des groupes fonctionnels, nomenclature et oxydation ménagée des alcools.")
        ),
        t3 = listOf(
            fr("Ondes mécaniques progressives", "Célérité, longueur d'onde, diffraction", "Étude de la propagation d'une perturbation sans transport de matière, périodicité spatiale et temporelle (λ = v·T)."),
            fr("Optique ondulatoire (introduction)", "Dispersion, spectre lumineux", "Comprendre le caractère ondulatoire de la lumière, la fréquence, la longueur d'onde dans le vide et les spectres."),
            fr("Équilibres chimiques", "Loi d'action de masse, déplacement", "Étude des réactions réversibles, du quotient de réaction Q et des principes de déplacement d'équilibre."),
            fr("Estérification et saponification", "Rendement et synthèse", "Mécanisme de synthèse des esters (parfums, arômes), hydrolyse et fabrication du savon.")
        )
    )

    private val svt3Sci = TrimesterPlan(
        t1 = listOf(
            fr("L'information génétique", "ADN, gènes, réplication, mitose", "Structure en double hélice de l'ADN, réplication semi-conservative et transmission conforme de l'information lors de la mitose."),
            fr("Expression de l'information génétique", "Transcription, traduction, code génétique", "Du gène à la protéine : synthèse de l'ARNm dans le noyau puis traduction en acides aminés au niveau des ribosomes.")
        ),
        t2 = listOf(
            fr("La méiose et la diversité génétique", "Brassage inter/intrachromosomique", "Comment la méiose et la fécondation assurent la stabilité du caryotype tout en créant une diversité génétique infinie."),
            fr("Reproduction humaine (bases)", "Gamétogenèse et cycle ovarien", "Anatomie fonctionnelle des appareils reproducteurs, spermatogenèse, ovogenèse et synchronisation des cycles.")
        ),
        t3 = listOf(
            fr("Régulation nerveuse et hormonale", "Système nerveux végétatif, glycémie", "Boucles de rétrocontrôle maintenant constantes la glycémie (insuline/glucagon) et les fonctions vitales."),
            fr("Géologie interne", "Structure du globe, tectonique des plaques", "Comprendre la dérive des continents, la subduction, les séismes et le volcanisme grâce à la tectonique des plaques.")
        )
    )

    private val algo3 = TrimesterPlan(
        t1 = listOf(
            fr("Types avancés & tableaux 1D/2D", "Matrices, recherches séquentielle/dichotomique", "Manipulation efficace des tableaux à une et deux dimensions et comparaison des vitesses de recherche séquentielle vs dichotomique."),
            fr("Tris classiques", "Tri à bulles, sélection, insertion", "Comprendre le principe, l'écriture et la trace d'exécution des principaux algorithmes de tri.")
        ),
        t2 = listOf(
            fr("Sous-programmes : fonctions & procédures", "Passage par valeur et par variable", "Structuration modulaire des algorithmes : choisir entre fonction et procédure et maîtriser la portée des variables locales/globales."),
            fr("Récursivité (initiation)", "Principe et exemples simples", "Savoir identifier le cas de base et l'appel récursif sur des exemples classiques comme factorielle, puissance ou somme.")
        ),
        t3 = listOf(
            fr("Enregistrements et fichiers texte", "Manipulation de données persistantes", "Regrouper plusieurs champs dans un type enregistrement et sauvegarder/lire des informations durablement sur disque."),
            fr("Projet algorithmique annuel", "Résolution complète d'un problème", "Conception complète depuis l'analyse jusqu'à l'implémentation et la validation sur des cas tests.")
        )
    )

    private val sti3 = TrimesterPlan(
        t1 = listOf(
            fr("Logique combinatoire et séquentielle", "Portes logiques, bascules, compteurs", "Simplification d'équations logiques (tableau de Karnaugh) et découverte des circuits à mémoire (bascules et compteurs)."),
            fr("Architecture matérielle", "CPU, mémoire, bus, périphériques", "Comprendre le cycle d'exécution d'une instruction par le processeur et la hiérarchie des mémoires (cache, RAM, disque).")
        ),
        t2 = listOf(
            fr("Bases de données (MCD / Modèle relationnel)", "Entités, associations, cardinalités", "Modéliser un système d'information réel avant de le traduire en tables relationnelles dotées de clés primaires et étrangères."),
            fr("Réseaux informatiques locaux", "Topologies, adressage IP, protocoles", "Configuration de base d'un réseau local (LAN), adresses IPv4, masque de sous-réseau et rôle du routeur/switch.")
        ),
        t3 = listOf(
            fr("SQL de base", "CREATE, INSERT, SELECT, WHERE", "Écrire des requêtes SQL pour créer des tables, insérer des données et extraire exactement les informations recherchées."),
            fr("Développement Web dynamique", "HTML/CSS + JavaScript / PHP", "Rendre un site interactif côté client (JavaScript) et connecté à un serveur/base de données (PHP).")
        )
    )

    private val eco3 = TrimesterPlan(
        t1 = listOf(
            fr("Le chômage et l'emploi", "Mesure, types, causes et politiques", "Distinction entre chômage conjoncturel et structurel, calcul du taux de chômage et efficacité des politiques d'emploi."),
            fr("L'inflation et la stabilité des prix", "IPC, causes, conséquences", "Mesure de la hausse générale des prix par l'IPC, causes monétaires ou par la demande et impact sur le pouvoir d'achat.")
        ),
        t2 = listOf(
            fr("La croissance économique", "PIB, IDH, facteurs de croissance", "Distinction entre croissance (quantitative) et développement (qualitatif), et contribution du travail, du capital et du progrès technique."),
            fr("Le rôle économique de l'État", "Budget, politique fiscale et budgétaire", "Comment les recettes fiscales et les dépenses publiques permettent de réguler la conjoncture et réduire les inégalités.")
        ),
        t3 = listOf(
            fr("La banque centrale et la politique monétaire", "Taux directeur, liquidité", "Les instruments utilisés par la banque centrale pour maîtriser l'inflation et soutenir le financement de l'économie."),
            fr("Échanges extérieurs & balance des paiements", "Taux de change, ouverture", "Comprendre les importations/exportations, la balance commerciale et l'effet des variations du taux de change.")
        )
    )

    private val gestion3 = TrimesterPlan(
        t1 = listOf(
            fr("Approvisionnement et gestion des stocks", "CUMP, FIFO, seuil d'alerte", "Valorisation des sorties de stock (méthodes CUMP et FIFO) et calcul du stock de sécurité pour éviter les ruptures."),
            fr("La fonction commerciale", "Étude de marché, politique produit/prix", "Démarche marketing : analyser la demande, segmenter le marché et fixer le juste prix.")
        ),
        t2 = listOf(
            fr("Calcul des coûts complets", "Charges directes/indirectes, coût de revient", "Répartir les charges indirectes dans les centres d'analyse afin de calculer précisément le coût de revient et le résultat analytique."),
            fr("Les amortissements", "Linéaire et dégressif, tableau d'amortissement", "Constatation comptable de la perte de valeur des immobilisations au fil du temps.")
        ),
        t3 = listOf(
            fr("Analyse du résultat et seuil de rentabilité", "Marge sur coût variable, point mort", "Déterminer le chiffre d'affaires minimal à partir duquel l'entreprise commence à réaliser un bénéfice."),
            fr("Financement à court terme", "Besoin en fonds de roulement (BFR)", "Gérer le décalage entre paiements fournisseurs et encaissements clients pour sécuriser la trésorerie.")
        )
    )

    // ==================== 4ÈME ANNÉE (BACCALAURÉAT) ====================
    private val maths4Math = TrimesterPlan(
        t1 = listOf(
            fr("Nombres complexes", "Formes algébrique, trigonométrique, exponentielle, géométrie", "Chapitre clé du Bac : calcul algébrique, équations dans C, forme exponentielle, racines n-ièmes et applications aux transformations géométriques (rotations, similitudes)."),
            fr("Limites et continuité", "Théorème des valeurs intermédiaires (TVI), bijection", "Étude rigoureuse des limites, prolongements par continuité, théorème de la bijection et encadrement des solutions de f(x)=k."),
            fr("Dérivation et étude de fonctions", "Accroissements finis, branches infinies, courbes", "Théorèmes de Rolle et des accroissements finis, dérivées successives, points d'inflexion et tracé précis des courbes avec tangentes et asymptotes.")
        ),
        t2 = listOf(
            fr("Suites numériques", "Monotonie, convergence, suites adjacentes et récurrentes", "Étude des suites un+1=f(un), suites adjacentes et théorèmes de convergence incontournables dans les épreuves nationales."),
            fr("Fonctions logarithme (ln) et exponentielle (exp)", "Propriétés, limites, équations", "Maîtrise totale des courbes, croissances comparées, dérivées et équations faisant intervenir ln et exp."),
            fr("Calcul intégral & primitives", "Intégration par parties, aires et volumes", "Propriétés de l'intégrale, relation de Chasles, intégration par parties, suites d'intégrales et calcul d'aires et de volumes de révolution.")
        ),
        t3 = listOf(
            fr("Arithmétique (Bac Maths)", "Divisibilité, congruences, Bézout, Gauss, nombres premiers", "Spécialité Bac Maths : division euclidienne, congruences modulo n, PGCD/PPCM, théorèmes de Bézout et Gauss et équations diophantiennes."),
            fr("Probabilités", "Conditionnelles, variables aléatoires, loi binomiale", "Arbres pondérés, indépendance, lois discrètes et continues de base (binomiale, exponentielle) et calcul d'espérance."),
            fr("Géométrie dans l'espace & coniques", "Produit vectoriel, plans, sphères, isométries", "Produit vectoriel/mixte, distance point-plan, sections de sphères, déplacements/antidéplacements et équations réduites des coniques.")
        )
    )

    private val maths4Sci = TrimesterPlan(
        t1 = listOf(
            fr("Nombres complexes", "Résolution dans C, module, argument, interprétation géométrique", "Passer aisément entre formes algébrique, trigonométrique et exponentielle pour résoudre des équations et prouver des alignements ou orthogonalités."),
            fr("Limites et continuité", "TVI, image d'un intervalle, fonction réciproque", "Calculer les limites aux bornes, prouver l'existence et l'unicité d'une solution α grâce au TVI et étudier la fonction réciproque f⁻¹."),
            fr("Dérivation et étude de fonctions", "Dérivée composée, variations, tracé de courbe", "Méthode complète de l'épreuve d'analyse du Bac : dérivabilité, tangentes, tableau de variation, branches infinies et tracé soigné.")
        ),
        t2 = listOf(
            fr("Suites numériques", "Arithmétiques, géométriques, récurrentes, convergence", "Montrer qu'une suite auxiliaire est géométrique, exprimer un en fonction de n, démontrer sa convergence et trouver sa limite."),
            fr("Fonctions ln(x) et exp(x)", "Dérivées, limites usuelles, études complètes", "Les limites de croissances comparées et les propriétés algébriques de ln et exp sont au cœur de la majorité des problèmes de Bac."),
            fr("Primitives et calcul intégral", "Intégration par parties, calcul d'aires", "Calculer des primitives composées, appliquer l'intégration par parties et déterminer l'aire comprise entre deux courbes.")
        ),
        t3 = listOf(
            fr("Probabilités", "Probabilités conditionnelles, loi binomiale, espérance", "Exploiter les arbres pondérés, la formule des probabilités totales et les paramètres de la loi binomiale."),
            fr("Géométrie dans l'espace", "Produit scalaire/vectoriel, droites, plans, sphères", "Trouver l'équation cartésienne d'un plan, les représentations paramétriques d'une droite et l'intersection avec une sphère."),
            fr("Statistiques & révisions Bac", "Ajustement affine et annales nationales", "Entraînement intensif sur les sujets officiels des sessions principales et de contrôle.")
        )
    )

    private val maths4Tech = TrimesterPlan(
        t1 = listOf(
            fr("Nombres complexes", "Forme exponentielle et notation électrique", "Utilisation directe des nombres complexes et de leur module/argument pour résoudre les circuits en régime sinusoïdal."),
            fr("Limites, continuité et dérivation", "Étude complète de fonctions", "Calcul de limites, asymptotes, TVI et étude de variations pour l'épreuve de synthèse."),
            fr("Suites numériques", "Récurrence, limites et convergence", "Étude de suites arithmético-géométriques et de convergence monotone.")
        ),
        t2 = listOf(
            fr("Fonctions logarithme et exponentielle", "Résolution d'équations, courbes", "Fonctions indispensables en électronique et automatique (charge/décharge, gain en décibels)."),
            fr("Calcul intégral", "Primitives usuelles, valeur moyenne, aires", "Calcul de la valeur moyenne d'un signal, intégration par parties et calcul d'aires planes."),
            fr("Équations différentielles", "1er et 2nd ordre (applications RC/RL/RLC)", "Résolution exacte de y' + ay = b et y'' + ω²y = 0, directement utilisées en Sciences Physiques et Technologie.")
        ),
        t3 = listOf(
            fr("Probabilités", "Conditionnelles, arbre pondéré, variables aléatoires", "Calculs de fiabilité, événements indépendants et loi binomiale."),
            fr("Géométrie dans l'espace", "Produit scalaire et produit vectoriel", "Calcul d'aires, volumes, distances et équations de plans en 3D."),
            fr("Préparation intensive au Bac", "Sujets types et corrections", "Résolution chronométrée d'annales du Bac Technique.")
        )
    )

    private val maths4Info = TrimesterPlan(
        t1 = listOf(
            fr("Limites, continuité et dérivation", "Étude de fonctions et TVI", "Maîtrise complète de l'étude de fonctions, du TVI et des tangentes pour l'épreuve écrite du Bac Info."),
            fr("Suites numériques", "Suites récurrentes et convergence", "Récurrence, suites géométriques auxiliaires et limites utiles en algorithmique numérique."),
            fr("Nombres complexes", "Formes algébrique et trigonométrique", "Opérations dans C, module, argument et interprétation géométrique simple.")
        ),
        t2 = listOf(
            fr("Fonctions ln et exp", "Propriétés, dérivées et limites", "Études de fonctions comportant ln et exp et résolution d'équations/inéquations."),
            fr("Calcul intégral", "Primitives, calcul d'aires", "Primitives usuelles, intégration par parties et valeur approchée d'intégrales."),
            fr("Arithmétique et matrices", "Congruences, divisibilité, systèmes matriciels", "Très important en Bac Info : congruences, chiffrement, déterminant, matrice inverse et résolution de systèmes linéaires.")
        ),
        t3 = listOf(
            fr("Probabilités", "Conditionnelles, variables aléatoires, loi binomiale", "Arbres pondérés, probabilités totales, espérance et variance."),
            fr("Statistiques à deux variables", "Droite de régression, corrélation", "Ajustement affine et estimation de valeurs futures à partir d'un nuage de points."),
            fr("Révisions générales Bac", "Synthèses et annales", "Consolidation des méthodes clés sur les examens nationaux récents.")
        )
    )

    private val maths4Eco = TrimesterPlan(
        t1 = listOf(
            fr("Limites, continuité et dérivation", "Étude de fonctions appliquée à l'économie", "Maîtriser les variations, asymptotes et dérivées pour optimiser le profit ou minimiser un coût moyen."),
            fr("Suites réelles", "Suites arithmético-géométriques, convergence", "Modélisation d'évolutions annuelles, d'investissements et d'emprunts à l'aide des suites.")
        ),
        t2 = listOf(
            fr("Fonctions logarithme et exponentielle", "Croissance, coût, profit", "Calculs d'élasticité, de taux de croissance continu et résolution d'équations avec ln et exp."),
            fr("Primitives et calcul intégral", "Surplus du consommateur/producteur", "Application économique concrète de l'intégrale pour calculer des aires et surplus de marché."),
            fr("Matrices et systèmes linéaires", "Inversion de matrice, résolution", "Résolution matricielle AX = B appliquée aux tableaux d'entrées-sorties économiques.")
        ),
        t3 = listOf(
            fr("Probabilités conditionnelles", "Formule des probabilités totales, Bayes", "Analyse rigoureuse de situations aléatoires en gestion et étude de marché."),
            fr("Lois de probabilité & statistiques", "Loi binomiale, ajustement exponentiel", "Calculs d'espérance et ajustements statistiques avec changement de variable."),
            fr("Révisions Bac Éco", "Sujets de synthèse", "Entraînement sur les sujets nationaux complets du Bac Économie et Gestion.")
        )
    )

    private val phys4 = TrimesterPlan(
        t1 = listOf(
            fr("Dipôle RC", "Charge et décharge d'un condensateur, constante de temps", "Équation différentielle de uc(t), constante de temps τ = R·C, régime transitoire/permanent et énergie stockée dans le condensateur."),
            fr("Dipôle RL", "Établissement et rupture du courant dans une bobine", "Rôle d'une bobine qui s'oppose aux variations brusques de courant, constante de temps τ = L/R et énergie magnétique."),
            fr("Cinétique chimique", "Suivi temporel, vitesse, temps de demi-réaction", "Tracer la courbe d'avancement x(t), déterminer la vitesse volumique et t₁/₂, et maîtriser le rôle des facteurs cinétiques."),
            fr("Lois de Newton (Mécanique)", "Chute libre, plan incliné, mouvements plans", "Application de ΣF=m·a pour établir les équations horaires et l'équation de la trajectoire d'un projectile ou solide sur plan.")
        ),
        t2 = listOf(
            fr("Oscillations libres (RLC série)", "Régimes périodique, pseudo-périodique, apériodique", "Échanges d'énergie entre condensateur et bobine, amortissement dû à R et période propre T₀ = 2π√(LC)."),
            fr("Oscillations forcées (régime sinusoïdal)", "Impédance, résonance d'intensité", "Construction de Fresnel, calcul de l'impédance Z, déphasage φ et condition de résonance électrique (ω = ω₀)."),
            fr("Acides et bases en solution aqueuse", "pH, constantes Ka/pKa, dosages", "Distinction acide/base fort et faible, diagramme de prédominance, titrage pH-métrique et point de demi-équivalence."),
            fr("Équilibres chimiques", "Quotient de réaction, constante K", "Comparer Q et K pour prévoir le sens d'évolution spontanée d'une réaction réversible et calculer le taux d'avancement final.")
        ),
        t3 = listOf(
            fr("Oscillations mécaniques", "Pendule élastique, simple et de pesanteur", "Équation différentielle d'un oscillateur mécanique, conservation de l'énergie mécanique et analogie électromécanique."),
            fr("Ondes mécaniques & lumineuses", "Diffraction, interférences", "Condition de diffraction, expérience des fentes de Young, interfrange i = λD/a et calcul de la longueur d'onde lumineuse."),
            fr("Estérification & hydrolyse", "Contrôle de l'évolution des systèmes", "Comment améliorer le rendement et la vitesse d'une synthèse organique (excès de réactif, distillation, chlorure d'acyle)."),
            fr("Physique nucléaire", "Radioactivité, fission, fusion, défaut de masse", "Lois de décroissance radioactive N(t)=N₀e⁻λt, temps de demi-vie, énergie de liaison et bilan énergétique des réactions nucléaires.")
        )
    )

    private val svt4Exp = TrimesterPlan(
        t1 = listOf(
            fr("Reproduction humaine", "Fonctions reproductrices H/F, régulation hormonale, procréation", "Axe hypothalamo-hypophyso-gonadique, rétrocontrôles positif/négatif, fécondation, contraception et procréation médicalement assistée."),
            fr("Génétique formelle (diploïdes)", "Lois de Mendel, brassage génétique, carte factorielle", "Interprétation des croisements (monohybridisme, dihybridisme), gènes indépendants ou liés, crossing-over et calcul des distances génétiques.")
        ),
        t2 = listOf(
            fr("Génétique humaine", "Arbres généalogiques, maladies héréditaires, caryotype", "Analyser un pedigree pour déterminer la dominance et la localisation (autosome/X) d'un allèle et repérer les anomalies chromosomiques."),
            fr("Immunologie", "Immunité innée/adaptative, VIH, allergies", "Soi et non-soi (CMH), coopération cellulaire, réponses humorale (anticorps) et cellulaire (LTc), ainsi que les dysfonctionnements immunitaires."),
            fr("Neurophysiologie (1)", "Potentiel de repos, potentiel d'action, synapse", "Transmission du message nerveux le long du neurone et fonctionnement des synapses excitatrices (PPSE) et inhibitrices (PPSI).")
        ),
        t3 = listOf(
            fr("Neurophysiologie (2) & muscle", "Contraction musculaire et métabolisme énergétique", "Structure du sarcomère, mécanisme de glissement des myofilaments d'actine/myosine et régénération de l'ATP."),
            fr("Géologie & géodynamique", "Tectonique, métamorphisme, histoire de la Terre", "Reconstitution de l'histoire géologique d'une région à partir des strates, discordances, plis et failles."),
            fr("Évolution biologique & révisions Bac", "Mécanismes de l'évolution et annales", "Arguments de l'évolution, sélection naturelle et entraînement intensif aux sujets du Bac SVT.")
        )
    )

    private val svt4Light = TrimesterPlan(
        t1 = listOf(
            fr("Reproduction humaine et santé", "Cycles sexuels, régulation, maîtrise de la procréation", "Essentiel sur les gamètes, la régulation hormonale, la fécondation et la prévention des IST."),
            fr("Hérédité et information génétique", "Transmission des caractères", "Notions fondamentales de gène, allèle, génotype/phénotype et transmission héréditaire.")
        ),
        t2 = listOf(
            fr("Immunologie", "Défenses de l'organisme, vaccination, VIH", "Comprendre les barrières naturelles, l'immunité spécifique et l'intérêt de la vaccination."),
            fr("Système nerveux", "Message nerveux et réflexes", "Organisation du système nerveux et arc réflexe myotatique.")
        ),
        t3 = listOf(
            fr("Fonctionnement musculaire", "Énergie et contraction", "Lien entre effort physique, oxygénation et métabolisme énergétique du muscle."),
            fr("Révisions Bac", "Synthèses biologiques essentielles", "Fiches bilans et exercices types du Baccalauréat.")
        )
    )

    private val algo4 = TrimesterPlan(
        t1 = listOf(
            fr("Sous-programmes, tableaux & chaînes", "Perfectionnement, modularité, tris", "Consolidation des fondamentaux du Bac Info : découpage modulaire propre, tris avancés et manipulation rapide de chaînes."),
            fr("Récursivité", "Fonctions récursives, trace et complexité", "Écrire et dérouler à la main des fonctions récursives sur les entiers, tableaux et chaînes de caractères.")
        ),
        t2 = listOf(
            fr("Structures de données avancées", "Enregistrements, fichiers typés et texte", "Création, mise à jour, recherche et tri d'enregistrements stockés dans des fichiers binaires/texte."),
            fr("Algorithmes arithmétiques & numériques", "Approximation, conversion, suites", "Méthodes de calcul approché (point fixe, dichotomie, aire sous une courbe) et algorithmes de divisibilité.")
        ),
        t3 = listOf(
            fr("Python & PyQt / interfaces", "Développement pratique orienté Bac Pratique", "Construire et relier une interface graphique PyQt5 à des scripts Python propres en respectant le temps imparti du Bac Pratique."),
            fr("Annales Bac Pratique & Écrit", "Sujets types complets", "Entraînement sur les épreuves pratiques et écrites des sessions officielles.")
        )
    )

    private val sti4 = TrimesterPlan(
        t1 = listOf(
            fr("Bases de données (MCD & MR)", "Normalisation, clés primaires/étrangères", "Conception rigoureuse d'une base de données relationnelle sans redondance à partir d'un cahier des charges."),
            fr("Architecture & systèmes d'exploitation", "Gestion des processus et réseaux", "Comprendre le multitâche, la gestion mémoire et le routage des paquets dans un réseau IP.")
        ),
        t2 = listOf(
            fr("Langage SQL complet", "DDL, DML, jointures, agrégations, sous-requêtes", "Maîtrise des requêtes complexes : JOIN, GROUP BY, HAVING, fonctions d'agrégation et contraintes d'intégrité."),
            fr("Développement Web front-end", "HTML5, CSS3, validation JavaScript", "Création de formulaires ergonomiques avec contrôle de saisie dynamique en JavaScript.")
        ),
        t3 = listOf(
            fr("Développement Web back-end", "PHP + MySQL (CRUD sécurisé)", "Connexion d'un site web à une base MySQL pour afficher, ajouter, modifier et supprimer des enregistrements."),
            fr("Préparation Bac Pratique STI", "Projets et sujets officiels", "Réalisation en conditions d'examen d'applications web complètes.")
        )
    )

    private val tech4 = TrimesterPlan(
        t1 = listOf(
            fr("Génie Mécanique : liaisons & torseurs", "Cinématique des solides, statique", "Schéma cinématique minimal, graphe des liaisons et résolution d'équilibre par torseurs statiques ou méthode graphique."),
            fr("RDM (Résistance des Matériaux)", "Traction, compression, cisaillement", "Vérifier qu'une pièce mécanique résiste aux efforts imposés (contrainte ≤ résistance pratique)."),
            fr("Génie Électrique : logique & asservissement", "Amplificateurs opérationnels, GRAFCET", "Étude des montages à AOP, filtrage et description fonctionnelle des systèmes automatisés via GRAFCET.")
        ),
        t2 = listOf(
            fr("Cotation fonctionnelle & dynamique", "Chaînes de cotes, énergie mécanique", "Tracer une chaîne de cotes minimale pour garantir un jeu fonctionnel et appliquer les lois de la dynamique."),
            fr("Conversion d'énergie électrique", "Moteurs CC / AC, redressement, hacheur", "Comprendre la variation de vitesse des moteurs industriels et le bilan de puissance/rendement."),
            fr("Microcontrôleurs (Arduino / PIC)", "Acquisition, commande, temporisation", "Programmation embarquée de capteurs, afficheurs et actionneurs pour automatiser un système.")
        ),
        t3 = listOf(
            fr("Systèmes industriels automatisés", "Étude complète de dossiers techniques", "Croisement des compétences mécaniques et électriques sur de vrais systèmes de production."),
            fr("Bac Pratique TP & Bac Blanc", "Synthèses et annales nationales", "Entraînement intensif sur les épreuves écrites et les manipulations de laboratoire.")
        )
    )

    private val eco4 = TrimesterPlan(
        t1 = listOf(
            fr("Croissance et développement", "Indicateurs, facteurs, développement durable", "Analyser la croissance économique (PIB), ses sources, le développement humain (IDH) et les exigences du développement durable."),
            fr("Fluctuations, crises et inflation", "Cycles économiques et chômage", "Explication des phases d'expansion/récession et des grands déséquilibres macroéconomiques.")
        ),
        t2 = listOf(
            fr("Mondialisation et commerce international", "Libre-échange, protectionnisme, IDE", "Théories du commerce international, rôle des firmes multinationales et impacts positifs/négatifs de la mondialisation."),
            fr("Politiques économiques", "Politique conjoncturelle et structurelle", "Comparer les politiques budgétaires, monétaires et sociales utilisées par les États pour relancer ou stabiliser l'économie.")
        ),
        t3 = listOf(
            fr("Mutations contemporaines", "Endettement, transition écologique, numérique", "Les défis économiques actuels des pays en développement et des économies avancées."),
            fr("Méthodologie Bac Économie", "Dissertation économique & annales", "Savoir construire un plan dialectique argumenté et exploiter des documents statistiques.")
        )
    )

    private val gestion4 = TrimesterPlan(
        t1 = listOf(
            fr("Travaux d'inventaire", "Amortissements, provisions, régularisations", "Écritures de fin d'exercice indispensables pour présenter un bilan et un état de résultat fidèles."),
            fr("Opérations courantes & TVA", "Synthèse comptable", "Révision rapide des facturations, effets de commerce et déclarations fiscales.")
        ),
        t2 = listOf(
            fr("Analyse financière", "Bilan fonctionnel, FRNG, BFR, ratios", "Évaluer l'équilibre financier, la solvabilité et la rentabilité d'une entreprise à partir de ses états financiers."),
            fr("Gestion de production & stocks", "CUMP, Wilson, optimisation", "Modèle de Wilson pour calculer la quantité économique optimale de commande et minimiser le coût total.")
        ),
        t3 = listOf(
            fr("Gestion commerciale & RH", "Marketing mix, recrutement, paie", "Cohérence des 4P (Produit, Prix, Distribution, Communication) et suivi de la masse salariale et des compétences."),
            fr("Choix d'investissement & stratégie", "VAN, DRCI, planification financière", "Évaluer la rentabilité d'un projet d'investissement grâce à la valeur actuelle nette (VAN) et au délai de récupération.")
        )
    )

    // ==================== SHARED HUMANITIES & LANGUAGES ====================
    private fun arabePlan(year: YearLevel): TrimesterPlan = when (year) {
        YearLevel.FIRST -> TrimesterPlan(
            t1 = listOf(
                ar("المحور الأول: أدب الوصف والطبيعة", "شرح نصوص + نحو وصرف", "يتناول هذا المحور جماليات الوصف وتوظيف الطبيعة للتعبير عن المشاعر والأفكار. يتدرّب التلميذ على استخراج الحقول المعجمية والصور البيانية وبناء فقرة وصفية متماسكة مع مراجعة قواعد النحو والصرف الأساسية."),
                ar("التعبير الكتابي (السرد والوصف)", "بناء فقرة وصفية وسردية", "منهجية دمج الوصف داخل السرد وتنويع الجمل الاسمية والفعلية لإنتاج نص واضح، ثري المعجم وسليم اللغة.")
            ),
            t2 = listOf(
                ar("المحور الثاني: القيم الإنسانية والمجتمع", "دراسة نص، بلاغة، عروض", "دراسة نصوص أدبية تعالج قضايا التضامن والكرامة والتسامح مع التمرّن على التشبيه والاستعارة وبحور الشعر البسيطة."),
                ar("قواعد اللغة: الجملة الاسمية والفعلية", "تطبيقات نحوية", "ترسيخ التمييز بين أركان الجملة الاسمية (المبتدأ والخبر) والفعلية (الفعل والفاعل والمفاعيل) وتوظيفها بدقة في التحرير.")
            ),
            t3 = listOf(
                ar("المحور الثالث: الحجاج والإقناع", "مقالة ونصوص حجاجية", "التعرّف على بنية النص الحجاجي: الأطروحة، سيرورة الحجاج، الحجج والأمثلة وأدوات الربط المنطقية للإقناع."),
                ar("التوسيع والمناقشة", "تحرير موضوع متكامل", "تدريب عملي على كتابة مقدمة وخاتمة وموضوع متكامل يوازن بين الشرح والتحليل والرأي الشخصي المعلّل.")
            )
        )
        YearLevel.SECOND -> TrimesterPlan(
            t1 = listOf(
                ar("الأدب الجاهلي والإسلامي", "الشعر الجاهلي وقيم الفروسية", "استكشاف بنية القصيدة الجاهلية وموضوعات الفروسية والكرم والحكمة، ومقارنة التحوّلات القيمية والفنية التي أحدثها مجيء الإسلام."),
                ar("البلاغة والعروض", "الاستعارة والتشبيه والبحور البسيطة", "إتقان تحليل الصور البيانية وأثرها في المعنى إلى جانب التقطيع العروضي لتحديد البحر والقافية.")
            ),
            t2 = listOf(
                ar("الأدب الأموي والعباسي", "الكتابة الفنية والشعر الحضري", "تطوّر الشعر والنثر مع توسّع الحضارة العربية وظهور التجديد الفني والكتابة الأدبية في العصر العباسي."),
                ar("النحو: المنصوبات والمفاعيل", "تطبيقات إعرابية", "إتقان المفعول به والمطلق ولأجله والحال والتمييز مع تطبيقات إعرابية متنوّعة.")
            ),
            t3 = listOf(
                ar("المطالعة الموجهة والنصوص الحديثة", "قضايا الإنسان المعاصر", "الانفتاح على نصوص فكرية وأدبية حديثة تعالج علاقة الإنسان بالزمان والهوية والمجتمع."),
                ar("التحرير الأدبي", "تحليل ومناقشة نص", "بناء مقالة أدبية منهجية تعتمد على توظيف الشواهد وتحليل الأساليب الفنية.")
            )
        )
        YearLevel.THIRD -> TrimesterPlan(
            t1 = listOf(
                ar("الأدب العباسي والنهضة العربية", "تيارات التجديد والنثر الفني", "متابعة صراع القديم والجديد في الثقافة العربية وبدايات النهضة الحديثة وإشكالات التحديث والتأصيل."),
                ar("تحليل النصوص الشعرية", "بناء منهجية المقال", "تقنيات تقسيم القصيدة إلى مقاطع واستخراج المعاني الضمنية والروابط الإيقاعية والدلالية.")
            ),
            t2 = listOf(
                ar("المدرسة الرومانسية في الشعر العربي", "الذات والطبيعة والالتزام", "فهم خصوصيات الشعر الرومانسي: الانكفاء على الذات، الهروب إلى الطبيعة، الحنين والتحوّل نحو شعر الالتزام."),
                ar("قواعد الحجاج والبلاغة", "توظيف الشواهد", "تعزيز القدرة على إثبات الأفكار بحجج منطقية وشواهد أدبية دقيقة ومتنوعة.")
            ),
            t3 = listOf(
                ar("القصة والرواية العربية الحديثة", "الكتابة القصصية وبنيتها", "تحليل عناصر السرد الحديث: الراوي، الزمن، الفضاء، الشخصيات والتحوّلات الدرامية."),
                ar("منهجية المقال الأدبي", "تحضير تدريجي للبكالوريا", "إتقان التخطيط المحكم والربط السلس بين الفقرات استعداداً لامتحان البكالوريا.")
            )
        )
        YearLevel.FOURTH -> TrimesterPlan(
            t1 = listOf(
                ar("الحماسة والالتزام في الشعر العربي", "محاور البكالوريا (علمي/آداب)", "دراسة شعر الحماسة والالتزام وقيم البطولة والمقاومة مع التمييز بين المقاربات المخصّصة للشعب العلمية وشعبة الآداب."),
                ar("البناء الفكري والمنهجي للمقال", "توظيف الشواهد والتحليل", "منهجية واضحة لصياغة الإشكالية، التخطيط، توظيف الشواهد الشعرية والنثرية وصياغة خلاصة تركيبية مقنعة.")
            ),
            t2 = listOf(
                ar("الإنسان والمجتمع / التفكير العلمي", "نصوص فلسفية وفكرية وأدبية", "التعمّق في قضايا التفكير العلمي، العقلانية، الحرية وعلاقة الإنسان بالمجتمع والعالم الحديث."),
                ar("الكتابة الإبداعية والنقدية", "مسائل التحديث والإصلاح", "تطوير القدرة على النقاش النقدي لمواقف المفكرين والأدباء مع سلامة اللغة ودقة المصطلح.")
            ),
            t3 = listOf(
                ar("مراجعة شاملة لمحاور البكالوريا", "منهجية الشرح والمقال", "مراجعة مركّزة لأهم المفاهيم، الخصائص الفنية وأفضل الشواهد لكل محور من محاور البرنامج."),
                ar("مواضيع نموذجية مصححة", "دورات سابقة", "التدرّب على مواضيع البكالوريا الرسمية وإدارة الوقت يوم الامتحان.")
            )
        )
    }

    private fun francaisPlan(year: YearLevel): TrimesterPlan = when (year) {
        YearLevel.FIRST -> TrimesterPlan(
            t1 = listOf(
                fr("Le récit et la description", "Schéma narratif, temps du récit", "Ce module t'apprend à repérer les cinq étapes du schéma narratif, à alterner passé simple et imparfait et à enrichir une histoire grâce à une description vivante."),
                fr("Outils de la langue", "Lexique, accords, figures de style", "Consolidation des accords essentiels (participe passé, verbes), du vocabulaire mélioratif/péjoratif et des figures de style courantes (comparaison, métaphore).")
            ),
            t2 = listOf(
                fr("Le portrait et le dialogue", "Caractérisation physique et morale", "Analyser comment un auteur révèle le caractère d'un personnage à travers son apparence, ses gestes et ses paroles rapportées au discours direct ou indirect."),
                fr("Texte explicatif & informatif", "Connecteurs logiques", "Comprendre l'organisation d'un texte qui informe et explique un phénomène en identifiant les liens de cause, conséquence et opposition.")
            ),
            t3 = listOf(
                fr("Initiation à l'argumentation", "Thèse, arguments, exemples", "Apprendre à distinguer une opinion (thèse) des arguments qui la justifient et des exemples qui l'illustrent dans un texte engagé."),
                fr("Expression écrite", "Compte rendu et paragraphe argumenté", "Structurer un paragraphe argumentatif clair : idée directrice, justification, exemple précis et connecteur logique.")
            )
        )
        YearLevel.SECOND -> TrimesterPlan(
            t1 = listOf(
                fr("Le roman et la nouvelle", "Étude d'extraits et point de vue", "Distinguer narrateur et auteur, identifier les trois focalisations (zéro, interne, externe) et comprendre la construction d'un personnage romanesque."),
                fr("Syntaxe de la phrase complexe", "Subordination et concordance", "Maîtriser les propositions subordonnées relatives, complétives et circonstancielles pour écrire des phrases plus fluides et précises.")
            ),
            t2 = listOf(
                fr("Le théâtre classique et moderne", "Didascalies, quiproquo, comique/tragique", "Découvrir les codes spécifiques du texte théâtral (scène d'exposition, répliques, didascalies) et les ressorts du rire ou du tragique."),
                fr("La description valorisante/dévalorisante", "Figures d'amplification", "Comment l'hyperbole, la gradation et le champ lexical orientent le jugement du lecteur.")
            ),
            t3 = listOf(
                fr("Le texte argumentatif", "Stratégies de persuasion", "Repérer les procédés rhétoriques utilisés pour convaincre par la raison ou persuader par l'émotion."),
                fr("Production écrite : l'essai", "Plan dialectique / thématique", "Méthode complète pour rédiger une introduction, développer deux ou trois axes équilibrés et conclure avec une ouverture.")
            )
        )
        YearLevel.THIRD -> TrimesterPlan(
            t1 = listOf(
                fr("Le courant humaniste et les Lumières", "Critique sociale et tolérance", "Étude de textes philosophiques et satiriques défendant la raison, la liberté de pensée et la tolérance contre les préjugés."),
                fr("Étude d'œuvre intégrale", "Analyse linéaire et synthétique", "Lecture suivie d'une œuvre majeure afin de relier ses thèmes, ses personnages et son style à son contexte historique.")
            ),
            t2 = listOf(
                fr("Le romantisme et le réalisme", "Expression des sentiments & société", "Opposition entre l'exaltation du « moi » romantique et la peinture lucide de la société par les écrivains réalistes."),
                fr("Maîtrise de la langue", "Énonciation, modalisation", "Analyser la présence de l'émetteur dans son texte grâce aux indices de subjectivité et aux modalisateurs.")
            ),
            t3 = listOf(
                fr("Littérature engagée du XXe siècle", "Guerre, liberté, droits humains", "Textes marquants témoignant des grandes crises du XXe siècle et de l'engagement des intellectuels."),
                fr("Entraînement à l'essai du Bac", "Introduction, développement, conclusion", "Perfectionner la rédaction d'essais argumentatifs en respectant la progression logique et la richesse lexicale.")
            )
        )
        YearLevel.FOURTH -> TrimesterPlan(
            t1 = listOf(
                fr("Module 1 : Souvenirs d'enfance / Liberté", "Étude de textes et problématiques", "Analyse des thèmes clés du programme du Bac (mémoire, identité, liberté, émancipation) à travers des textes littéraires et argumentatifs."),
                fr("Langue : nuances & connecteurs", "Enrichissement argumentatif", "Maîtriser les procédés d'emphase, de concession et de cause/conséquence pour gagner en précision à l'écrit.")
            ),
            t2 = listOf(
                fr("Module 2 : Guerre, paix & humanisme", "Analyse littéraire et synthèse", "Réflexion critique sur la violence, la solidarité, les droits humains et la responsabilité collective."),
                fr("Méthodologie de l'essai argumentatif", "Plans, transitions, exemples", "Construire une argumentation solide (thèse/antithèse/synthèse ou plan analytique) illustrée de références culturelles précises.")
            ),
            t3 = listOf(
                fr("Module 3 : Travail, science & avenir", "Débats contemporains", "Préparer les sujets d'actualité du Bac : progrès scientifique, éthique, environnement et monde du travail."),
                fr("Révisions Bac Écrit & Oral", "Annales officielles corrigées", "Entraînement complet aux questions de compréhension, langue et essai argumentatif dans le temps réglementaire.")
            )
        )
    }

    private fun anglaisPlan(year: YearLevel): TrimesterPlan = when (year) {
        YearLevel.FIRST -> TrimesterPlan(
            t1 = listOf(
                en("Family, school life & daily routines", "Present tenses, articles, prepositions", "Learn how to talk smoothly about daily habits, school subjects, and family life while mastering the present simple vs. continuous, articles, and key time prepositions."),
                en("Reading & writing paragraphs", "Descriptive writing", "Build clear paragraphs with a topic sentence, supporting details, and simple connectors to describe a person, place, or routine.")
            ),
            t2 = listOf(
                en("Health, environment & media", "Past tenses, modals, comparatives", "Explore vocabulary about healthy habits, pollution, and social media. Grammar focuses on past simple, modals of advice (should/must), and comparisons."),
                en("Listening & speaking skills", "Expressing opinions", "Practice asking for and giving simple opinions, making suggestions, and summarizing short spoken passages.")
            ),
            t3 = listOf(
                en("Technology, holidays & culture", "Future forms, conditionals (type 0/1)", "Discuss travel plans, digital tools, and cultural celebrations using will/going to and real conditional sentences."),
                en("Guided writing tasks", "Emails and short essays", "Write clear informal emails and short structured essays with correct punctuation and linking words.")
            )
        )
        YearLevel.SECOND -> TrimesterPlan(
            t1 = listOf(
                en("Youth issues & family relationships", "Present perfect, gerunds/infinitives", "Examine generation gaps, friendship, and pocket money while practicing present perfect tenses and verb patterns (gerund vs. infinitive)."),
                en("Paragraph cohesion", "Topic sentences & linkers", "Organize ideas logically using contrast, addition, and result linkers such as however, moreover, and therefore.")
            ),
            t2 = listOf(
                en("Education, science & technology", "Passive voice, reported speech", "Talk about modern learning, inventions, and online safety. Grammar covers turning active sentences into passive and reporting statements or questions."),
                en("Functional language", "Agreeing, disagreeing, advising", "Master polite expressions for debates, formal requests, and writing balanced recommendations.")
            ),
            t3 = listOf(
                en("Environment & global citizenship", "Conditionals, relative clauses", "Explore climate change, volunteering, and community action using conditional types 1 & 2 and defining relative clauses."),
                en("Essay writing practice", "Cause-effect & opinion essays", "Draft cohesive multi-paragraph essays presenting clear causes, consequences, and personal viewpoints.")
            )
        )
        YearLevel.THIRD -> TrimesterPlan(
            t1 = listOf(
                en("Unit 1: In Time of Need (Humanitarian)", "Grammar review, compound adjectives", "Study charity work, volunteering, and solidarity. Practice word formation, compound adjectives, and tense consistency."),
                en("Writing: formal letters & articles", "Language & vocabulary", "Learn the layout, tone, and useful expressions for formal letters, speeches, and magazine articles.")
            ),
            t2 = listOf(
                en("Unit 2: Science, Tech & Art", "Passive, modals of deduction, phrasal verbs", "Analyze the impact of technology on society, entertainment, and creativity while enriching your command of phrasal verbs and deduction modals."),
                en("Essay organization", "Argumentative paragraphs", "Develop persuasive body paragraphs backed by realistic examples and crisp transitions.")
            ),
            t3 = listOf(
                en("Unit 3: Nature, Ethics & Success", "Mixed conditionals, inversion", "Reflect on eco-tourism, professional ethics, and keys to success with advanced conditional structures and emphasis."),
                en("Reading comprehension strategies", "Preparation for Bac format", "Build speed in skimming, scanning, referencing pronouns, and answering inference questions accurately.")
            )
        )
        YearLevel.FOURTH -> TrimesterPlan(
            t1 = listOf(
                en("Unit 1: Art Shows & Holidaying", "Tenses, collocations, writing emails/articles", "Master Bac vocabulary around tourism, package holidays, and cultural festivals alongside tense accuracy and collocations."),
                en("Unit 2: Education Matters", "Modals, linking words, essay", "Discuss virtual learning, lifelong education, and student life—a frequent topic in Tunisian Bac writing exams.")
            ),
            t2 = listOf(
                en("Unit 3: Creative, Inventive Minds", "Technology, brain drain, passive voice", "Explore scientific progress, AI, and the brain drain phenomenon with sharp grammar control (passive voice, relative clauses)."),
                en("Unit 4: Life Issues", "Health, environment, reported speech", "Tackle global challenges like eco-friendly living, quitting smoking, and work-life balance while mastering reported speech.")
            ),
            t3 = listOf(
                en("Exam Skills & Essay Workshop", "Formal/informal writing, argumentative essay", "Fine-tune intros, thesis statements, balanced arguments, and memorable conclusions for maximum writing marks."),
                en("Bac Past Papers Practice", "Reading, Language, Writing", "Timed full-paper practice on official Tunisian Baccalaureate exams to build confidence and avoid common traps.")
            )
        )
    }

    private fun philoPlan(year: YearLevel): TrimesterPlan = when (year) {
        YearLevel.FOURTH -> TrimesterPlan(
            t1 = listOf(
                fr("L'identité, la conscience et l'inconscient", "Le moi, autrui, liberté", "Problématisation de l'identité personnelle : sommes-nous pleinement maîtres de nos pensées ou influencés par l'inconscient et le regard d'autrui ?"),
                fr("La vérité et la raison", "Opinion, certitude, démonstration", "Distinguer l'opinion commune du savoir démontré et examiner les critères philosophiques et scientifiques de la vérité.")
            ),
            t2 = listOf(
                fr("La technique, la science et l'art", "Nature vs culture, progrès", "Comment la culture, le langage, le travail et la technique transforment-ils l'être humain et la nature ? Le progrès technique est-il toujours un progrès humain ?"),
                fr("La société, l'État et le droit", "Justice, citoyenneté, politique", "Origine et légitimité du pouvoir politique, équilibre entre liberté individuelle, lois de l'État et idéal de justice.")
            ),
            t3 = listOf(
                fr("La morale, la religion et la valeur", "Devoir, bonheur, tolérance", "Analyse des fondements du devoir moral, de la recherche du bonheur et du rôle de la tolérance et de l'universel."),
                fr("Méthodologie dissertation & commentaire", "Problématisation et annales Bac", "Savoir formuler une problématique féconde, mobiliser les auteurs avec précision et rédiger une analyse philosophique nuancée.")
            )
        )
        else -> TrimesterPlan(
            t1 = listOf(
                fr("Qu'est-ce que la philosophie ?", "Étonnement, mythe et logos", "Naissance du questionnement philosophique : passer du mythe à l'argumentation rationnelle et apprendre à douter de manière constructive."),
                fr("L'homme comme être pensant", "Raison et conscience", "Réflexion sur la conscience de soi, le langage et ce qui distingue l'humain de l'animal.")
            ),
            t2 = listOf(
                fr("L'homme, la société et la culture", "Langage, norme, liberté", "Comprendre comment les normes sociales façonnent nos comportements tout en rendant possible la liberté citoyenne."),
                fr("La science et la technique", "Démarche expérimentale", "Initiation à l'épistémologie : hypothèse, expérience, preuve et limites éthiques de la technique.")
            ),
            t3 = listOf(
                fr("Les valeurs morales et esthétiques", "Bien, mal, beau", "S'interroger sur le sens du bien, de la responsabilité et de l'expérience artistique."),
                fr("Initiation à l'essai philosophique", "Construction d'arguments", "Apprendre à définir les concepts d'un sujet et structurer un paragraphe argumenté rigoureux.")
            )
        )
    }

    private fun histoirePlan(year: YearLevel): TrimesterPlan = when (year) {
        YearLevel.FOURTH -> TrimesterPlan(
            t1 = listOf(
                fr("Les relations internationales (1919–1945)", "Crises, montée des régimes, Seconde Guerre", "Des traités de paix à la crise de 1929 et à la Seconde Guerre mondiale : comprendre l'enchaînement des tensions qui ont bouleversé le monde."),
                fr("La guerre froide et la bipolarisation", "Blocs Est/Ouest, crises majeures", "Rivalité idéologique, économique et stratégique entre les États-Unis et l'URSS jusqu'à l'effondrement du bloc soviétique.")
            ),
            t2 = listOf(
                fr("La décolonisation et le Tiers-Monde", "Mouvements de libération nationale", "Émancipation progressive des peuples colonisés en Asie et en Afrique et naissance du mouvement des non-alignés."),
                fr("La Tunisie contemporaine", "Indépendance et construction de l'État", "Étapes de l'indépendance, réformes sociales et économiques majeures et transformations de la Tunisie moderne.")
            ),
            t3 = listOf(
                fr("Le monde arabe & nouvel ordre mondial", "Enjeux géopolitiques depuis 1991", "Analyse des recompositions géopolitiques contemporaines et des conflits majeurs depuis la fin de la guerre froide."),
                fr("Méthodologie du commentaire de documents", "Annales Bac", "Savoir contextualiser, critiquer et synthétiser un dossier de documents historiques le jour du Bac.")
            )
        )
        YearLevel.THIRD -> TrimesterPlan(
            t1 = listOf(
                fr("L'Europe et le monde au XIXe siècle", "Révolution industrielle, impérialisme", "Transformation économique et sociale liée à l'industrialisation et expansion coloniale européenne dans le monde."),
                fr("La Première Guerre mondiale", "Causes, déroulement, bilans", "Un conflit total qui met fin aux grands empires européens et redessine la carte du monde en 1919.")
            ),
            t2 = listOf(
                fr("L'entre-deux-guerres", "Crise de 1929, régimes totalitaires", "Comment la grande dépression économique favorise l'ascension des régimes autoritaires et affaiblit les démocraties."),
                fr("La Tunisie sous le protectorat", "Mouvement national tunisien", "Structuration du mouvement national tunisien, ses revendications politiques et ses principales étapes avant l'indépendance.")
            ),
            t3 = listOf(
                fr("La Seconde Guerre mondiale", "Grandes phases et conséquences", "Bilan humain, matériel et moral sans précédent et émergence des deux superpuissances."),
                fr("Organisation des Nations Unies", "Nouvel ordre d'après-guerre", "Création, organes principaux et mission de l'ONU pour préserver la paix internationale.")
            )
        )
        else -> TrimesterPlan(
            t1 = listOf(
                fr("Civilisations antiques et méditerranéennes", "Carthage, Rome, bassin méditerranéen", "Rayonnement de Carthage et des civilisations antiques autour de la Méditerranée."),
                fr("La civilisation arabo-musulmane", "Âge d'or, sciences et échanges", "Essor scientifique, culturel et commercial du monde arabo-musulman du Moyen Âge.")
            ),
            t2 = listOf(
                fr("La Renaissance et les découvertes", "Humanisme, réformes, commerce", "Renouveau artistique et intellectuel en Europe et ouverture des grandes routes maritimes mondiales."),
                fr("Les révolutions politiques modernes", "Droits de l'homme et Lumières", "Affirmation des libertés individuelles et de la souveraineté populaire.")
            ),
            t3 = listOf(
                fr("La Tunisie moderne", "Évolution politique et sociale", "Aperçu des grandes réformes et mutations de la Tunisie moderne."),
                fr("Initiation à l'analyse de documents", "Frise chronologique et synthèse", "Méthode pour dater, situer et expliquer un document historique simple.")
            )
        )
    }

    private fun geoPlan(year: YearLevel): TrimesterPlan = when (year) {
        YearLevel.FOURTH -> TrimesterPlan(
            t1 = listOf(
                fr("L'organisation de l'espace mondial", "Nord/Sud, échanges, mondialisation", "Comprendre les flux commerciaux, financiers et migratoires et la hiérarchie entre pays développés, émergents et en développement."),
                fr("Les États-Unis : superpuissance", "Territoire, économie, influence", "Analyse des fondements, réussites et limites de la puissance économique, technologique et culturelle américaine.")
            ),
            t2 = listOf(
                fr("L'Union Européenne", "Intégration, puissance et défis", "Construction d'un grand marché intégré et enjeux démographiques, énergétiques et politiques de l'UE."),
                fr("Les puissances émergentes", "Chine, pays émergents", "L'ascension rapide de la Chine et des économies émergentes qui rééquilibrent l'économie mondiale.")
            ),
            t3 = listOf(
                fr("Le développement durable", "Énergie, climat, ressources en eau", "Concilier croissance économique, équité sociale et préservation de l'environnement."),
                fr("Cartographie et croquis Bac", "Révisions générales", "Savoir lire, compléter et légender proprement une carte thématique ou un croquis géographique.")
            )
        )
        YearLevel.THIRD -> TrimesterPlan(
            t1 = listOf(
                fr("La Tunisie : milieux et population", "Relief, climat, démographie", "Contraintes naturelles (aridité, eau) et dynamique démographique et urbaine de la Tunisie."),
                fr("Les activités économiques en Tunisie", "Agriculture, industrie, tourisme", "Atouts, mutations et défis des grands secteurs économiques tunisiens.")
            ),
            t2 = listOf(
                fr("Aménagement du territoire tunisien", "Littoralisation, disparités régionales", "Comprendre le poids économique du littoral et les politiques visant à équilibrer les régions intérieures."),
                fr("Le Maghreb et l'espace méditerranéen", "Coopération et échanges", "Potentiel de coopération économique et enjeux communs autour de la Méditerranée.")
            ),
            t3 = listOf(
                fr("Les grands défis urbains et ruraux", "Transport, environnement, eau", "Gestion durable des villes, des ressources hydriques et des espaces ruraux."),
                fr("Commentaire de cartes et graphiques", "Synthèse", "Techniques d'analyse chiffrée et cartographique.")
            )
        )
        else -> TrimesterPlan(
            t1 = listOf(
                fr("La population mondiale", "Répartition, croissance, migrations", "Grands foyers de peuplement, transition démographique et mouvements migratoires mondiaux."),
                fr("Les milieux naturels", "Zones climatiques et risques", "Adaptation des sociétés humaines aux milieux désertiques, tropicaux, tempérés et polaires.")
            ),
            t2 = listOf(
                fr("Les ressources et l'énergie", "Eau, sols, énergies renouvelables", "Inégale répartition des ressources et transition vers les énergies durables."),
                fr("Villes et urbanisation", "Métropoles et mobilités", "Croissance urbaine rapide et défis de logement, transport et environnement.")
            ),
            t3 = listOf(
                fr("Les inégalités de développement", "Indicateurs et coopération", "Lire et comparer PIB/hab, IDH et pauvreté à l'échelle mondiale."),
                fr("Lecture de cartes et statistiques", "Méthodologie", "Construire un graphique clair et rédiger un court commentaire géographique.")
            )
        )
    }

    private val histGeo4 = TrimesterPlan(
        t1 = listOf(
            fr("Histoire : Relations internationales & Guerre froide", "1919–1991, crises majeures", "Comprendre la marche vers la Seconde Guerre mondiale puis l'affrontement Est/Ouest qui a structuré le XXe siècle."),
            fr("Géo : Espace mondial & États-Unis", "Mondialisation, puissance américaine", "Flux de la mondialisation, contrastes Nord/Sud et fondements de la puissance des États-Unis.")
        ),
        t2 = listOf(
            fr("Histoire : Décolonisation & Tunisie moderne", "Indépendance, État national", "Émancipation des peuples colonisés et étapes clés de la construction de la Tunisie contemporaine."),
            fr("Géo : Union Européenne & puissances émergentes", "Chine, défis économiques", "Puissance et limites de l'intégration européenne face à l'essor rapide de la Chine et des pays émergents.")
        ),
        t3 = listOf(
            fr("Histoire : Nouvel ordre mondial", "Enjeux du XXIe siècle", "Recomposition géopolitique depuis 1991 et nouveaux équilibres régionaux et internationaux."),
            fr("Géo : Développement durable & cartographie", "Synthèse et sujets Bac", "Maîtrise des croquis, commentaires de documents statistiques et enjeux environnementaux mondiaux.")
        )
    )

    private val penseeIslPlan = TrimesterPlan(
        t1 = listOf(
            ar("العقل والنقل والمعرفة", "أهمية التفكير النقدي والبرهان", "يبحث هذا الدرس في التكامل بين العقل والوحي في بناء المعرفة، مع التأكيد على أهمية التدبّر والنقد العلمي والبرهان في مواجهة الخرافة والتقليد الأعمى."),
            ar("مقاصد الشريعة والقيم الأخلاقية", "العدل، الحرية، المسؤولية", "التعرّف على الكليات الخمس ومقاصد الشريعة الإسلامية في حفظ كرامة الإنسان وتحقيق العدل والمسؤولية الأخلاقية في المجتمع.")
        ),
        t2 = listOf(
            ar("الإنسان والمجتمع والأسرة", "التكافل الاجتماعي وحقوق الإنسان", "دور الأسرة والتكافل في بناء مجتمع متوازن يحترم الحقوق الأساسية للإنسان ويعزّز قيم التسامح والعيش المشترك."),
            ar("العمل والاقتصاد في الإسلام", "الوسطية والتنمية", "أهمية العمل والإتقان والتنمية العادلة ومبادئ الوسطية والشفافية في المعاملات الاقتصادية.")
        ),
        t3 = listOf(
            ar("الاجتهاد والتجديد في الفكر الإسلامي", "قضايا معاصرة وحوار الثقافات", "كيفية استجابة الفكر الإسلامي المنفتح لقضايا العصر كالبيئة والعلم وحوار الحضارات."),
            ar("مراجعة وتطبيقات منهجية", "تحليل نصوص ومقالات", "تدريب على تفكيك الإشكالية وتحليل النصوص الفكرية وصياغة مقال واضح ومتوازن.")
        )
    )

    private val civiquePlan = TrimesterPlan(
        t1 = listOf(
            fr("L'État de droit et la Constitution", "Souveraineté, séparation des pouvoirs", "Principes fondamentaux d'un État démocratique : primauté de la loi, équilibre entre pouvoirs législatif, exécutif et judiciaire."),
            fr("Droits et libertés fondamentales", "Égalité, liberté d'expression", "Garanties constitutionnelles et conventions internationales protégeant la dignité et les libertés individuelles et collectives.")
        ),
        t2 = listOf(
            fr("La citoyenneté active", "Participation électorale, vie associative", "Comprendre les droits et devoirs du citoyen : vote, engagement bénévole, esprit critique et respect du bien public."),
            fr("La justice et les institutions", "Tribunaux, médiation, responsabilité", "Organisation du système judiciaire et rôle de la médiation pour régler pacifiquement les conflits.")
        ),
        t3 = listOf(
            fr("Paix, solidarité et développement", "Rôle de la société civile et ONU", "Contribution de la société civile et des organisations internationales à la paix et au développement humain."),
            fr("Débats et études de cas", "Synthèse annuelle", "Développer l'argumentation citoyenne sur des situations réelles.")
        )
    )

    private val sportPlan = TrimesterPlan(
        t1 = listOf(
            fr("Endurance & condition physique", "Tests VMA, préparation cardiovasculaire", "Évaluation de ta capacité aérobie et programmation progressive pour améliorer ton endurance et ta récupération."),
            fr("Sport collectif (1)", "Handball / Football / Basketball", "Acquisition des fondamentaux techniques, du jeu collectif et du respect des règles et de l'esprit sportif.")
        ),
        t2 = listOf(
            fr("Athlétisme", "Sprint, saut en longueur, lancer de poids", "Travail de la vitesse, de la coordination motrice et des techniques d'élan, d'impulsion et de projection."),
            fr("Gymnastique / expression corporelle", "Coordination et souplesse", "Maîtrise de l'équilibre, de la posture et de l'enchaînement fluide de mouvements.")
        ),
        t3 = listOf(
            fr("Sport collectif (2) & perfectionnement", "Tactique et arbitrage", "Approfondissement tactique en attaque/défense et initiation au rôle d'arbitre."),
            fr("Évaluation pratique de synthèse / Bac Sport", "Barème officiel EPS", "Préparation ciblée aux épreuves notées selon le barème officiel du Ministère.")
        )
    )

    private fun planFor(year: YearLevel, section: SectionType, subjectId: String): TrimesterPlan {
        return when (subjectId) {
            "maths" -> when (year) {
                YearLevel.FIRST -> maths1
                YearLevel.SECOND -> when (section) {
                    SectionType.ECO_SERVICES -> maths2Eco
                    SectionType.LETTRES -> maths2Let
                    else -> maths2Sci
                }
                YearLevel.THIRD -> when (section) {
                    SectionType.TECHNIQUE -> maths3Tech
                    SectionType.ECO -> maths3Eco
                    else -> maths3Sci
                }
                YearLevel.FOURTH -> when (section) {
                    SectionType.MATHS -> maths4Math
                    SectionType.TECHNIQUE -> maths4Tech
                    SectionType.INFO -> maths4Info
                    SectionType.ECO -> maths4Eco
                    else -> maths4Sci
                }
            }
            "physique" -> when (year) {
                YearLevel.FIRST -> phys1
                YearLevel.SECOND -> phys2Sci
                YearLevel.THIRD -> phys3Sci
                YearLevel.FOURTH -> phys4
            }
            "svt", "bio" -> when (year) {
                YearLevel.FIRST -> svt1
                YearLevel.SECOND -> svt2Sci
                YearLevel.THIRD -> svt3Sci
                YearLevel.FOURTH -> if (section == SectionType.SCIENCES_EXP || section == SectionType.SPORT) svt4Exp else svt4Light
            }
            "info" -> when (year) {
                YearLevel.FIRST -> info1
                YearLevel.SECOND -> info2
                YearLevel.THIRD -> sti3
                YearLevel.FOURTH -> sti4
            }
            "algo" -> if (year == YearLevel.FOURTH) algo4 else algo3
            "sti" -> if (year == YearLevel.FOURTH) sti4 else sti3
            "tech", "tech_tp" -> when (year) {
                YearLevel.FIRST, YearLevel.SECOND -> tech1
                YearLevel.THIRD, YearLevel.FOURTH -> tech4
            }
            "eco" -> if (year == YearLevel.FOURTH) eco4 else if (year == YearLevel.THIRD) eco3 else eco2
            "gestion" -> if (year == YearLevel.FOURTH) gestion4 else if (year == YearLevel.THIRD) gestion3 else gestion2
            "arabe" -> arabePlan(year)
            "francais" -> francaisPlan(year)
            "anglais" -> anglaisPlan(year)
            "philo" -> philoPlan(year)
            "histoire" -> histoirePlan(year)
            "geo" -> geoPlan(year)
            "hist_geo" -> histGeo4
            "pensee_isl" -> penseeIslPlan
            "civique" -> civiquePlan
            "sport", "sport_gen", "spec_sport", "spec_pratique", "spec_theorie" -> sportPlan
            else -> TrimesterPlan(
                t1 = listOf(fr("Chapitre 1 : Notions fondamentales", "Cours et applications", "Introduction des notions essentielles et exercices de base pour bien démarrer le trimestre.")),
                t2 = listOf(fr("Chapitre 2 : Approfondissement", "Exercices et travaux pratiques", "Approfondissement des concepts et résolution de problèmes variés.")),
                t3 = listOf(fr("Chapitre 3 : Synthèse & révisions", "Préparation aux devoirs", "Consolidation des acquis et préparation ciblée aux épreuves de synthèse."))
            )
        }
    }

    /**
     * Returns all subject programs for the given [year], [section], and [term] (T1, T2, or T3).
     * Each lesson carries a stable persistent ID scoped to year/section/term/subject/index.
     */
    fun getProgramForTerm(
        year: YearLevel,
        section: SectionType,
        term: Term
    ): List<SubjectProgram> {
        val safeTerm = if (term == Term.T1 || term == Term.T2 || term == Term.T3) term else Term.T1
        val curriculum = TunisianCurriculum.getCurriculum(year, section)
        return curriculum.subjects.map { subject ->
            val items = planFor(year, curriculum.section, subject.id).forTerm(safeTerm)
            SubjectProgram(
                subjectId = subject.id,
                subjectName = subject.name,
                lessons = items.mapIndexed { idx, seed ->
                    ProgramLesson(
                        id = "${year.id}_${curriculum.section.id}_${safeTerm.id}_${subject.id}_$idx",
                        title = seed.title,
                        subtitle = seed.subtitle,
                        summary = seed.summary,
                        isRtl = seed.isRtl
                    )
                }
            )
        }
    }
}
