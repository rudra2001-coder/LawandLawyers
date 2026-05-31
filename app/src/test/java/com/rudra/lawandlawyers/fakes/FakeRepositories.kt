package com.rudra.lawandlawyers.fakes

import com.rudra.lawandlawyers.data.repository.*
import com.rudra.lawandlawyers.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

open class FakeCaseRepository : CaseRepository {
    private val cases = mutableListOf<Case>()
    private val flow = MutableStateFlow(listOf<Case>())

    fun addCase(c: Case) { cases.add(c); flow.value = cases.toList() }

    override fun getAllCases(): Flow<List<Case>> = flow
    override fun getCasesBySection(sectionId: Long): Flow<List<Case>> = flow.map { it.filter { c -> c.sectionId == sectionId } }
    override suspend fun getCaseById(id: Long): Case? = cases.find { it.id == id }
    override suspend fun insert(c: Case): Long { cases.add(c); flow.value = cases.toList(); return cases.size.toLong() }
    override suspend fun update(c: Case) { val i = cases.indexOfFirst { it.id == c.id }; if (i >= 0) { cases[i] = c; flow.value = cases.toList() } }
    override suspend fun delete(c: Case) { cases.remove(c); flow.value = cases.toList() }
    override fun searchCases(query: String): Flow<List<Case>> = flow
    override suspend fun getAllCasesSync(): List<Case> = cases.toList()
    override suspend fun getCount(): Int = cases.size
}

open class FakeSectionRepository : SectionRepository {
    private val sections = mutableListOf<Section>()
    private val flow = MutableStateFlow(listOf<Section>())

    fun addSection(s: Section) { sections.add(s); flow.value = sections.toList() }

    override fun getAllSections(): Flow<List<Section>> = flow
    override suspend fun getSectionById(id: Long): Section? = sections.find { it.id == id }
    override suspend fun insert(s: Section): Long { sections.add(s); flow.value = sections.toList(); return sections.size.toLong() }
    override suspend fun update(s: Section) { val i = sections.indexOfFirst { it.id == s.id }; if (i >= 0) { sections[i] = s; flow.value = sections.toList() } }
    override suspend fun delete(s: Section) { sections.remove(s); flow.value = sections.toList() }
    override suspend fun getAllSectionsSync(): List<Section> = sections.toList()
}

open class FakeHearingRepository : HearingRepository {
    private val hearings = mutableListOf<Hearing>()
    private val flow = MutableStateFlow(listOf<Hearing>())

    fun addHearing(h: Hearing) { hearings.add(h); flow.value = hearings.toList() }

    override fun getAllHearings(): Flow<List<Hearing>> = flow
    override fun getHearingsByCase(caseId: Long): Flow<List<Hearing>> = flow.map { it.filter { h -> h.caseId == caseId } }
    override suspend fun getHearingById(id: Long): Hearing? = hearings.find { it.id == id }
    override suspend fun insert(h: Hearing): Long { hearings.add(h); flow.value = hearings.toList(); return hearings.size.toLong() }
    override suspend fun update(h: Hearing) { val i = hearings.indexOfFirst { it.id == h.id }; if (i >= 0) { hearings[i] = h; flow.value = hearings.toList() } }
    override suspend fun delete(h: Hearing) { hearings.remove(h); flow.value = hearings.toList() }
    override suspend fun getAllHearingsSync(): List<Hearing> = hearings.toList()
}

open class FakeFollowUpRepository : FollowUpRepository {
    private val followUps = mutableListOf<FollowUp>()
    private val flow = MutableStateFlow(listOf<FollowUp>())

    fun addFollowUp(f: FollowUp) { followUps.add(f); flow.value = followUps.toList() }

    override fun getFollowUpsByCase(caseId: Long): Flow<List<FollowUp>> = flow.map { it.filter { f -> f.caseId == caseId } }
    override fun getPendingFollowUps(): Flow<List<FollowUp>> = flow.map { it.filter { f -> !f.isCompleted } }
    override suspend fun getFollowUpById(id: Long): FollowUp? = followUps.find { it.id == id }
    override suspend fun getOverdueFollowUps(now: Long): List<FollowUp> = followUps.filter { !it.isCompleted && it.dueDate < now }
    override suspend fun insert(f: FollowUp): Long { followUps.add(f); flow.value = followUps.toList(); return followUps.size.toLong() }
    override suspend fun update(f: FollowUp) { val i = followUps.indexOfFirst { it.id == f.id }; if (i >= 0) { followUps[i] = f; flow.value = followUps.toList() } }
    override suspend fun delete(f: FollowUp) { followUps.remove(f); flow.value = followUps.toList() }
}

