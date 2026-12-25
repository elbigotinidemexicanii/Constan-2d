package com.example.game

object WorldData {
  const val WORLD_W = 960f
  const val WORLD_H = 540f
  const val TILE = 48f
  const val INTERACT_RANGE = 68f

  fun playableBounds(room: RoomId): RoomRect = when (room) {
    RoomId.LOC_01 -> RoomRect(60f, 128f, 840f, 360f)
    RoomId.LOC_02 -> RoomRect(72f, 118f, 816f, 368f)
    RoomId.LOC_03 -> RoomRect(160f, 130f, 640f, 340f)
    RoomId.LOC_04 -> RoomRect(120f, 130f, 720f, 340f)
    RoomId.LOC_05 -> RoomRect(96f, 114f, 768f, 376f)
  }

  fun obstacles(room: RoomId): List<RoomRect> = when (room) {
    RoomId.LOC_01 -> listOf(
      RoomRect(60f, 128f, 220f, 70f),   // Fire escape alcove
      RoomRect(710f, 220f, 180f, 110f), // Dumpster & wet crates
    )
    RoomId.LOC_02 -> listOf(
      RoomRect(180f, 160f, 92f, 44f),   // Hall bench left
      RoomRect(688f, 160f, 92f, 44f),   // Hall console right
    )
    RoomId.LOC_03 -> listOf(
      RoomRect(172f, 146f, 118f, 132f), // Bathtub left
      RoomRect(666f, 148f, 116f, 96f),  // Cracked washbasin counter
    )
    RoomId.LOC_04 -> listOf(
      RoomRect(380f, 250f, 200f, 86f),  // Wooden dining table
      RoomRect(680f, 142f, 142f, 66f),  // Kitchen counter
    )
    RoomId.LOC_05 -> listOf(
      RoomRect(130f, 152f, 136f, 68f),  // Desk left
      RoomRect(700f, 152f, 140f, 72f),  // Bookshelf right
    )
  }

  fun doors(room: RoomId): List<RoomDoor> = when (room) {
    RoomId.LOC_01 -> listOf(
      RoomDoor(
        id = "door_01_to_02",
        rect = RoomRect(416f, 102f, 128f, 52f),
        targetRoom = RoomId.LOC_02,
        spawnX = 480f,
        spawnY = 428f,
        label = "4B",
      ),
    )
    RoomId.LOC_02 -> listOf(
      RoomDoor(
        id = "door_02_to_01",
        rect = RoomRect(420f, 456f, 120f, 48f),
        targetRoom = RoomId.LOC_01,
        spawnX = 480f,
        spawnY = 188f,
        label = "SALIDA",
      ),
      RoomDoor(
        id = "door_02_to_03",
        rect = RoomRect(52f, 254f, 46f, 104f),
        targetRoom = RoomId.LOC_03,
        spawnX = 720f,
        spawnY = 310f,
        label = "BAÑO",
      ),
      RoomDoor(
        id = "door_02_to_04",
        rect = RoomRect(862f, 254f, 46f, 104f),
        targetRoom = RoomId.LOC_04,
        spawnX = 190f,
        spawnY = 310f,
        label = "COCINA",
      ),
      RoomDoor(
        id = "door_02_to_05",
        rect = RoomRect(416f, 94f, 128f, 50f),
        targetRoom = RoomId.LOC_05,
        spawnX = 480f,
        spawnY = 432f,
        label = "ESTUDIO",
        requiresLockCheck = true,
      ),
    )
    RoomId.LOC_03 -> listOf(
      RoomDoor(
        id = "door_03_to_02",
        rect = RoomRect(776f, 258f, 48f, 104f),
        targetRoom = RoomId.LOC_02,
        spawnX = 132f,
        spawnY = 304f,
        label = "PASILLO",
      ),
    )
    RoomId.LOC_04 -> listOf(
      RoomDoor(
        id = "door_04_to_02",
        rect = RoomRect(96f, 258f, 48f, 104f),
        targetRoom = RoomId.LOC_02,
        spawnX = 826f,
        spawnY = 304f,
        label = "PASILLO",
      ),
    )
    RoomId.LOC_05 -> listOf(
      RoomDoor(
        id = "door_05_to_02",
        rect = RoomRect(420f, 460f, 120f, 48f),
        targetRoom = RoomId.LOC_02,
        spawnX = 480f,
        spawnY = 178f,
        label = "PASILLO",
      ),
    )
  }

