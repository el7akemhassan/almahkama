package com.thecourt.game.di

import android.content.Context
import androidx.room.Room
import com.thecourt.game.data.local.AppDatabase
import com.thecourt.game.data.local.CourtDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "the_court.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideCourtDao(database: AppDatabase): CourtDao = database.courtDao()
}
