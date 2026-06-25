package com.thecourt.game.data.local

data class SeedBundle(
    val cases: List<CaseEntity>,
    val suspects: List<SuspectEntity>,
    val witnesses: List<WitnessEntity>,
    val evidence: List<EvidenceEntity>,
    val dialogues: List<DialogueEntity>,
    val achievements: List<AchievementEntity>,
    val playerState: PlayerStateEntity
)
