package com.example.game

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

data class ChoiceOption(
    val label: String,
    val symbol: String = "",
    val appleCount: Int? = null,
    val isCorrect: Boolean
)

sealed interface QuestionVisual {
    data object None : QuestionVisual
    data class Sequence(val items: List<String>, val missingIndex: Int) : QuestionVisual
    data class AdditionApples(val left: Int, val right: Int) : QuestionVisual
    data class SubtractionApples(val total: Int, val eaten: Int) : QuestionVisual
    data class AppleGroup(val count: Int) : QuestionVisual
    data class BigLetter(val upper: String, val lower: String) : QuestionVisual
    data class BigWord(val word: String) : QuestionVisual
    data class BigCry(val cry: String) : QuestionVisual
    data class BigSymbol(val symbol: String) : QuestionVisual
    data class DefinitionQuote(val text: String) : QuestionVisual
}

data class LetterTile(
    val id: Int,
    val ch: Char,
    val used: Boolean = false
)

sealed interface GameQuestion {
    val prompt: String
    val speakText: String
    val speakLang: String
    val praise: String

    data class MultipleChoice(
        override val prompt: String,
        override val speakText: String,
        override val speakLang: String = "fr-FR",
        override val praise: String = "Bravo !",
        val visual: QuestionVisual = QuestionVisual.None,
        val options: List<ChoiceOption>,
        val wideLayout: Boolean = false
    ) : GameQuestion

    data class CollectApples(
        override val prompt: String,
        override val speakText: String,
        override val speakLang: String = "fr-FR",
        override val praise: String = "Super récolte !",
        val targetCount: Int,
        val totalApples: Int
    ) : GameQuestion

    data class SpellWord(
        override val prompt: String,
        override val speakText: String,
        override val speakLang: String = "fr-FR",
        override val praise: String,
        val word: String,
        val symbol: String,
        val tiles: List<LetterTile>
    ) : GameQuestion
}

class QuestionEngine {
    private val seenKeys = mutableMapOf<String, MutableSet<String>>()

    fun nextQuestion(gameId: String, level: Int): GameQuestion {
        val seen = seenKeys.getOrPut(gameId) { mutableSetOf() }
        var generated: GameQuestion? = null
        repeat(45) {
            val candidate = generateRaw(gameId, level.coerceIn(1, 8))
            val key = buildKey(candidate)
            if (seen.add(key)) return candidate
            generated = candidate
        }
        seen.clear()
        return generated ?: generateRaw(gameId, level.coerceIn(1, 8))
    }

    private fun buildKey(q: GameQuestion): String = when (q) {
        is GameQuestion.MultipleChoice -> "${q.prompt}|${q.visual}|${q.options.joinToString(",") { it.label }}"
        is GameQuestion.CollectApples -> "${q.prompt}|${q.targetCount}|${q.totalApples}"
        is GameQuestion.SpellWord -> "${q.prompt}|${q.word}"
    }

    private fun rnd(min: Int, max: Int): Int =
        if (max <= min) min else Random.nextInt(min, max + 1)

    private fun distractors(ans: Int, count: Int, spread: Int, minVal: Int = 0): List<Int> {
        val set = linkedSetOf<Int>()
        var tries = 0
        while (set.size < count && tries++ < 300) {
            val delta = rnd(1, maxOf(1, spread)) * if (Random.nextBoolean()) 1 else -1
            val candidate = ans + delta
            if (candidate >= minVal && candidate != ans) set.add(candidate)
        }
        var k = 1
        while (set.size < count) {
            val candidate = ans + k++
            if (candidate >= minVal && candidate != ans) set.add(candidate)
        }
        return set.take(count)
    }

    private fun numOptions(ans: Int, count: Int, spread: Int, minVal: Int = 0): List<ChoiceOption> {
        val all = (listOf(ans) + distractors(ans, count - 1, spread, minVal)).shuffled()
        return all.map { ChoiceOption(label = it.toString(), isCorrect = it == ans) }
    }

    private fun textOptions(ans: String, wrongs: List<String>): List<ChoiceOption> {
        val all = (listOf(ans) + wrongs).shuffled()
        return all.map { ChoiceOption(label = it, isCorrect = it == ans) }
    }

