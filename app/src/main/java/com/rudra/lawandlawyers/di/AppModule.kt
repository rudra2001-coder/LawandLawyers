package com.rudra.lawandlawyers.di

import android.content.Context
import androidx.room.Room
import com.rudra.lawandlawyers.data.local.LawDatabase
import com.rudra.lawandlawyers.data.local.dao.*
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
    fun provideDatabase(@ApplicationContext context: Context): LawDatabase {
        return Room.databaseBuilder(
            context,
            LawDatabase::class.java,
            "law_and_lawyers.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideSectionDao(db: LawDatabase): SectionDao = db.sectionDao()
    @Provides fun provideGroupDao(db: LawDatabase): GroupDao = db.groupDao()
    @Provides fun provideProcedureDao(db: LawDatabase): ProcedureDao = db.procedureDao()
    @Provides fun provideProcedureStepDao(db: LawDatabase): ProcedureStepDao = db.procedureStepDao()
    @Provides fun provideCaseDao(db: LawDatabase): CaseDao = db.caseDao()
    @Provides fun provideCaseProcedureStepDao(db: LawDatabase): CaseProcedureStepDao = db.caseProcedureStepDao()
    @Provides fun provideHearingDao(db: LawDatabase): HearingDao = db.hearingDao()
    @Provides fun provideFollowUpDao(db: LawDatabase): FollowUpDao = db.followUpDao()
    @Provides fun provideDocumentDao(db: LawDatabase): DocumentDao = db.documentDao()
    @Provides fun provideAuditLogDao(db: LawDatabase): AuditLogDao = db.auditLogDao()
}
