package com.schoolos.android.feature.learning

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolos.android.core.common.toHumanReadableError
import com.schoolos.android.core.designsystem.BaseNeonBlue
import com.schoolos.android.core.designsystem.StudentPrimary
import com.schoolos.android.core.designsystem.TeacherPrimary
import com.schoolos.android.domain.model.MaterialType
import com.schoolos.android.domain.repository.LearningMaterialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaterialItem(
    val id: String,
    val title: String,
    val type: String, // PDF, VIDEO, MODULE, ARTICLE
    val size: String,
    val subject: String,
    val color: Color,
    val isCompleted: Boolean = false,
    val completedCount: Long = 0L,
    val readTimeMinutes: Int = 8,
    val description: String? = null,
    val teacherName: String? = null,
    val className: String? = null,
    val startPage: Int? = null,
    val endPage: Int? = null,
    val mediaUrl: String? = null,
    val thumbnailUrl: String? = null,
    val createdAt: String? = null,
    val isScheduled: Boolean = false,
    val releaseAt: String? = null,
    val visibility: String? = null,
)

data class LearningUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val materials: List<MaterialItem> = emptyList(),
    val totalCompleted: Int = 0,
    val totalMaterials: Int = 0,
    val userRole: String = "student",
    val subjectFilter: String? = null,
    val classFilter: String? = null,
    val dateFilter: String? = null,
    val selectedSubjectChip: String? = null,
    val availableSubjects: List<String> = emptyList(),
    val bookPdfCount: Int = 0,
    val videoCount: Int = 0,
    val infographicCount: Int = 0,
    val articleCount: Int = 0,
    val pendingCount: Int = 0,
    val scheduledCount: Int = 0,
)

