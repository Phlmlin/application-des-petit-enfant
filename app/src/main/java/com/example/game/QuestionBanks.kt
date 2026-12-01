package com.example.game

data class WordImageItem(val word: String, val symbol: String)
data class AnimalCryItem(val animal: String, val articleName: String, val symbol: String, val cry: String)
data class AnimalMealItem(val articleName: String, val symbol: String, val food: String, val foodSymbol: String)
data class OddOneOutItem(val items: List<String>, val odd: String)
data class QuizItem(val question: String, val answer: String, val wrong: List<String>, val topic: String = "", val symbol: String = "")
data class LexiconItem(val category: String, val fr: String, val en: String, val es: String, val de: String, val number: Int? = null, val symbol: String = "")
data class DefinitionItem(val topic: String, val term: String, val question: String, val answer: String, val near: List<String> = emptyList())

object QuestionBanks {
    val wordImages = listOf(
        WordImageItem("abeille", "🐝"), WordImageItem("banane", "🍌"), WordImageItem("chat", "🐱"),
        WordImageItem("fraise", "🍓"), WordImageItem("lion", "🦁"), WordImageItem("maison", "🏠"),
        WordImageItem("pomme", "🍎"), WordImageItem("soleil", "☀️"), WordImageItem("tortue", "🐢"),
        WordImageItem("vache", "🐄"), WordImageItem("dauphin", "🐬"), WordImageItem("girafe", "🦒"),
        WordImageItem("hibou", "🦉"), WordImageItem("nuage", "☁️"), WordImageItem("oiseau", "🐦"),
        WordImageItem("renard", "🦊"), WordImageItem("zèbre", "🦓"), WordImageItem("éléphant", "🐘"),
        WordImageItem("ballon", "⚽"), WordImageItem("poisson", "🐟"), WordImageItem("lune", "🌙"),
        WordImageItem("papillon", "🦋"), WordImageItem("bateau", "🚢"), WordImageItem("chocolat", "🍫"),
        WordImageItem("fromage", "🧀")
    )

    val animalCries = listOf(
        AnimalCryItem("vache", "la vache", "🐮", "Meuh !"),
        AnimalCryItem("chien", "le chien", "🐶", "Ouaf ouaf !"),
        AnimalCryItem("chat", "le chat", "🐱", "Miaou !"),
        AnimalCryItem("canard", "le canard", "🦆", "Coin coin !"),
        AnimalCryItem("cochon", "le cochon", "🐷", "Groin groin !"),
        AnimalCryItem("coq", "le coq", "🐓", "Cocorico !"),
        AnimalCryItem("mouton", "le mouton", "🐑", "Bêê !"),
        AnimalCryItem("lion", "le lion", "🦁", "Rrrr !")
    )

    val animalMeals = listOf(
        AnimalMealItem("le lapin", "🐰", "carotte", "🥕"),
        AnimalMealItem("le singe", "🐵", "banane", "🍌"),
        AnimalMealItem("la vache", "🐮", "herbe", "🌿"),
        AnimalMealItem("l’abeille", "🐝", "fleur", "🌸"),
        AnimalMealItem("l’ours", "🐻", "miel", "🍯"),
        AnimalMealItem("l’écureuil", "🐿️", "noisette", "🌰")
    )

