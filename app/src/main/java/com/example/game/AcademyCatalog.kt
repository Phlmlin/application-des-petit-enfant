package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.StageProgress
import com.example.data.UserProfile

data class SchoolGrade(
    val id: String,
    val name: String,
    val cycle: String,
    val baseLevel: Int
)

data class AvatarAccessory(
    val id: String,
    val name: String,
    val cost: Int
)

data class WorldDef(
    val id: String,
    val mode: String,
    val name: String,
    val shortTitle: String,
    val categoryTag: String,
    val iconKey: String,
    val accentColor: Color,
    val softColor: Color,
    val requiredStars: Int,
    val gameIds: List<String>,
    val note: String? = null
)

data class GameDef(
    val id: String,
    val title: String,
    val desc: String,
    val skill: String,
    val worldId: String,
    val mode: String,
    val iconKey: String
)

data class BadgeDef(
    val id: String,
    val name: String,
    val description: String,
    val iconKey: String,
    val accentColor: Color,
    val mode: String?,
    val check: (UserProfile, Map<String, StageProgress>) -> Boolean
)

object AcademyCatalog {
    val skinColors = listOf(
        Color(0xFFF6D2B5),
        Color(0xFFE0A97E),
        Color(0xFFB9825A),
        Color(0xFF7A4E33)
    )

    val hairColors = listOf(
        Color(0xFF3B2A20),
        Color(0xFFE8B04B),
        Color(0xFFC9432D),
        Color(0xFF2E5BA8)
    )

    val shirtColors = listOf(
        Color(0xFFFF8A5B),
        Color(0xFF4CB782),
        Color(0xFF4BA9E8),
        Color(0xFF7B61FF)
    )

    val grades = listOf(
        SchoolGrade("ps", "Petite section", "Maternelle", 1),
        SchoolGrade("ms", "Moyenne section", "Maternelle", 1),
        SchoolGrade("gs", "Grande section", "Maternelle", 2),
        SchoolGrade("cp", "CP", "Primaire", 2),
        SchoolGrade("ce1", "CE1", "Primaire", 3),
        SchoolGrade("ce2", "CE2", "Primaire", 3),
        SchoolGrade("cm1", "CM1", "Primaire", 4),
        SchoolGrade("cm2", "CM2", "Primaire", 4),
        SchoolGrade("6e", "6e", "Collège", 5),
        SchoolGrade("5e", "5e", "Collège", 5),
        SchoolGrade("4e", "4e", "Collège", 6),
        SchoolGrade("3e", "3e", "Collège", 6),
        SchoolGrade("2nde", "Seconde", "Lycée", 7),
        SchoolGrade("1re", "Première", "Lycée", 7),
        SchoolGrade("tle", "Terminale", "Lycée", 8)
    )

    val accessories = listOf(
        AvatarAccessory("chapeau", "Chapeau magicien", 10),
        AvatarAccessory("lunettes", "Lunettes soleil", 12),
        AvatarAccessory("diplome", "Toque diplômé", 15),
        AvatarAccessory("couronne", "Couronne royale", 20)
    )

