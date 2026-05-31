package com.rudra.lawandlawyers.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rudra.lawandlawyers.data.local.dao.*
import com.rudra.lawandlawyers.data.local.entity.*

@Database(
    entities = [
        SectionEntity::class,
        GroupEntity::class,
        ProcedureEntity::class,
        ProcedureStepEntity::class,
        CaseEntity::class,
        CaseProcedureStepEntity::class,
        HearingEntity::class,
        FollowUpEntity::class,
        DocumentEntity::class,
        AuditLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class LawDatabase : RoomDatabase() {
    abstract fun sectionDao(): SectionDao
    abstract fun groupDao(): GroupDao
    abstract fun procedureDao(): ProcedureDao
    abstract fun procedureStepDao(): ProcedureStepDao
    abstract fun caseDao(): CaseDao
    abstract fun caseProcedureStepDao(): CaseProcedureStepDao
    abstract fun hearingDao(): HearingDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun documentDao(): DocumentDao
    abstract fun auditLogDao(): AuditLogDao
}