    private fun wordMaxLen(lvl: Int): Int = listOf(4, 4, 5, 5, 6, 7, 8, 9)[(lvl - 1).coerceIn(0, 7)]

    private fun generateRaw(gid: String, lvl: Int): GameQuestion = when (gid) {
        "ramasser" -> {
            val lo = when { lvl <= 2 -> 2; lvl <= 4 -> 3; lvl <= 6 -> 5; else -> 7 }
            val hi = when { lvl <= 2 -> 5; lvl <= 4 -> 8; lvl <= 6 -> 10; else -> 12 }
            val target = rnd(lo, hi)
            val total = target + rnd(2, if (lvl >= 5) 5 else 4)
            val plural = if (target > 1) "s" else ""
            GameQuestion.CollectApples(
                prompt = "Ramasse $target pomme$plural puis valide !",
                speakText = "Ramasse $target pomme$plural, puis valide.",
                targetCount = target,
                totalApples = total
            )
        }
        "manquant" -> {
            val (mx, stMin, stMax) = when {
                lvl <= 2 -> Triple(10, 1, 1)
                lvl <= 4 -> Triple(20, 1, 2)
                lvl <= 6 -> Triple(50, 2, 5)
                else -> Triple(100, 3, 10)
            }
            val step = rnd(stMin, stMax)
            val dir = if (lvl >= 5 && Random.nextBoolean()) -1 else 1
            val start = if (dir == 1) rnd(1, maxOf(2, mx - 3 * step)) else rnd(3 * step + 1, mx)
            val seq = (0..3).map { start + dir * it * step }
            val missingIdx = rnd(0, 3)
            val ans = seq[missingIdx]
            GameQuestion.MultipleChoice(
                prompt = "Quel nombre manque dans la suite ?",
                speakText = "Quel nombre manque dans la suite ?",
                visual = QuestionVisual.Sequence(seq.map { it.toString() }, missingIdx),
                options = numOptions(ans, if (lvl >= 5) 4 else 3, maxOf(2, step), 1)
            )
        }
        "addition" -> {
            if (lvl <= 4) {
                val maxTotal = if (lvl <= 2) 10 else 16
                val a = rnd(1, maxTotal - 1)
                val b = rnd(1, maxTotal - a)
                GameQuestion.MultipleChoice(
                    prompt = "Combien de pommes en tout ?",
                    speakText = "Combien de pommes en tout ?",
                    visual = QuestionVisual.AdditionApples(a, b),
                    options = numOptions(a + b, 3, 3, 1)
                )
            } else {
                val big = lvl >= 7
                val a = if (big) rnd(20, 99) else rnd(10, 60)
                val b = if (big) rnd(10, 99) else rnd(5, 30)
                GameQuestion.MultipleChoice(
                    prompt = "Combien font $a + $b ?",
                    speakText = "Combien font $a plus $b ?",
                    options = numOptions(a + b, 3, if (big) 9 else 6, 1)
                )
            }
        }
        "soustraire" -> {
            if (lvl <= 3) {
                val total = rnd(3, 10)
                val eaten = rnd(1, total - 1)
                val txt = "Il y a $total pommes. Tu en manges $eaten. Combien il en reste ?"
                GameQuestion.MultipleChoice(
                    prompt = txt,
                    speakText = txt,
                    visual = QuestionVisual.SubtractionApples(total, eaten),
                    options = numOptions(total - eaten, 3, 2, 0)
                )
            } else {
                val big = lvl >= 7
                val a = if (big) rnd(50, 100) else rnd(10, 50)
                val b = if (big) rnd(10, minOf(50, a - 10)) else rnd(2, maxOf(3, a / 2))
                val txt = "Combien font $a moins $b ?"
                GameQuestion.MultipleChoice(
                    prompt = txt,
                    speakText = txt,
                    options = numOptions(a - b, 3, if (big) 8 else 5, 0)
                )
            }
        }
        "comparer" -> {
            if (lvl <= 3) {
                val m = if (lvl <= 2) 5 else 8
                val x = rnd(1, m)
                var y = rnd(1, m)
                while (y == x) y = rnd(1, m)
                GameQuestion.MultipleChoice(
                    prompt = "Touche le groupe qui a le plus de pommes.",
                    speakText = "Touche le groupe qui a le plus de pommes.",
                    wideLayout = true,
                    options = listOf(
                        ChoiceOption("$x pommes", appleCount = x, isCorrect = x > y),
                        ChoiceOption("$y pommes", appleCount = y, isCorrect = y > x)
                    ).shuffled()
                )
            } else {
                val lo = when { lvl == 4 -> 1; lvl <= 6 -> 10; else -> 50 }
                val hi = when { lvl == 4 -> 30; lvl <= 6 -> 99; else -> 100 }
                val set = linkedSetOf<Int>()
                while (set.size < 3) set.add(rnd(lo, hi))
                val mx = set.max()
                GameQuestion.MultipleChoice(
                    prompt = "Quel est le plus grand nombre ?",
                    speakText = "Quel est le plus grand nombre ?",
                    options = set.shuffled().map { ChoiceOption(it.toString(), isCorrect = it == mx) }
                )
            }
        }
        "associer" -> {
            val endMode = lvl >= 5
            val pool = QuestionBanks.wordImages.filter { it.word.first() in 'a'..'z' }
            val keyOf: (WordImageItem) -> String = { item ->
                (if (endMode) item.word.last() else item.word.first()).uppercase()
            }
            val target = pool.random()
            val key = keyOf(target)
            val others = pool.filter { keyOf(it) != key }.shuffled().take(2)
            val prompt = if (endMode) "Quelle image finit par la lettre $key ?" else "Quelle image commence par la lettre $key ?"
            GameQuestion.MultipleChoice(
                prompt = prompt,
                speakText = prompt,
                praise = if (endMode) "Bravo ! ${target.word} finit par $key !" else "Bravo ! ${target.word} commence par $key !",
                visual = QuestionVisual.BigLetter(key, key.lowercase()),
                options = (listOf(target) + others).shuffled().map {
                    ChoiceOption(label = it.word, symbol = it.symbol, isCorrect = it == target)
                }
            )
        }
        "lire-mot" -> {
            val pool = QuestionBanks.wordImages.filter { it.word.length <= wordMaxLen(lvl) }
            val target = pool.random()
            val count = if (lvl >= 5) 4 else 3
            val others = QuestionBanks.wordImages.filter { it != target }.shuffled().take(count - 1)
            GameQuestion.MultipleChoice(
                prompt = "Quelle image correspond à ce mot ?",
                speakText = "Quelle image correspond à ce mot ?",
                praise = "Bravo ! Tu sais lire le mot ${target.word} !",
                visual = QuestionVisual.BigWord(target.word),
                options = (listOf(target) + others).shuffled().map {
                    ChoiceOption(label = "", symbol = it.symbol, isCorrect = it == target)
                }
            )
        }
        "former-mot" -> {
            val pool = QuestionBanks.wordImages.filter { it.word.length <= wordMaxLen(lvl) }
            val target = pool.random()
            val extraCount = if (lvl >= 5) 3 else 2
            val extras = ('a'..'z').filter { it !in target.word }.shuffled().take(extraCount)
            val tiles = (target.word.toList() + extras).shuffled().mapIndexed { idx, ch -> LetterTile(idx, ch) }
            GameQuestion.SpellWord(
                prompt = "Forme le mot en touchant les lettres.",
                speakText = "Forme le mot ${target.word}.",
                praise = "Bravo ! C’est « ${target.word} » !",
                word = target.word,
                symbol = target.symbol,
                tiles = tiles
            )
        }
        "cri" -> {
            val target = QuestionBanks.animalCries.random()
            val count = if (lvl >= 5) 4 else 3
            val others = QuestionBanks.animalCries.filter { it != target }.shuffled().take(count - 1)
            GameQuestion.MultipleChoice(
                prompt = "Qui fait ce cri ?",
                speakText = "Écoute bien. ${target.cry} Qui fait ce cri ?",
                praise = "Bravo ! C’est ${target.articleName} !",
                visual = QuestionVisual.BigCry(target.cry),
                options = (listOf(target) + others).shuffled().map {
                    ChoiceOption(label = it.animal, symbol = it.symbol, isCorrect = it == target)
                }
            )
        }
        "nourrir" -> {
            val target = QuestionBanks.animalMeals.random()
            val count = if (lvl >= 5) 4 else 3
            val others = QuestionBanks.animalMeals.filter { it != target }.shuffled().take(count - 1)
            GameQuestion.MultipleChoice(
                prompt = "Que mange ${target.articleName} ?",
                speakText = "Que mange ${target.articleName} ?",
                visual = QuestionVisual.BigSymbol(target.symbol),
                options = (listOf(target) + others).shuffled().map {
                    ChoiceOption(label = it.food, symbol = it.foodSymbol, isCorrect = it == target)
                }
            )
        }
        "mots-anglais", "mots-espagnol", "lang-anglais", "lang-espagnol", "lang-allemand" -> makeLanguageQuestion(gid, lvl)
        "espace-planetes", "espace-corps", "espace-nature",
        "ville-metiers", "ville-transports", "ville-lieux",
        "village-capitales", "village-nature" -> makeKidQuizQuestion(gid, lvl)
        "savoirs-metiers", "savoirs-numerique", "savoirs-vie",
        "savoirs-gestion", "savoirs-travail" -> makeDefinitionQuestion(gid, lvl)
        "culture-histoire", "culture-geo", "culture-sciences",
        "culture-lettres", "culture-institutions" -> makeCultureTopicQuestion(gid, lvl)
        "calcul-rapide" -> makeCalculRapide(lvl)
        "calcul-ecole" -> makeCalculEcole(lvl)
        "pourcentages" -> makePourcentages(lvl)
        "suite-logique" -> if (lvl >= 5 && Random.nextFloat() < 0.35f) makeReasoning() else makeSuiteLogique(lvl)
        "raisonnement-logique" -> makeReasoning()
        "intrus" -> {
            val item = (if (lvl >= 5) QuestionBanks.oddOneOutAdvanced else QuestionBanks.oddOneOutBasic).random()
            GameQuestion.MultipleChoice(
                prompt = "Lequel ne va pas avec les autres ?",
                speakText = "Lequel ne va pas avec les autres ?",
                options = item.items.shuffled().map { ChoiceOption(it, isCorrect = it == item.odd) }
            )
        }
        "quiz-culture" -> {
            val q = (if (lvl >= 5) QuestionBanks.quizAdvanced else QuestionBanks.quizGeneral).random()
            GameQuestion.MultipleChoice(
                prompt = q.question,
                speakText = q.question,
                praise = "Bravo, c’est la bonne réponse !",
                options = textOptions(q.answer, q.wrong)
            )
        }
        "orthographe" -> {
            if (lvl >= 5 && Random.nextBoolean()) {
                val g = QuestionBanks.grammarItems.random()
                GameQuestion.MultipleChoice(
                    prompt = g.question,
                    speakText = g.question,
                    praise = "Bravo ! « ${g.answer} » est la bonne forme.",
                    options = textOptions(g.answer, g.wrong)
                )
            } else {
                val trio = (if (lvl >= 5) QuestionBanks.orthographeAdvanced else QuestionBanks.orthographeBasic).random()
                GameQuestion.MultipleChoice(
                    prompt = "Laquelle de ces orthographes est correcte ?",
                    speakText = "Laquelle de ces orthographes est correcte ?",
                    praise = "Bravo ! On écrit « ${trio[0]} ».",
                    options = trio.mapIndexed { idx, w -> ChoiceOption(w, isCorrect = idx == 0) }.shuffled()
                )
            }
        }
        "vocabulaire" -> {
            val v = (if (lvl >= 5) QuestionBanks.vocabAdvanced else QuestionBanks.vocabBasic).random()
            GameQuestion.MultipleChoice(
                prompt = v.question,
                speakText = v.question,
                praise = "Bravo ! ${v.answer} !",
                options = textOptions(v.answer, v.wrong)
            )
        }
        else -> makeCalculRapide(lvl)
    }