  fun interactables(state: GameUiState): List<RoomInteractable> = when (state.roomId) {
    RoomId.LOC_01 -> listOf(
      RoomInteractable(
        id = "npc_mateo",
        kind = InteractableKind.NPC_MATEO,
        x = 290f,
        y = 350f,
        radius = 74f,
        prompt = "Hablar con Mateo",
      ),
    )
    RoomId.LOC_02 -> listOf(
      RoomInteractable(
        id = "hall_candle",
        kind = InteractableKind.LIGHTER_CANDLE,
        x = 640f,
        y = 228f,
        radius = 68f,
        prompt = "Recargar encendedor",
      ),
    )
    RoomId.LOC_03 -> buildList {
      if (!state.mirrorCovered) {
        add(
          RoomInteractable(
            id = "trg_mirror",
            kind = InteractableKind.MIRROR_TRG,
            x = 620f,
            y = 196f,
            radius = 86f,
            prompt = "Cubrir espejo con tiza",
          ),
        )
      }
      if (!state.hasRosary) {
        add(
          RoomInteractable(
            id = "itm_rosary",
            kind = InteractableKind.ROSARY_ITEM,
            x = 460f,
            y = 376f,
            radius = 74f,
            prompt = "Recoger Rosario roto",
          ),
        )
      }
    }
    RoomId.LOC_04 -> buildList {
      if (!state.windowClosed) {
        add(
          RoomInteractable(
            id = "trg_draft",
            kind = InteractableKind.WINDOW_DRAFT_TRG,
            x = 480f,
            y = 152f,
            radius = 84f,
            prompt = "Cerrar ventana abierta",
          ),
        )
      }
      if (!state.saltPickupTaken) {
        add(
          RoomInteractable(
            id = "itm_salt_extra",
            kind = InteractableKind.SALT_PICKUP,
            x = 642f,
            y = 398f,
            radius = 72f,
            prompt = "Tomar Sal / Tiza extra (+3)",
          ),
        )
      }
      if (!state.hasContractNote) {
        add(
          RoomInteractable(
            id = "itm_contract_note",
            kind = InteractableKind.CONTRACT_NOTE,
            x = 340f,
            y = 304f,
            radius = 78f,
            prompt = "Examinar Nota de contrato",
          ),
        )
      }
    }
    RoomId.LOC_05 -> buildList {
      if (!state.hasRecorder) {
        add(
          RoomInteractable(
            id = "itm_recorder",
            kind = InteractableKind.RECORDER_ITEM,
            x = 228f,
            y = 248f,
            radius = 76f,
            prompt = "Recoger Grabadora",
          ),
        )
      }
      if (!state.hasMirrorShard) {
        add(
          RoomInteractable(
            id = "itm_mirror_shard",
            kind = InteractableKind.MIRROR_SHARD,
            x = 738f,
            y = 338f,
            radius = 76f,
            prompt = "Recoger Fragmento de espejo",
          ),
        )
      }
      add(
        RoomInteractable(
          id = "sigil_anchor",
          kind = InteractableKind.SIGIL_ANCHOR,
          x = 480f,
          y = 292f,
          radius = 96f,
          prompt = if (state.hasMirrorShard) "Activar [SIGIL-ANCHOR]" else "Examinar triángulo de sal",
        ),
      )
    }
  }

  fun veilFootsteps(state: GameUiState): List<FootstepAsh> = when (state.roomId) {
    RoomId.LOC_01 -> listOf(
      FootstepAsh(RoomId.LOC_01, 210f, 380f, -0.3f),
      FootstepAsh(RoomId.LOC_01, 285f, 330f, -0.6f),
      FootstepAsh(RoomId.LOC_01, 355f, 275f, -0.8f),
      FootstepAsh(RoomId.LOC_01, 425f, 222f, -1.0f),
      FootstepAsh(RoomId.LOC_01, 476f, 168f, -1.4f),
    )
    RoomId.LOC_02 -> buildList {
      // Guide towards missing clue or unlocked study
      if (!state.hasRosary) {
        for (i in 0..5) {
          add(FootstepAsh(RoomId.LOC_02, 460f - i * 62f, 312f + if (i % 2 == 0) -8f else 8f, 3.14f))
        }
      }
      if (!state.hasContractNote) {
        for (i in 0..5) {
          add(FootstepAsh(RoomId.LOC_02, 505f + i * 62f, 304f + if (i % 2 == 0) -8f else 8f, 0f))
        }
      }
      if (state.studyUnlocked) {
        for (i in 0..4) {
          add(FootstepAsh(RoomId.LOC_02, 480f + if (i % 2 == 0) -10f else 10f, 345f - i * 50f, -1.57f))
        }
      }
    }
    RoomId.LOC_05 -> listOf(
      FootstepAsh(RoomId.LOC_05, 480f, 400f, -1.57f),
      FootstepAsh(RoomId.LOC_05, 535f, 360f, -0.9f),
      FootstepAsh(RoomId.LOC_05, 625f, 342f, -0.1f),
      FootstepAsh(RoomId.LOC_05, 700f, 340f, 0f),
    )
    else -> emptyList()
  }
}