    val lexiconKids = listOf(
        LexiconItem("couleurs", "rouge", "red", "rojo", "rot", symbol = "🔴"),
        LexiconItem("couleurs", "bleu", "blue", "azul", "blau", symbol = "🔵"),
        LexiconItem("couleurs", "vert", "green", "verde", "grün", symbol = "🟢"),
        LexiconItem("couleurs", "jaune", "yellow", "amarillo", "gelb", symbol = "🟡"),
        LexiconItem("couleurs", "noir", "black", "negro", "schwarz", symbol = "⚫"),
        LexiconItem("couleurs", "blanc", "white", "blanco", "weiß", symbol = "⚪"),
        LexiconItem("couleurs", "orange", "orange", "naranja", "orange", symbol = "🟠"),
        LexiconItem("couleurs", "rose", "pink", "rosa", "rosa", symbol = "🌸"),
        LexiconItem("couleurs", "marron", "brown", "marrón", "braun", symbol = "🟤"),
        LexiconItem("couleurs", "violet", "purple", "morado", "violett", symbol = "🟣"),
        LexiconItem("animaux", "chat", "cat", "gato", "Katze", symbol = "🐱"),
        LexiconItem("animaux", "chien", "dog", "perro", "Hund", symbol = "🐶"),
        LexiconItem("animaux", "vache", "cow", "vaca", "Kuh", symbol = "🐄"),
        LexiconItem("animaux", "cheval", "horse", "caballo", "Pferd", symbol = "🐴"),
        LexiconItem("animaux", "oiseau", "bird", "pájaro", "Vogel", symbol = "🐦"),
        LexiconItem("animaux", "poisson", "fish", "pez", "Fisch", symbol = "🐟"),
        LexiconItem("animaux", "lapin", "rabbit", "conejo", "Kaninchen", symbol = "🐰"),
        LexiconItem("animaux", "cochon", "pig", "cerdo", "Schwein", symbol = "🐷"),
        LexiconItem("animaux", "lion", "lion", "león", "Löwe", symbol = "🦁"),
        LexiconItem("animaux", "canard", "duck", "pato", "Ente", symbol = "🦆"),
        LexiconItem("nombres", "un", "one", "uno", "eins", number = 1),
        LexiconItem("nombres", "deux", "two", "dos", "zwei", number = 2),
        LexiconItem("nombres", "trois", "three", "tres", "drei", number = 3),
        LexiconItem("nombres", "quatre", "four", "cuatro", "vier", number = 4),
        LexiconItem("nombres", "cinq", "five", "cinco", "fünf", number = 5),
        LexiconItem("nombres", "six", "six", "seis", "sechs", number = 6),
        LexiconItem("nombres", "sept", "seven", "siete", "sieben", number = 7),
        LexiconItem("nombres", "huit", "eight", "ocho", "acht", number = 8),
        LexiconItem("nombres", "neuf", "nine", "nueve", "neun", number = 9),
        LexiconItem("nombres", "dix", "ten", "diez", "zehn", number = 10),
        LexiconItem("salutations", "bonjour", "hello", "hola", "Hallo", symbol = "👋"),
        LexiconItem("salutations", "au revoir", "goodbye", "adiós", "Auf Wiedersehen", symbol = "👋"),
        LexiconItem("salutations", "merci", "thank you", "gracias", "Danke", symbol = "🙏"),
        LexiconItem("salutations", "bonne nuit", "good night", "buenas noches", "Gute Nacht", symbol = "🌙")
    )

    val lexiconAdults = listOf(
        LexiconItem("verbes", "acheter", "to buy", "comprar", "kaufen"),
        LexiconItem("verbes", "ouvrir", "to open", "abrir", "öffnen"),
        LexiconItem("verbes", "comprendre", "to understand", "entender", "verstehen"),
        LexiconItem("verbes", "réserver", "to book", "reservar", "buchen"),
        LexiconItem("verbes", "envoyer", "to send", "enviar", "senden"),
        LexiconItem("verbes", "travailler", "to work", "trabajar", "arbeiten"),
        LexiconItem("verbes", "payer", "to pay", "pagar", "bezahlen"),
        LexiconItem("verbes", "signer", "to sign", "firmar", "unterschreiben"),
        LexiconItem("verbes", "vendre", "to sell", "vender", "verkaufen"),
        LexiconItem("expressions", "Je ne sais pas", "I don't know", "No sé", "Ich weiß nicht"),
        LexiconItem("expressions", "Excusez-moi", "excuse me", "perdone", "Entschuldigung"),
        LexiconItem("expressions", "À bientôt", "see you soon", "hasta pronto", "bis bald"),
        LexiconItem("expressions", "S’il vous plaît", "please", "por favor", "bitte"),
        LexiconItem("adjectifs", "important", "important", "importante", "wichtig"),
        LexiconItem("adjectifs", "difficile", "difficult", "difícil", "schwierig"),
        LexiconItem("adjectifs", "rapide", "fast", "rápido", "schnell"),
        LexiconItem("adjectifs", "fatigué", "tired", "cansado", "müde"),
        LexiconItem("adjectifs", "content", "happy", "contento", "glücklich"),
        LexiconItem("adjectifs", "propre", "clean", "limpio", "sauber"),
        LexiconItem("adjectifs", "cher", "expensive", "caro", "teuer"),
        LexiconItem("voyage", "aéroport", "airport", "aeropuerto", "Flughafen"),
        LexiconItem("voyage", "billet", "ticket", "billete", "Fahrkarte"),
        LexiconItem("voyage", "passeport", "passport", "pasaporte", "Reisepass"),
        LexiconItem("voyage", "gare", "train station", "estación", "Bahnhof"),
        LexiconItem("sante", "pharmacie", "pharmacy", "farmacia", "Apotheke"),
        LexiconItem("sante", "médecin", "doctor", "médico", "Arzt"),
        LexiconItem("sante", "fièvre", "fever", "fiebre", "Fieber"),
        LexiconItem("sante", "urgence", "emergency", "emergencia", "Notfall"),
        LexiconItem("vie-pro", "réunion", "meeting", "reunión", "Besprechung"),
        LexiconItem("vie-pro", "facture", "invoice", "factura", "Rechnung"),
        LexiconItem("vie-pro", "salaire", "salary", "salario", "Gehalt"),
        LexiconItem("vie-pro", "entreprise", "company", "empresa", "Unternehmen"),
        LexiconItem("vie-pro", "contrat", "contract", "contrato", "Vertrag"),
        LexiconItem("vie-pro", "client", "customer", "cliente", "Kunde"),
        LexiconItem("vie-pro", "bénéfice", "profit", "beneficio", "Gewinn")
    )