    private fun makeLanguageQuestion(gid: String, lvl: Int): GameQuestion {
        val isAdult = gid.startsWith("lang-")
        val (langName, bcp, getter) = when {
            gid.endsWith("anglais") -> Triple("anglais", "en-US", { item: LexiconItem -> item.en })
            gid.endsWith("espagnol") -> Triple("espagnol", "es-ES", { item: LexiconItem -> item.es })
            else -> Triple("allemand", "de-DE", { item: LexiconItem -> item.de })
        }
        val pool = if (isAdult) {
            QuestionBanks.lexiconAdults.filter { lvl >= 7 || it.category != "vie-pro" }
        } else {
            QuestionBanks.lexiconKids.filter {
                it.category == "couleurs" || it.category == "animaux" ||
                    (lvl >= 3 && it.category == "nombres") ||
                    (lvl >= 5 && it.category == "salutations")
            }
        }
        val target = pool.random()
        val count = if (lvl >= 5) 4 else 3
        val others = pool.filter { it != target && it.category == target.category && getter(it) != getter(target) }
            .shuffled()
            .take(count - 1)
        val toTarget = lvl <= 2 || Random.nextBoolean()

        return if (toTarget) {
            val prompt = "Comment dit-on « ${target.fr} » en $langName ?"
            val vis = when {
                target.number != null -> QuestionVisual.AppleGroup(target.number)
                target.symbol.isNotEmpty() -> QuestionVisual.BigSymbol(target.symbol)
                else -> QuestionVisual.BigWord(target.fr)
            }
            GameQuestion.MultipleChoice(
                prompt = prompt,
                speakText = prompt,
                praise = "Bravo ! On dit « ${getter(target)} ».",
                visual = vis,
                options = textOptions(getter(target), others.map(getter))
            )
        } else {
            GameQuestion.MultipleChoice(
                prompt = "Que veut dire « ${getter(target)} » en français ?",
                speakText = getter(target),
                speakLang = bcp,
                praise = "Bravo ! ${getter(target)} veut dire ${target.fr} !",
                visual = QuestionVisual.BigWord(getter(target)),
                options = textOptions(target.fr, others.map { it.fr })
            )
        }
    }

