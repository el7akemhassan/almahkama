package com.thecourt.game.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CourtDao {
    @Query("SELECT COUNT(*) FROM cases")
    suspend fun countCases(): Int

    @Upsert
    suspend fun upsertCases(items: List<CaseEntity>)

    @Upsert
    suspend fun upsertSuspects(items: List<SuspectEntity>)

    @Upsert
    suspend fun upsertWitnesses(items: List<WitnessEntity>)

    @Upsert
    suspend fun upsertEvidence(items: List<EvidenceEntity>)

    @Upsert
    suspend fun upsertDialogues(items: List<DialogueEntity>)

    @Upsert
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    @Upsert
    suspend fun upsertPlayerState(item: PlayerStateEntity)

    @Transaction
    suspend fun seedAll(seed: SeedBundle) {
        upsertCases(seed.cases)
        upsertSuspects(seed.suspects)
        upsertWitnesses(seed.witnesses)
        upsertEvidence(seed.evidence)
        upsertDialogues(seed.dialogues)
        upsertAchievements(seed.achievements)
        upsertPlayerState(seed.playerState)
    }

    @Query("SELECT * FROM cases ORDER BY id ASC")
    fun observeCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :caseId LIMIT 1")
    fun observeCase(caseId: Int): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE id = :caseId LIMIT 1")
    suspend fun getCase(caseId: Int): CaseEntity?

    @Query("UPDATE cases SET status = :status WHERE id = :caseId")
    suspend fun updateCaseStatus(caseId: Int, status: String)

    @Query("SELECT * FROM suspects WHERE caseId = :caseId ORDER BY name ASC")
    fun observeSuspects(caseId: Int): Flow<List<SuspectEntity>>

    @Query("SELECT * FROM suspects WHERE caseId = :caseId ORDER BY name ASC")
    suspend fun getSuspects(caseId: Int): List<SuspectEntity>

    @Query("SELECT * FROM witnesses WHERE caseId = :caseId ORDER BY name ASC")
    fun observeWitnesses(caseId: Int): Flow<List<WitnessEntity>>

    @Query("SELECT * FROM evidence WHERE caseId = :caseId ORDER BY id ASC")
    fun observeEvidence(caseId: Int): Flow<List<EvidenceEntity>>

    @Query("SELECT * FROM evidence WHERE caseId = :caseId ORDER BY id ASC")
    suspend fun getEvidence(caseId: Int): List<EvidenceEntity>

    @Query("UPDATE evidence SET isCollected = 1 WHERE id = :evidenceId")
    suspend fun collectEvidence(evidenceId: String)

    @Query("UPDATE evidence SET isAnalyzed = 1 WHERE id = :evidenceId")
    suspend fun analyzeEvidence(evidenceId: String)

    @Query("SELECT * FROM dialogues WHERE caseId = :caseId ORDER BY id ASC")
    fun observeDialogues(caseId: Int): Flow<List<DialogueEntity>>

    @Query("SELECT * FROM connections WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun observeConnections(caseId: Int): Flow<List<BoardConnectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnection(item: BoardConnectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerdict(item: VerdictEntity)

    @Query("SELECT * FROM verdicts WHERE caseId = :caseId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestVerdict(caseId: Int): Flow<VerdictEntity?>

    @Query("SELECT * FROM verdicts WHERE caseId = :caseId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestVerdict(caseId: Int): VerdictEntity?

    @Query("SELECT * FROM player_state WHERE id = 1 LIMIT 1")
    fun observePlayerState(): Flow<PlayerStateEntity?>

    @Query("SELECT * FROM player_state WHERE id = 1 LIMIT 1")
    suspend fun getPlayerState(): PlayerStateEntity?

    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :time WHERE id = :id")
    suspend fun unlockAchievement(id: Int, time: Long)

    @Upsert
    suspend fun upsertSaveSlot(item: SaveSlotEntity)

    @Query("SELECT * FROM save_slots ORDER BY slot ASC")
    fun observeSaveSlots(): Flow<List<SaveSlotEntity>>
}