open class FakeCaseProcedureStepRepository : CaseProcedureStepRepository {
    private val steps = mutableListOf<CaseProcedureStep>()
    private val flow = MutableStateFlow(listOf<CaseProcedureStep>())

    fun addStep(s: CaseProcedureStep) { steps.add(s); flow.value = steps.toList() }

    override fun getStepsByCase(caseId: Long): Flow<List<CaseProcedureStep>> = flow.map { it.filter { s -> s.caseId == caseId } }
    override suspend fun getStepsByCaseSync(caseId: Long): List<CaseProcedureStep> = steps.filter { it.caseId == caseId }
    override suspend fun getStepById(id: Long): CaseProcedureStep? = steps.find { it.id == id }
    override suspend fun insert(s: CaseProcedureStep): Long { steps.add(s); flow.value = steps.toList(); return steps.size.toLong() }
    override suspend fun insertAll(s: List<CaseProcedureStep>) { steps.addAll(s); flow.value = steps.toList() }
    override suspend fun update(s: CaseProcedureStep) { val i = steps.indexOfFirst { it.id == s.id }; if (i >= 0) { steps[i] = s; flow.value = steps.toList() } }
    override suspend fun delete(s: CaseProcedureStep) { steps.remove(s); flow.value = steps.toList() }
    override suspend fun deleteByCase(caseId: Long) { steps.removeAll { it.caseId == caseId }; flow.value = steps.toList() }
    override suspend fun getIncompleteMandatoryCount(caseId: Long): Int = steps.count { it.caseId == caseId && !it.isCompleted && it.isMandatory }
    override suspend fun getMandatoryCount(caseId: Long): Int = steps.count { it.caseId == caseId && it.isMandatory }
    override suspend fun getOverdueCount(caseId: Long, now: Long): Int = steps.count { it.caseId == caseId && !it.isCompleted && it.dueDate != null && it.dueDate < now }
    override suspend fun getAllOverdueSteps(now: Long): List<CaseProcedureStep> = steps.filter { !it.isCompleted && it.dueDate != null && it.dueDate < now }
}

open class FakeGroupRepository : GroupRepository {
    private val groups = mutableListOf<Group>()
    private val flow = MutableStateFlow(listOf<Group>())

    fun addGroup(g: Group) { groups.add(g); flow.value = groups.toList() }

    override fun getAllGroups(): Flow<List<Group>> = flow
    override suspend fun getGroupById(id: Long): Group? = groups.find { it.id == id }
    override suspend fun insert(g: Group): Long { groups.add(g); flow.value = groups.toList(); return groups.size.toLong() }
    override suspend fun update(g: Group) { val i = groups.indexOfFirst { it.id == g.id }; if (i >= 0) { groups[i] = g; flow.value = groups.toList() } }
    override suspend fun delete(g: Group) { groups.remove(g); flow.value = groups.toList() }
}

open class FakeProcedureRepository : ProcedureRepository {
    private val procedureSteps = mutableListOf<ProcedureStep>()
    private val flow = MutableStateFlow(listOf<ProcedureStep>())

    fun addStep(s: ProcedureStep) { procedureSteps.add(s); flow.value = procedureSteps.toList() }

    override fun getStepsByOwner(ownerType: String, ownerId: Long): Flow<List<ProcedureStep>> = flow.map { it.filter { s -> s.ownerType == ownerType && s.ownerId == ownerId } }
    override suspend fun getStepById(id: Long): ProcedureStep? = procedureSteps.find { it.id == id }
    override suspend fun insert(s: ProcedureStep): Long { procedureSteps.add(s); flow.value = procedureSteps.toList(); return procedureSteps.size.toLong() }
    override suspend fun update(s: ProcedureStep) { val i = procedureSteps.indexOfFirst { it.id == s.id }; if (i >= 0) { procedureSteps[i] = s; flow.value = procedureSteps.toList() } }
    override suspend fun delete(s: ProcedureStep) { procedureSteps.remove(s); flow.value = procedureSteps.toList() }
    override suspend fun deleteByOwner(ownerType: String, ownerId: Long) { procedureSteps.removeAll { it.ownerType == ownerType && it.ownerId == ownerId }; flow.value = procedureSteps.toList() }
    override suspend fun getStepsByOwnerSync(ownerType: String, ownerId: Long): List<ProcedureStep> = procedureSteps.filter { it.ownerType == ownerType && it.ownerId == ownerId }
}
