package com.rudra.lawandlawyers

import com.rudra.lawandlawyers.fakes.*
import com.rudra.lawandlawyers.domain.model.*
import com.rudra.lawandlawyers.presentation.ui.screens.analytics.AnalyticsViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var caseRepo: FakeCaseRepository
    private lateinit var sectionRepo: FakeSectionRepository
    private lateinit var hearingRepo: FakeHearingRepository
    private lateinit var followUpRepo: FakeFollowUpRepository
    private lateinit var stepRepo: FakeCaseProcedureStepRepository
    private lateinit var viewModel: AnalyticsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        caseRepo = FakeCaseRepository()
        sectionRepo = FakeSectionRepository()
        hearingRepo = FakeHearingRepository()
        followUpRepo = FakeFollowUpRepository()
        stepRepo = FakeCaseProcedureStepRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `analytics shows zero state when no data`() = runTest {
        viewModel = AnalyticsViewModel(caseRepo, sectionRepo, hearingRepo, followUpRepo, stepRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        Assert.assertEquals(0, state.totalCases)
        Assert.assertEquals(0, state.solvedCases)
        Assert.assertEquals(0, state.totalHearings)
        Assert.assertEquals(0f, state.caseCompletionRate, 0.01f)
        Assert.assertFalse(state.isLoading)
    }

    @Test
    fun `analytics counts cases by status correctly`() = runTest {
        sectionRepo.addSection(Section(1, "Section 1", "Desc", 1))
        caseRepo.addCase(makeCase(1, "C001", 1, "OPEN"))
        caseRepo.addCase(makeCase(2, "C002", 1, "IN_PROGRESS"))
        caseRepo.addCase(makeCase(3, "C003", 1, "SOLVED"))
        caseRepo.addCase(makeCase(4, "C004", 1, "SOLVED"))

        viewModel = AnalyticsViewModel(caseRepo, sectionRepo, hearingRepo, followUpRepo, stepRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        Assert.assertEquals(4, state.totalCases)
        Assert.assertEquals(1, state.openCases)
        Assert.assertEquals(1, state.inProgressCases)
        Assert.assertEquals(2, state.solvedCases)
        Assert.assertEquals(0.5f, state.caseCompletionRate, 0.01f)
    }

    @Test
    fun `analytics counts hearings correctly`() = runTest {
        sectionRepo.addSection(Section(1, "Section 1", "Desc", 1))
        caseRepo.addCase(makeCase(1, "C001", 1, "OPEN"))
        hearingRepo.addHearing(makeHearing(1, 1, isCompleted = true))
        hearingRepo.addHearing(makeHearing(2, 1, isCompleted = false))

        viewModel = AnalyticsViewModel(caseRepo, sectionRepo, hearingRepo, followUpRepo, stepRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        Assert.assertEquals(2, state.totalHearings)
        Assert.assertEquals(1, state.completedHearings)
        Assert.assertEquals(1, state.pendingHearings)
        Assert.assertEquals(0.5f, state.hearingSuccessRate, 0.01f)
    }

    @Test
    fun `analytics reports overdue follow-ups`() = runTest {
        sectionRepo.addSection(Section(1, "Section 1", "Desc", 1))
        caseRepo.addCase(makeCase(1, "C001", 1, "OPEN"))
        caseRepo.addCase(makeCase(2, "C002", 1, "OPEN"))
        val yesterday = Date().time - 86400000
        followUpRepo.addFollowUp(
            FollowUp(1, 1, "Overdue", "", yesterday, "HIGH", isCompleted = false)
        )
        followUpRepo.addFollowUp(
            FollowUp(2, 2, "Future", "", Date().time + 86400000, "LOW", isCompleted = false)
        )

        viewModel = AnalyticsViewModel(caseRepo, sectionRepo, hearingRepo, followUpRepo, stepRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        Assert.assertEquals(1, state.overdueFollowUps)
        Assert.assertTrue(state.totalFollowUps > 0)
    }

    @Test
    fun `analytics computes section stats`() = runTest {
        val sectionId = 1L
        sectionRepo.addSection(Section(sectionId, "IPC", "Indian Penal Code", 1))
        caseRepo.addCase(makeCase(1, "C001", sectionId, "SOLVED"))
        caseRepo.addCase(makeCase(2, "C002", sectionId, "OPEN"))

        viewModel = AnalyticsViewModel(caseRepo, sectionRepo, hearingRepo, followUpRepo, stepRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        Assert.assertEquals(1, state.sectionStats.size)
        Assert.assertEquals("IPC", state.sectionStats[0].sectionName)
        Assert.assertEquals(2, state.sectionStats[0].totalCases)
        Assert.assertEquals(1, state.sectionStats[0].solvedCases)
    }

    private fun makeCase(id: Long, number: String, sectionId: Long, status: String) = Case(
        id = id, caseNumber = number, clientName = "Client", clientContact = "123",
        lossDate = Date().time, sectionId = sectionId, registrationDate = Date().time,
        status = status, solvedDate = if (status == "SOLVED") Date().time else null
    )

    private fun makeHearing(id: Long, caseId: Long, isCompleted: Boolean) = Hearing(
        id = id, caseId = caseId, date = Date().time, time = "10:00",
        venue = "Court", judgeName = "Judge", isCompleted = isCompleted
    )
}