    private fun makeKidQuizQuestion(gid: String, lvl: Int): GameQuestion {
        val topic = when (gid) {
            "espace-planetes" -> "espace"
            "espace-corps" -> "corps"
            "espace-nature" -> "nature"
            "ville-metiers" -> "metiers"
            "ville-transports" -> "transports"
            "ville-lieux" -> "lieux"
            "village-capitales" -> "capitales"
            else -> "nature-afrique"
        }
        val item = QuestionBanks.kidQuizzes.filter { it.topic == topic }.random()
        val count = if (lvl >= 5) 4 else 3
        return GameQuestion.MultipleChoice(
            prompt = item.question,
            speakText = item.question,
            praise = "Bravo ! La bonne réponse : ${item.answer}.",
            options = textOptions(item.answer, item.wrong.take(count - 1))
        )
    }

    private fun makeDefinitionQuestion(gid: String, lvl: Int): GameQuestion {
        val topic = gid.removePrefix("savoirs-")
        val pool = QuestionBanks.definitions.filter { it.topic == topic }
        val target = pool.random()
        val count = if (lvl >= 5) 4 else 3
        return if (!(lvl >= 5 && Random.nextBoolean())) {
            val others = pool.filter { it != target && it.term !in target.near }.shuffled().take(count - 1).map { it.answer }
            GameQuestion.MultipleChoice(
                prompt = target.question,
                speakText = target.question,
                praise = "Bravo ! Tu connais bien « ${target.term} ».",
                options = textOptions(target.answer, others)
            )
        } else {
            val others = pool.filter { it != target }.shuffled().take(count - 1).map { it.term }
            GameQuestion.MultipleChoice(
                prompt = "Quel mot correspond à cette définition ?",
                speakText = "Quel mot correspond à cette définition ?",
                praise = "Bravo ! C’est « ${target.term} ».",
                visual = QuestionVisual.DefinitionQuote(target.answer),
                options = textOptions(target.term, others)
            )
        }
    }

