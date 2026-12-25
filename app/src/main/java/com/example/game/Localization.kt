package com.example.game

/**
 * Full 6-language localization table (ES, EN, PT, FR, DE, IT) covering every UI
 * string, room label, prompt, clue, ending, game-over, and Act I-IV dialogue.
 */
object Localization {
  fun ui(lang: GameLanguage, key: String): String = when (key) {
    "subtitle_case" -> mapOf(
      GameLanguage.ES to "CASO 4B · NOIR OCULTISTA",
      GameLanguage.EN to "CASE 4B · OCCULT NOIR",
      GameLanguage.PT to "CASO 4B · NOIR OCULTISTA",
      GameLanguage.FR to "AFFAIRE 4B · NOIR OCCULTE",
      GameLanguage.DE to "FALL 4B · OKKULT-NOIR",
      GameLanguage.IT to "CASO 4B · NOIR OCCULTO",
    )[lang]
    "tagline" -> mapOf(
      GameLanguage.ES to "Un edificio bajo la lluvia. Un espejo que golpea. Salva a Elena antes del alba.",
      GameLanguage.EN to "A tenement in the rain. A mirror knocking inside. Save Elena before dawn.",
      GameLanguage.PT to "Um prédio sob a chuva. Um espelho que bate. Salve Elena antes do amanhecer.",
      GameLanguage.FR to "Un immeuble sous la pluie. Un miroir qui frappe. Sauvez Elena avant l'aube.",
      GameLanguage.DE to "Ein Mietshaus im Regen. Ein klopfender Spiegel. Rette Elena vor der Morgendämmerung.",
      GameLanguage.IT to "Un palazzo sotto la pioggia. Uno specchio che bussa. Salva Elena prima dell'alba.",
    )[lang]
    "play" -> mapOf(
      GameLanguage.ES to "NUEVA PARTIDA",
      GameLanguage.EN to "NEW GAME",
      GameLanguage.PT to "NOVO JOGO",
      GameLanguage.FR to "NOUVELLE PARTIE",
      GameLanguage.DE to "NEUES SPIEL",
      GameLanguage.IT to "NUOVA PARTITA",
    )[lang]
    "continue" -> mapOf(
      GameLanguage.ES to "CONTINUAR",
      GameLanguage.EN to "CONTINUE",
      GameLanguage.PT to "CONTINUAR",
      GameLanguage.FR to "CONTINUER",
      GameLanguage.DE to "FORTSETZEN",
      GameLanguage.IT to "CONTINUA",
    )[lang]
    "settings" -> mapOf(
      GameLanguage.ES to "AJUSTES",
      GameLanguage.EN to "SETTINGS",
      GameLanguage.PT to "OPÇÕES",
      GameLanguage.FR to "PARAMÈTRES",
      GameLanguage.DE to "EINSTELLUNGEN",
      GameLanguage.IT to "IMPOSTAZIONI",
    )[lang]
    "skip" -> mapOf(
      GameLanguage.ES to "OMITIR",
      GameLanguage.EN to "SKIP",
      GameLanguage.PT to "PULAR",
      GameLanguage.FR to "PASSER",
      GameLanguage.DE to "ÜBERSPRINGEN",
      GameLanguage.IT to "SALTA",
    )[lang]
    "resume" -> mapOf(
      GameLanguage.ES to "REANUDAR",
      GameLanguage.EN to "RESUME",
      GameLanguage.PT to "RETOMAR",
      GameLanguage.FR to "REPRENDRE",
      GameLanguage.DE to "FORTFAHREN",
      GameLanguage.IT to "RIPRENDI",
    )[lang]
    "close" -> mapOf(
      GameLanguage.ES to "CERRAR",
      GameLanguage.EN to "CLOSE",
      GameLanguage.PT to "FECHAR",
      GameLanguage.FR to "FERMER",
      GameLanguage.DE to "SCHLIESSEN",
      GameLanguage.IT to "CHIUDI",
    )[lang]
    "retry_cp" -> mapOf(
      GameLanguage.ES to "REINTENTAR CHECKPOINT",
      GameLanguage.EN to "RETRY CHECKPOINT",
      GameLanguage.PT to "REPETIR CHECKPOINT",
      GameLanguage.FR to "REPRENDRE CHECKPOINT",
      GameLanguage.DE to "CHECKPOINT LADEN",
      GameLanguage.IT to "RIPROVA CHECKPOINT",
    )[lang]
    "restart_case" -> mapOf(
      GameLanguage.ES to "REINICIAR CASO",
      GameLanguage.EN to "RESTART CASE",
      GameLanguage.PT to "REINICIAR CASO",
      GameLanguage.FR to "RECOMMENCER",
      GameLanguage.DE to "FALL NEUSTARTEN",
      GameLanguage.IT to "RIAVVIA CASO",
    )[lang]
    "dossier" -> mapOf(
      GameLanguage.ES to "EXPEDIENTE 4B",
      GameLanguage.EN to "DOSSIER 4B",
      GameLanguage.PT to "DOSSIÊ 4B",
      GameLanguage.FR to "DOSSIER 4B",
      GameLanguage.DE to "AKTE 4B",
      GameLanguage.IT to "DOSSIER 4B",
    )[lang]
    "clues" -> mapOf(
      GameLanguage.ES to "PISTAS REUNIDAS",
      GameLanguage.EN to "CLUES FOUND",
      GameLanguage.PT to "PISTAS COLETADAS",
      GameLanguage.FR to "INDICES TROUVÉS",
      GameLanguage.DE to "HINWEISE GEFUNDEN",
      GameLanguage.IT to "INDIZI TROVATI",
    )[lang]
    "no_clues" -> mapOf(
      GameLanguage.ES to "Explora el baño (O) y la cocina (E) para reunir pistas.",
      GameLanguage.EN to "Explore the bathroom (W) and kitchen (E) to find clues.",
      GameLanguage.PT to "Explore o banheiro (O) e a cozinha (L) para achar pistas.",
      GameLanguage.FR to "Explorez la salle de bain (O) et la cuisine (E).",
      GameLanguage.DE to "Untersuche Bad (W) und Küche (O) nach Hinweisen.",
      GameLanguage.IT to "Esplora il bagno (O) e la cucina (E) per trovare indizi.",
    )[lang]
    "map" -> mapOf(
      GameLanguage.ES to "PLANO 4B",
      GameLanguage.EN to "FLOORPLAN 4B",
      GameLanguage.PT to "MAPA 4B",
      GameLanguage.FR to "PLAN 4B",
      GameLanguage.DE to "GRUNDRISS 4B",
      GameLanguage.IT to "MAPPA 4B",
    )[lang]
    "language" -> mapOf(
      GameLanguage.ES to "Idioma",
      GameLanguage.EN to "Language",
      GameLanguage.PT to "Idioma",
      GameLanguage.FR to "Langue",
      GameLanguage.DE to "Sprache",
      GameLanguage.IT to "Lingua",
    )[lang]
    "resolution" -> mapOf(
      GameLanguage.ES to "Resolución interna",
      GameLanguage.EN to "Internal resolution",
      GameLanguage.PT to "Resolução interna",
      GameLanguage.FR to "Résolution interne",
      GameLanguage.DE to "Interne Auflösung",
      GameLanguage.IT to "Risoluzione interna",
    )[lang]
    "fps_limit" -> mapOf(
      GameLanguage.ES to "Límite de FPS",
      GameLanguage.EN to "FPS Limit",
      GameLanguage.PT to "Limite de FPS",
      GameLanguage.FR to "Limite FPS",
      GameLanguage.DE to "FPS-Limit",
      GameLanguage.IT to "Limite FPS",
    )[lang]
    "music_vol" -> mapOf(
      GameLanguage.ES to "Música adaptativa",
      GameLanguage.EN to "Adaptive music",
      GameLanguage.PT to "Música adaptativa",
      GameLanguage.FR to "Musique adaptative",
      GameLanguage.DE to "Adaptive Musik",
      GameLanguage.IT to "Musica adattiva",
    )[lang]
    "sfx_vol" -> mapOf(
      GameLanguage.ES to "Efectos / Lluvia",
      GameLanguage.EN to "SFX / Rain",
      GameLanguage.PT to "Efeitos / Chuva",
      GameLanguage.FR to "Bruitages / Pluie",
      GameLanguage.DE to "SFX / Regen",
      GameLanguage.IT to "Effetti / Pioggia",
    )[lang]
    "show_fps" -> mapOf(
      GameLanguage.ES to "Mostrar FPS y res.",
      GameLanguage.EN to "Show FPS & res.",
      GameLanguage.PT to "Mostrar FPS e res.",
      GameLanguage.FR to "Afficher FPS et rés.",
      GameLanguage.DE to "FPS & Aufl. zeigen",
      GameLanguage.IT to "Mostra FPS e ris.",
    )[lang]
    "pixel_filter" -> mapOf(
      GameLanguage.ES to "Texturas nítidas (Pixel)",
      GameLanguage.EN to "Crisp pixel textures",
      GameLanguage.PT to "Texturas nítidas (Pixel)",
      GameLanguage.FR to "Textures pixel nettes",
      GameLanguage.DE to "Scharfe Pixeltexturen",
      GameLanguage.IT to "Texture pixel nitide",
    )[lang]
    "touch_controls" -> mapOf(
      GameLanguage.ES to "Controles táctiles",
      GameLanguage.EN to "Touch controls",
      GameLanguage.PT to "Controles táteis",
      GameLanguage.FR to "Commandes tactiles",
      GameLanguage.DE to "Touch-Steuerung",
      GameLanguage.IT to "Comandi touch",
    )[lang]
    "ctrl_auto" -> mapOf(
      GameLanguage.ES to "AUTO",
      GameLanguage.EN to "AUTO",
      GameLanguage.PT to "AUTO",
      GameLanguage.FR to "AUTO",
      GameLanguage.DE to "AUTO",
      GameLanguage.IT to "AUTO",
    )[lang]
    "ctrl_always" -> mapOf(
      GameLanguage.ES to "SIEMPRE",
      GameLanguage.EN to "ALWAYS",
      GameLanguage.PT to "SEMPRE",
      GameLanguage.FR to "TOUJOURS",
      GameLanguage.DE to "IMMER",
      GameLanguage.IT to "SEMPRE",
    )[lang]
    "ctrl_hide" -> mapOf(
      GameLanguage.ES to "OCULTAR",
      GameLanguage.EN to "HIDE",
      GameLanguage.PT to "OCULTAR",
      GameLanguage.FR to "MASQUER",
      GameLanguage.DE to "AUS",
      GameLanguage.IT to "NASCONDI",
    )[lang]
    "info" -> mapOf(
      GameLanguage.ES to "INFORMACIÓN",
      GameLanguage.EN to "INFO & CREDITS",
      GameLanguage.PT to "INFORMAÇÕES",
      GameLanguage.FR to "INFOS & CRÉDITS",
      GameLanguage.DE to "INFO & CREDITS",
      GameLanguage.IT to "INFO E CREDITI",
    )[lang]
    "info_title" -> mapOf(
      GameLanguage.ES to "INFORMACIÓN Y CRÉDITOS",
      GameLanguage.EN to "ABOUT & CREDITS",
      GameLanguage.PT to "SOBRE E CRÉDITOS",
      GameLanguage.FR to "À PROPOS ET CRÉDITS",
      GameLanguage.DE to "ÜBER & CREDITS",
      GameLanguage.IT to "INFO E CREDITI",
    )[lang]
    "info_film_heading" -> mapOf(
      GameLanguage.ES to "INSPIRADO EN UNA PELÍCULA REAL",
      GameLanguage.EN to "INSPIRED BY A REAL FILM",
      GameLanguage.PT to "INSPIRADO EM UM FILME REAL",
      GameLanguage.FR to "INSPIRÉ D'UN FILM RÉEL",
      GameLanguage.DE to "INSPIRIERT VON EINEM ECHTEN FILM",
      GameLanguage.IT to "ISPIRATO A UN FILM REALE",
    )[lang]
    "info_film_body" -> mapOf(
      GameLanguage.ES to "Este juego está inspirado en la película real Constantine (2005): su atmósfera noir sobrenatural bajo la lluvia, el encendedor de latón, los espejos como umbral y la estética ocultista callejera. La historia del Departamento 4B es un homenaje original.",
      GameLanguage.EN to "This game is inspired by the real film Constantine (2005): its rain-soaked supernatural noir atmosphere, brass lighter, mirrors as thresholds, and street occult aesthetic. The Department 4B story is an original tribute.",
      GameLanguage.PT to "Este jogo é inspirado no filme real Constantine (2005): sua atmosfera noir sobrenatural sob a chuva, o isqueiro de latão, espelhos como limiar e estética ocultista. A história do Apartamento 4B é uma homenagem original.",
      GameLanguage.FR to "Ce jeu s'inspire du film réel Constantine (2005) : son atmosphère noir surnaturelle sous la pluie, le briquet en laiton, les miroirs et l'esthétique occulte. L'histoire du 4B est un hommage original.",
      GameLanguage.DE to "Dieses Spiel ist vom echten Film Constantine (2005) inspiriert: seine regennasse übernatürliche Noir-Atmosphäre, das Messingfeuerzeug, Spiegel als Schwelle und okkulte Ästhetik. Die Geschichte von Apartment 4B ist eine eigene Hommage.",
      GameLanguage.IT to "Questo gioco è ispirato al film reale Constantine (2005): la sua atmosfera noir soprannaturale sotto la pioggia, l'accendino d'ottone, gli specchi come soglia e l'estetica occulta. La storia del 4B è un tributo originale.",
    )[lang]
    "info_thanks_heading" -> mapOf(
      GameLanguage.ES to "AGRADECIMIENTOS",
      GameLanguage.EN to "SPECIAL THANKS",
      GameLanguage.PT to "AGRADECIMENTOS",
      GameLanguage.FR to "REMERCIEMENTS",
      GameLanguage.DE to "DANKSAGUNG",
      GameLanguage.IT to "RINGRAZIAMENTI",
    )[lang]
    "info_thanks_body" -> mapOf(
      GameLanguage.ES to "Muchas gracias por jugar Constan-2D, por tomarte el tiempo de entrar al 4B bajo la lluvia y por disfrutar este proyecto. Gracias también a los creadores de la película Constantine (2005) por inspirar este mundo y esta estética.",
      GameLanguage.EN to "Thank you so much for playing Constan-2D, stepping into apartment 4B in the rain, and enjoying this project. Thanks as well to the creators behind the film Constantine (2005) for inspiring this world and aesthetic.",
      GameLanguage.PT to "Muito obrigado por jogar Constan-2D, entrar no 4B sob a chuva e aproveitar este projeto. Obrigado também aos criadores do filme Constantine (2005) por inspirarem este universo.",
      GameLanguage.FR to "Merci beaucoup de jouer à Constan-2D, d'entrer dans le 4B sous la pluie et d'apprécier ce projet. Merci également aux créateurs du film Constantine (2005) pour leur inspiration.",
      GameLanguage.DE to "Vielen Dank, dass du Constan-2D spielst, Apartment 4B im Regen betrittst und dieses Projekt genießt. Danke auch an die Macher von Constantine (2005) für die Inspiration.",
      GameLanguage.IT to "Grazie mille per aver giocato a Constan-2D, per essere entrato nel 4B sotto la pioggia e per aver apprezzato questo progetto. Grazie anche ai creatori del film Constantine (2005) per l'ispirazione.",
    )[lang]
    "info_disclaimer" -> mapOf(
      GameLanguage.ES to "Proyecto tributo no comercial creado por fans. No está afiliado ni respaldado oficialmente por los productores o titulares de derechos de la película.",
      GameLanguage.EN to "Non-commercial fan-made tribute project. Not officially affiliated with or endorsed by the film's producers or rights holders.",
      GameLanguage.PT to "Projeto tributo não comercial feito por fãs. Sem afiliação oficial aos produtores ou detentores dos direitos do filme.",
      GameLanguage.FR to "Projet hommage non commercial créé par des fans. Non affilié officiellement aux ayants droit du film.",
      GameLanguage.DE to "Nicht-kommerzielles Fan-Tributprojekt. Nicht offiziell mit den Rechteinhabern des Films verbunden.",
      GameLanguage.IT to "Progetto tributo non commerciale creato dai fan. Non affiliato ufficialmente ai detentori dei diritti del film.",
    )[lang]
    "controls_summary" -> mapOf(
      GameLanguage.ES to "Teclado: WASD/Flechas · Shift correr · Q/Clic der. Otro Lado · E/Espacio/Clic izq. Usar · F Foco · 1–4/Rueda Objetos · Esc Pausa.\nGamepad: Stick izq./D-Pad mover · Stick der. Foco · A Usar · X/L1 Otro Lado · Y/R1 Foco · R2 Correr · Start Pausa.",
      GameLanguage.EN to "Keyboard: WASD/Arrows · Shift sprint · Q/R-Click Other Side · E/Space/L-Click Use · F Light · 1–4/Wheel Items · Esc Pause.\nGamepad: L-Stick/D-Pad move · R-Stick Aim · A Use · X/L1 Veil · Y/R1 Light · R2 Sprint · Start Pause.",
      GameLanguage.PT to "Teclado: WASD/Setas · Shift correr · Q/Botão dir. Outro Lado · E/Espaço/Botão esq. Usar · F Foco · 1–4/Roda Itens · Esc Pausa.\nGamepad: Stick esq. mover · Stick dir. Mira · A Usar · X/L1 Véu · Y/R1 Foco · R2 Correr · Start Pausa.",
      GameLanguage.FR to "Clavier : WASD/Flèches · Shift courir · Q/Clic droit Autre Côté · E/Espace/Clic gauche Utiliser · F Lampe · 1–4/Molette · Esc Pause.\nManette : Stick G bouger · Stick D viser · A Utiliser · X/L1 Voile · Y/R1 Lampe · R2 Courir · Start Pause.",
      GameLanguage.DE to "Tastatur: WASD/Pfeile · Shift sprinten · Q/Rechtsklick Jenseits · E/Leertaste/Linksklick Nutzen · F Licht · 1–4/Mausrad · Esc Pause.\nGamepad: L-Stick bewegen · R-Stick Zielen · A Nutzen · X/L1 Schleier · Y/R1 Licht · R2 Sprint · Start Pause.",
      GameLanguage.IT to "Tastiera: WASD/Frecce · Shift corri · Q/Clic dx Altrove · E/Spazio/Clic sx Usa · F Torcia · 1–4/Rotella · Esc Pausa.\nGamepad: Stick sx muovi · Stick dx mira · A Usa · X/L1 Velo · Y/R1 Torcia · R2 Corri · Start Pausa.",
    )[lang]
    "use" -> mapOf(
      GameLanguage.ES to "USAR",
      GameLanguage.EN to "USE",
      GameLanguage.PT to "USAR",
      GameLanguage.FR to "UTIL.",
      GameLanguage.DE to "NUTZ.",
      GameLanguage.IT to "USA",
    )[lang]
    "seal" -> mapOf(
      GameLanguage.ES to "SELLO",
      GameLanguage.EN to "SEAL",
      GameLanguage.PT to "SELAR",
      GameLanguage.FR to "SCEAU",
      GameLanguage.DE to "SIEGEL",
      GameLanguage.IT to "SIGIL.",
    )[lang]
    "veil" -> mapOf(
      GameLanguage.ES to "VELO",
      GameLanguage.EN to "VEIL",
      GameLanguage.PT to "VÉU",
      GameLanguage.FR to "VOILE",
      GameLanguage.DE to "SCHL.",
      GameLanguage.IT to "VELO",
    )[lang]
    "light" -> mapOf(
      GameLanguage.ES to "FOCO",
      GameLanguage.EN to "LIGHT",
      GameLanguage.PT to "FOCO",
      GameLanguage.FR to "LAMPE",
      GameLanguage.DE to "LICHT",
      GameLanguage.IT to "TORC.",
    )[lang]
    "sprint" -> mapOf(
      GameLanguage.ES to "CORRER",
      GameLanguage.EN to "RUN",
      GameLanguage.PT to "CORRER",
      GameLanguage.FR to "COURIR",
      GameLanguage.DE to "LAUF",
      GameLanguage.IT to "CORRI",
    )[lang]
    "other_side" -> mapOf(
      GameLanguage.ES to "OTRO LADO",
      GameLanguage.EN to "OTHER SIDE",
      GameLanguage.PT to "OUTRO LADO",
      GameLanguage.FR to "AUTRE CÔTÉ",
      GameLanguage.DE to "JENSEITS",
      GameLanguage.IT to "ALTROVE",
    )[lang]
    "tap_continue" -> mapOf(
      GameLanguage.ES to "TOCA / E / A ▶",
      GameLanguage.EN to "CLICK / E / A ▶",
      GameLanguage.PT to "CLIQUE / E / A ▶",
      GameLanguage.FR to "CLIC / E / A ▶",
      GameLanguage.DE to "KLICK / E / A ▶",
      GameLanguage.IT to "CLIC / E / A ▶",
    )[lang]
    "ending_choice_title" -> mapOf(
      GameLanguage.ES to "EL ÚLTIMO SELLO",
      GameLanguage.EN to "THE FINAL SEAL",
      GameLanguage.PT to "O ÚLTIMO SELO",
      GameLanguage.FR to "LE DERNIER SCEAU",
      GameLanguage.DE to "DAS LETZTE SIEGEL",
      GameLanguage.IT to "L'ULTIMO SIGILLO",
    )[lang]
    "ending_choice_desc" -> mapOf(
      GameLanguage.ES to "El triángulo de sal arde en el centro del estudio. Elige cómo cerrar la grieta del 4B:",
      GameLanguage.EN to "The salt triangle burns at the center of the study. Choose how to seal rift 4B:",
      GameLanguage.PT to "O triângulo de sal arde no centro do estúdio. Escolha como fechar a fenda do 4B:",
      GameLanguage.FR to "Le triangle de sel brûle au centre de l'étude. Choisissez comment sceller le 4B :",
      GameLanguage.DE to "Das Salzdreieck brennt mitten im Studio. Wähle, wie der Riss in 4B geschlossen wird:",
      GameLanguage.IT to "Il triangolo di sale arde al centro dello studio. Scegli come chiudere la fenditura 4B:",
    )[lang]
    "ending_a_btn" -> mapOf(
      GameLanguage.ES to "QUEMAR EL CONTRATO",
      GameLanguage.EN to "BURN THE CONTRACT",
      GameLanguage.PT to "QUEIMAR O CONTRATO",
      GameLanguage.FR to "BRÛLER LE CONTRAT",
      GameLanguage.DE to "VERTRAG VERBRENNEN",
      GameLanguage.IT to "BRUCIA IL CONTRATTO",
    )[lang]
    "ending_b_btn" -> mapOf(
      GameLanguage.ES to "LEER EL NOMBRE REAL",
      GameLanguage.EN to "READ THE TRUE NAME",
      GameLanguage.PT to "LER O NOME REAL",
      GameLanguage.FR to "LIRE LE VRAI NOM",
      GameLanguage.DE to "WAHREN NAMEN LESEN",
      GameLanguage.IT to "LEGGI IL VERO NOME",
    )[lang]
    "ending_a_title" -> mapOf(
      GameLanguage.ES to "FINAL A · CENIZA LIMPIA",
      GameLanguage.EN to "ENDING A · CLEAN ASH",
      GameLanguage.PT to "FINAL A · CINZA LIMPA",
      GameLanguage.FR to "FIN A · CENDRE PURE",
      GameLanguage.DE to "ENDE A · REINE ASCHE",
      GameLanguage.IT to "FINALE A · CENERE PULITA",
    )[lang]
    "ending_a_text" -> mapOf(
      GameLanguage.ES to "John acerca el encendedor de latón al contrato. El fuego ámbar recorre el triángulo de sal y sella el espejo del 4B.\n\nElena cruza el umbral respirando aire húmedo. John pierde unas horas de memoria mientras la lluvia limpia el callejón.",
      GameLanguage.EN to "John lowers the brass lighter onto the contract. Amber fire races along the salt triangle and seals mirror 4B.\n\nElena crosses the threshold breathing damp air. John loses a few hours of memory as rain washes the alley clean.",
      GameLanguage.PT to "John aproxima o isqueiro de latão do contrato. O fogo âmbar percorre o triângulo de sal e sela o espelho do 4B.\n\nElena cruza o limiar respirando ar úmido enquanto a chuva limpa o beco.",
      GameLanguage.FR to "John approche le briquet en laiton du contrat. La flamme ambrée scelle le miroir du 4B.\n\nElena traverse le seuil. John perd quelques heures de mémoire sous la pluie.",
      GameLanguage.DE to "John hält das Messingfeuerzeug an den Vertrag. Bernsteinfeuer rast durch das Salzdreieck und versiegelt Spiegel 4B.\n\nElena entkommt, während Regen die Gasse reinwäscht.",
      GameLanguage.IT to "John avvicina l'accendino d'ottone al contratto. Il fuoco ambrato sigilla lo specchio del 4B.\n\nElena attraversa la soglia mentre la pioggia lava il vicolo.",
    )[lang]
    "ending_b_title" -> mapOf(
      GameLanguage.ES to "FINAL B · EL NOMBRE REAL",
      GameLanguage.EN to "ENDING B · THE TRUE NAME",
      GameLanguage.PT to "FINAL B · O NOME REAL",
      GameLanguage.FR to "FIN B · LE VRAI NOM",
      GameLanguage.DE to "ENDE B · DER WAHRE NAME",
      GameLanguage.IT to "FINALE B · IL VERO NOME",
    )[lang]
    "ending_b_text" -> mapOf(
      GameLanguage.ES to "John pronuncia las sílabas grabadas en la grieta. La Sombra del Yeso se arrodilla y se rompe en polvo azul.\n\nElena escapa... pero en cada charco del callejón, la mirada de John ahora se retrasa un segundo.",
      GameLanguage.EN to "John speaks the syllables carved into the rift. The Plaster Shadow kneels and shatters into blue dust.\n\nElena escapes... yet in every alley puddle, John's reflection now lags one second behind.",
      GameLanguage.PT to "John pronuncia as sílabas gravadas na fenda. A Sombra do Gesso se desfaz em pó azul.\n\nElena escapa... mas em cada poça o reflexo de John agora atrasa um segundo.",
      GameLanguage.FR to "John prononce les syllabes gravées dans la faille. L'Ombre de Plâtre éclate en poussière bleue.\n\nElena fuit... mais dans chaque flaque, le reflet de John accuse une seconde de retard.",
      GameLanguage.DE to "John spricht die Silben im Riss. Der Gipsschatten zersplittert in blauen Staub.\n\nElena entkommt... doch in jeder Pfütze hinkt Johns Spiegelbild eine Sekunde hinterher.",
      GameLanguage.IT to "John pronuncia le sillabe incise nella fenditura. L'Ombra del Gesso si spezza in polvere blu.\n\nElena fugge... ma in ogni pozzanghera il riflesso di John ora ritarda di un secondo.",
    )[lang]
    "sealed" -> mapOf(
      GameLanguage.ES to "SELLADA",
      GameLanguage.EN to "SEALED",
      GameLanguage.PT to "SELADA",
      GameLanguage.FR to "SCELLÉE",
      GameLanguage.DE to "VERSIEG.",
      GameLanguage.IT to "SIGILL.",
    )[lang]
    "time_label" -> mapOf(
      GameLanguage.ES to "TIEMPO",
      GameLanguage.EN to "TIME",
      GameLanguage.PT to "TEMPO",
      GameLanguage.FR to "TEMPS",
      GameLanguage.DE to "ZEIT",
      GameLanguage.IT to "TEMPO",
    )[lang]
    "seals_label" -> mapOf(
      GameLanguage.ES to "SELLOS",
      GameLanguage.EN to "SEALS",
      GameLanguage.PT to "SELOS",
      GameLanguage.FR to "SCEAUX",
      GameLanguage.DE to "SIEGEL",
      GameLanguage.IT to "SIGILLI",
    )[lang]
    "clues_label" -> mapOf(
      GameLanguage.ES to "PISTAS",
      GameLanguage.EN to "CLUES",
      GameLanguage.PT to "PISTAS",
      GameLanguage.FR to "INDICES",
      GameLanguage.DE to "HINWEISE",
      GameLanguage.IT to "INDIZI",
    )[lang]
    else -> null
  } ?: key