    val kidQuizzes = listOf(
        QuizItem("Quelle planète est la plus proche du Soleil ?", "Mercure", listOf("Vénus", "Mars", "la Terre"), "espace"),
        QuizItem("Quelle est la plus grosse planète du système solaire ?", "Jupiter", listOf("Saturne", "la Terre", "Mars"), "espace"),
        QuizItem("Combien de planètes compte le système solaire ?", "8", listOf("7", "9", "10"), "espace"),
        QuizItem("Quel astre éclaire la Terre pendant le jour ?", "le Soleil", listOf("la Lune", "Mars", "Vénus"), "espace"),
        QuizItem("Quel satellite tourne autour de la Terre ?", "la Lune", listOf("Mars", "le Soleil", "Vénus"), "espace"),
        QuizItem("Quelle planète est surnommée la planète rouge ?", "Mars", listOf("Vénus", "Jupiter", "Neptune"), "espace"),
        QuizItem("Combien de sens l’être humain possède-t-il ?", "5", listOf("3", "4", "6"), "corps"),
        QuizItem("Avec quel organe sent-on les odeurs ?", "le nez", listOf("l’oreille", "la bouche", "les yeux"), "corps"),
        QuizItem("Avec quel organe entend-on ?", "l’oreille", listOf("le nez", "la main", "les yeux"), "corps"),
        QuizItem("Quel organe pompe le sang dans le corps ?", "le cœur", listOf("le foie", "les poumons", "le cerveau"), "corps"),
        QuizItem("Combien de pattes a un insecte ?", "6", listOf("4", "8", "10"), "corps"),
        QuizItem("Combien de pattes a une araignée ?", "8", listOf("4", "6", "10"), "corps"),
        QuizItem("Avec quel organe voit-on ?", "les yeux", listOf("les oreilles", "le nez", "la bouche"), "corps"),
        QuizItem("Combien de saisons compte une année ?", "4", listOf("2", "3", "5"), "nature"),
        QuizItem("Quelle saison vient après le printemps ?", "l’été", listOf("l’automne", "l’hiver", "la rentrée"), "nature"),
        QuizItem("Quel animal pond des œufs ?", "la poule", listOf("la vache", "le chien", "le lapin"), "nature"),
        QuizItem("Quel est l’animal le plus rapide de la savane ?", "le guépard", listOf("le lion", "l’éléphant", "la girafe"), "nature"),
        QuizItem("Quelle est la plus haute montagne du monde ?", "l’Everest", listOf("le mont Blanc", "le Kilimandjaro", "le mont Fuji"), "nature"),
        QuizItem("Qui soigne les malades ?", "le médecin", listOf("le boulanger", "le pilote", "l’instituteur"), "metiers"),
        QuizItem("Qui fait le pain ?", "le boulanger", listOf("le coiffeur", "le facteur", "le pompier"), "metiers"),
        QuizItem("Qui éteint les incendies ?", "le pompier", listOf("le facteur", "le cuisinier", "le jardinier"), "metiers"),
        QuizItem("Qui distribue le courrier ?", "le facteur", listOf("le pompier", "le pilote", "le chauffeur"), "metiers"),
        QuizItem("Qui pilote un avion ?", "le pilote", listOf("le mécanicien", "le boulanger", "le facteur"), "metiers"),
        QuizItem("Qui répare les voitures ?", "le mécanicien", listOf("le coiffeur", "le menuisier", "le pompier"), "metiers"),
        QuizItem("Qui enseigne à l’école ?", "l’enseignant", listOf("le chauffeur", "le cuisinier", "le facteur"), "metiers"),
        QuizItem("Quel moyen de transport roule sur des rails ?", "le train", listOf("le bateau", "le vélo", "l’avion"), "transports"),
        QuizItem("Quel moyen de transport vole dans le ciel ?", "l’avion", listOf("le bus", "le bateau", "le train"), "transports"),
        QuizItem("Quel moyen de transport navigue sur l’eau ?", "le bateau", listOf("le train", "le camion", "le taxi"), "transports"),
        QuizItem("Que demande un feu rouge ?", "de s’arrêter", listOf("de passer vite", "de klaxonner", "de tourner à gauche"), "transports"),
        QuizItem("Où achète-t-on du pain ?", "à la boulangerie", listOf("à la pharmacie", "à la bibliothèque", "à la poste"), "lieux"),
        QuizItem("Où achète-t-on des médicaments ?", "à la pharmacie", listOf("à la boulangerie", "à la librairie", "à la boucherie"), "lieux"),
        QuizItem("Où emprunte-t-on des livres ?", "à la bibliothèque", listOf("à la mairie", "au marché", "à la gare"), "lieux"),
        QuizItem("Où envoie-t-on une lettre ?", "à la poste", listOf("à la mairie", "à l’école", "à la gare"), "lieux"),
        QuizItem("Quelle est la capitale du Mali ?", "Bamako", listOf("Niamey", "Dakar", "Conakry"), "capitales"),
        QuizItem("Quelle est la capitale du Cameroun ?", "Yaoundé", listOf("Douala", "Libreville", "Brazzaville"), "capitales"),
        QuizItem("Quelle est la capitale du Kenya ?", "Nairobi", listOf("Kampala", "Addis-Abeba", "Kigali"), "capitales"),
        QuizItem("Quelle est la capitale de l’Égypte ?", "Le Caire", listOf("Alexandrie", "Louxor", "Khartoum"), "capitales"),
        QuizItem("Quelle est la capitale du Maroc ?", "Rabat", listOf("Casablanca", "Marrakech", "Tunis"), "capitales"),
        QuizItem("Quelle est la capitale du Nigeria ?", "Abuja", listOf("Lagos", "Kano", "Port-Harcourt"), "capitales"),
        QuizItem("Quelle est la capitale du Ghana ?", "Accra", listOf("Kumasi", "Lomé", "Abidjan"), "capitales"),
        QuizItem("Quelle est la capitale de la RDC ?", "Kinshasa", listOf("Brazzaville", "Lubumbashi", "Goma"), "capitales"),
        QuizItem("Quelle est la capitale de l’Éthiopie ?", "Addis-Abeba", listOf("Nairobi", "Asmara", "Mogadiscio"), "capitales"),
        QuizItem("Quelle est la capitale de la Tunisie ?", "Tunis", listOf("Alger", "Rabat", "Tripoli"), "capitales"),
        QuizItem("Quel est le plus grand désert chaud d’Afrique ?", "le Sahara", listOf("le Kalahari", "le Namib", "le Danakil"), "nature-afrique"),
        QuizItem("Quel fleuve traverse l’Égypte ?", "le Nil", listOf("le Congo", "le Niger", "le Zambèze"), "nature-afrique"),
        QuizItem("Quelle est la plus haute montagne d’Afrique ?", "le Kilimandjaro", listOf("le mont Kenya", "le mont Cameroun", "le Ruwenzori"), "nature-afrique"),
        QuizItem("Quel animal a une très longue trompe ?", "l’éléphant", listOf("la girafe", "le rhinocéros", "le zèbre"), "nature-afrique"),
        QuizItem("Quel animal a des rayures noires et blanches ?", "le zèbre", listOf("la girafe", "le guépard", "l’hippopotame"), "nature-afrique"),
        QuizItem("Quel animal a un très long cou ?", "la girafe", listOf("le lion", "l’éléphant", "le buffle"), "nature-afrique"),
        QuizItem("Quelles chutes d’eau se trouvent entre la Zambie et le Zimbabwe ?", "les chutes Victoria", listOf("les chutes du Niagara", "les chutes Iguaçu", "les chutes Angel"), "nature-afrique")
    )

