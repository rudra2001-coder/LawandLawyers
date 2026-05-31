package com.rudra.lawandlawyers.di

import com.rudra.lawandlawyers.data.repository.AuditLogRepository
import com.rudra.lawandlawyers.data.repository.AuditLogRepositoryImpl
import com.rudra.lawandlawyers.data.repository.CaseProcedureStepRepository
import com.rudra.lawandlawyers.data.repository.CaseProcedureStepRepositoryImpl
import com.rudra.lawandlawyers.data.repository.CaseRepository
import com.rudra.lawandlawyers.data.repository.CaseRepositoryImpl
import com.rudra.lawandlawyers.data.repository.DocumentRepository
import com.rudra.lawandlawyers.data.repository.DocumentRepositoryImpl
import com.rudra.lawandlawyers.data.repository.FollowUpRepository
import com.rudra.lawandlawyers.data.repository.FollowUpRepositoryImpl
import com.rudra.lawandlawyers.data.repository.GroupRepository
import com.rudra.lawandlawyers.data.repository.GroupRepositoryImpl
import com.rudra.lawandlawyers.data.repository.HearingRepository
import com.rudra.lawandlawyers.data.repository.HearingRepositoryImpl
import com.rudra.lawandlawyers.data.repository.ProcedureRepository
import com.rudra.lawandlawyers.data.repository.ProcedureRepositoryImpl
import com.rudra.lawandlawyers.data.repository.ProcedureStepRepository
import com.rudra.lawandlawyers.data.repository.ProcedureStepRepositoryImpl
import com.rudra.lawandlawyers.data.repository.SectionRepository
import com.rudra.lawandlawyers.data.repository.SectionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindCaseRepository(impl: CaseRepositoryImpl): CaseRepository

    @Binds @Singleton
    abstract fun bindSectionRepository(impl: SectionRepositoryImpl): SectionRepository

    @Binds @Singleton
    abstract fun bindGroupRepository(impl: GroupRepositoryImpl): GroupRepository

    @Binds @Singleton
    abstract fun bindHearingRepository(impl: HearingRepositoryImpl): HearingRepository

    @Binds @Singleton
    abstract fun bindFollowUpRepository(impl: FollowUpRepositoryImpl): FollowUpRepository

    @Binds @Singleton
    abstract fun bindDocumentRepository(impl: DocumentRepositoryImpl): DocumentRepository

    @Binds @Singleton
    abstract fun bindAuditLogRepository(impl: AuditLogRepositoryImpl): AuditLogRepository

    @Binds @Singleton
    abstract fun bindProcedureRepository(impl: ProcedureRepositoryImpl): ProcedureRepository

    @Binds @Singleton
    abstract fun bindProcedureStepRepository(impl: ProcedureStepRepositoryImpl): ProcedureStepRepository

    @Binds @Singleton
    abstract fun bindCaseProcedureStepRepository(impl: CaseProcedureStepRepositoryImpl): CaseProcedureStepRepository
}