  fun roomTitle(lang: GameLanguage, room: RoomId): String = when (room) {
    RoomId.LOC_01 -> mapOf(
      GameLanguage.ES to "Callejón y Entrada",
      GameLanguage.EN to "Alley & Entrance",
      GameLanguage.PT to "Beco e Entrada",
      GameLanguage.FR to "Ruelle et Entrée",
      GameLanguage.DE to "Gasse & Eingang",
      GameLanguage.IT to "Vicolo e Ingresso",
    )[lang]
    RoomId.LOC_02 -> mapOf(
      GameLanguage.ES to "Pasillo del 4B",
      GameLanguage.EN to "4B Hallway",
      GameLanguage.PT to "Corredor do 4B",
      GameLanguage.FR to "Couloir du 4B",
      GameLanguage.DE to "Flur 4B",
      GameLanguage.IT to "Corridoio 4B",
    )[lang]
    RoomId.LOC_03 -> mapOf(
      GameLanguage.ES to "Baño / Lavabo",
      GameLanguage.EN to "Bathroom / Sink",
      GameLanguage.PT to "Banheiro / Pia",
      GameLanguage.FR to "Salle de Bain",
      GameLanguage.DE to "Bad / Waschbecken",
      GameLanguage.IT to "Bagno / Lavabo",
    )[lang]
    RoomId.LOC_04 -> mapOf(
      GameLanguage.ES to "Cocina / Comedor",
      GameLanguage.EN to "Kitchen / Dining",
      GameLanguage.PT to "Cozinha / Jantar",
      GameLanguage.FR to "Cuisine / Salle",
      GameLanguage.DE to "Küche / Esszimmer",
      GameLanguage.IT to "Cucina / Pranzo",
    )[lang]
    RoomId.LOC_05 -> mapOf(
      GameLanguage.ES to "Estudio Principal",
      GameLanguage.EN to "Main Study",
      GameLanguage.PT to "Estúdio Principal",
      GameLanguage.FR to "Étude Principale",
      GameLanguage.DE to "Hauptstudio",
      GameLanguage.IT to "Studio Principale",
    )[lang]
  } ?: room.title

