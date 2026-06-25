package com.thecourt.game.data.repository

import com.thecourt.game.data.SeedData
import com.thecourt.game.data.local.BoardConnectionEntity
import com.thecourt.game.data.local.CourtDao
import com.thecourt.game.data.local.SaveSlotEntity
import com.thecourt.game.data.local.VerdictEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

@Singleton
class CourtRepository @Inject constructor(
    private val dao: CourtDao
) {
    suspend fun ensureSeeded() {
        if (dao.countCases() == 0) {
            dao.seedAll(SeedData.build())
        }
    }

    fun observeCases() = dao.observeCases()
    fun observeCase(caseId: Int) = dao.observeCase(caseId)
    fun observeSuspects(caseId: Int) = dao.observeSuspects(caseId)
    fun observeWitnesses(caseId: Int) = dao.observeWitnesses(caseId)
    fun observeEvidence(caseId: Int) = dao.observeEvidence(caseId)
    fun observeDialogues(caseId: Int) = dao.observeDialogues(caseId)
    fun observeConnections(caseId: Int) = dao.observeConnections(caseId)
    fun observeLatestVerdict(caseId: Int) = dao.observeLatestVerdict(caseId)
    fun observePlayerState() = dao.observePlayerState()
    fun observeAchievements() = dao.observeAchievements()
    fun observeSaveSlots() = dao.observeSaveSlots()

    suspend fun openCase(caseId: Int) {
        val case = dao.getCase(caseId) ?: return
        if (case.status != "مغلق") {
            dao.updateCaseStatus(caseId, "قيد التحقيق")
            val state = dao.getPlayerState() ?: return
            dao.upsertPlayerState(state.copy(activeCaseId = caseId))
        }
    }

    suspend fun collectEvidence(evidenceId: String) {
        dao.collectEvidence(evidenceId)
        unlockAchievement(1)
    }

    suspend fun analyzeEvidence(evidenceId: String) {
        dao.analyzeEvidence(evidenceId)
        unlockAchievement(2)
    }

    suspend fun addConnection(caseId: Int, from: String, to: String, reasoning: String) {
        val cleanReason = reasoning.ifBlank { "رابط منطقي بين عنصرين في ملف التحقيق." }
        dao.insertConnection(BoardConnectionEntity("c_${caseId}_${System.currentTimeMillis()}", caseId, from, to, cleanReason, System.currentTimeMillis()))
        unlockAchievement(4)
    }

    suspend fun submitVerdict(
        caseId: Int,
        verdictType: String,
        suspectId: String,
        motive: String,
        weapon: String,
        timeline: String
    ): VerdictResult {
        val case = dao.getCase(caseId) ?: return VerdictResult(0, false, "تعذر قراءة ملف القضية.", "لم يصدر خبر صحفي بسبب نقص بيانات القضية.")
        val suspects = dao.getSuspects(caseId)
        val chosen = suspects.firstOrNull { it.id == suspectId }
        val evidence = dao.getEvidence(caseId)
        val analyzedTrust = evidence.filter { it.isAnalyzed }.sumOf { it.trustScore } / max(1, evidence.size)
        var score = 0
        if (suspectId == case.correctSuspectId) score += 40
        if (motive == case.correctMotive) score += 20
        if (weapon == case.correctWeapon) score += 20
        if (timeline == case.correctTimeline) score += 20
        score = min(100, score + min(10, analyzedTrust / 10))
        val correct = score >= 85 && verdictType == "إدانة"
        val suspectName = chosen?.name ?: "غير محدد"
        val judgment = buildString {
            append("بعد مطالعة محضر الشرطة وتقارير المعمل الجنائي وسماع أقوال الشهود، ثبت للمحكمة أن تسلسل الوقائع يشير إلى ")
            append(suspectName)
            append(". ")
            if (correct) {
                append("وحيث إن الدليل المادي والرقمي قد تعاضدا على نحو كافٍ، تقضي المحكمة بالإدانة مع حفظ حق المجني عليه وأسرته في التعويض المدني.")
            } else if (verdictType == "تأجيل الحكم") {
                append("ولعدم اكتمال اليقين القضائي، تقرر المحكمة تأجيل الحكم واستمرار التحقيق في نقاط التناقض.")
            } else {
                append("ولما كان الشك يفسر لمصلحة المتهم، فإن الحكم لا يبلغ درجة اليقين الكافي للإدانة.")
            }
        }
        val article = buildString {
            append(case.newspaperTemplate)
            append(" النتيجة: ")
            append(if (correct) "إدانة مبنية على أدلة مترابطة" else "حكم أثار نقاشاً عاماً بسبب فجوات الاستدلال")
            append(". درجة الملف: ")
            append(score)
            append("/١٠٠.")
        }
        dao.insertVerdict(VerdictEntity("v_${caseId}_${System.currentTimeMillis()}", caseId, verdictType, suspectId, suspectName, motive, weapon, timeline, score, correct, judgment, article, System.currentTimeMillis()))
        val state = dao.getPlayerState()
        if (state != null) {
            val delta = if (correct) case.xpReward else 35
            val newXp = state.xp + delta
            val newLevel = 1 + newXp / 300
            dao.upsertPlayerState(
                state.copy(
                    xp = newXp,
                    level = newLevel,
                    rank = rankFor(newLevel),
                    judgeReputation = clampRep(state.judgeReputation + if (correct) 4 else -5),
                    policeReputation = clampRep(state.policeReputation + if (correct) 3 else -3),
                    mediaReputation = clampRep(state.mediaReputation + if (correct) 2 else -2),
                    publicTrust = clampRep(state.publicTrust + if (correct) 4 else -6),
                    lawyerTrust = clampRep(state.lawyerTrust + if (correct) 1 else 3),
                    victimFamilyTrust = clampRep(state.victimFamilyTrust + if (correct) 5 else -7),
                    activeCaseId = if (correct) caseId + 1 else caseId
                )
            )
        }
        if (correct) {
            dao.updateCaseStatus(caseId, "محسوم")
            dao.getCase(caseId + 1)?.let { dao.updateCaseStatus(it.id, "متاح") }
            unlockAchievement(6)
        }
        return VerdictResult(score, correct, judgment, article)
    }

    suspend fun manualSave(slot: Int) {
        val state = dao.getPlayerState() ?: return
        val caseTitle = state.activeCaseId?.let { dao.getCase(it)?.title } ?: "بدون قضية نشطة"
        dao.upsertSaveSlot(
            SaveSlotEntity(
                slot = slot,
                title = "حفظ رقم $slot",
                savedAt = System.currentTimeMillis(),
                activeCaseId = state.activeCaseId,
                xp = state.xp,
                level = state.level,
                summary = "المستوى ${state.level}، الملف النشط: $caseTitle"
            )
        )
        unlockAchievement(8)
    }

    private suspend fun unlockAchievement(id: Int) {
        dao.unlockAchievement(id, System.currentTimeMillis())
    }

    private fun clampRep(value: Int) = min(100, max(0, value))

    private fun rankFor(level: Int): String = when {
        level >= 20 -> "رئيس دائرة جنائية"
        level >= 14 -> "قاضي استئناف"
        level >= 9 -> "قاضي تحقيق أول"
        level >= 5 -> "مستشار مساعد"
        else -> "قاضي تحقيق مبتدئ"
    }
}