@HiltViewModel
class LearningViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LearningMaterialRepository,
    private val academicRepository: com.schoolos.android.domain.repository.AcademicRepository,
    private val authManager: com.schoolos.android.core.auth.AuthManager,
    private val gamificationRepository: com.schoolos.android.domain.repository.GamificationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LearningUiState())
    val state = _state.asStateFlow()

    private var allMaterials: List<MaterialItem> = emptyList()
    private var hasLoadedInitialData: Boolean = false

    /** Optional subject filter passed via navigation (e.g. from a session detail). */
    private var subjectFilter: String? = savedStateHandle.get<String>("subjectId")?.takeIf { it.isNotBlank() }

    /** Optional class/rombel filter passed via navigation (e.g. "PAKET B 8A"). */
    private var classFilter: String? = savedStateHandle.get<String>("className")?.takeIf { it.isNotBlank() }

    /** Enrolled class of the logged-in student (strictly enforced so other classes never leak). */
    private var studentEnrolledClass: String? = null

    /** Taught subject(s) of the logged-in teacher (e.g. "IPS, Geografi") for automatic subject isolation. */
    private var teacherSubject: String? = null

    /** Optional date filter passed via navigation (e.g. "2026-11-02" or "today"). */
    private var dateFilter: String? = savedStateHandle.get<String>("date")?.takeIf { it.isNotBlank() }

    val selectedMaterial = MutableStateFlow<com.schoolos.android.domain.model.LearningMaterial?>(null)
    val isLoadingMaterialDetail = MutableStateFlow(false)
    val materialDetailError = MutableStateFlow<String?>(null)
    val materialCompletions = MutableStateFlow<List<com.schoolos.android.domain.model.MaterialStudentCompletion>>(emptyList())
    val isLoadingCompletions = MutableStateFlow(false)
    val xpRewardEvent = MutableStateFlow<com.schoolos.android.core.designsystem.XpRewardData?>(null)

    fun clearXpReward() {
        xpRewardEvent.value = null
    }

    init {
        viewModelScope.launch {
            authManager.authState.collect { auth ->
                val role = auth.role ?: "student"
                val isPrincipal = com.schoolos.android.core.auth.isPrincipalRole(role) || auth.isPrincipal
                val isTeacher = !isPrincipal && com.schoolos.android.core.auth.isTeacherRole(role)
                val isStudent = !isTeacher && !isPrincipal
                studentEnrolledClass = if (isStudent) {
                    auth.className?.trim()?.takeIf { it.isNotBlank() && !it.equals("ALL", ignoreCase = true) }
                } else {
                    null
                }
                teacherSubject = if (isTeacher) auth.subject?.trim()?.takeIf { it.isNotBlank() } else null
                _state.value = _state.value.copy(userRole = role)
                if (allMaterials.isNotEmpty()) {
                    filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
                } else if (!hasLoadedInitialData) {
                    loadMaterials()
                }
            }
        }
        loadMaterials()
    }

    fun loadMaterials() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = !hasLoadedInitialData && allMaterials.isEmpty(),
                error = null
            )
            try {
                kotlinx.coroutines.withTimeoutOrNull(5000L) {
                    repository.getMaterials()
                        .onSuccess { list ->
                            hasLoadedInitialData = true
                            allMaterials = mapMaterials(list)
                            filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
                        }
                        .onFailure { err ->
                            hasLoadedInitialData = true
                            _state.value = _state.value.copy(
                                error = err.toHumanReadableError(fallback = "Gagal memuat modul pembelajaran. Periksa koneksi internet Anda.")
                            )
                        }
                }
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun refresh(isPullRefresh: Boolean = false) {
        if (!isPullRefresh && hasLoadedInitialData) return
        viewModelScope.launch {
            if (isPullRefresh) {
                _state.value = _state.value.copy(isRefreshing = true, error = null)
            }
            try {
                kotlinx.coroutines.withTimeoutOrNull(3500L) {
                    repository.getMaterials()
                        .onSuccess { list ->
                            hasLoadedInitialData = true
                            allMaterials = mapMaterials(list)
                            filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
                        }
                        .onFailure { err ->
                            _state.value = _state.value.copy(
                                error = err.toHumanReadableError(fallback = "Gagal memperbarui modul pembelajaran. Periksa koneksi internet Anda.")
                            )
                        }
                }
            } finally {
                _state.value = _state.value.copy(isRefreshing = false, isLoading = false)
            }
        }
    }

    private fun mapMaterials(list: List<com.schoolos.android.domain.model.LearningMaterial>): List<MaterialItem> {
        val sortedList = list.sortedWith(
            compareByDescending<com.schoolos.android.domain.model.LearningMaterial> { it.createdAt ?: "" }
                .thenByDescending { it.id }
        )
        return sortedList.mapIndexed { idx, m ->
            val color = when (idx % 4) {
                0 -> BaseNeonBlue
                1 -> TeacherPrimary
                2 -> Color(0xFF8B5CF6)
                else -> StudentPrimary
            }
            val typeLabel = when (m.materialType) {
                MaterialType.VIDEO -> "VIDEO"
                MaterialType.DOCUMENT -> "PDF"
                MaterialType.IMAGE -> "IMAGE"
                MaterialType.INFOGRAPHIC -> "INFOGRAPHIC"
                MaterialType.ARTICLE -> "ARTICLE"
            }
            MaterialItem(
                id = m.id,
                title = m.title,
                type = typeLabel,
                size = m.size ?: "PDF Digital",
                subject = m.subject,
                color = color,
                isCompleted = m.isCompleted,
                readTimeMinutes = calculateEstimatedReadingMinutes(m),
                teacherName = m.teacherName,
                className = m.className,
                startPage = m.startPage,
                endPage = m.endPage,
                mediaUrl = m.mediaUrl,
                thumbnailUrl = m.thumbnailUrl,
                createdAt = m.createdAt,
                isScheduled = m.isScheduled,
                releaseAt = m.releaseAt,
                visibility = m.visibility,
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        filterMaterials(query, _state.value.selectedCategory)
    }

    fun onCategorySelected(category: String) {
        _state.value = _state.value.copy(selectedCategory = category)
        filterMaterials(_state.value.searchQuery, category)
    }

    fun onSubjectChipSelected(subject: String?) {
        _state.value = _state.value.copy(selectedSubjectChip = subject)
        filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
    }

    fun loadMaterialCompletions(materialId: String) {
        viewModelScope.launch {
            isLoadingCompletions.value = true
            repository.getMaterialCompletions(materialId)
                .onSuccess { completions ->
                    // Backend directly returns the class-scoped completions roster without whole-school leakage
                    materialCompletions.value = completions
                    isLoadingCompletions.value = false
                }
                .onFailure {
                    materialCompletions.value = emptyList()
                    isLoadingCompletions.value = false
                }
        }
    }

    fun loadMaterialDetail(id: String) {
        viewModelScope.launch {
            isLoadingMaterialDetail.value = true
            materialDetailError.value = null
            repository.getMaterialById(id)
                .onSuccess {
                    selectedMaterial.value = it
                    isLoadingMaterialDetail.value = false
                    loadMaterialCompletions(id)
                }
                .onFailure { err ->
                    selectedMaterial.value = null
                    isLoadingMaterialDetail.value = false
                    materialDetailError.value = err.message ?: "Materi modul pembelajaran tidak dapat dimuat atau belum tersedia untuk rombel kelas Anda."
                }
        }
    }

    /**
     * Menandai materi selesai dipelajari (Permanen / Terkunci).
     * Sesuai integritas akademik anti-kecurangan, materi yang telah selesai TIDAK DAPAT dibatalkan.
     */
    fun markMaterialAsCompleted(id: String, onResult: ((Boolean, String?) -> Unit)? = null) {
        viewModelScope.launch {
            val currentMat = selectedMaterial.value
            val currentCompleted = currentMat?.isCompleted ?: allMaterials.find { it.id == id }?.isCompleted ?: false
            if (currentCompleted) {
                // Status sudah selesai dan terkunci permanen - tolak pembatalan
                onResult?.invoke(true, null)
                return@launch
            }

            val newCompleted = true

            // Optimistic update
            if (currentMat != null && currentMat.id == id) {
                selectedMaterial.value = currentMat.copy(isCompleted = newCompleted)
            }
            allMaterials = allMaterials.map {
                if (it.id == id) it.copy(isCompleted = newCompleted) else it
            }
            filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)

            // Network sync
            repository.toggleMaterialCompletion(id)
                .onSuccess { serverIsCompleted ->
                    val finalCompleted = if (serverIsCompleted) true else true // Always locked to true
                    if (selectedMaterial.value?.id == id) {
                        selectedMaterial.value = selectedMaterial.value?.copy(isCompleted = finalCompleted)
                    }
                    allMaterials = allMaterials.map {
                        if (it.id == id) it.copy(isCompleted = finalCompleted) else it
                    }
                    filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
                    loadMaterialCompletions(id)

                    viewModelScope.launch {
                        gamificationRepository.awardXp(
                            actionType = "READ_MATERIAL",
                            referenceId = id,
                            description = "Membaca materi: ${selectedMaterial.value?.title ?: "Materi Pelajaran"}",
                        ).onSuccess { res ->
                            if (res.awarded || res.alreadyAwarded) {
                                xpRewardEvent.value = com.schoolos.android.core.designsystem.XpRewardData(
                                    xpEarned = res.xpEarned,
                                    newTotalXp = res.totalXp.toInt(),
                                    level = res.level,
                                    title = if (res.alreadyAwarded) "Materi Telah Dipelajari" else "Materi Selesai Dibaca!",
                                    description = if (res.alreadyAwarded) "Anda telah menyelesaikan materi ini sebelumnya." else "Hebat! Anda mendapatkan +${res.xpEarned} XP dan pemahaman materi Anda semakin mendalam.",
                                    actionType = "READ_MATERIAL",
                                )
                            }
                        }
                    }
                    onResult?.invoke(true, null)
                }
                .onFailure { err ->
                    // Revert on network error
                    if (selectedMaterial.value?.id == id) {
                        selectedMaterial.value = currentMat?.copy(isCompleted = currentCompleted)
                    }
                    allMaterials = allMaterials.map {
                        if (it.id == id) it.copy(isCompleted = currentCompleted) else it
                    }
                    filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
                    onResult?.invoke(false, err.toHumanReadableError(fallback = "Gagal menandai materi selesai. Silakan coba lagi."))
                }
        }
    }

    @Deprecated("Gunakan markMaterialAsCompleted karena materi yang selesai tidak boleh dibatalkan")
    fun toggleMaterialCompletion(id: String) {
        markMaterialAsCompleted(id)
    }

    fun clearSubjectFilter() {
        subjectFilter = null
        _state.value = _state.value.copy(subjectFilter = null)
        filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
    }

    fun clearClassFilter() {
        classFilter = null
        _state.value = _state.value.copy(classFilter = null)
        filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
    }

    fun clearDateFilter() {
        dateFilter = null
        _state.value = _state.value.copy(dateFilter = null)
        filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
    }

    fun clearFilters() {
        subjectFilter = null
        classFilter = null
        dateFilter = null
        _state.value = _state.value.copy(subjectFilter = null, classFilter = null, dateFilter = null)
        filterMaterials(_state.value.searchQuery, _state.value.selectedCategory)
    }

    private fun extractMaterialDate(item: MaterialItem): java.time.LocalDate? {
        val targetIso = item.releaseAt?.takeIf { it.isNotBlank() }
            ?: item.createdAt?.takeIf { it.isNotBlank() }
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

    private fun filterMaterials(query: String, category: String) {
        val roleScopedMaterials = when {
            studentEnrolledClass != null -> {
                allMaterials.filter { item ->
                    com.schoolos.android.core.designsystem.matchesClassFilter(item.className, studentEnrolledClass) ||
                    (item.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(item.title, studentEnrolledClass))
                }
            }
            teacherSubject != null && subjectFilter == null -> {
                allMaterials.filter { item ->
                    com.schoolos.android.core.designsystem.matchesTeacherTaughtSubjects(item.subject, teacherSubject)
                }
            }
            else -> allMaterials
        }

        var filtered = roleScopedMaterials

        dateFilter?.let { dFilter ->
            val targetDate = if (dFilter.equals("today", ignoreCase = true)) {
                java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta"))
            } else {
                try { java.time.LocalDate.parse(dFilter.trim().substringBefore(" ").substringBefore("T")) }
                catch (_: Exception) { java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")) }
            }
            filtered = filtered.filter { item ->
                val mDate = extractMaterialDate(item)
                mDate == null || !mDate.isAfter(targetDate)
            }
        }

        subjectFilter?.let { filter ->
            filtered = filtered.filter { com.schoolos.android.core.designsystem.matchesSubjectFilter(it.subject, filter) }
        }

        classFilter?.let { filter ->
            filtered = filtered.filter {
                com.schoolos.android.core.designsystem.matchesClassFilter(it.className, filter) ||
                (it.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(it.title, filter))
            }
        }

        val subjectsList = filtered
            .mapNotNull { it.subject.trim().takeIf { s -> s.isNotEmpty() } }
            .distinct()
            .sorted()

        val activeSubjectChip = _state.value.selectedSubjectChip
        if (!activeSubjectChip.isNullOrBlank()) {
            filtered = filtered.filter {
                it.subject.equals(activeSubjectChip, ignoreCase = true)
            }
        }

        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.subject.contains(query, ignoreCase = true)
            }
        }

        when (category) {
            "Selesai" -> filtered = filtered.filter { it.isCompleted }
            "Belum Selesai" -> filtered = filtered.filter { !it.isCompleted }
            "Buku & PDF" -> filtered = filtered.filter { it.type == "PDF" || it.startPage != null }
            "Video" -> filtered = filtered.filter { it.type == "VIDEO" }
            "Infografis" -> filtered = filtered.filter { it.type == "INFOGRAPHIC" || it.type == "IMAGE" }
            "Artikel" -> filtered = filtered.filter { it.type == "ARTICLE" }
            "Terjadwal" -> filtered = filtered.filter { it.isScheduled }
            "Semua" -> {}
            else -> {
                filtered = filtered.filter {
                    it.subject.contains(category, ignoreCase = true)
                }
            }
        }

        // Base scoped pool for count statistics (scoped by active subject/class/date filters + chosen mapel chip)
        val scopedBase = if (subjectFilter != null || classFilter != null || dateFilter != null || !activeSubjectChip.isNullOrBlank()) {
            roleScopedMaterials.filter { item ->
                (subjectFilter == null || com.schoolos.android.core.designsystem.matchesSubjectFilter(item.subject, subjectFilter)) &&
                (activeSubjectChip.isNullOrBlank() || item.subject.equals(activeSubjectChip, ignoreCase = true)) &&
                (classFilter == null || com.schoolos.android.core.designsystem.matchesClassFilter(item.className, classFilter) ||
                    (item.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(item.title, classFilter))) &&
                (dateFilter == null || run {
                    val targetDate = if (dateFilter!!.equals("today", ignoreCase = true)) {
                        java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta"))
                    } else {
                        try { java.time.LocalDate.parse(dateFilter!!.trim().substringBefore(" ").substringBefore("T")) }
                        catch (_: Exception) { java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")) }
                    }
                    val mDate = extractMaterialDate(item)
                    mDate == null || !mDate.isAfter(targetDate)
                })
            }
        } else {
            roleScopedMaterials
        }

        val completedCount = scopedBase.count { it.isCompleted }
        val pendingCount = scopedBase.size - completedCount
        val bookPdfCount = scopedBase.count { it.type == "PDF" || it.startPage != null }
        val videoCount = scopedBase.count { it.type == "VIDEO" }
        val infographicCount = scopedBase.count { it.type == "INFOGRAPHIC" || it.type == "IMAGE" }
        val articleCount = scopedBase.count { it.type == "ARTICLE" }
        val scheduledCount = scopedBase.count { it.isScheduled }

        _state.value = _state.value.copy(
            isLoading = false,
            materials = filtered,
            totalCompleted = completedCount,
            totalMaterials = scopedBase.size,
            pendingCount = pendingCount,
            bookPdfCount = bookPdfCount,
            videoCount = videoCount,
            infographicCount = infographicCount,
            articleCount = articleCount,
            scheduledCount = scheduledCount,
            subjectFilter = subjectFilter,
            classFilter = classFilter,
            dateFilter = dateFilter,
            availableSubjects = subjectsList,
        )
    }

    fun deleteMaterial(id: String, onResult: (Boolean, String?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.deleteMaterial(id)
                .onSuccess {
                    loadMaterials()
                    onResult(true, null)
                }
                .onFailure { err ->
                    val humanMsg = err.toHumanReadableError("Gagal menghapus materi pembelajaran.")
                    _state.value = _state.value.copy(isLoading = false, error = humanMsg)
                    onResult(false, humanMsg)
                }
        }
    }

    fun updateMaterial(
        id: String,
        title: String?,
        description: String?,
        mediaUrl: String? = null,
        startPage: Int? = null,
        endPage: Int? = null,
        visibility: String? = null,
        releaseAt: String? = null,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.updateMaterial(
                id = id,
                title = title,
                description = description,
                mediaUrl = mediaUrl,
                startPage = startPage,
                endPage = endPage,
                visibility = visibility,
                releaseAt = releaseAt,
            )
                .onSuccess { updated ->
                    selectedMaterial.value = updated
                    loadMaterials()
                    onResult(true, null)
                }
                .onFailure { err ->
                    val humanMsg = err.toHumanReadableError("Gagal memperbarui materi pembelajaran.")
                    _state.value = _state.value.copy(isLoading = false, error = humanMsg)
                    onResult(false, humanMsg)
                }
        }
    }
}