  fun doorLabel(lang: GameLanguage, defaultLabel: String): String = when (defaultLabel) {
    "SALIDA" -> mapOf(
      GameLanguage.ES to "SALIDA", GameLanguage.EN to "EXIT", GameLanguage.PT to "SAÍDA",
      GameLanguage.FR to "SORTIE", GameLanguage.DE to "AUSGANG", GameLanguage.IT to "USCITA",
    )[lang]
    "BAÑO" -> mapOf(
      GameLanguage.ES to "BAÑO", GameLanguage.EN to "BATH", GameLanguage.PT to "BANHO",
      GameLanguage.FR to "BAIN", GameLanguage.DE to "BAD", GameLanguage.IT to "BAGNO",
    )[lang]
    "COCINA" -> mapOf(
      GameLanguage.ES to "COCINA", GameLanguage.EN to "KITCHEN", GameLanguage.PT to "COZINHA",
      GameLanguage.FR to "CUISINE", GameLanguage.DE to "KÜCHE", GameLanguage.IT to "CUCINA",
    )[lang]
    "ESTUDIO" -> mapOf(
      GameLanguage.ES to "ESTUDIO", GameLanguage.EN to "STUDY", GameLanguage.PT to "ESTÚDIO",
      GameLanguage.FR to "ÉTUDE", GameLanguage.DE to "STUDIO", GameLanguage.IT to "STUDIO",
    )[lang]
    "PASILLO" -> mapOf(
      GameLanguage.ES to "PASILLO", GameLanguage.EN to "HALL", GameLanguage.PT to "CORRED.",
      GameLanguage.FR to "COULOIR", GameLanguage.DE to "FLUR", GameLanguage.IT to "CORRID.",
    )[lang]
    else -> defaultLabel
  } ?: defaultLabel

