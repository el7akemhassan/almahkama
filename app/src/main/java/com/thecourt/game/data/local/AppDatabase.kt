package com.thecourt.game.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CaseEntity::class,
        SuspectEntity::class,
        WitnessEntity::class,
        EvidenceEntity::class,
        DialogueEntity::class,
        BoardConnectionEntity::class,
        VerdictEntity::class,
        PlayerStateEntity::class,
        AchievementEntity::class,
        SaveSlotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courtDao(): CourtDao
}