    val oddOneOutBasic = listOf(
        OddOneOutItem(listOf("chien", "chat", "vache", "serpent"), "serpent"),
        OddOneOutItem(listOf("carotte", "poireau", "navet", "banane"), "banane"),
        OddOneOutItem(listOf("rouge", "bleu", "vert", "rapide"), "rapide"),
        OddOneOutItem(listOf("Paris", "Londres", "Madrid", "Nil"), "Nil"),
        OddOneOutItem(listOf("Mars", "Jupiter", "Vénus", "Lune"), "Lune"),
        OddOneOutItem(listOf("triangle", "carré", "cercle", "cube"), "cube"),
        OddOneOutItem(listOf("lundi", "mardi", "janvier", "jeudi"), "janvier"),
        OddOneOutItem(listOf("avion", "train", "bateau", "pain"), "pain"),
        OddOneOutItem(listOf("Ghana", "Mali", "Japon", "Sénégal"), "Japon"),
        OddOneOutItem(listOf("pomme", "fraise", "orange", "carotte"), "carotte")
    )

    val oddOneOutAdvanced = listOf(
        OddOneOutItem(listOf("baleine", "dauphin", "requin", "phoque"), "requin"),
        OddOneOutItem(listOf("Seine", "Loire", "Amazone", "Sahara"), "Sahara"),
        OddOneOutItem(listOf("fémur", "tibia", "radius", "aorte"), "aorte"),
        OddOneOutItem(listOf("oxygène", "azote", "hélium", "eau"), "eau"),
        OddOneOutItem(listOf("cuivre", "fer", "aluminium", "bois"), "bois"),
        OddOneOutItem(listOf("11", "13", "15", "17"), "15"),
        OddOneOutItem(listOf("4", "9", "16", "20"), "20"),
        OddOneOutItem(listOf("triangle", "carré", "pentagone", "cercle"), "cercle"),
        OddOneOutItem(listOf("Molière", "Racine", "Corneille", "Descartes"), "Descartes"),
        OddOneOutItem(listOf("ampère", "volt", "ohm", "kilogramme"), "kilogramme")
    )