    private fun makeCultureTopicQuestion(gid: String, lvl: Int): GameQuestion {
        val topic = gid.removePrefix("culture-")
        val item = QuestionBanks.cultureByTopic.filter { it.topic == topic }.random()
        val count = if (lvl >= 5) 4 else 3
        return GameQuestion.MultipleChoice(
            prompt = item.question,
            speakText = item.question,
            praise = "Bravo ! La bonne réponse : ${item.answer}.",
            options = textOptions(item.answer, item.wrong.take(count - 1))
        )
    }

    private fun makeCalculRapide(lvl: Int): GameQuestion {
        if (lvl <= 4) {
            return if (lvl <= 2) {
                if (Random.nextBoolean()) {
                    val a = rnd(10, 99); val b = rnd(10, 99); val ans = a + b
                    GameQuestion.MultipleChoice("Combien font $a + $b ?", "Combien font $a plus $b ?", options = numOptions(ans, 4, maxOf(4, ans / 8)))
                } else {
                    val a = rnd(20, 99); val b = rnd(10, a - 1); val ans = a - b
                    GameQuestion.MultipleChoice("Combien font $a − $b ?", "Combien font $a moins $b ?", options = numOptions(ans, 4, maxOf(4, ans / 8)))
                }
            } else {
                val a = rnd(3, if (lvl == 3) 9 else 12); val b = rnd(3, 12); val ans = a * b
                GameQuestion.MultipleChoice("Combien font $a × $b ?", "Combien font $a fois $b ?", options = numOptions(ans, 4, maxOf(4, ans / 8)))
            }
        }
        val kind = when (lvl) {
            5 -> listOf("add3", "sub3", "mul21", "div21").random()
            6 -> listOf("mul22", "div22", "carre").random()
            7 -> listOf("mul31", "ordre", "carre").random()
            else -> listOf("ordre", "racine", "frac", "puiss").random()
        }
        return when (kind) {
            "add3" -> { val a = rnd(100, 999); val b = rnd(100, 999); GameQuestion.MultipleChoice("Combien font $a + $b ?", "Combien font $a plus $b ?", options = numOptions(a + b, 4, 60)) }
            "sub3" -> { val a = rnd(300, 999); val b = rnd(100, a - 1); GameQuestion.MultipleChoice("Combien font $a − $b ?", "Combien font $a moins $b ?", options = numOptions(a - b, 4, 50)) }
            "mul21" -> { val a = rnd(12, 99); val b = rnd(6, 9); GameQuestion.MultipleChoice("Combien font $a × $b ?", "Combien font $a fois $b ?", options = numOptions(a * b, 4, 25)) }
            "div21" -> { val b = rnd(6, 12); val q = rnd(12, 40); GameQuestion.MultipleChoice("Combien font ${b * q} ÷ $b ?", "Combien font ${b * q} divisé par $b ?", options = numOptions(q, 4, 4)) }
            "mul22" -> { val a = rnd(11, 39); val b = rnd(11, 29); GameQuestion.MultipleChoice("Combien font $a × $b ?", "Combien font $a fois $b ?", options = numOptions(a * b, 4, 80)) }
            "div22" -> { val b = rnd(11, 25); val q = rnd(11, 40); GameQuestion.MultipleChoice("Combien font ${b * q} ÷ $b ?", "Combien font ${b * q} divisé par $b ?", options = numOptions(q, 4, 5)) }
            "carre" -> { val n = rnd(12, 30); GameQuestion.MultipleChoice("Combien font $n² ?", "Combien font $n au carré ?", options = numOptions(n * n, 4, 30)) }
            "mul31" -> { val a = rnd(100, 999); val b = rnd(3, 9); GameQuestion.MultipleChoice("Combien font $a × $b ?", "Combien font $a fois $b ?", options = numOptions(a * b, 4, 150)) }
            "ordre" -> { val a = rnd(11, 19); val b = rnd(11, 19); val c = rnd(2, 9); val d = rnd(2, 9); GameQuestion.MultipleChoice("Combien font $a × $b − $c × $d ?", "Combien font $a fois $b moins $c fois $d ?", options = numOptions(a * b - c * d, 4, 15)) }
            "racine" -> { val n = rnd(12, 40); GameQuestion.MultipleChoice("Combien vaut la racine carrée de ${n * n} ?", "Combien vaut la racine carrée de ${n * n} ?", options = numOptions(n, 4, 4)) }
            "frac" -> { val d = listOf(4, 5, 8, 10).random(); val num = rnd(1, d - 1); val n = d * rnd(10, 60); GameQuestion.MultipleChoice("Combien font $num/$d de $n ?", "Combien font $num sur $d de $n ?", options = numOptions(n * num / d, 4, 12)) }
            else -> { val n = rnd(5, 10); val ans = 1 shl n; GameQuestion.MultipleChoice("Combien font 2 puissance $n ?", "Combien font 2 puissance $n ?", options = numOptions(ans, 4, 60)) }
        }
    }

