package com.thecourt.game.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "cases")
@Serializable
data class CaseEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val type: String,
    val district: String,
    val court: String,
    val policeStation: String,
    val dateText: String,
    val status: String,
    val difficulty: Int,
    val synopsis: String,
    val policeReport: String,
    val crimeSceneDescription: String,
    val victimName: String,
    val newspaperTemplate: String,
    val correctSuspectId: String,
    val correctMotive: String,
    val correctWeapon: String,
    val correctTimeline: String,
    val xpReward: Int,
    val unlockedAfterCaseId: Int?
)

@Entity(
    tableName = "suspects",
    indices = [Index("caseId")],
    foreignKeys = [ForeignKey(entity = CaseEntity::class, parentColumns = ["id"], childColumns = ["caseId"], onDelete = ForeignKey.CASCADE)]
)
@Serializable
data class SuspectEntity(
    @PrimaryKey val id: String,
    val caseId: Int,
    val name: String,
    val age: Int,
    val occupation: String,
    val personality: String,
    val relationship: String,
    val alibi: String,
    val secret: String,
    val stress: Int,
    val confidence: Int,
    val fear: Int,
    val bodyLanguage: String,
    val isCulprit: Boolean
)

@Entity(
    tableName = "witnesses",
    indices = [Index("caseId")],
    foreignKeys = [ForeignKey(entity = CaseEntity::class, parentColumns = ["id"], childColumns = ["caseId"], onDelete = ForeignKey.CASCADE)]
)
@Serializable
data class WitnessEntity(
    @PrimaryKey val id: String,
    val caseId: Int,
    val name: String,
    val age: Int,
    val occupation: String,
    val statement: String,
    val reliability: Int,
    val fear: Int,
    val hiddenDetail: String
)

@Entity(
    tableName = "evidence",
    indices = [Index("caseId")],
    foreignKeys = [ForeignKey(entity = CaseEntity::class, parentColumns = ["id"], childColumns = ["caseId"], onDelete = ForeignKey.CASCADE)]
)
@Serializable
data class EvidenceEntity(
    @PrimaryKey val id: String,
    val caseId: Int,
    val title: String,
    val category: String,
    val description: String,
    val location: String,
    val reliability: String,
    val analysisType: String,
    val labResult: String,
    val isCollected: Boolean,
    val isAnalyzed: Boolean,
    val trustScore: Int
)

@Entity(
    tableName = "dialogues",
    indices = [Index("caseId"), Index("characterId")],
    foreignKeys = [ForeignKey(entity = CaseEntity::class, parentColumns = ["id"], childColumns = ["caseId"], onDelete = ForeignKey.CASCADE)]
)
@Serializable
data class DialogueEntity(
    @PrimaryKey val id: String,
    val caseId: Int,
    val characterId: String,
    val speakerName: String,
    val question: String,
    val neutralAnswer: String,
    val pressureAnswer: String,
    val contradictionHint: String
)

@Entity(tableName = "connections")
@Serializable
data class BoardConnectionEntity(
    @PrimaryKey val id: String,
    val caseId: Int,
    val fromNode: String,
    val toNode: String,
    val reasoning: String,
    val createdAt: Long
)

@Entity(tableName = "verdicts")
@Serializable
data class VerdictEntity(
    @PrimaryKey val id: String,
    val caseId: Int,
    val verdictType: String,
    val suspectId: String,
    val suspectName: String,
    val motive: String,
    val weapon: String,
    val timeline: String,
    val score: Int,
    val isCorrect: Boolean,
    val judgmentText: String,
    val newspaperArticle: String,
    val createdAt: Long
)

@Entity(tableName = "player_state")
@Serializable
data class PlayerStateEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int,
    val level: Int,
    val rank: String,
    val judgeReputation: Int,
    val policeReputation: Int,
    val mediaReputation: Int,
    val publicTrust: Int,
    val lawyerTrust: Int,
    val victimFamilyTrust: Int,
    val activeCaseId: Int?
)

@Entity(tableName = "achievements")
@Serializable
data class AchievementEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val xpReward: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long?
)

@Entity(tableName = "save_slots")
@Serializable
data class SaveSlotEntity(
    @PrimaryKey val slot: Int,
    val title: String,
    val savedAt: Long,
    val activeCaseId: Int?,
    val xp: Int,
    val level: Int,
    val summary: String
)