    val quizGeneral = listOf(
        QuizItem("Quelle est la capitale du Gabon ?", "Libreville", listOf("Franceville", "Port-Gentil", "Oyem")),
        QuizItem("Quelle est la capitale du Sénégal ?", "Dakar", listOf("Thiès", "Saint-Louis", "Ziguinchor")),
        QuizItem("Quelle est la capitale politique de la Côte d’Ivoire ?", "Yamoussoukro", listOf("Abidjan", "Bouaké", "Korhogo")),
        QuizItem("Quel est le plus long fleuve d’Afrique ?", "Le Nil", listOf("Le Niger", "Le Congo", "Le Zambèze")),
        QuizItem("Combien de côtés a un hexagone ?", "6", listOf("5", "7", "8")),
        QuizItem("Quel est le symbole chimique de l’or ?", "Au", listOf("Or", "Ag", "Fe")),
        QuizItem("Combien de jours compte une année bissextile ?", "366", listOf("365", "364", "360")),
        QuizItem("Combien d’os compte environ le squelette d’un adulte ?", "206", listOf("106", "306", "150")),
        QuizItem("Quel est le continent le plus peuplé ?", "L’Asie", listOf("L’Afrique", "L’Europe", "L’Amérique")),
        QuizItem("Quel est le plus petit pays du monde ?", "Le Vatican", listOf("Monaco", "Nauru", "Saint-Marin"))
    )

    val quizAdvanced = listOf(
        QuizItem("Qui a été le premier président du Gabon ?", "Léon M’ba", listOf("Omar Bongo", "Ali Bongo Ondimba", "Paul Biya")),
        QuizItem("En quelle année le Gabon a-t-il proclamé son indépendance ?", "1960", listOf("1958", "1962", "1965")),
        QuizItem("Qui a été le premier président de la Côte d’Ivoire ?", "Félix Houphouët-Boigny", listOf("Henri Konan Bédié", "Laurent Gbagbo", "Alassane Ouattara")),
        QuizItem("Qui a été le premier président du Ghana ?", "Kwame Nkrumah", listOf("Jerry Rawlings", "Kofi Annan", "Nelson Mandela")),
        QuizItem("En quelle année le Ghana est-il devenu indépendant ?", "1957", listOf("1960", "1954", "1962")),
        QuizItem("Qui a été le premier président du Sénégal ?", "Léopold Sédar Senghor", listOf("Abdou Diouf", "Abdoulaye Wade", "Mamadou Dia")),
        QuizItem("Où se trouve le siège de l’Union africaine ?", "Addis-Abeba", listOf("Nairobi", "Kigali", "Dakar")),
        QuizItem("Qui a écrit « Le Monde s’effondre » ?", "Chinua Achebe", listOf("Wole Soyinka", "Ben Okri", "Amos Tutuola")),
        QuizItem("Qui a écrit « Une si longue lettre » ?", "Mariama Bâ", listOf("Aminata Sow Fall", "Ken Bugul", "Calixthe Beyala")),
        QuizItem("Quelle est la formule chimique de l’eau ?", "H2O", listOf("CO2", "O2", "H2O2")),
        QuizItem("Quel est le symbole chimique du sodium ?", "Na", listOf("So", "Sd", "Sn"))
    )