  fun dialogueText(lang: GameLanguage, id: String, fallback: String): String {
    if (lang == GameLanguage.ES) return fallback
    return dialogueTranslations[id]?.get(lang) ?: fallback
  }

  fun promptText(lang: GameLanguage, kind: InteractableKind, hasShard: Boolean): String = when (kind) {
    InteractableKind.NPC_MATEO -> mapOf(
      GameLanguage.ES to "Hablar con Mateo", GameLanguage.EN to "Talk to Mateo", GameLanguage.PT to "Falar com Mateo",
      GameLanguage.FR to "Parler à Mateo", GameLanguage.DE to "Mit Mateo reden", GameLanguage.IT to "Parla con Mateo",
    )[lang]
    InteractableKind.LIGHTER_CANDLE -> mapOf(
      GameLanguage.ES to "Recargar encendedor", GameLanguage.EN to "Refill lighter", GameLanguage.PT to "Recarregar isqueiro",
      GameLanguage.FR to "Recharger le briquet", GameLanguage.DE to "Feuerzeug füllen", GameLanguage.IT to "Ricarica accendino",
    )[lang]
    InteractableKind.MIRROR_TRG -> mapOf(
      GameLanguage.ES to "Cubrir espejo con tiza", GameLanguage.EN to "Mark mirror with chalk", GameLanguage.PT to "Cobrir espelho com giz",
      GameLanguage.FR to "Tracer la craie sur le miroir", GameLanguage.DE to "Spiegel mit Kreide sichern", GameLanguage.IT to "Segna specchio col gesso",
    )[lang]
    InteractableKind.ROSARY_ITEM -> mapOf(
      GameLanguage.ES to "Recoger Rosario roto", GameLanguage.EN to "Take broken rosary", GameLanguage.PT to "Pegar rosário quebrado",
      GameLanguage.FR to "Prendre le rosaire brisé", GameLanguage.DE to "Zerbrochenen Rosenkranz nehmen", GameLanguage.IT to "Prendi rosario spezzato",
    )[lang]
    InteractableKind.WINDOW_DRAFT_TRG -> mapOf(
      GameLanguage.ES to "Cerrar ventana abierta", GameLanguage.EN to "Close open window", GameLanguage.PT to "Fechar janela aberta",
      GameLanguage.FR to "Fermer la fenêtre", GameLanguage.DE to "Fenster schließen", GameLanguage.IT to "Chiudi finestra aperta",
    )[lang]
    InteractableKind.SALT_PICKUP -> mapOf(
      GameLanguage.ES to "Tomar Sal / Tiza (+3)", GameLanguage.EN to "Take Salt / Chalk (+3)", GameLanguage.PT to "Pegar Sal / Giz (+3)",
      GameLanguage.FR to "Prendre Sel / Craie (+3)", GameLanguage.DE to "Salz / Kreide nehmen (+3)", GameLanguage.IT to "Prendi Sale / Gesso (+3)",
    )[lang]
    InteractableKind.CONTRACT_NOTE -> mapOf(
      GameLanguage.ES to "Examinar Nota de contrato", GameLanguage.EN to "Inspect contract note", GameLanguage.PT to "Ler nota do contrato",
      GameLanguage.FR to "Lire le contrat", GameLanguage.DE to "Vertragsnotiz prüfen", GameLanguage.IT to "Esamina contratto",
    )[lang]
    InteractableKind.RECORDER_ITEM -> mapOf(
      GameLanguage.ES to "Recoger Grabadora", GameLanguage.EN to "Take tape recorder", GameLanguage.PT to "Pegar gravador",
      GameLanguage.FR to "Prendre le magnétophone", GameLanguage.DE to "Tonbandgerät nehmen", GameLanguage.IT to "Prendi registratore",
    )[lang]
    InteractableKind.MIRROR_SHARD -> mapOf(
      GameLanguage.ES to "Recoger Fragmento de espejo", GameLanguage.EN to "Take mirror shard", GameLanguage.PT to "Pegar fragmento de espelho",
      GameLanguage.FR to "Prendre l'éclat de miroir", GameLanguage.DE to "Spiegelscherbe nehmen", GameLanguage.IT to "Prendi frammento di specchio",
    )[lang]
    InteractableKind.SIGIL_ANCHOR -> if (hasShard) {
      mapOf(
        GameLanguage.ES to "Activar [SIGIL-ANCHOR]", GameLanguage.EN to "Activate [SIGIL-ANCHOR]", GameLanguage.PT to "Ativar [SIGIL-ANCHOR]",
        GameLanguage.FR to "Activer [SIGIL-ANCHOR]", GameLanguage.DE to "[SIGIL-ANCHOR] aktivieren", GameLanguage.IT to "Attiva [SIGIL-ANCHOR]",
      )[lang]
    } else {
      mapOf(
        GameLanguage.ES to "Examinar triángulo de sal", GameLanguage.EN to "Inspect salt triangle", GameLanguage.PT to "Examinar triângulo de sal",
        GameLanguage.FR to "Examiner le triangle de sel", GameLanguage.DE to "Salzdreieck prüfen", GameLanguage.IT to "Esamina triangolo di sale",
      )[lang]
    }
  } ?: kind.name

