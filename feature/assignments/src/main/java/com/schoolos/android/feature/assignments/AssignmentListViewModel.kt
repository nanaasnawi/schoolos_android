package com.schoolos.android.feature.assignments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolos.android.core.common.toHumanReadableError
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.repository.AssignmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class AssignmentListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val userRole: String = "student",
    val childName: String = "",
    val active: List<Assignment> = emptyList(),
    val dueSoon: List<Assignment> = emptyList(),
    val completed: List<Assignment> = emptyList(),
    val scheduled: List<Assignment> = emptyList(),
    val subjectFilter: String? = null,
    val classFilter: String? = null,
    val dateFilter: String? = null,
    val searchQuery: String = "",
    val selectedSubjectChip: String? = null,
    val availableSubjects: List<String> = emptyList(),
)

@HiltViewModel
class AssignmentListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AssignmentRepository,
    private val authManager: com.schoolos.android.core.auth.AuthManager,
) : ViewModel() {

    private val _state = MutableStateFlow(AssignmentListUiState())
    val state = _state.asStateFlow()

    private val classId = ""
    private var hasLoadedInitialData: Boolean = false
    private var rawAssignments: List<Assignment> = emptyList()

    /** Optional subject filter passed via navigation (e.g. from a session detail). */
    private var subjectFilter: String? = savedStateHandle.get<String>("subjectId")?.takeIf { it.isNotBlank() }

    /** Optional class/rombel filter passed via navigation (e.g. from a session detail). */
    private var classFilter: String? = savedStateHandle.get<String>("className")?.takeIf { it.isNotBlank() }

    /** Optional date filter passed via navigation (e.g. "2026-11-02" or "today"). */
    private var dateFilter: String? = savedStateHandle.get<String>("date")?.takeIf { it.isNotBlank() }

    /** Enrolled class of the logged-in student (strictly enforced so other classes never leak). */
    private var studentEnrolledClass: String? = null

    /** Taught subject(s) of the logged-in teacher (e.g. "IPS, Geografi") for automatic subject isolation. */
    private var teacherSubject: String? = null
    private var isTeacher: Boolean = false
    private var isPrincipal: Boolean = false

    init {
        viewModelScope.launch {
            authManager.authState.collect { auth ->
                val role = auth.role ?: "student"
                isPrincipal = auth.isPrincipal || com.schoolos.android.core.auth.isPrincipalRole(role)
                isTeacher = !isPrincipal && com.schoolos.android.core.auth.isTeacherRole(role)
                val isStudent = !isTeacher && !isPrincipal
                studentEnrolledClass = if (isStudent) {
                    auth.className?.trim()?.takeIf { it.isNotBlank() && !it.equals("ALL", ignoreCase = true) }
                } else {
                    null
                }
                teacherSubject = if (isTeacher) auth.subject?.trim()?.takeIf { it.isNotBlank() } else null
                _state.value = _state.value.copy(
                    userRole = role,
                    childName = auth.childName ?: ""
                )
                load()
            }
        }
    }

    fun refresh(isPullRefresh: Boolean = false) {
        if (!isPullRefresh && hasLoadedInitialData) return
        if (isPullRefresh) {
            _state.value = _state.value.copy(isRefreshing = true)
        }
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = !hasLoadedInitialData && _state.value.active.isEmpty() && _state.value.dueSoon.isEmpty() && _state.value.completed.isEmpty(),
                error = null
            )
            repository.getAssignments(classId)
                .onSuccess { assignments ->
                    hasLoadedInitialData = true
                    rawAssignments = assignments
                    applyFiltersAndUpdateState()
                }
                .onFailure { e ->
                    hasLoadedInitialData = true
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = e.toHumanReadableError("Gagal memuat daftar penugasan. Periksa koneksi internet Anda."),
                    )
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        applyFiltersAndUpdateState()
    }

    fun onSubjectChipSelected(subject: String?) {
        _state.value = _state.value.copy(selectedSubjectChip = subject)
        applyFiltersAndUpdateState()
    }

    private fun applyFiltersAndUpdateState() {
        var filtered = rawAssignments

        // 1. Strict class scoping for students (prevents cross-class leakage) or explicit class filter
        val effectiveClass = classFilter ?: studentEnrolledClass
        if (effectiveClass != null) {
            filtered = filtered.filter { a ->
                com.schoolos.android.core.designsystem.matchesClassFilter(a.className, effectiveClass) ||
                (a.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(a.title, effectiveClass))
            }
        }
        if (!isTeacher && !isPrincipal) {
            filtered = filtered.filterNot { it.isBlockedUnpublishedForStudent }
        }

        // 2. Subject filter from nav or teacher taught subjects scoping
        if (subjectFilter != null) {
            filtered = filtered.filter { a ->
                com.schoolos.android.core.designsystem.matchesSubjectFilter(a.subjectName, subjectFilter) ||
                (a.subjectName.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesSubjectFilter(a.title, subjectFilter))
            }
        } else if (isTeacher && !isPrincipal && !teacherSubject.isNullOrBlank()) {
            filtered = filtered.filter { a ->
                com.schoolos.android.core.designsystem.matchesTeacherTaughtSubjects(a.subjectName ?: a.title, teacherSubject)
            }
        }

        // 3. Optional date filter
        dateFilter?.let { dFilter ->
            val targetDate = if (dFilter.equals("today", ignoreCase = true)) {
                java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta"))
            } else {
                try { java.time.LocalDate.parse(dFilter.trim().substringBefore(" ").substringBefore("T")) }
                catch (_: Exception) { java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")) }
            }
            filtered = filtered.filter { a ->
                val aDate = extractAssignmentDate(a)
                aDate == null || !aDate.isAfter(targetDate)
            }
        }

        val subjectsList = filtered
            .mapNotNull { it.subjectName?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .distinct()
            .sorted()

        val activeSubjectChip = _state.value.selectedSubjectChip
        if (!activeSubjectChip.isNullOrBlank()) {
            filtered = filtered.filter {
                it.subjectName?.equals(activeSubjectChip, ignoreCase = true) == true
            }
        }

        val query = _state.value.searchQuery.trim()
        if (query.isNotEmpty()) {
            filtered = filtered.filter { a ->
                a.title.contains(query, ignoreCase = true) ||
                    (a.subjectName?.contains(query, ignoreCase = true) == true) ||
                    (a.className?.contains(query, ignoreCase = true) == true) ||
                    (a.teacherName?.contains(query, ignoreCase = true) == true)
            }
        }

        val grouped = groupAssignments(filtered)
        _state.value = _state.value.copy(
            isLoading = false,
            isRefreshing = false,
            active = grouped.active,
            dueSoon = grouped.dueSoon,
            completed = grouped.completed,
            scheduled = grouped.scheduled,
            subjectFilter = subjectFilter,
            classFilter = classFilter,
            dateFilter = dateFilter,
            availableSubjects = subjectsList,
        )
    }

    fun clearDateFilter() {
        dateFilter = null
        _state.value = _state.value.copy(dateFilter = null)
        load()
    }

    fun clearSubjectFilter() {
        subjectFilter = null
        _state.value = _state.value.copy(subjectFilter = null)
        refresh()
    }

    private fun extractAssignmentDate(assignment: Assignment): java.time.LocalDate? {
        val targetIso = assignment.releaseAt?.takeIf { it.isNotBlank() }
            ?: assignment.createdAt.takeIf { it.isNotBlank() }
            ?: return null
        return parseDate(targetIso)
    }

    private fun parseDate(iso: String): java.time.LocalDate? {
        val clean = iso.trim()
        val zone = java.time.ZoneId.of("Asia/Jakarta")
        return try {
            java.time.Instant.parse(clean).atZone(zone).toLocalDate()
        } catch (_: Exception) {
            try {
                java.time.ZonedDateTime.parse(clean).withZoneSameInstant(zone).toLocalDate()
            } catch (_: Exception) {
                try {
                    val datePart = clean.substringBefore(" ").substringBefore("T")
                    java.time.LocalDate.parse(datePart)
                } catch (_: Exception) { null }
            }
        }
    }

    private fun groupAssignments(assignments: List<Assignment>): Grouped {
        val now = Instant.now()
        val active = mutableListOf<Assignment>()
        val dueSoon = mutableListOf<Assignment>()
        val completed = mutableListOf<Assignment>()
        val scheduled = mutableListOf<Assignment>()
        val isStaff = isTeacher || isPrincipal

        for (a in assignments) {
            if (a.isScheduled || a.status.equals("draft", ignoreCase = true)) {
                if (isStaff) {
                    scheduled.add(a)
                }
                continue
            }
            if (!isStaff && a.isBlockedUnpublishedForStudent) {
                continue
            }
            if (isStaff) {
                when {
                    a.isReadyToGrade -> dueSoon.add(a)
                    a.isExpiredOrClosed -> completed.add(a)
                    else -> active.add(a)
                }
            } else {
                when (a.status.lowercase()) {
                    "submitted", "graded" -> completed.add(a)
                    else -> {
                        val dueAt = a.dueAt?.let {
                            try {
                                Instant.parse(it)
                            } catch (_: Exception) {
                                try {
                                    java.time.ZonedDateTime.parse(it).toInstant()
                                } catch (_: Exception) { null }
                            }
                        }
                        if (dueAt != null && ChronoUnit.DAYS.between(now, dueAt) <= 3 && ChronoUnit.DAYS.between(now, dueAt) >= 0) {
                            dueSoon.add(a)
                        } else {
                            active.add(a)
                        }
                    }
                }
            }
        }

        return Grouped(
            active = active.sortedByDescending { it.createdAt },
            dueSoon = dueSoon.sortedWith(
                compareByDescending<Assignment> { it.isExpiredOrClosed }
                    .thenByDescending { it.effectiveUngradedCount }
                    .thenByDescending { it.createdAt }
            ),
            completed = completed.sortedByDescending { it.dueAt ?: it.updatedAt },
            scheduled = scheduled.sortedByDescending { it.releaseAt ?: it.createdAt },
        )
    }

    private data class Grouped(
        val active: List<Assignment>,
        val dueSoon: List<Assignment>,
        val completed: List<Assignment>,
        val scheduled: List<Assignment>,
    )
}