    val cultureByTopic = listOf(
        QuizItem("En quelle année a commencé la Première Guerre mondiale ?", "1914", listOf("1912", "1918", "1939"), "histoire"),
        QuizItem("En quelle année s’est terminée la Seconde Guerre mondiale ?", "1945", listOf("1944", "1946", "1939"), "histoire"),
        QuizItem("En quelle année a eu lieu la prise de la Bastille ?", "1789", listOf("1792", "1804", "1815"), "histoire"),
        QuizItem("En quelle année le mur de Berlin est-il tombé ?", "1989", listOf("1979", "1990", "1991"), "histoire"),
        QuizItem("En quelle année l’ONU a-t-elle été créée ?", "1945", listOf("1919", "1948", "1950"), "histoire"),
        QuizItem("En quelle année Nelson Mandela est-il devenu président d’Afrique du Sud ?", "1994", listOf("1990", "1996", "2000"), "histoire"),
        QuizItem("En quelle année la CEDEAO a-t-elle été créée ?", "1975", listOf("1963", "1980", "1994"), "histoire"),
        QuizItem("Quelle année est appelée « l’année de l’Afrique » ?", "1960", listOf("1957", "1963", "1975"), "histoire"),
        QuizItem("Quelle est la capitale de l’Australie ?", "Canberra", listOf("Sydney", "Melbourne", "Auckland"), "geo"),
        QuizItem("Quelle est la capitale du Canada ?", "Ottawa", listOf("Toronto", "Montréal", "Vancouver"), "geo"),
        QuizItem("Quelle est la capitale du Brésil ?", "Brasília", listOf("Rio de Janeiro", "São Paulo", "Buenos Aires"), "geo"),
        QuizItem("Quel fleuve traverse Kinshasa ?", "le Congo", listOf("le Niger", "le Zambèze", "le Nil"), "geo"),
        QuizItem("Quel est le pays le plus peuplé d’Afrique ?", "le Nigeria", listOf("l’Éthiopie", "l’Égypte", "la RDC"), "geo"),
        QuizItem("Quel est le plus grand lac d’Afrique ?", "le lac Victoria", listOf("le lac Tanganyika", "le lac Malawi", "le lac Tchad"), "geo"),
        QuizItem("Lequel de ces pays n’a pas d’accès à la mer ?", "le Tchad", listOf("le Gabon", "le Cameroun", "le Sénégal"), "geo"),
        QuizItem("Quel organe filtre le sang pour fabriquer l’urine ?", "les reins", listOf("les poumons", "le cœur", "l’estomac"), "sciences"),
        QuizItem("Quel est le principal gaz de l’air que nous respirons ?", "l’azote", listOf("l’oxygène", "le dioxyde de carbone", "l’hélium"), "sciences"),
        QuizItem("Quelle est la forme de la molécule d’ADN ?", "une double hélice", listOf("une sphère", "un cube", "une pyramide"), "sciences"),
        QuizItem("Quelle est l’unité de mesure de la force ?", "le newton", listOf("le joule", "le watt", "le pascal"), "sciences"),
        QuizItem("Combien de chromosomes possède une cellule humaine normale ?", "46", listOf("23", "44", "48"), "sciences"),
        QuizItem("Quelle est la formule chimique du sel de cuisine ?", "NaCl", listOf("KCl", "H2SO4", "CO2"), "sciences"),
        QuizItem("Qui a écrit L’Étranger ?", "Albert Camus", listOf("Jean-Paul Sartre", "Marcel Proust", "Victor Hugo"), "lettres"),
        QuizItem("Qui a écrit Les Misérables ?", "Victor Hugo", listOf("Émile Zola", "Honoré de Balzac", "Molière"), "lettres"),
        QuizItem("Qui a écrit Cahier d’un retour au pays natal ?", "Aimé Césaire", listOf("Léopold Sédar Senghor", "Frantz Fanon", "Léon-Gontran Damas"), "lettres"),
        QuizItem("Qui a écrit Les Soleils des indépendances ?", "Ahmadou Kourouma", listOf("Amadou Hampâté Bâ", "Ousmane Sembène", "Tierno Monénembo"), "lettres"),
        QuizItem("Qui a peint Guernica ?", "Pablo Picasso", listOf("Salvador Dalí", "Claude Monet", "Vincent van Gogh"), "lettres"),
        QuizItem("Quel compositeur a écrit Les Quatre Saisons ?", "Vivaldi", listOf("Bach", "Haendel", "Haydn"), "lettres"),
        QuizItem("Quel organisme veille à la stabilité monétaire mondiale ?", "le FMI", listOf("l’OMC", "l’OMS", "l’UNESCO"), "institutions"),
        QuizItem("Quel sigle désigne l’organisation mondiale de la santé ?", "l’OMS", listOf("l’OMC", "l’OIT", "l’UNESCO"), "institutions"),
        QuizItem("Quel indicateur mesure la richesse produite dans un pays en un an ?", "le PIB", listOf("l’IDH", "l’IPC", "le SMIG"), "institutions"),
        QuizItem("Comment appelle-t-on une hausse générale et durable des prix ?", "l’inflation", listOf("la déflation", "la récession", "le chômage"), "institutions"),
        QuizItem("Où se trouve le siège de l’ONU ?", "à New York", listOf("à Genève", "à Paris", "à Bruxelles"), "institutions")
    )

    val orthographeBasic = listOf(
        listOf("accueillir", "acueillir", "accueilir"),
        listOf("occasion", "ocassion", "occassion"),
        listOf("exceptionnel", "exeptionnel", "exceptionel"),
        listOf("dictionnaire", "dictionaire", "dictionnnaire"),
        listOf("rythme", "rithme", "rhytme"),
        listOf("éléphant", "éléfant", "élefant"),
        listOf("parallèle", "parralèle", "paralèle"),
        listOf("appartement", "apartement", "appartment"),
        listOf("immédiatement", "imédiatement", "immédiatment")
    )

    val orthographeAdvanced = listOf(
        listOf("chrysanthème", "crisanthème", "chrysantème"),
        listOf("accommoder", "acommoder", "accomoder"),
        listOf("nonchalance", "nonchallance", "nonchalence"),
        listOf("essoufflé", "essouflé", "essoufflet"),
        listOf("hiérarchie", "hierarchie", "hiérarchye"),
        listOf("occurrence", "occurence", "ocurrence"),
        listOf("irrésistible", "irrésistable", "irrésistiable"),
        listOf("parenthèse", "parenthése", "parenthèze"),
        listOf("intelligence", "inteligence", "intelligance"),
        listOf("nécessaire", "nécessère", "necessaire"),
        listOf("cauchemar", "cauchemard", "cochemar")
    )