    val worldsEnfants = listOf(
        WorldDef(
            id = "chiffres",
            mode = "enfants",
            name = "Le monde des chiffres",
            shortTitle = "Maths",
            categoryTag = "Nombres",
            iconKey = "numbers",
            accentColor = Color(0xFFFF8A5B),
            softColor = Color(0xFFFFECE4),
            requiredStars = 0,
            gameIds = listOf("ramasser", "manquant", "addition", "soustraire", "comparer")
        ),
        WorldDef(
            id = "lettres",
            mode = "enfants",
            name = "La forêt des lettres",
            shortTitle = "Lecture",
            categoryTag = "Mots",
            iconKey = "letters",
            accentColor = Color(0xFF4CB782),
            softColor = Color(0xFFE1F7EC),
            requiredStars = 0,
            gameIds = listOf("associer", "lire-mot", "former-mot")
        ),
        WorldDef(
            id = "langues",
            mode = "enfants",
            name = "Le pays des langues",
            shortTitle = "Langues",
            categoryTag = "Langues",
            iconKey = "languages",
            accentColor = Color(0xFFFF6F91),
            softColor = Color(0xFFFFE8EE),
            requiredStars = 3,
            gameIds = listOf("mots-anglais", "mots-espagnol"),
            note = "Mots de base en anglais et en espagnol : couleurs, animaux, nombres et salutations."
        ),
        WorldDef(
            id = "animaux",
            mode = "enfants",
            name = "Le royaume des animaux",
            shortTitle = "Animaux",
            categoryTag = "Nature",
            iconKey = "animals",
            accentColor = Color(0xFFF5B841),
            softColor = Color(0xFFFFF5D6),
            requiredStars = 4,
            gameIds = listOf("cri", "nourrir")
        ),
        WorldDef(
            id = "espace",
            mode = "enfants",
            name = "L’espace des découvertes",
            shortTitle = "Sciences",
            categoryTag = "Sciences",
            iconKey = "space",
            accentColor = Color(0xFF7B61FF),
            softColor = Color(0xFFEEEAFF),
            requiredStars = 10,
            gameIds = listOf("espace-planetes", "espace-corps", "espace-nature")
        ),
        WorldDef(
            id = "ville",
            mode = "enfants",
            name = "La ville des connaissances",
            shortTitle = "Ville",
            categoryTag = "Découverte",
            iconKey = "city",
            accentColor = Color(0xFF4BA9E8),
            softColor = Color(0xFFE4F4FF),
            requiredStars = 16,
            gameIds = listOf("ville-metiers", "ville-transports", "ville-lieux")
        ),
        WorldDef(
            id = "village",
            mode = "enfants",
            name = "Le village africain",
            shortTitle = "Afrique",
            categoryTag = "Monde",
            iconKey = "africa",
            accentColor = Color(0xFFE0786B),
            softColor = Color(0xFFFFECEA),
            requiredStars = 22,
            gameIds = listOf("village-capitales", "village-nature"),
            note = "Capitales, fleuves, paysages et animaux d’Afrique."
        )
    )

    val worldsAdultes = listOf(
        WorldDef(
            id = "calcul",
            mode = "adultes",
            name = "Le calcul mental",
            shortTitle = "Calcul",
            categoryTag = "Maths",
            iconKey = "calc",
            accentColor = Color(0xFF4BA9E8),
            softColor = Color(0xFFE4F4FF),
            requiredStars = 0,
            gameIds = listOf("calcul-rapide", "calcul-ecole", "pourcentages")
        ),
        WorldDef(
            id = "savoirs",
            mode = "adultes",
            name = "Savoirs pratiques",
            shortTitle = "Pratique",
            categoryTag = "Vie active",
            iconKey = "practical",
            accentColor = Color(0xFF4CB782),
            softColor = Color(0xFFE1F7EC),
            requiredStars = 0,
            gameIds = listOf("savoirs-metiers", "savoirs-numerique", "savoirs-vie", "savoirs-gestion", "savoirs-travail"),
            note = "Des définitions simples pour comprendre le monde du travail, le numérique, la santé et la vie courante."
        ),
        WorldDef(
            id = "langues-adultes",
            mode = "adultes",
            name = "Centre des langues",
            shortTitle = "Langues",
            categoryTag = "Langues",
            iconKey = "globe",
            accentColor = Color(0xFF4ECDC4),
            softColor = Color(0xFFDFF7F5),
            requiredStars = 0,
            gameIds = listOf("lang-anglais", "lang-espagnol", "lang-allemand"),
            note = "Vocabulaire courant, voyage, santé et vie professionnelle en anglais, espagnol et allemand."
        ),
        WorldDef(
            id = "logique",
            mode = "adultes",
            name = "La logique",
            shortTitle = "Logique",
            categoryTag = "Logique",
            iconKey = "logic",
            accentColor = Color(0xFF7B61FF),
            softColor = Color(0xFFEEEAFF),
            requiredStars = 3,
            gameIds = listOf("suite-logique", "raisonnement-logique", "intrus")
        ),
        WorldDef(
            id = "culture",
            mode = "adultes",
            name = "Culture et langue",
            shortTitle = "Culture",
            categoryTag = "Culture",
            iconKey = "culture",
            accentColor = Color(0xFFE0786B),
            softColor = Color(0xFFFFECEA),
            requiredStars = 6,
            gameIds = listOf(
                "quiz-culture", "culture-histoire", "culture-geo",
                "culture-sciences", "culture-lettres", "culture-institutions",
                "orthographe", "vocabulaire"
            )
        )
    )

    val allWorlds: List<WorldDef> = worldsEnfants + worldsAdultes

