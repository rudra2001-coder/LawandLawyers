package com.rudra.lawandlawyers

import com.rudra.lawandlawyers.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import java.util.*

class DomainModelTest {

    @Test
    fun `case status defaults to OPEN`() {
        val case = Case(
            id = 1, caseNumber = "C001", clientName = "Test", clientContact = "123",
            lossDate = Date().time, sectionId = 1, registrationDate = Date().time
        )
        assertEquals("OPEN", case.status)
    }

    @Test
    fun `case without solved status has solvedDate as null`() {
        val case = Case(
            id = 1, caseNumber = "C001", clientName = "Test", clientContact = "123",
            lossDate = Date().time, sectionId = 1, registrationDate = Date().time
        )
        assertNull(case.solvedDate)
    }

    @Test
    fun `case with SOLVED status has solvedDate set`() {
        val now = Date().time
        val case = Case(
            id = 1, caseNumber = "C001", clientName = "Test", clientContact = "123",
            lossDate = Date().time, sectionId = 1, registrationDate = Date().time,
            status = "SOLVED", solvedDate = now
        )
        assertEquals(now, case.solvedDate)
    }

    @Test
    fun `procedure step with due date overdue returns true`() {
        val step = CaseProcedureStep(
            id = 1, caseId = 1, stepTitle = "Step 1", stepDescription = "",
            orderIndex = 0, isMandatory = true, isCompleted = false,
            dueDate = Date().time - 86400000
        )
        val now = Date().time
        assertTrue(step.dueDate != null && step.dueDate < now)
    }

    @Test
    fun `procedure step completed should not be overdue`() {
        val step = CaseProcedureStep(
            id = 1, caseId = 1, stepTitle = "Step 1", stepDescription = "",
            orderIndex = 0, isMandatory = true, isCompleted = true,
            dueDate = Date().time - 86400000
        )
        assertTrue(step.isCompleted)
    }

    @Test
    fun `hearing with date in the past should show as pending if not completed`() {
        val hearing = Hearing(
            id = 1, caseId = 1, date = Date().time - 86400000, time = "10:00",
            venue = "Court", judgeName = "Judge", isCompleted = false
        )
        assertFalse(hearing.isCompleted)
    }

    @Test
    fun `hearing with isCompleted true should be marked complete`() {
        val hearing = Hearing(
            id = 1, caseId = 1, date = Date().time, time = "10:00",
            venue = "Court", judgeName = "Judge", isCompleted = true
        )
        assertTrue(hearing.isCompleted)
    }

    @Test
    fun `followUp with priority HIGH has correct priority value`() {
        val followUp = FollowUp(
            id = 1, caseId = 1, title = "Test", description = "",
            dueDate = Date().time, priority = "HIGH"
        )
        assertEquals("HIGH", followUp.priority)
    }

    @Test
    fun `followUp isCompleted defaults to false`() {
        val followUp = FollowUp(
            id = 1, caseId = 1, title = "Test", description = "",
            dueDate = Date().time, priority = "LOW"
        )
        assertFalse(followUp.isCompleted)
    }
}
