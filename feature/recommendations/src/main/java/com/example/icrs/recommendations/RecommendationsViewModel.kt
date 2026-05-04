package com.example.icrs.recommendations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.icrs.domain.model.PrivacyMode
import com.example.icrs.domain.model.UserProfile
import com.example.icrs.domain.usecase.GenerateAiExplanationUseCase
import com.example.icrs.domain.usecase.GetAcademicYearsUseCase
import com.example.icrs.domain.usecase.GetCourseSemestersUseCase
import com.example.icrs.domain.usecase.GetRecommendationsUseCase
import com.example.icrs.domain.usecase.GetSpecialtiesUseCase
import com.example.icrs.domain.usecase.RegisterUseCase
import com.example.icrs.domain.usecase.SaveProfileUseCase
import com.example.icrs.domain.usecase.SignInUseCase
import com.example.icrs.recommendations.model.RecommendationResultUiModel
import com.example.icrs.recommendations.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── Auth tab ────────────────────────────────────────────────────────────────
enum class AuthTab { SIGN_IN, REGISTER }

// ─── UI State ─────────────────────────────────────────────────────────────────
sealed interface RecommendationsUiState {
    data object Idle    : RecommendationsUiState
    data object Loading : RecommendationsUiState
    data class  Success(val result: RecommendationResultUiModel) : RecommendationsUiState
    data class  Error(val message: String) : RecommendationsUiState
}

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val getSpecialtiesUseCase: GetSpecialtiesUseCase,
    private val getAcademicYearsUseCase: GetAcademicYearsUseCase,
    private val getCourseSemestersUseCase: GetCourseSemestersUseCase,
    private val signInUseCase: SignInUseCase,
    private val registerUseCase: RegisterUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val generateAiExplanationUseCase: GenerateAiExplanationUseCase
) : ViewModel() {

    val careerOptions: List<String> = listOf(
        "Software Engineer", "Data Scientist", "Automation Engineer",
        "IT Manager", "Maritime Engineer", "Materials Engineer", "Chemical Engineer"
    )
    val privacyModes: List<PrivacyMode> = PrivacyMode.entries

    // ── Auth tab ──────────────────────────────────────────────────────────────
    private val _authTab = MutableStateFlow(AuthTab.SIGN_IN)
    val authTab: StateFlow<AuthTab> = _authTab.asStateFlow()

    fun onAuthTabSelected(tab: AuthTab) {
        _authTab.update { tab }
        _validationError.update { null }
    }

    // ── Sign-in fields ────────────────────────────────────────────────────────
    private val _studentIdInput  = MutableStateFlow("")
    val studentIdInput: StateFlow<String> = _studentIdInput.asStateFlow()

    private val _passwordInput = MutableStateFlow("")
    val passwordInput: StateFlow<String> = _passwordInput.asStateFlow()

    private val _activeStudentId = MutableStateFlow<String?>(null)
    val activeStudentId: StateFlow<String?> = _activeStudentId.asStateFlow()

    // ── Registration fields ───────────────────────────────────────────────────
    private val _regStudentId      = MutableStateFlow("")
    val regStudentId: StateFlow<String> = _regStudentId.asStateFlow()

    private val _regPassword       = MutableStateFlow("")
    val regPassword: StateFlow<String> = _regPassword.asStateFlow()

    private val _regFullName       = MutableStateFlow("")
    val regFullName: StateFlow<String> = _regFullName.asStateFlow()

    private val _regCareer         = MutableStateFlow(careerOptions.first())
    val regCareer: StateFlow<String> = _regCareer.asStateFlow()

    private val _regInterests      = MutableStateFlow("")
    val regInterests: StateFlow<String> = _regInterests.asStateFlow()

    private val _regPrivacyMode    = MutableStateFlow(PrivacyMode.BALANCED)
    val regPrivacyMode: StateFlow<PrivacyMode> = _regPrivacyMode.asStateFlow()

    private val _regExplainability = MutableStateFlow(true)
    val regExplainability: StateFlow<Boolean> = _regExplainability.asStateFlow()

    fun onRegStudentIdChanged(v: String)     { _regStudentId.update { v }; _validationError.update { null } }
    fun onRegPasswordChanged(v: String)      { _regPassword.update { v }; _validationError.update { null } }
    fun onRegFullNameChanged(v: String)      { _regFullName.update { v } }
    fun onRegCareerSelected(v: String)       { _regCareer.update { v } }
    fun onRegInterestsChanged(v: String)     { _regInterests.update { v } }
    fun onRegPrivacyModeSelected(v: PrivacyMode) { _regPrivacyMode.update { v } }
    fun onRegExplainabilityChanged(v: Boolean)   { _regExplainability.update { v } }

    fun onRegister() {
        val id   = _regStudentId.value.trim()
        val pass = _regPassword.value
        val name = _regFullName.value.trim()
        when {
            id.isBlank()    -> { _validationError.update { "Student ID is required." }; return }
            id.length < 4   -> { _validationError.update { "Student ID must be at least 4 characters." }; return }
            pass.isBlank()  -> { _validationError.update { "Password is required." }; return }
            pass.length < 6 -> { _validationError.update { "Password must be at least 6 characters." }; return }
            name.isBlank()  -> { _validationError.update { "Full name is required." }; return }
        }
        viewModelScope.launch {
            try {
                val profile = UserProfile(
                    studentId             = id,
                    password              = pass,
                    fullName              = name,
                    targetCareer          = _regCareer.value,
                    interests             = _regInterests.value.trim(),
                    privacyMode           = _regPrivacyMode.value,
                    explainabilityEnabled = _regExplainability.value,
                    aiAssistantEnabled    = true
                )
                registerUseCase(profile)
                applyProfile(profile)
                _activeStudentId.update { id }
                _validationError.update { "Registration successful! Welcome, $name." }
                // Clear registration form
                _regStudentId.update { "" }; _regPassword.update { "" }; _regFullName.update { "" }
                _regInterests.update { "" }; _regCareer.update { careerOptions.first() }
                _regPrivacyMode.update { PrivacyMode.BALANCED }; _regExplainability.update { true }
            } catch (e: Exception) {
                _validationError.update { e.message ?: "Registration failed." }
            }
        }
    }

    // ── Profile fields (after sign-in / register) ─────────────────────────────
    private val _profileNameInput      = MutableStateFlow("")
    val profileNameInput: StateFlow<String> = _profileNameInput.asStateFlow()

    private val _profilePasswordInput  = MutableStateFlow("")
    val profilePasswordInput: StateFlow<String> = _profilePasswordInput.asStateFlow()

    private val _selectedCareer        = MutableStateFlow(careerOptions.first())
    val selectedCareer: StateFlow<String> = _selectedCareer.asStateFlow()

    private val _interestsInput        = MutableStateFlow("")
    val interestsInput: StateFlow<String> = _interestsInput.asStateFlow()

    private val _selectedPrivacyMode   = MutableStateFlow(PrivacyMode.BALANCED)
    val selectedPrivacyMode: StateFlow<PrivacyMode> = _selectedPrivacyMode.asStateFlow()

    private val _explainabilityEnabled = MutableStateFlow(true)
    val explainabilityEnabled: StateFlow<Boolean> = _explainabilityEnabled.asStateFlow()

    private val _aiAssistantEnabled    = MutableStateFlow(true)
    val aiAssistantEnabled: StateFlow<Boolean> = _aiAssistantEnabled.asStateFlow()

    // ── Course selection ──────────────────────────────────────────────────────
    val specialties: StateFlow<List<String>> = getSpecialtiesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedSpecialty   = MutableStateFlow<String?>(null)
    val selectedSpecialty: StateFlow<String?> = _selectedSpecialty.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val academicYears: StateFlow<List<String>> = _selectedSpecialty
        .flatMapLatest { s -> if (s.isNullOrBlank()) flowOf(emptyList()) else getAcademicYearsUseCase(s) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedAcademicYear = MutableStateFlow<String?>(null)
    val selectedAcademicYear: StateFlow<String?> = _selectedAcademicYear.asStateFlow()

    private val _selectedSemester = MutableStateFlow<Int?>(null)
    val selectedSemester: StateFlow<Int?> = _selectedSemester.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val availableSemesters: StateFlow<List<Int>> = combine(_selectedSpecialty, _selectedAcademicYear) { s, y -> s to y }
        .flatMapLatest { (s, y) ->
            if (s.isNullOrBlank() || y.isNullOrBlank()) flowOf(emptyList())
            else getCourseSemestersUseCase(s, y)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── GPA ───────────────────────────────────────────────────────────────────
    private val _gpaInput      = MutableStateFlow("")
    val gpaInput: StateFlow<String> = _gpaInput.asStateFlow()

    private val _committedGpa  = MutableStateFlow<Double?>(null)

    // ── Validation ────────────────────────────────────────────────────────────
    private val _validationError = MutableStateFlow<String?>(null)
    val validationError: StateFlow<String?> = _validationError.asStateFlow()

    // ── AI Explanation ────────────────────────────────────────────────────────
    private val _aiExplanations = MutableStateFlow<Map<Int, String>>(emptyMap())
    val aiExplanations: StateFlow<Map<Int, String>> = _aiExplanations.asStateFlow()

    private val _aiExplanationsLoading = MutableStateFlow<Set<Int>>(emptySet())
    val aiExplanationsLoading: StateFlow<Set<Int>> = _aiExplanationsLoading.asStateFlow()

    fun onRequestAiExplanation(courseId: Int, courseTitle: String, difficulty: String, failureRateRaw: String) {
        if (_aiExplanations.value.containsKey(courseId)) return
        if (_aiExplanationsLoading.value.contains(courseId)) return

        _aiExplanationsLoading.update { it + courseId }
        viewModelScope.launch {
            try {
                val career = _selectedCareer.value
                val interests = _interestsInput.value
                val gpa = _committedGpa.value ?: 0.0
                val explanation = generateAiExplanationUseCase(
                    courseTitle = courseTitle,
                    career = career,
                    interests = interests,
                    gpa = gpa,
                    difficulty = difficulty,
                    failureRate = failureRateRaw
                )
                _aiExplanations.update { it + (courseId to explanation) }
            } catch (e: Exception) {
                _aiExplanations.update { it + (courseId to "Failed to load AI explanation.") }
            } finally {
                _aiExplanationsLoading.update { it - courseId }
            }
        }
    }

    // ── Derived current profile ───────────────────────────────────────────────
    private val currentProfile: StateFlow<UserProfile?> = combine(
        _activeStudentId, _profileNameInput, _selectedCareer,
        _interestsInput, _selectedPrivacyMode, _explainabilityEnabled, _aiAssistantEnabled,
        _profilePasswordInput
    ) { args ->
        val sid = args[0] as String?
        if (sid.isNullOrBlank()) null
        else UserProfile(
            studentId = sid,
            password = args[7] as String, // Preserves current password or updated one
            fullName = (args[1] as String).ifBlank { "Student $sid" },
            targetCareer = args[2] as String,
            interests = args[3] as String,
            privacyMode = args[4] as PrivacyMode,
            explainabilityEnabled = args[5] as Boolean,
            aiAssistantEnabled = args[6] as Boolean
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ── Main UI state ─────────────────────────────────────────────────────────
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<RecommendationsUiState> = combine(
        _activeStudentId, _selectedSpecialty, _selectedAcademicYear,
        _committedGpa, currentProfile, _selectedSemester
    ) { args ->
        RecommendationRequest(args[0] as String?, args[1] as String?, args[2] as String?,
            args[3] as Double?, args[4] as UserProfile?, args[5] as Int?)
    }.flatMapLatest { req ->
        if (req.studentId.isNullOrBlank() || req.specialty.isNullOrBlank() ||
            req.academicYear.isNullOrBlank() || req.gpa == null || req.profile == null
        ) {
            flowOf(RecommendationsUiState.Idle)
        } else {
            getRecommendationsUseCase(
                specialty = req.specialty, academicYear = req.academicYear, gpa = req.gpa,
                targetCareer = req.profile.targetCareer, interests = req.profile.interests,
                privacyMode = req.profile.privacyMode, explainabilityEnabled = req.profile.explainabilityEnabled
            ).map { d -> RecommendationsUiState.Success(d.toUiModel(req.selectedSemester)) as RecommendationsUiState }
             .catch  { t -> emit(RecommendationsUiState.Error(t.localizedMessage ?: "Unknown error")) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecommendationsUiState.Idle)

    // ── Event handlers ────────────────────────────────────────────────────────

    fun onStudentIdInputChanged(v: String) { _studentIdInput.update { v }; _validationError.update { null } }
    fun onPasswordInputChanged(v: String) { _passwordInput.update { v }; _validationError.update { null } }

    fun onSignIn() {
        val id = _studentIdInput.value.trim()
        val pass = _passwordInput.value
        when {
            id.isBlank()  -> _validationError.update { "Please enter a student ID." }
            id.length < 4 -> _validationError.update { "Student ID must be at least 4 characters." }
            pass.isBlank() -> _validationError.update { "Please enter your password." }
            else -> viewModelScope.launch {
                try {
                    val profile = signInUseCase(id, pass, careerOptions.first())
                    applyProfile(profile)
                    _activeStudentId.update { id }
                    _validationError.update { null }
                    _passwordInput.update { "" }
                } catch (e: Exception) {
                    _validationError.update { e.message ?: "Authentication failed." }
                }
            }
        }
    }

    fun onSignOut() {
        _activeStudentId.update { null }; _studentIdInput.update { "" }; _passwordInput.update { "" }
        _profileNameInput.update { "" }; _profilePasswordInput.update { "" }
        _selectedCareer.update { careerOptions.first() }
        _interestsInput.update { "" }; _selectedPrivacyMode.update { PrivacyMode.BALANCED }
        _explainabilityEnabled.update { true }; _aiAssistantEnabled.update { true }
        _selectedSpecialty.update { null }; _selectedAcademicYear.update { null }
        _selectedSemester.update { null }; _gpaInput.update { "" }; _committedGpa.update { null }
        _authTab.update { AuthTab.SIGN_IN }
        _aiExplanations.update { emptyMap() }
    }

    fun onProfileNameChanged(v: String)         { _profileNameInput.update { v } }
    fun onProfilePasswordChanged(v: String)     { _profilePasswordInput.update { v } }
    fun onCareerSelected(v: String)             { _selectedCareer.update { v } }
    fun onInterestsChanged(v: String)           { _interestsInput.update { v } }
    fun onPrivacyModeSelected(v: PrivacyMode)   { _selectedPrivacyMode.update { v } }
    fun onExplainabilityChanged(v: Boolean)     { _explainabilityEnabled.update { v } }
    fun onAiAssistantChanged(v: Boolean)        { _aiAssistantEnabled.update { v } }

    fun onSaveProfile() {
        val profile = currentProfile.value ?: run { _validationError.update { "Sign in first." }; return }
        viewModelScope.launch {
            try {
                // The profile here contains either the existing hash or a new plain-text password
                saveProfileUseCase(profile)
                _validationError.update { "Profile saved." }
            } catch (e: Exception) {
                _validationError.update { "Failed to save profile: ${e.localizedMessage}" }
            }
        }
    }

    fun onSpecialtySelected(v: String)    { _selectedSpecialty.update { v }; _selectedAcademicYear.update { null }; _selectedSemester.update { null } }
    fun onAcademicYearSelected(v: String) { _selectedAcademicYear.update { v }; _selectedSemester.update { null } }
    fun onSemesterSelected(v: Int?)       { _selectedSemester.update { v } }
    fun onChangeSpecialty()   { _selectedSpecialty.update { null }; _selectedAcademicYear.update { null }; _selectedSemester.update { null }; _committedGpa.update { null } }
    fun onChangeAcademicYear(){ _selectedAcademicYear.update { null }; _selectedSemester.update { null }; _committedGpa.update { null } }
    fun onGpaInputChanged(v: String) { _gpaInput.update { v }; _validationError.update { null } }

    fun onGetRecommendations() {
        if (_activeStudentId.value.isNullOrBlank()) { _validationError.update { "Sign in first." }; return }
        val gpa = _gpaInput.value.trim().toDoubleOrNull()
        when {
            gpa == null      -> { _validationError.update { "Enter a valid GPA (e.g. 2.5)." }; _committedGpa.update { null } }
            gpa !in 0.0..4.0 -> { _validationError.update { "GPA must be 0.0–4.0." }; _committedGpa.update { null } }
            else             -> { _validationError.update { null }; _committedGpa.update { gpa } }
        }
    }

    private fun applyProfile(p: UserProfile) {
        _profileNameInput.update { p.fullName }; _selectedCareer.update { p.targetCareer }
        _interestsInput.update { p.interests }; _selectedPrivacyMode.update { p.privacyMode }
        _explainabilityEnabled.update { p.explainabilityEnabled }; _aiAssistantEnabled.update { p.aiAssistantEnabled }
        _profilePasswordInput.update { p.password } // Stores the hash in the UI state
    }

    private data class RecommendationRequest(
        val studentId: String?, val specialty: String?, val academicYear: String?,
        val gpa: Double?, val profile: UserProfile?, val selectedSemester: Int?
    )
}