    val grammarItems = listOf(
        QuizItem("Il faut que tu ___ tes devoirs. (faire)", "fasses", listOf("fais", "feras", "ferais")),
        QuizItem("Les lettres que j’ai ___ hier sont parties. (écrire)", "écrites", listOf("écrit", "écrire", "écrivent")),
        QuizItem("Bien qu’il ___ fatigué, il continue. (être)", "soit", listOf("est", "sera", "serait")),
        QuizItem("Elle s’est ___ les mains avant le repas. (laver)", "lavé", listOf("lavée", "lavés", "lavées")),
        QuizItem("Dès que tu ___, appelle-moi. (arriver)", "arriveras", listOf("arrives", "arriverais", "arrive")),
        QuizItem("Je doute qu’il ___ ce soir. (venir)", "vienne", listOf("vient", "viendra", "viendrait")),
        QuizItem("Il faut que nous ___ à l’heure. (être)", "soyons", listOf("sommes", "serons", "étions")),
        QuizItem("Les dossiers que tu m’as ___ sont complets. (envoyer)", "envoyés", listOf("envoyé", "envoyée", "envoyées"))
    )

    val vocabBasic = listOf(
        QuizItem("Synonyme de « rapide »", "vite", listOf("lent", "lourd", "calme")),
        QuizItem("Contraire de « ancien »", "nouveau", listOf("vieux", "lointain", "proche")),
        QuizItem("Synonyme de « content »", "heureux", listOf("triste", "fâché", "fatigué")),
        QuizItem("Contraire de « courageux »", "peureux", listOf("fort", "rapide", "gentil")),
        QuizItem("Synonyme de « magnifique »", "superbe", listOf("laid", "ennuyeux", "minuscule")),
        QuizItem("Contraire de « intérieur »", "extérieur", listOf("centre", "milieu", "profond")),
        QuizItem("Synonyme de « commencer »", "débuter", listOf("finir", "terminer", "arrêter")),
        QuizItem("Contraire de « épais »", "mince", listOf("large", "gros", "lourd"))
    )

    val vocabAdvanced = listOf(
        QuizItem("Synonyme de « éphémère »", "passager", listOf("durable", "permanent", "solide")),
        QuizItem("Contraire de « éphémère »", "durable", listOf("bref", "fugace", "passager")),
        QuizItem("Synonyme de « obstiné »", "tenace", listOf("flexible", "docile", "indécis")),
        QuizItem("Contraire de « prodigue »", "avare", listOf("généreux", "riche", "dépensier")),
        QuizItem("Synonyme de « frugal »", "sobre", listOf("abondant", "gourmand", "somptueux")),
        QuizItem("Contraire de « altruiste »", "égoïste", listOf("généreux", "bienveillant", "solidaire")),
        QuizItem("Synonyme de « éloquent »", "convaincant", listOf("muet", "timide", "silencieux")),
        QuizItem("Synonyme de « ardu »", "difficile", listOf("facile", "simple", "aisé")),
        QuizItem("Contraire de « concis »", "verbeux", listOf("bref", "succinct", "laconique"))
    )

    val reasoningItems = listOf(
        QuizItem("Un livre sert à lire. Un couteau sert à … ?", "couper", listOf("laver", "dormir", "marcher")),
        QuizItem("Un médecin soigne. Un professeur … ?", "enseigne", listOf("construit", "conduit", "cuisine")),
        QuizItem("Un thermomètre mesure la température. Une balance mesure … ?", "le poids", listOf("la distance", "la vitesse", "le temps")),
        QuizItem("Le calendrier indique les dates. La boussole indique … ?", "la direction", listOf("la température", "l’heure", "la pression")),
        QuizItem("Tous les mammifères respirent de l’air. Les baleines sont des mammifères. Conclusion ?", "Les baleines respirent de l’air.", listOf("Les poissons sont des mammifères.", "Aucune baleine ne respire.", "Les baleines vivent sur terre.")),
        QuizItem("Si une figure a trois côtés, c’est un triangle. Cette figure a trois côtés. Conclusion ?", "C’est un triangle.", listOf("C’est un carré.", "C’est un cercle.", "Elle a quatre angles droits.")),
        QuizItem("S’il pleut, la route est mouillée. Il pleut. Que peut-on conclure ?", "La route est mouillée.", listOf("La route est sèche.", "Il ne pleut pas.", "La route est gelée.")),
        QuizItem("Si le stock est sous le seuil, on commande. Le stock est sous le seuil. Que faire ?", "Passer une commande.", listOf("Attendre un an.", "Vendre le stock.", "Ne rien faire."))
    )

