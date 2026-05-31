package com.rudra.lawandlawyers

import android.content.Context
import com.rudra.lawandlawyers.data.local.LawDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupManager(private val context: Context) {

    private val db: LawDatabase get() = LawDatabaseHolder.getDatabase(context)

    private val backupDir: File
        get() = File(context.filesDir, "backups").also { it.mkdirs() }

    suspend fun performBackup(): File = withContext(Dispatchers.IO) {
        val json = JSONObject()

        json.put("version", 1)
        json.put("timestamp", System.currentTimeMillis())
        json.put("appName", "LawAndLawyers")

        json.put("groups", JSONArray().apply {
            db.groupDao().getAllGroupsSync().forEach { group ->
                put(JSONObject().apply {
                    put("id", group.id)
                    put("name", group.name)
                    put("defaultProcedureId", group.defaultProcedureId)
                })
            }
        })

        json.put("sections", JSONArray().apply {
            db.sectionDao().getAllSectionsSync().forEach { section ->
                put(JSONObject().apply {
                    put("id", section.id)
                    put("sectionNumber", section.sectionNumber)
                    put("title", section.title)
                    put("details", section.details)
                    put("groupId", section.groupId)
                })
            }
        })

        json.put("procedures", JSONArray().apply {
            db.procedureDao().getAllProceduresSync().forEach { proc ->
                put(JSONObject().apply {
                    put("id", proc.id)
                    put("name", proc.name)
                    put("ownerType", proc.ownerType)
                    put("ownerId", proc.ownerId)
                })
            }
        })

        json.put("procedureSteps", JSONArray().apply {
            db.procedureStepDao().getAllStepsSync().forEach { step ->
                put(JSONObject().apply {
                    put("id", step.id)
                    put("procedureId", step.procedureId)
                    put("orderIndex", step.orderIndex)
                    put("title", step.title)
                    put("description", step.description)
                    put("isMandatory", step.isMandatory)
                    put("estimatedDays", step.estimatedDays)
                })
            }
        })

        json.put("cases", JSONArray().apply {
            db.caseDao().getAllCasesSync().forEach { case ->
                put(JSONObject().apply {
                    put("id", case.id)
                    put("caseNumber", case.caseNumber)
                    put("clientName", case.clientName)
                    put("clientContact", case.clientContact)
                    put("lossDate", case.lossDate)
                    put("description", case.description)
                    put("sectionId", case.sectionId)
                    put("status", case.status)
                    put("registrationDate", case.registrationDate)
                })
            }
        })

        json.put("caseProcedureSteps", JSONArray().apply {
            db.caseProcedureStepDao().getAllStepsSync().forEach { step ->
                put(JSONObject().apply {
                    put("id", step.id)
                    put("caseId", step.caseId)
                    put("stepTitle", step.stepTitle)
                    put("stepDescription", step.stepDescription)
                    put("orderIndex", step.orderIndex)
                    put("isMandatory", step.isMandatory)
                    put("isCompleted", step.isCompleted)
                    put("completedDate", step.completedDate)
                    put("dueDate", step.dueDate)
                })
            }
        })

        json.put("hearings", JSONArray().apply {
            db.hearingDao().getAllHearingsSync().forEach { hearing ->
                put(JSONObject().apply {
                    put("id", hearing.id)
                    put("caseId", hearing.caseId)
                    put("date", hearing.date)
                    put("time", hearing.time)
                    put("venue", hearing.venue)
                    put("judgeName", hearing.judgeName)
                    put("notes", hearing.notes)
                    put("isCompleted", hearing.isCompleted)
                })
            }
        })

        json.put("followUps", JSONArray().apply {
            db.followUpDao().getAllFollowUpsSync().forEach { followUp ->
                put(JSONObject().apply {
                    put("id", followUp.id)
                    put("caseId", followUp.caseId)
                    put("title", followUp.title)
                    put("dueDate", followUp.dueDate)
                    put("isCompleted", followUp.isCompleted)
                    put("priority", followUp.priority)
                })
            }
        })

        json.put("documents", JSONArray().apply {
            db.documentDao().getAllDocumentsSync().forEach { doc ->
                put(JSONObject().apply {
                    put("id", doc.id)
                    put("caseId", doc.caseId)
                    put("fileName", doc.fileName)
                    put("filePath", doc.filePath)
                    put("mimeType", doc.mimeType)
                    put("fileSize", doc.fileSize)
                    put("createdAt", doc.createdAt)
                })
            }
        })

        json.put("auditLogs", JSONArray().apply {
            db.auditLogDao().getAllSync().forEach { log ->
                put(JSONObject().apply {
                    put("id", log.id)
                    put("caseId", log.caseId)
                    put("action", log.action)
                    put("entityType", log.entityType)
                    put("entityId", log.entityId)
                    put("description", log.description)
                    put("oldValue", log.oldValue)
                    put("newValue", log.newValue)
                    put("timestamp", log.timestamp)
                })
            }
        })

        val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US)
        val fileName = "backup_${dateFormat.format(Date())}.json"
        val backupFile = File(backupDir, fileName)

        backupFile.writeText(json.toString(2))

        cleanupOldBackups()

        backupFile
    }

    suspend fun restoreFromBackup(inputStream: InputStream): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val reader = BufferedReader(InputStreamReader(inputStream))
            val stringBuilder = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                stringBuilder.append(line)
            }
            val json = JSONObject(stringBuilder.toString())

            db.clearAllTables()

            val groups = json.getJSONArray("groups")
            for (i in 0 until groups.length()) {
                val obj = groups.getJSONObject(i)
                db.groupDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.GroupEntity(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        defaultProcedureId = obj.optLong("defaultProcedureId", -1).let { if (it == -1L) null else it }
                    )
                )
            }

            val sections = json.getJSONArray("sections")
            for (i in 0 until sections.length()) {
                val obj = sections.getJSONObject(i)
                db.sectionDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.SectionEntity(
                        id = obj.getLong("id"),
                        sectionNumber = obj.getString("sectionNumber"),
                        title = obj.getString("title"),
                        details = obj.getString("details"),
                        groupId = obj.optLong("groupId", -1).let { if (it == -1L) null else it }
                    )
                )
            }

            val procedures = json.getJSONArray("procedures")
            for (i in 0 until procedures.length()) {
                val obj = procedures.getJSONObject(i)
                db.procedureDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.ProcedureEntity(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        ownerType = obj.getString("ownerType"),
                        ownerId = obj.getLong("ownerId")
                    )
                )
            }

            val procedureSteps = json.getJSONArray("procedureSteps")
            for (i in 0 until procedureSteps.length()) {
                val obj = procedureSteps.getJSONObject(i)
                db.procedureStepDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.ProcedureStepEntity(
                        id = obj.getLong("id"),
                        procedureId = obj.getLong("procedureId"),
                        orderIndex = obj.getInt("orderIndex"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        isMandatory = obj.getBoolean("isMandatory"),
                        estimatedDays = obj.optInt("estimatedDays", -1).let { if (it == -1) null else it }
                    )
                )
            }

            val cases = json.getJSONArray("cases")
            for (i in 0 until cases.length()) {
                val obj = cases.getJSONObject(i)
                db.caseDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.CaseEntity(
                        id = obj.getLong("id"),
                        caseNumber = obj.getString("caseNumber"),
                        clientName = obj.getString("clientName"),
                        clientContact = obj.getString("clientContact"),
                        lossDate = obj.getLong("lossDate"),
                        description = obj.getString("description"),
                        sectionId = obj.getLong("sectionId"),
                        status = obj.getString("status"),
                        registrationDate = obj.getLong("registrationDate")
                    )
                )
            }

            val caseSteps = json.getJSONArray("caseProcedureSteps")
            for (i in 0 until caseSteps.length()) {
                val obj = caseSteps.getJSONObject(i)
                db.caseProcedureStepDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.CaseProcedureStepEntity(
                        id = obj.getLong("id"),
                        caseId = obj.getLong("caseId"),
                        stepTitle = obj.getString("stepTitle"),
                        stepDescription = obj.getString("stepDescription"),
                        orderIndex = obj.getInt("orderIndex"),
                        isMandatory = obj.getBoolean("isMandatory"),
                        isCompleted = obj.getBoolean("isCompleted"),
                        completedDate = obj.optLong("completedDate", -1).let { if (it == -1L) null else it },
                        dueDate = obj.optLong("dueDate", -1).let { if (it == -1L) null else it }
                    )
                )
            }

            val hearings = json.getJSONArray("hearings")
            for (i in 0 until hearings.length()) {
                val obj = hearings.getJSONObject(i)
                db.hearingDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.HearingEntity(
                        id = obj.getLong("id"),
                        caseId = obj.getLong("caseId"),
                        date = obj.getLong("date"),
                        time = obj.getString("time"),
                        venue = obj.getString("venue"),
                        judgeName = obj.getString("judgeName"),
                        notes = obj.getString("notes"),
                        isCompleted = obj.getBoolean("isCompleted")
                    )
                )
            }

            val followUps = json.getJSONArray("followUps")
            for (i in 0 until followUps.length()) {
                val obj = followUps.getJSONObject(i)
                db.followUpDao().insert(
                    com.rudra.lawandlawyers.data.local.entity.FollowUpEntity(
                        id = obj.getLong("id"),
                        caseId = obj.getLong("caseId"),
                        title = obj.getString("title"),
                        dueDate = obj.getLong("dueDate"),
                        isCompleted = obj.getBoolean("isCompleted"),
                        priority = obj.getInt("priority")
                    )
                )
            }

            val documentsJson = json.optJSONArray("documents")
            if (documentsJson != null) {
                for (i in 0 until documentsJson.length()) {
                    val obj = documentsJson.getJSONObject(i)
                    db.documentDao().insert(
                        com.rudra.lawandlawyers.data.local.entity.DocumentEntity(
                            id = obj.getLong("id"),
                            caseId = obj.getLong("caseId"),
                            fileName = obj.getString("fileName"),
                            filePath = obj.getString("filePath"),
                            mimeType = obj.getString("mimeType"),
                            fileSize = obj.getLong("fileSize"),
                            createdAt = obj.getLong("createdAt")
                        )
                    )
                }
            }

            val auditLogsJson = json.optJSONArray("auditLogs")
            if (auditLogsJson != null) {
                for (i in 0 until auditLogsJson.length()) {
                    val obj = auditLogsJson.getJSONObject(i)
                    db.auditLogDao().insert(
                        com.rudra.lawandlawyers.data.local.entity.AuditLogEntity(
                            id = obj.getLong("id"),
                            caseId = obj.getLong("caseId"),
                            action = obj.getString("action"),
                            entityType = obj.getString("entityType"),
                            entityId = obj.getLong("entityId"),
                            description = obj.getString("description"),
                            oldValue = obj.optString("oldValue", null),
                            newValue = obj.optString("newValue", null),
                            timestamp = obj.getLong("timestamp")
                        )
                    )
                }
            }

            val totalCount = groups.length() + sections.length() + procedures.length() +
                    procedureSteps.length() + cases.length() + caseSteps.length() +
                    hearings.length() + followUps.length() + (documentsJson?.length() ?: 0) +
                    (auditLogsJson?.length() ?: 0)

            Result.success(totalCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getBackupFiles(): List<File> {
        return backupDir.listFiles()
            ?.filter { it.name.endsWith(".json") && it.name.startsWith("backup_") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun getLatestBackupFile(): File? = getBackupFiles().firstOrNull()

    fun getBackupDirSize(): Long {
        return backupDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun getBackupCount(): Int = getBackupFiles().size

    private fun cleanupOldBackups() {
        val files = getBackupFiles()
        if (files.size > 7) {
            files.drop(7).forEach { it.delete() }
        }
    }

    companion object {
        const val BACKUP_CHANNEL_ID = "backup_notifications"
    }
}