    val games: Map<String, GameDef> = listOf(
        // Enfants
        GameDef("ramasser", "Ramasse les pommes", "Ramasse le bon nombre de pommes.", "Compter jusqu’à 10", "chiffres", "enfants", "apple"),
        GameDef("manquant", "Le chiffre manquant", "Trouve le nombre qui manque dans la suite.", "Suites de nombres", "chiffres", "enfants", "numbers"),
        GameDef("addition", "Petites additions", "Additionne les pommes et les nombres.", "Additions", "chiffres", "enfants", "plus"),
        GameDef("soustraire", "Il en reste combien ?", "Retire ce qui est mangé ou pris.", "Soustractions", "chiffres", "enfants", "minus"),
        GameDef("comparer", "Qui est le plus grand ?", "Compare les groupes et les nombres.", "Comparer les nombres", "chiffres", "enfants", "compare"),
        GameDef("associer", "La lettre et l’image", "Trouve l’image avec la bonne lettre.", "Reconnaître les lettres", "lettres", "enfants", "letters"),
        GameDef("lire-mot", "Lis le mot", "Lis le mot écrit et trouve l’image.", "Lire des mots", "lettres", "enfants", "book"),
        GameDef("former-mot", "Forme le mot", "Remets les lettres dans le bon ordre.", "Former des mots", "lettres", "enfants", "puzzle"),
        GameDef("cri", "Qui fait ce cri ?", "Écoute le cri et trouve l’animal.", "Les cris des animaux", "animaux", "enfants", "animals"),
        GameDef("nourrir", "Au repas !", "Trouve ce que mange chaque animal.", "Le repas des animaux", "animaux", "enfants", "food"),
        GameDef("mots-anglais", "Les mots en anglais", "Couleurs, animaux et nombres en anglais.", "Mots en anglais", "langues", "enfants", "languages"),
        GameDef("mots-espagnol", "Les mots en espagnol", "Couleurs, animaux et nombres en espagnol.", "Mots en espagnol", "langues", "enfants", "languages"),
        GameDef("espace-planetes", "Le système solaire", "Les planètes, le Soleil et la Lune.", "Le système solaire", "espace", "enfants", "space"),
        GameDef("espace-corps", "Mon corps et mes sens", "Les sens et les organes du corps.", "Mon corps", "espace", "enfants", "heart"),
        GameDef("espace-nature", "Saisons et animaux", "Les saisons, les animaux et la nature.", "Saisons et animaux", "espace", "enfants", "leaf"),
        GameDef("ville-metiers", "Les métiers de la ville", "Qui fait quoi dans la ville ?", "Les métiers", "ville", "enfants", "work"),
        GameDef("ville-transports", "Les transports", "Quel moyen de transport pour quel usage ?", "Les transports", "ville", "enfants", "train"),
        GameDef("ville-lieux", "Les lieux de la ville", "Où acheter, emprunter ou envoyer ?", "Les lieux de la ville", "ville", "enfants", "city"),
        GameDef("village-capitales", "Capitales d’Afrique", "Retrouve la capitale de chaque pays.", "Capitales d’Afrique", "village", "enfants", "africa"),
        GameDef("village-nature", "Afrique : animaux et paysages", "Animaux, fleuves et montagnes d’Afrique.", "Nature d’Afrique", "village", "enfants", "leaf"),

        // Grandes personnes
        GameDef("calcul-rapide", "Calcul rapide", "Additions, multiplications, divisions.", "Calcul mental", "calcul", "adultes", "bolt"),
        GameDef("calcul-ecole", "Calcul de l’école", "Divisions, fractions, décimaux, priorités.", "Calcul écrit", "calcul", "adultes", "calc"),
        GameDef("pourcentages", "Pourcentages", "Remises, hausses et proportions.", "Pourcentages", "calcul", "adultes", "chart"),
        GameDef("suite-logique", "Suites logiques", "Suites numériques et raisonnements.", "Raisonnement logique", "logique", "adultes", "logic"),
        GameDef("raisonnement-logique", "Raisonnement", "Analogies, syllogismes et déductions.", "Raisonnement", "logique", "adultes", "bulb"),
        GameDef("intrus", "L’intrus", "Trouve celui qui ne va pas avec les autres.", "Classer et comparer", "logique", "adultes", "search"),
        GameDef("quiz-culture", "Quiz culture générale", "Géographie, sciences, histoire.", "Culture générale", "culture", "adultes", "globe"),
        GameDef("culture-histoire", "Histoire", "Dates, événements et personnages clés.", "Histoire générale", "culture", "adultes", "history"),
        GameDef("culture-geo", "Géographie du monde", "Capitales, fleuves, sommets et pays.", "Géographie", "culture", "adultes", "africa"),
        GameDef("culture-sciences", "Sciences", "Corps humain, chimie, physique et unités.", "Sciences", "culture", "adultes", "science"),
        GameDef("culture-lettres", "Littérature et arts", "Auteurs, œuvres et peintres.", "Littérature et arts", "culture", "adultes", "book"),
        GameDef("culture-institutions", "Institutions et économie", "ONU, FMI, OMS, inflation, PIB.", "Institutions", "culture", "adultes", "city"),
        GameDef("orthographe", "Bien écrire", "Repère la bonne orthographe et grammaire.", "Orthographe", "culture", "adultes", "edit"),
        GameDef("vocabulaire", "Synonymes et contraires", "Trouve le synonyme ou le contraire.", "Vocabulaire", "culture", "adultes", "swap"),
        GameDef("savoirs-metiers", "Métiers et entreprise", "Gérant, marketeur, comptable… qui fait quoi ?", "Connaître les métiers", "savoirs", "adultes", "work"),
        GameDef("savoirs-numerique", "Numérique", "Ordinateur, logiciel, cybersécurité, cloud…", "Culture numérique", "savoirs", "adultes", "computer"),
        GameDef("savoirs-vie", "Santé et vie courante", "Médecin, vaccin, mutuelle, habitat…", "Santé et vie courante", "savoirs", "adultes", "heart"),
        GameDef("savoirs-gestion", "Gestion et affaires", "Facture, bilan, TVA, trésorerie, budget.", "Gestion d’entreprise", "savoirs", "adultes", "chart"),
        GameDef("savoirs-travail", "Emploi et formation", "CV, contrat, entretien, diplômes, RH.", "Emploi et formation", "savoirs", "adultes", "practical"),
        GameDef("lang-anglais", "Vocabulaire anglais", "Vocabulaire courant et pro, dans les deux sens.", "Vocabulaire anglais de base", "langues-adultes", "adultes", "languages"),
        GameDef("lang-espagnol", "Vocabulaire espagnol", "Vocabulaire courant et pro, dans les deux sens.", "Vocabulaire espagnol de base", "langues-adultes", "adultes", "languages"),
        GameDef("lang-allemand", "Vocabulaire allemand", "Vocabulaire courant et pro, dans les deux sens.", "Vocabulaire allemand de base", "langues-adultes", "adultes", "languages")
    ).associateBy { it.id }