    val definitions = listOf(
        DefinitionItem("metiers", "gérant", "Quel est le rôle d’un gérant ?", "Diriger l’entreprise au quotidien et prendre les décisions de gestion."),
        DefinitionItem("metiers", "marketeur", "Qu’est-ce qu’un marketeur ?", "Un professionnel qui conçoit les actions pour faire connaître et vendre une offre.", listOf("marketing")),
        DefinitionItem("metiers", "développeur web", "Qu’est-ce qu’un développeur web ?", "Une personne qui conçoit, écrit et maintient les sites et applications internet."),
        DefinitionItem("metiers", "comptable", "Qu’est-ce qu’un comptable ?", "Une personne qui enregistre, contrôle et analyse les opérations financières."),
        DefinitionItem("metiers", "chef de projet", "Qu’est-ce qu’un chef de projet ?", "Une personne qui planifie un projet, coordonne l’équipe et suit les délais."),
        DefinitionItem("metiers", "avocat", "Qu’est-ce qu’un avocat ?", "Un professionnel du droit qui conseille et défend ses clients devant les tribunaux.", listOf("notaire")),
        DefinitionItem("metiers", "architecte", "Qu’est-ce qu’un architecte ?", "Un professionnel qui conçoit des bâtiments et suit leur réalisation."),
        DefinitionItem("numerique", "ordinateur", "C’est quoi un ordinateur ?", "Une machine électronique qui traite des informations selon des programmes."),
        DefinitionItem("numerique", "logiciel", "C’est quoi un logiciel ?", "Un ensemble de programmes qui indique à un ordinateur quoi faire."),
        DefinitionItem("numerique", "base de données", "C’est quoi une base de données ?", "Un ensemble d’informations organisées pour être consultées et mises à jour."),
        DefinitionItem("numerique", "cybersécurité", "C’est quoi la cybersécurité ?", "L’ensemble des moyens qui protègent les systèmes informatiques contre les attaques.", listOf("phishing")),
        DefinitionItem("numerique", "phishing", "C’est quoi le phishing ?", "Une fraude par faux message ou faux site visant à voler des identifiants.", listOf("cybersécurité")),
        DefinitionItem("numerique", "cloud", "C’est quoi le cloud ?", "Des serveurs distants accessibles par internet qui stockent des données."),
        DefinitionItem("numerique", "algorithme", "C’est quoi un algorithme ?", "Une suite d’instructions précises et ordonnées pour résoudre un problème."),
        DefinitionItem("vie", "docteur", "Dans la santé, qu’est-ce qu’un docteur ?", "Un médecin, professionnel qui soigne les patients."),
        DefinitionItem("vie", "paracétamol", "C’est quoi le paracétamol ?", "Un médicament qui soulage la douleur et fait baisser la fièvre.", listOf("antibiotique")),
        DefinitionItem("vie", "vaccin", "C’est quoi un vaccin ?", "Un produit qui prépare l’organisme à se défendre contre une maladie précise."),
        DefinitionItem("vie", "antibiotique", "C’est quoi un antibiotique ?", "Un médicament qui combat les infections causées par des bactéries.", listOf("paracétamol")),
        DefinitionItem("vie", "mutuelle", "C’est quoi une mutuelle ?", "Une assurance complémentaire qui rembourse une partie des frais de santé."),
        DefinitionItem("gestion", "facture", "C’est quoi une facture ?", "Un document indiquant ce qui a été vendu et demandant le paiement.", listOf("devis")),
        DefinitionItem("gestion", "devis", "C’est quoi un devis ?", "Une proposition écrite de prix remise avant la commande.", listOf("facture")),
        DefinitionItem("gestion", "TVA", "C’est quoi la TVA ?", "Une taxe sur la consommation collectée par les entreprises pour l’État."),
        DefinitionItem("gestion", "chiffre d’affaires", "C’est quoi le chiffre d’affaires ?", "Le total des ventes de biens ou de services réalisées sur une période.", listOf("bénéfice")),
        DefinitionItem("gestion", "bénéfice", "C’est quoi le bénéfice ?", "Ce qui reste du chiffre d’affaires après avoir payé toutes les charges.", listOf("chiffre d’affaires")),
        DefinitionItem("gestion", "trésorerie", "C’est quoi la trésorerie ?", "L’argent disponible immédiatement en banque et en caisse."),
        DefinitionItem("gestion", "budget", "C’est quoi un budget ?", "Un plan chiffré des recettes et des dépenses prévues pour une période."),
        DefinitionItem("travail", "CV", "C’est quoi un CV ?", "Un document qui résume le parcours, les diplômes et les expériences.", listOf("lettre de motivation")),
        DefinitionItem("travail", "lettre de motivation", "C’est quoi une lettre de motivation ?", "Un courrier où le candidat explique pourquoi il veut le poste.", listOf("CV")),
        DefinitionItem("travail", "CDI", "C’est quoi un CDI ?", "Un contrat de travail sans date de fin prévue.", listOf("CDD")),
        DefinitionItem("travail", "CDD", "C’est quoi un CDD ?", "Un contrat de travail prenant fin à une date fixée ou fin de mission.", listOf("CDI")),
        DefinitionItem("travail", "salaire net", "C’est quoi le salaire net ?", "Le salaire qui reste après déduction des cotisations sociales et impôts.")
    )
}
