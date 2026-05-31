package com.rudra.lawandlawyers.domain.usecase

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.rudra.lawandlawyers.data.repository.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class GenerateCasePdfUseCase @Inject constructor(
    private val caseRepository: CaseRepository,
    private val caseProcedureStepRepository: CaseProcedureStepRepository,
    private val hearingRepository: HearingRepository,
    private val followUpRepository: FollowUpRepository,
    private val sectionRepository: SectionRepository
) {
    suspend operator fun invoke(context: Context, caseId: Long): File {
        val case = caseRepository.getCaseById(caseId) ?: throw Exception("Case not found")
        val section = sectionRepository.getSectionById(case.sectionId)
        val steps = caseProcedureStepRepository.getStepsByCaseSync(caseId)
        val hearings = hearingRepository.getHearingsByCase(caseId)
        val followUps = followUpRepository.getFollowUpsByCase(caseId)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var y = 50f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        val titlePaint = Paint().apply {
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        }
        val headerPaint = Paint().apply {
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        }
        val bodyPaint = Paint().apply {
            textSize = 12f
        }

        canvas.drawText("Case Report: ${case.caseNumber}", 40f, y, titlePaint)
        y += 40f

        canvas.drawText("Client: ${case.clientName}", 40f, y, headerPaint)
        y += 20f
        canvas.drawText("Contact: ${case.clientContact}", 40f, y, bodyPaint)
        y += 20f
        canvas.drawText("Loss Date: ${dateFormat.format(Date(case.lossDate))}", 40f, y, bodyPaint)
        y += 20f
        canvas.drawText("Section: ${section?.title ?: "N/A"}", 40f, y, bodyPaint)
        y += 20f
        canvas.drawText("Status: ${case.status}", 40f, y, bodyPaint)
        y += 30f

        canvas.drawText("Procedure Steps:", 40f, y, headerPaint)
        y += 25f
        steps.forEach { step ->
            val check = if (step.isCompleted) "[x]" else "[ ]"
            canvas.drawText("$check ${step.stepTitle}", 50f, y, bodyPaint)
            y += 18f
        }
        y += 15f

        canvas.drawText("Hearings:", 40f, y, headerPaint)
        y += 25f
        hearings.collect { list ->
            list.forEach { hearing ->
                canvas.drawText("${dateFormat.format(Date(hearing.date))} at ${hearing.time} - ${hearing.venue}", 50f, y, bodyPaint)
                y += 18f
            }
        }
        y += 15f

        canvas.drawText("Follow-ups:", 40f, y, headerPaint)
        y += 25f
        followUps.collect { list ->
            list.forEach { fu ->
                canvas.drawText("${fu.title} (Due: ${dateFormat.format(Date(fu.dueDate))})", 50f, y, bodyPaint)
                y += 18f
            }
        }

        document.finishPage(page)

        val dir = File(context.cacheDir, "pdfs")
        dir.mkdirs()
        val file = File(dir, "case_${case.caseNumber}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }
}
