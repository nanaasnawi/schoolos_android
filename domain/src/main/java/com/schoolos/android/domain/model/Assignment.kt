package com.schoolos.android.domain.model

data class Assignment(
    val id: String,
    val title: String,
    val description: String?,
    val instructions: String?,
    val maxScore: Int,
    val dueAt: String?,
    val assignmentType: String,
    val status: String,
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val materials: List<LearningMaterial> = emptyList(),
    val classId: String? = null,
    val className: String? = null,
    val subjectName: String? = null,
    val teacherName: String? = null,
    val questions: List<AssignmentQuestion> = emptyList(),
    val releaseAt: String? = null,
    val thumbnailUrl: String? = null,
    val hasGameQuestions: Boolean = false,
    val totalStudents: Int = 0,
    val submittedCount: Int = 0,
    val gradedCount: Int = 0,
    val ungradedCount: Int = 0,
    val isPastDue: Boolean = false,
) {
    val hasAnyGame: Boolean
        get() = hasGameQuestions || questions.any {
            it.questionType.uppercase() in setOf("MATCHING", "ORDERING", "FILL_BLANK")
        }

    /**
     * Whether this assignment accepts file/photo attachments from students.
     * - Enabled for explicit file-submission / hybrid formats (`HOMEWORK`, `HOMEWORK_PR`, `HYBRID`,
     *   `FILE_UPLOAD`, `UPLOAD`, `FILE`, `DOCUMENT`, `PROJECT`, `BERKAS`).
     * - Disabled for online structured/quiz/game formats (`QUIZ`, `STRUCTURED`, `STRUCTURED_QUESTIONS`,
     *   `MCQ`, `ESSAY`, `TEXT`, `GAME`, `GAME_MIXED`, `INTERACTIVE_GAMES`) and legacy/default types
     *   (`individual`, `group`, blank) whenever structured [questions] are present.
     * - Enabled as fallback for legacy/default types without structured [questions].
     */
    val allowsFileSubmission: Boolean
        get() {
            val normalized = assignmentType.trim().uppercase()
            return when {
                normalized in setOf(
                    "HOMEWORK",
                    "HOMEWORK_PR",
                    "HYBRID",
                    "FILE_UPLOAD",
                    "UPLOAD",
                    "FILE",
                    "DOCUMENT",
                    "PROJECT",
                    "BERKAS",
                    "ASSIGNMENT_HOMEWORK",
                ) -> true
                normalized in setOf(
                    "QUIZ",
                    "STRUCTURED",
                    "STRUCTURED_QUESTIONS",
                    "ASSIGNMENT_STRUCTURED",
                    "MCQ",
                    "ESSAY",
                    "TEXT",
                    "GAME",
                    "GAME_MIXED",
                    "INTERACTIVE_GAMES",
                ) -> false
                else -> questions.isEmpty()
            }
        }

    val isScheduled: Boolean
        get() {
            val st = status.trim().lowercase()
            if (st == "draft" || st == "scheduled") {
                val rel = parseTimestampInstant(releaseAt)
                // Manual drafts without releaseAt OR scheduled release in the future
                return rel == null || rel.isAfter(java.time.Instant.now())
            }
            val rel = parseTimestampInstant(releaseAt)
            return rel != null && rel.isAfter(java.time.Instant.now())
        }

    val isBlockedUnpublishedForStudent: Boolean
        get() {
            val st = status.trim().lowercase()
            return !isActive || st in setOf("draft", "scheduled", "archived", "cancelled") || isScheduled
        }

    private fun parseTimestampInstant(raw: String?): java.time.Instant? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return try {
            java.time.Instant.parse(text)
        } catch (_: Exception) {
            try {
                java.time.ZonedDateTime.parse(text).toInstant()
            } catch (_: Exception) {
                try {
                    java.time.OffsetDateTime.parse(text).toInstant()
                } catch (_: Exception) {
                    try {
                        java.time.LocalDateTime.parse(text)
                            .atZone(java.time.ZoneId.of("Asia/Jakarta"))
                            .toInstant()
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }
    }

    val isExpiredOrClosed: Boolean
        get() = isPastDue ||
            status.equals("closed", ignoreCase = true) ||
            status.equals("archived", ignoreCase = true) ||
            (!dueAt.isNullOrBlank() && try {
                java.time.Instant.parse(dueAt).isBefore(java.time.Instant.now())
            } catch (_: Exception) {
                try {
                    java.time.ZonedDateTime.parse(dueAt).toInstant().isBefore(java.time.Instant.now())
                } catch (_: Exception) {
                    try {
                        java.time.LocalDate.parse(dueAt.substringBefore("T").substringBefore(" "))
                            .isBefore(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")))
                    } catch (_: Exception) { false }
                }
            })

    val effectiveUngradedCount: Int
        get() = if (ungradedCount > 0) ungradedCount else (submittedCount - gradedCount).coerceAtLeast(0)

    val isReadyToGrade: Boolean
        get() = !isScheduled && effectiveUngradedCount > 0
}
