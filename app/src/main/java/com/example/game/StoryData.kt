package com.example.game

object StoryData {
  val clues: Map<String, ClueNote> = mapOf(
    "CLUE_CONTRACT" to ClueNote(
      id = "CLUE_CONTRACT",
      title = "Nota de contrato (ITM-03b)",
      text = "Firmada con ceniza: «El umbral del 4B reclama una hermana por cada nombre pronunciado.»",
    ),
    "CLUE_ROSARY" to ClueNote(
      id = "CLUE_ROSARY",
      title = "Rosario roto (ITM-03)",
      text = "Las cuentas de madera siguen tibias. Reduce el drenaje de Cordura en el baño en un 35%.",
    ),
    "CLUE_TAPE" to ClueNote(
      id = "CLUE_TAPE",
      title = "Grabación del 4B (ITM-04)",
      text = "La voz de Elena se corta con golpes huecos: «No mires el espejo sin tiza. Reproducirla atrae a la sombra.»",
    ),
    "CLUE_SHARD" to ClueNote(
      id = "CLUE_SHARD",
      title = "Fragmento de espejo (ITM-05)",
      text = "Refleja un cuarto que ya no existe. Pieza necesaria para activar [SIGIL-ANCHOR].",
    ),
  )

  val dialogues: Map<String, DialogueNode> = mapOf(
    // ACTO I - La lluvia y el encargo
    "intro_01" to DialogueNode(
      id = "intro_01",
      speaker = CharacterId.MATEO,
      expression = PortraitExpression.MATEO_WORRIED,
      veil = false,
      text = "No subió nadie al 4B, John... pero el espejo lleva golpeando desde las dos de la madrugada.",
      nextId = "intro_02",
    ),
    "intro_02" to DialogueNode(
      id = "intro_02",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_SMOKE,
      veil = false,
      text = "Cobro por adelantado. Si la puerta tiene la línea de sal rota, ya llego tarde para ser amable.",
      nextId = "intro_03",
    ),
    "intro_03" to DialogueNode(
      id = "intro_03",
      speaker = CharacterId.MATEO,
      expression = PortraitExpression.MATEO_WORRIED,
      veil = false,
      text = "Mi hermana Elena dejó de contestar después de oír pasos detrás del yeso. Sácale de allí antes del alba.",
      nextId = "intro_04",
    ),
    "intro_04" to DialogueNode(
      id = "intro_04",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_TENSE,
      veil = false,
      text = "Quédate bajo la lluvia. Voy a encender el latón y abrir el 4B. Si escuchas cristal... no mires arriba.",
      nextId = "intro_05",
    ),
    "intro_05" to DialogueNode(
      id = "intro_05",
      speaker = CharacterId.ELENA,
      expression = PortraitExpression.ELENA_VEIL,
      veil = true,
      text = "...John... el pasillo respira. Usa El Otro Lado para ver las huellas de ceniza, pero no abuses de la grieta.",
      setMode = GameMode.GAMEPLAY,
    ),

    // Interacciones dentro del juego
    "mateo_repeat" to DialogueNode(
      id = "mateo_repeat",
      speaker = CharacterId.MATEO,
      expression = PortraitExpression.MATEO_WORRIED,
      veil = false,
      text = "La puerta norte lleva al pasillo del 4B. Encuentra dos pistas en el baño o la cocina para abrir el estudio.",
      setMode = GameMode.GAMEPLAY,
    ),
    "door_locked" to DialogueNode(
      id = "door_locked",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_TENSE,
      veil = false,
      text = "La cerradura del estudio no cede a la fuerza. Necesito dos pistas del departamento para romper el sello.",
      setMode = GameMode.GAMEPLAY,
    ),
    "rosary_found" to DialogueNode(
      id = "rosary_found",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_NEUTRAL,
      veil = false,
      text = "Un rosario roto junto al lavabo. Todavía guarda peso: calmará la mente frente al espejo.",
      unlockClue = "CLUE_ROSARY",
      setMode = GameMode.GAMEPLAY,
    ),
    "mirror_covered" to DialogueNode(
      id = "mirror_covered",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_SMOKE,
      veil = false,
      text = "Una línea de tiza cruzada sobre el marco. Ya no puede morderme la cabeza desde el cristal.",
      setMode = GameMode.GAMEPLAY,
    ),
    "window_closed" to DialogueNode(
      id = "window_closed",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_NEUTRAL,
      veil = false,
      text = "Cerrada. Menos corriente, menos ruido para lo que sea que camina detrás del yeso.",
      setMode = GameMode.GAMEPLAY,
    ),
    "contract_found" to DialogueNode(
      id = "contract_found",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_TENSE,
      veil = true,
      text = "Un contrato firmado en ceniza. Alguien abrió el umbral a propósito usando el nombre de Elena.",
      unlockClue = "CLUE_CONTRACT",
      setMode = GameMode.GAMEPLAY,
    ),
    "salt_found" to DialogueNode(
      id = "salt_found",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_SMOKE,
      veil = false,
      text = "Sal gruesa y tiza bendita. Nunca sobra munición cuando el pasillo empieza a sangrar.",
      setMode = GameMode.GAMEPLAY,
    ),
    "recorder_found" to DialogueNode(
      id = "recorder_found",
      speaker = CharacterId.ELENA,
      expression = PortraitExpression.ELENA_PLEADING,
      veil = true,
      text = "«...Si oyes esto, ya encontré la grieta. Reproduce la cinta solo para distraer a la Sombra...»",
      unlockClue = "CLUE_TAPE",
      setMode = GameMode.GAMEPLAY,
    ),
    "shard_found" to DialogueNode(
      id = "shard_found",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_VEIL,
      veil = true,
      text = "El fragmento de espejo encaja en el triángulo central. Es hora de terminar el ritual en el estudio.",
      unlockClue = "CLUE_SHARD",
      setMode = GameMode.GAMEPLAY,
    ),
    "study_unlock_notice" to DialogueNode(
      id = "study_unlock_notice",
      speaker = CharacterId.ELENA,
      expression = PortraitExpression.ELENA_PLEADING,
      veil = true,
      text = "¡La puerta del estudio se abrió! Ven antes de que el yeso termine de caer...",
      setMode = GameMode.GAMEPLAY,
    ),
    "sigil_incomplete" to DialogueNode(
      id = "sigil_incomplete",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_NEUTRAL,
      veil = false,
      text = "El triángulo [SIGIL-ANCHOR] está trazado a medias. Falta el fragmento de espejo de este mismo cuarto.",
      setMode = GameMode.GAMEPLAY,
    ),
    "sigil_ready" to DialogueNode(
      id = "sigil_ready",
      speaker = CharacterId.ELENA,
      expression = PortraitExpression.ELENA_PLEADING,
      veil = true,
      text = "El círculo está completo, John... ¡Decide rápido! Quema el contrato o lee el nombre real detrás de la grieta.",
      nextId = "sigil_ready_john",
    ),
    "sigil_ready_john" to DialogueNode(
      id = "sigil_ready_john",
      speaker = CharacterId.JOHN,
      expression = PortraitExpression.JOHN_VEIL,
      veil = true,
      text = "Las dos salidas cobran intereses. El encendedor arde; el nombre real pesa más que el plomo.",
      showEndingChoice = true,
    ),
  )

  val endingATitle = "FINAL A · CENIZA LIMPIA"
  val endingAText = "John acerca el encendedor de latón al contrato. El fuego ámbar recorre el triángulo de sal y sella el espejo del 4B.\n\nElena cruza el umbral respirando aire húmedo. John pierde unas horas de memoria —y algo más que no dice— mientras la lluvia limpia el callejón."

  val endingBTitle = "FINAL B · EL NOMBRE REAL"
  val endingBText = "John pronuncia las sílabas grabadas en la grieta. La Sombra del Yeso se arrodilla y se rompe en polvo azul.\n\nElena escapa... pero en cada charco del callejón, la mirada de John ahora se retrasa un segundo. El 4B se cerró; otra puerta quedó entreabierta."
}