    private fun bestStars(stages: Map<String, StageProgress>, gameId: String): Int =
        stages[gameId]?.stars ?: 0

    val badges: List<BadgeDef> = listOf(
        BadgeDef("premier-pas", "Premier pas", "Termine ta toute première étape.", "steps", Color(0xFF7B61FF), null) { _, s ->
            s.values.any { it.completed }
        },
        BadgeDef("sans-faute", "Sans faute", "Réussis une manche avec 0 erreur.", "perfect", Color(0xFF4CB782), null) { _, s ->
            s.values.any { it.perfect }
        },
        BadgeDef("etoile", "Étoile brillante", "Cumule au moins 10 étoiles.", "star", Color(0xFFFFC83D), null) { p, _ ->
            p.totalStars >= 10
        },
        BadgeDef("explorateur", "Explorateur", "Visite 3 mondes différents.", "compass", Color(0xFF4ECDC4), null) { p, _ ->
            p.visitedWorlds.size >= 3
        },
        BadgeDef("petit-compteur", "Petit compteur", "3 étoiles à Ramasse les pommes.", "apple", Color(0xFFFF8A5B), "enfants") { _, s ->
            bestStars(s, "ramasser") >= 3
        },
        BadgeDef("lecteur", "Lecteur en herbe", "3 étoiles en lecture ou formation de mots.", "book", Color(0xFF4CB782), "enfants") { _, s ->
            bestStars(s, "lire-mot") >= 3 || bestStars(s, "former-mot") >= 3
        },
        BadgeDef("ami-animaux", "Ami des animaux", "2 étoiles aux deux jeux d’animaux.", "animals", Color(0xFFF5B841), "enfants") { _, s ->
            bestStars(s, "cri") >= 2 && bestStars(s, "nourrir") >= 2
        },
        BadgeDef("petit-linguiste", "Petit linguiste", "3 étoiles en anglais ou espagnol enfant.", "languages", Color(0xFFFF6F91), "enfants") { _, s ->
            bestStars(s, "mots-anglais") >= 3 || bestStars(s, "mots-espagnol") >= 3
        },
        BadgeDef("petit-curieux", "Petit curieux", "3 étoiles dans Espace, Ville ou Afrique.", "space", Color(0xFF7B61FF), "enfants") { _, s ->
            listOf("espace-planetes", "ville-metiers", "village-capitales").any { bestStars(s, it) >= 3 }
        },
        BadgeDef("esprit-vif", "Esprit vif", "Brille en calcul rapide et pourcentages.", "bolt", Color(0xFF4BA9E8), "adultes") { _, s ->
            bestStars(s, "calcul-rapide") >= 3 && bestStars(s, "pourcentages") >= 2
        },
        BadgeDef("logicien", "Logicien", "3 étoiles en suites logiques ou intrus.", "logic", Color(0xFF7B61FF), "adultes") { _, s ->
            bestStars(s, "suite-logique") >= 3 || bestStars(s, "intrus") >= 3
        },
        BadgeDef("culture-generale", "Culture générale", "3 étoiles au quiz culture générale.", "globe", Color(0xFFE0786B), "adultes") { _, s ->
            bestStars(s, "quiz-culture") >= 3
        },
        BadgeDef("bien-ecrit", "Bien écrit", "3 étoiles en orthographe ou vocabulaire.", "edit", Color(0xFFFF6F91), "adultes") { _, s ->
            bestStars(s, "orthographe") >= 3 || bestStars(s, "vocabulaire") >= 3
        },
        BadgeDef("polyglotte", "Polyglotte", "3 étoiles en anglais, espagnol et allemand.", "languages", Color(0xFF4ECDC4), "adultes") { _, s ->
            bestStars(s, "lang-anglais") >= 3 && bestStars(s, "lang-espagnol") >= 3 && bestStars(s, "lang-allemand") >= 3
        },
        BadgeDef("savant", "Savant pratique", "3 étoiles en métiers, numérique et vie.", "practical", Color(0xFF4CB782), "adultes") { _, s ->
            listOf("savoirs-metiers", "savoirs-numerique", "savoirs-vie").all { bestStars(s, it) >= 3 }
        }
    )