  private val dialogueTranslations: Map<String, Map<GameLanguage, String>> = mapOf(
    "intro_01" to mapOf(
      GameLanguage.EN to "Nobody went up to 4B, John... yet the mirror has been knocking since two in the morning.",
      GameLanguage.PT to "Ninguém subiu ao 4B, John... mas o espelho bate desde as duas da manhã.",
      GameLanguage.FR to "Personne n'est monté au 4B, John... mais le miroir frappe depuis deux heures.",
      GameLanguage.DE to "Niemand ging hoch in 4B, John... doch der Spiegel klopft seit zwei Uhr nachts.",
      GameLanguage.IT to "Nessuno è salito al 4B, John... ma lo specchio bussa dalle due di notte.",
    ),
    "intro_02" to mapOf(
      GameLanguage.EN to "Cash up front. If the doorway salt line is broken, I'm already too late to be polite.",
      GameLanguage.PT to "Pagamento adiantado. Se a linha de sal estiver quebrada, já cheguei tarde demais.",
      GameLanguage.FR to "Paiement d'avance. Si la ligne de sel est brisée, il est déjà trop tard.",
      GameLanguage.DE to "Bezahlung im Voraus. Wenn die Salzlinie gebrochen ist, bin ich schon zu spät.",
      GameLanguage.IT to "Pago in anticipo. Se la riga di sale è spezzata, sono già in ritardo.",
    ),
    "intro_03" to mapOf(
      GameLanguage.EN to "My sister Elena stopped answering after footsteps started behind the plaster. Bring her out before dawn.",
      GameLanguage.PT to "Minha irmã Elena parou de responder depois dos passos atrás do gesso. Tire-a dali antes do alba.",
      GameLanguage.FR to "Ma sœur Elena ne répond plus depuis les pas derrière le plâtre. Sors-la avant l'aube.",
      GameLanguage.DE to "Meine Schwester Elena antwortet nicht mehr seit den Schritten hinter dem Putz. Hol sie raus.",
      GameLanguage.IT to "Mia sorella Elena non risponde più dopo i passi dietro l'intonaco. Portala fuori.",
    ),
    "intro_04" to mapOf(
      GameLanguage.EN to "Stay under the rain. I'm lighting the brass and opening 4B. If glass shatters... don't look up.",
      GameLanguage.PT to "Fique sob a chuva. Vou acender o latão e abrir o 4B. Se vidro quebrar... não olhe.",
      GameLanguage.FR to "Reste sous la pluie. J'allume le briquet et j'ouvre le 4B. Ne regarde pas en haut.",
      GameLanguage.DE to "Bleib im Regen. Ich zünde das Feuerzeug an und öffne 4B. Schau nicht nach oben.",
      GameLanguage.IT to "Resta sotto la pioggia. Accendo l'ottone e apro il 4B. Non guardare in alto.",
    ),
    "intro_05" to mapOf(
      GameLanguage.EN to "...John... the hall is breathing. Use The Other Side to see the ash tracks, but don't linger in the rift.",
      GameLanguage.PT to "...John... o corredor respira. Use O Outro Lado para ver as pegadas de cinza, mas sem abusar.",
      GameLanguage.FR to "...John... le couloir respire. Utilise L'Autre Côté pour voir les traces de cendre.",
      GameLanguage.DE to "...John... der Flur atmet. Nutze das Jenseits für die Aschespuren, aber nicht zu lange.",
      GameLanguage.IT to "...John... il corridoio respira. Usa l'Altrove per le impronte di cenere, ma fai in fretta.",
    ),
    "door_locked" to mapOf(
      GameLanguage.EN to "The study lock won't budge. I need two clues from the apartment to break the seal.",
      GameLanguage.PT to "A fechadura do estúdio não cede. Preciso de duas pistas do apartamento.",
      GameLanguage.FR to "La serrure résiste. Il faut deux indices pour briser le sceau.",
      GameLanguage.DE to "Das Schloss rührt sich nicht. Ich brauche zwei Hinweise aus der Wohnung.",
      GameLanguage.IT to "La serratura non cede. Servono due indizi per spezzare il sigillo.",
    ),
    "rosary_found" to mapOf(
      GameLanguage.EN to "A broken rosary by the sink. Still carries weight—it softens the mirror's bite by 35%.",
      GameLanguage.PT to "Um rosário quebrado perto da pia. Reduz a perda de sanidade no banheiro em 35%.",
      GameLanguage.FR to "Un rosaire brisé. Il réduit la perte de raison dans la salle de bain de 35%.",
      GameLanguage.DE to "Ein zerbrochener Rosenkranz. Verringert den Wahnsinn-Verlust im Bad um 35%.",
      GameLanguage.IT to "Un rosario spezzato. Riduce il drenaggio di sanità in bagno del 35%.",
    ),
    "contract_found" to mapOf(
      GameLanguage.EN to "A contract signed in ash. Someone opened the threshold on purpose using Elena's name.",
      GameLanguage.PT to "Um contrato assinado em cinzas. Alguém abriu o limiar usando o nome de Elena.",
      GameLanguage.FR to "Un contrat signé de cendres. Quelqu'un a ouvert le seuil avec le nom d'Elena.",
      GameLanguage.DE to "Ein Vertrag aus Asche. Jemand hat die Schwelle mit Elenas Namen geöffnet.",
      GameLanguage.IT to "Un contratto firmato in cenere. Qualcuno ha aperto la soglia col nome di Elena.",
    ),
    "shard_found" to mapOf(
      GameLanguage.EN to "The mirror shard fits the central triangle. Time to finish the ritual in the study.",
      GameLanguage.PT to "O fragmento encaixa no triângulo central. Hora de concluir o ritual.",
      GameLanguage.FR to "L'éclat s'emboîte dans le triangle central. Finissons le rituel.",
      GameLanguage.DE to "Die Scherbe passt ins Dreieck. Zeit, das Ritual zu beenden.",
      GameLanguage.IT to "Il frammento entra nel triangolo centrale. Ora chiudiamo il rituale.",
    ),
    "sigil_ready" to mapOf(
      GameLanguage.EN to "The circle is complete, John... Decide fast! Burn the contract or speak the true name behind the rift.",
      GameLanguage.PT to "O círculo está completo, John... Queime o contrato ou leia o nome real atrás da fenda.",
      GameLanguage.FR to "Le cercle est complet, John... Brûle le contrat ou lis le vrai nom.",
      GameLanguage.DE to "Der Kreis ist komplett, John... Verbrenn den Vertrag oder sprich den wahren Namen.",
      GameLanguage.IT to "Il cerchio è completo, John... Brucia il contratto o pronuncia il vero nome.",
    ),
    "sigil_ready_john" to mapOf(
      GameLanguage.EN to "Both doors charge interest. The lighter burns clean; the true name weighs heavier than lead.",
      GameLanguage.PT to "As duas saídas cobram juros. O isqueiro arde limpo; o nome real pesa mais que chumbo.",
      GameLanguage.FR to "Les deux issues ont un prix. Le feu est net ; le vrai nom pèse plus que le plomb.",
      GameLanguage.DE to "Beide Wege kosten Zinsen. Das Feuer brennt sauber; der Name wiegt schwerer als Blei.",
      GameLanguage.IT to "Entrambe le uscite hanno un prezzo. Il fuoco è pulito; il vero nome pesa più del piombo.",
    ),
  )

