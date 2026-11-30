package com.schoolos.android.domain.model

data class Quiz(
    val id: String,
    val title: String,
    val description: String?,
    val timeLimitMinutes: Int?,
    val passingScore: Int,
    val maxScore: Int,
    val questionsCount: Int,
    val status: String,
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val subjectName: String? = null,
    val classId: String? = null,
    val className: String? = null,
    val teacherId: String? = null,
    val teacherName: String? = null,
    val sessionId: String? = null,
    val examMode: String = "HOMEWORK_QUIZ",
    val assessmentCategory: String? = null,
    val examToken: String? = null,
    val requiresToken: Boolean = false,
    val tokenExpiresAt: String? = null,
    val maxTokenAttempts: Int = 5,
    val maxAttempts: Int = 1,
    val startAt: String? = null,
    val endAt: String? = null,
    val studentAttemptStatus: String? = null,
    val studentAttemptsCount: Int = 0,
    val studentHasCompleted: Boolean = false,
    val studentLastScore: Int? = null,
    val studentLastAttemptId: String? = null,
    val releaseAt: String? = null,
    val examPhase: String? = null,
    val isOpenForStudent: Boolean? = null,
    val secondsUntilStart: Long? = null,
    val secondsRemaining: Long? = null,
) {
    val isScheduled: Boolean
        get() = if (!examPhase.isNullOrBlank()) {
            examPhase.equals("UPCOMING", ignoreCase = true) || examPhase.equals("DRAFT", ignoreCase = true)
        } else {
            status.equals("draft", ignoreCase = true) || (!(releaseAt ?: startAt).isNullOrBlank() && try {
                java.time.Instant.parse(releaseAt ?: startAt).isAfter(java.time.Instant.now())
            } catch (_: Exception) { false })
        }

    val effectivePhase: String
        get() {
            val rawPhase = examPhase?.trim()?.uppercase()
            if (rawPhase in listOf("UPCOMING", "LIVE", "ENDED", "DRAFT")) {
                return rawPhase!!
            }
            val lowerStatus = status.trim().lowercase()
            if (lowerStatus in listOf("closed", "ended", "archived") || hasExpired) {
                return "ENDED"
            }
            val effectiveStart = releaseAt ?: startAt
            val startInFuture = !effectiveStart.isNullOrBlank() && try {
                java.time.Instant.parse(effectiveStart).isAfter(java.time.Instant.now())
            } catch (_: Exception) { false }
            return when {
                lowerStatus == "draft" && questionsCount <= 0 && !startInFuture -> "DRAFT"
                startInFuture || lowerStatus == "scheduled" -> "UPCOMING"
                lowerStatus in listOf("published", "active", "open", "live_exam", "live") -> "LIVE"
                else -> "DRAFT"
            }
        }

    val effectiveDisplayClass: String?
        get() = className?.takeIf { it.isNotBlank() }
            ?: Regex("PAKET\\s+[ABC]\\s+\\d+", RegexOption.IGNORE_CASE)
                .find("$title ${description.orEmpty()}")?.value?.uppercase()

    val hasExpired: Boolean
        get() = if (!examPhase.isNullOrBlank()) {
            examPhase.equals("ENDED", ignoreCase = true)
        } else {
            !endAt.isNullOrBlank() && try {
                java.time.Instant.parse(endAt).isBefore(java.time.Instant.now())
            } catch (_: Exception) { false }
        }

    val isCurrentlyOpenForExam: Boolean
        get() = isOpenForStudent ?: (
            isActive &&
                (status.equals("published", ignoreCase = true) ||
                    status.equals("active", ignoreCase = true) ||
                    status.equals("open", ignoreCase = true) ||
                    status.equals("live_exam", ignoreCase = true) ||
                    status.equals("live", ignoreCase = true)) &&
                !isScheduled &&
                !hasExpired &&
                !studentHasCompleted &&
                studentAttemptStatus?.lowercase() !in listOf("completed", "submitted", "graded", "auto_graded")
        )

    fun isStudentDone(): Boolean =
        studentHasCompleted ||
            studentAttemptStatus?.lowercase() in listOf("completed", "submitted", "graded", "auto_graded")

    fun phaseAt(nowMillis: Long = System.currentTimeMillis()): String {
        val now = java.time.Instant.ofEpochMilli(nowMillis)
        val lowerStatus = status.trim().lowercase()
        if (lowerStatus in listOf("closed", "ended", "archived")) return "ENDED"
        val startInst = parseIsoInstantOrNull(releaseAt ?: startAt)
        val endInst = parseIsoInstantOrNull(endAt)
        if (endInst != null && !now.isBefore(endInst)) return "ENDED"
        if (startInst != null && now.isBefore(startInst)) return "UPCOMING"
        val rawPhase = examPhase?.trim()?.uppercase()
        if (startInst != null || endInst != null) {
            return when {
                (lowerStatus == "draft" || rawPhase == "DRAFT") && questionsCount <= 0 -> "DRAFT"
                else -> "LIVE"
            }
        }
        return effectivePhase
    }

    fun isActiveTodayForStudent(
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: java.time.ZoneId = java.time.ZoneId.of("Asia/Jakarta"),
    ): Boolean {
        if (isStudentDone() || !isActive) return false
        if (phaseAt(nowMillis) != "LIVE") return false
        val lowerStatus = status.trim().lowercase()
        if (isOpenForStudent == false && lowerStatus == "draft") return false
        if (lowerStatus !in listOf("published", "active", "open", "live_exam", "live") && isOpenForStudent != true) {
            return false
        }
        val now = java.time.Instant.ofEpochMilli(nowMillis)
        val todayWib = now.atZone(zoneId).toLocalDate()
        val startInst = parseIsoInstantOrNull(releaseAt ?: startAt)
        val endInst = parseIsoInstantOrNull(endAt)
        return when {
            startInst == null && endInst == null -> true
            startInst != null && startInst.atZone(zoneId).toLocalDate() == todayWib -> true
            endInst != null && endInst.atZone(zoneId).toLocalDate() == todayWib -> true
            startInst != null && endInst != null -> !now.isBefore(startInst) && now.isBefore(endInst)
            startInst != null -> !startInst.atZone(zoneId).toLocalDate().isAfter(todayWib)
            else -> true
        }
    }

    fun formatWibScheduleSummary(): String? {
        val zone = java.time.ZoneId.of("Asia/Jakarta")
        val startInst = parseIsoInstantOrNull(releaseAt ?: startAt)
        val endInst = parseIsoInstantOrNull(endAt)
        if (startInst == null && endInst == null) return null
        val localeId = java.util.Locale("id", "ID")
        val dateFmt = java.time.format.DateTimeFormatter.ofPattern("EEE, d MMM yyyy", localeId)
        val timeFmt = java.time.format.DateTimeFormatter.ofPattern("HH:mm", localeId)
        val startZ = startInst?.atZone(zone)
        val endZ = endInst?.atZone(zone)
        return when {
            startZ != null && endZ != null -> "${startZ.format(dateFmt)} • ${startZ.format(timeFmt)}–${endZ.format(timeFmt)} WIB"
            startZ != null -> "${startZ.format(dateFmt)} • ${startZ.format(timeFmt)} WIB"
            endZ != null -> "s/d ${endZ.format(dateFmt)} ${endZ.format(timeFmt)} WIB"
            else -> null
        }
    }

    companion object {
        fun parseIsoInstantOrNull(raw: String?): java.time.Instant? {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return null
            return try {
                java.time.Instant.parse(trimmed)
            } catch (_: Exception) {
                try {
                    java.time.OffsetDateTime.parse(trimmed).toInstant()
                } catch (_: Exception) {
                    null
                }
            }
        }
    }
}