    fun worldsForMode(mode: String): List<WorldDef> =
        if (mode == "adultes") worldsAdultes else worldsEnfants

    fun starsForMode(mode: String, stages: Map<String, StageProgress>): Int {
        val validIds = worldsForMode(mode).flatMap { it.gameIds }.toSet()
        return stages.filterKeys { it in validIds }.values.sumOf { it.stars }
    }

    fun isWorldUnlocked(world: WorldDef, stages: Map<String, StageProgress>): Boolean {
        return starsForMode(world.mode, stages) >= world.requiredStars
    }

    fun isStageUnlocked(gameId: String, stages: Map<String, StageProgress>): Boolean {
        val game = games[gameId] ?: return false
        val world = allWorlds.find { it.id == game.worldId } ?: return false
        if (!isWorldUnlocked(world, stages)) return false
        val idx = world.gameIds.indexOf(gameId)
        if (idx <= 0) return true
        val prevId = world.gameIds[idx - 1]
        return stages[prevId]?.completed == true
    }

    fun nextRecommendedGameId(mode: String, stages: Map<String, StageProgress>): String {
        val worlds = worldsForMode(mode)
        for (world in worlds) {
            if (!isWorldUnlocked(world, stages)) continue
            for (gid in world.gameIds) {
                if (stages[gid]?.completed != true) return gid
            }
        }
        return worlds.first().gameIds.first()
    }

    fun nextGameInWorld(currentGameId: String): String? {
        val game = games[currentGameId] ?: return null
        val world = allWorlds.find { it.id == game.worldId } ?: return null
        val idx = world.gameIds.indexOf(currentGameId)
        return if (idx in 0 until world.gameIds.lastIndex) world.gameIds[idx + 1] else null
    }
}