    private fun gcd(a: Int, b: Int): Int = if (b == 0) abs(a) else gcd(b, a % b)

    private fun fracStr(p: Int, q: Int): String {
        val g = maxOf(1, gcd(p, q))
        val rn = p / g
        val rd = q / g
        return if (rd == 1) rn.toString() else "$rn/$rd"
    }

    private fun makeCalculEcole(lvl: Int): GameQuestion {
        val big = lvl >= 7
        return when (listOf("div", "priorites", "pgcd", "regle", "moyenne", "frac").random()) {
            "div" -> {
                val b = rnd(3, if (big) 19 else 12)
                val q = rnd(if (big) 20 else 6, if (big) 120 else 40)
                val r = rnd(0, b - 1)
                val a = b * q + r
                if (Random.nextBoolean()) {
                    GameQuestion.MultipleChoice("Quel est le quotient de $a par $b ?", "Quel est le quotient de $a par $b ?", options = numOptions(q, 4, 4, 0))
                } else {
                    GameQuestion.MultipleChoice("Quel est le reste de la division de $a par $b ?", "Quel est le reste de la division de $a par $b ?", options = numOptions(r, 4, 3, 0))
                }
            }
            "priorites" -> {
                val a = rnd(2, if (big) 30 else 12)
                val b = rnd(2, if (big) 12 else 9)
                val c = rnd(2, if (big) 9 else 6)
                val e = rnd(2, 6)
                val k = rnd(1, if (big) 16 else 9)
                val d = e * k
                val ans = a + b * c - k
                GameQuestion.MultipleChoice(
                    prompt = "Calcule : $a + $b × $c − $d ÷ $e",
                    speakText = "Calcule : $a plus $b fois $c moins $d divisé par $e",
                    praise = "Bravo, le calcul est juste !",
                    options = numOptions(ans, 4, 8, 0)
                )
            }
            "pgcd" -> {
                val (x, y) = listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 5 to 6, 3 to 7).random()
                val g = rnd(2, if (big) 12 else 8)
                GameQuestion.MultipleChoice("Quel est le PGCD de ${x * g} et ${y * g} ?", "Quel est le PGCD de ${x * g} et ${y * g} ?", options = numOptions(g, 4, 4, 1))
            }
            "regle" -> {
                val n = rnd(3, 12); val unit = rnd(20, if (big) 400 else 150) * 5
                val price = n * unit; val k = rnd(2, if (big) 20 else 12)
                val ans = unit * k
                GameQuestion.MultipleChoice(
                    prompt = "Si $n cahiers coûtent $price FCFA, combien coûtent $k cahiers ?",
                    speakText = "Si $n cahiers coûtent $price francs, combien coûtent $k cahiers ?",
                    options = numOptions(ans, 4, maxOf(50, unit), 10)
                )
            }
            "moyenne" -> {
                val m = rnd(9, 15)
                val a = rnd(6, 18); val b = rnd(6, 18); val c = rnd(6, 18)
                val d = (4 * m - (a + b + c)).coerceIn(0, 20)
                val notes = listOf(a, b, c, d)
                val avg = notes.sum() / 4
                val exactSum = avg * 4
                val adjustedD = (d + (exactSum - notes.sum())).coerceIn(0, 20)
                val finalNotes = listOf(a, b, c, adjustedD)
                val finalAvg = finalNotes.sum() / 4
                GameQuestion.MultipleChoice(
                    prompt = "Quelle est la moyenne des notes ${finalNotes.joinToString(", ")} ?",
                    speakText = "Quelle est la moyenne des notes ${finalNotes.joinToString(", ")} ?",
                    options = numOptions(finalAvg, 4, 3, 0)
                )
            }
            else -> {
                val k = rnd(2, if (big) 8 else 5)
                val p = rnd(2, 8); val q = rnd(p + 1, if (big) 15 else 12)
                val ans = fracStr(p, q)
                val wrongs = listOf(
                    fracStr(p + 1, q),
                    fracStr(p, q + 1),
                    fracStr(q, p),
                    fracStr(p + 2, q + 1)
                ).filter { it != ans }.distinct().take(3)
                GameQuestion.MultipleChoice(
                    prompt = "Simplifie la fraction ${p * k}/${q * k}",
                    speakText = "Simplifie la fraction ${p * k} sur ${q * k}",
                    options = textOptions(ans, wrongs)
                )
            }
        }
    }

    private fun makePourcentages(lvl: Int): GameQuestion {
        if (lvl <= 4) {
            val pct = (if (lvl <= 2) listOf(10, 50) else listOf(10, 20, 25, 50)).random()
            val base = 20 * rnd(1, if (lvl >= 4) 15 else 10)
            val ans = base * pct / 100
            return GameQuestion.MultipleChoice(
                prompt = "Combien font $pct % de $base ?",
                speakText = "Combien font $pct pour cent de $base ?",
                options = numOptions(ans, 4, maxOf(2, ans / 6), 1)
            )
        }
        return when (listOf("remise", "hausse", "part").random()) {
            "remise" -> {
                val p = rnd(4, 30) * 500
                val pct = listOf(10, 20, 25, 50).random()
                val ans = p * (100 - pct) / 100
                GameQuestion.MultipleChoice(
                    prompt = "Un article coûte $p FCFA avec une remise de $pct %. Combien paie-t-on ?",
                    speakText = "Un article coûte $p francs avec une remise de $pct pour cent. Combien paie-t-on ?",
                    options = numOptions(ans, 4, maxOf(100, ans / 8), 50)
                )
            }
            "hausse" -> {
                val n = rnd(2, 30) * 100
                val pct = listOf(10, 20, 25, 50).random()
                val ans = n * (100 + pct) / 100
                GameQuestion.MultipleChoice(
                    prompt = "Un prix de $n FCFA augmente de $pct %. Quel est le nouveau prix ?",
                    speakText = "Un prix de $n francs augmente de $pct pour cent. Quel est le nouveau prix ?",
                    options = numOptions(ans, 4, maxOf(50, ans / 8), 50)
                )
            }
            else -> {
                val total = listOf(200, 300, 400, 500, 600).random()
                val pct = listOf(10, 25, 50, 75).random()
                val ans = total * pct / 100
                GameQuestion.MultipleChoice(
                    prompt = "Sur $total visiteurs, $pct % ont acheté un billet. Combien de billets ?",
                    speakText = "Sur $total visiteurs, $pct pour cent ont acheté un billet. Combien de billets ?",
                    options = numOptions(ans, 4, maxOf(5, ans / 6), 1)
                )
            }
        }
    }

    private fun makeSuiteLogique(lvl: Int): GameQuestion {
        val seq = if (lvl <= 4) {
            when (listOf("arith", "geo2", "carres").random()) {
                "arith" -> { val a = rnd(1, 20); val d = rnd(2, 9); (0..4).map { a + it * d } }
                "geo2" -> { val a = rnd(1, 4); (0..4).map { a * (1 shl it) } }
                else -> { val n = rnd(1, 4); (0..4).map { (n + it) * (n + it) } }
            }
        } else {
            when (listOf("diff", "carre", "deux").random()) {
                "diff" -> {
                    var v = rnd(1, 10); val d = rnd(2, 5)
                    buildList { add(v); repeat(4) { i -> v += d + 2 * i; add(v) } }
                }
                "carre" -> { val n = rnd(1, 5); (0..4).map { (n + it) * (n + it) - 1 } }
                else -> {
                    val a = rnd(2, 20); val s = rnd(2, 6); val b = rnd(20, 60); val t = rnd(2, 8)
                    listOf(a, b, a + s, b + t, a + 2 * s)
                }
            }
        }
        val ans = seq[4]
        return GameQuestion.MultipleChoice(
            prompt = "Quel est le nombre suivant ?",
            speakText = "Quel est le nombre suivant ?",
            visual = QuestionVisual.Sequence(seq.take(4).map { it.toString() } + "?", 4),
            options = numOptions(ans, 4, maxOf(2, (ans / 8.0).roundToInt()), 1)
        )
    }

    private fun makeReasoning(): GameQuestion {
        val item = QuestionBanks.reasoningItems.random()
        return GameQuestion.MultipleChoice(
            prompt = item.question,
            speakText = item.question,
            praise = "Bravo, bien raisonné !",
            options = textOptions(item.answer, item.wrong)
        )
    }
}