  fun gameOverTitle(lang: GameLanguage, reason: GameOverReason?): String = when (reason) {
    GameOverReason.MIND -> mapOf(
      GameLanguage.ES to "RUPTURA MENTAL", GameLanguage.EN to "SHATTERED MIND", GameLanguage.PT to "RUPTURA MENTAL",
      GameLanguage.FR to "ESPRIT BRISÉ", GameLanguage.DE to "VERSTAND ZERBROCHEN", GameLanguage.IT to "MENTE SPEZZATA",
    )[lang]
    GameOverReason.BODY -> mapOf(
      GameLanguage.ES to "DESGARRO FÍSICO", GameLanguage.EN to "TORN FLESH", GameLanguage.PT to "CORPO RASGADO",
      GameLanguage.FR to "CHAIR DÉCHIRÉE", GameLanguage.DE to "KÖRPER ZERRISSEN", GameLanguage.IT to "CORPO LACERATO",
    )[lang]
    GameOverReason.UMBRAL -> mapOf(
      GameLanguage.ES to "ATRAPADO EN EL UMBRAL", GameLanguage.EN to "TAKEN BY THE THRESHOLD", GameLanguage.PT to "PRESO NO LIMIAR",
      GameLanguage.FR to "PRIS PAR LE SEUIL", GameLanguage.DE to "VON DER SCHWELLE GEHOLT", GameLanguage.IT to "INTRAPPOLATO NELLA SOGLIA",
    )[lang]
    null -> "GAME OVER"
  } ?: "GAME OVER"
}
