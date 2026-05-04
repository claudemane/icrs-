package com.example.icrs.recommendations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.icrs.domain.model.PrivacyMode
import com.example.icrs.recommendations.model.RecommendedCourseUiModel

@Composable
fun RecommendationsScreen(viewModel: RecommendationsViewModel = hiltViewModel()) {
    val specialties          by viewModel.specialties.collectAsStateWithLifecycle()
    val academicYears        by viewModel.academicYears.collectAsStateWithLifecycle()
    val availableSemesters   by viewModel.availableSemesters.collectAsStateWithLifecycle()
    val studentIdInput       by viewModel.studentIdInput.collectAsStateWithLifecycle()
    val passwordInput        by viewModel.passwordInput.collectAsStateWithLifecycle()
    val activeStudentId      by viewModel.activeStudentId.collectAsStateWithLifecycle()
    val profileNameInput     by viewModel.profileNameInput.collectAsStateWithLifecycle()
    val selectedCareer       by viewModel.selectedCareer.collectAsStateWithLifecycle()
    val interestsInput       by viewModel.interestsInput.collectAsStateWithLifecycle()
    val selectedPrivacyMode  by viewModel.selectedPrivacyMode.collectAsStateWithLifecycle()
    val explainabilityEnabled by viewModel.explainabilityEnabled.collectAsStateWithLifecycle()
    val aiAssistantEnabled   by viewModel.aiAssistantEnabled.collectAsStateWithLifecycle()
    val selectedSpecialty    by viewModel.selectedSpecialty.collectAsStateWithLifecycle()
    val selectedAcademicYear by viewModel.selectedAcademicYear.collectAsStateWithLifecycle()
    val selectedSemester     by viewModel.selectedSemester.collectAsStateWithLifecycle()
    val gpaInput             by viewModel.gpaInput.collectAsStateWithLifecycle()
    val validationError      by viewModel.validationError.collectAsStateWithLifecycle()
    val uiState              by viewModel.uiState.collectAsStateWithLifecycle()
    val authTab              by viewModel.authTab.collectAsStateWithLifecycle()
    // Registration fields
    val regStudentId         by viewModel.regStudentId.collectAsStateWithLifecycle()
    val regPassword          by viewModel.regPassword.collectAsStateWithLifecycle()
    val regFullName          by viewModel.regFullName.collectAsStateWithLifecycle()
    val regCareer            by viewModel.regCareer.collectAsStateWithLifecycle()
    val regInterests         by viewModel.regInterests.collectAsStateWithLifecycle()
    val regPrivacyMode       by viewModel.regPrivacyMode.collectAsStateWithLifecycle()
    val regExplainability    by viewModel.regExplainability.collectAsStateWithLifecycle()

    // AI Explanations
    val aiExplanations       by viewModel.aiExplanations.collectAsStateWithLifecycle()
    val aiExplanationsLoading by viewModel.aiExplanationsLoading.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(validationError) { validationError?.let { snackbarHostState.showSnackbar(it) } }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("ICRS – Smart Course Advisor") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            if (activeStudentId.isNullOrBlank()) {
                item {
                    AuthCard(
                        tab = authTab,
                        onTabSelected = viewModel::onAuthTabSelected,
                        // Sign-in
                        studentIdInput = studentIdInput,
                        passwordInput = passwordInput,
                        onStudentIdInputChanged = viewModel::onStudentIdInputChanged,
                        onPasswordInputChanged = viewModel::onPasswordInputChanged,
                        onSignIn = viewModel::onSignIn,
                        // Registration
                        regStudentId = regStudentId,
                        regPassword = regPassword,
                        regFullName = regFullName,
                        regCareer = regCareer,
                        regInterests = regInterests,
                        regPrivacyMode = regPrivacyMode,
                        regExplainability = regExplainability,
                        careerOptions = viewModel.careerOptions,
                        privacyModes = viewModel.privacyModes,
                        onRegStudentIdChanged = viewModel::onRegStudentIdChanged,
                        onRegPasswordChanged = viewModel::onRegPasswordChanged,
                        onRegFullNameChanged = viewModel::onRegFullNameChanged,
                        onRegCareerSelected = viewModel::onRegCareerSelected,
                        onRegInterestsChanged = viewModel::onRegInterestsChanged,
                        onRegPrivacyModeSelected = viewModel::onRegPrivacyModeSelected,
                        onRegExplainabilityChanged = viewModel::onRegExplainabilityChanged,
                        onRegister = viewModel::onRegister
                    )
                }
                item {
                    InfoMessage("Sign in or create an account to get personalised course recommendations.")
                }
                return@LazyColumn
            }

            item {
                CollapsedSelectionCard(
                    label = "Authenticated ID",
                    value = activeStudentId!!,
                    actionLabel = "Sign out",
                    onAction = viewModel::onSignOut
                )
            }

            item {
                UserProfileCard(
                    fullName = profileNameInput, selectedCareer = selectedCareer,
                    careerOptions = viewModel.careerOptions, interestsInput = interestsInput,
                    explainabilityEnabled = explainabilityEnabled, aiAssistantEnabled = aiAssistantEnabled,
                    onProfileNameChanged = viewModel::onProfileNameChanged,
                    onCareerSelected = viewModel::onCareerSelected,
                    onInterestsChanged = viewModel::onInterestsChanged,
                    onExplainabilityChanged = viewModel::onExplainabilityChanged,
                    onAiAssistantChanged = viewModel::onAiAssistantChanged,
                    onSaveProfile = viewModel::onSaveProfile
                )
            }

            item {
                PrivacyDashboardCard(
                    selectedPrivacyMode = selectedPrivacyMode,
                    privacyModes = viewModel.privacyModes,
                    onPrivacyModeSelected = viewModel::onPrivacyModeSelected
                )
            }

            if (selectedSpecialty.isNullOrBlank()) {
                item { Text("Select specialty", style = MaterialTheme.typography.titleMedium) }
                item { OptionSelector(specialties, selectedSpecialty, viewModel::onSpecialtySelected) }
            } else {
                item {
                    CollapsedSelectionCard("Specialty", selectedSpecialty!!, "Change", viewModel::onChangeSpecialty)
                }
            }

            if (!selectedSpecialty.isNullOrBlank()) {
                if (selectedAcademicYear.isNullOrBlank()) {
                    item { Text("Select academic year", style = MaterialTheme.typography.titleMedium) }
                    item { OptionSelector(academicYears, selectedAcademicYear, viewModel::onAcademicYearSelected) }
                } else {
                    item {
                        CollapsedSelectionCard("Academic year", selectedAcademicYear!!, "Change", viewModel::onChangeAcademicYear)
                    }
                }
            }

            if (!selectedSpecialty.isNullOrBlank() && !selectedAcademicYear.isNullOrBlank()) {
                item { Text("Select semester", style = MaterialTheme.typography.titleMedium) }
                item { SemesterSelector(availableSemesters, selectedSemester, viewModel::onSemesterSelected) }
                item { Text("Enter GPA", style = MaterialTheme.typography.titleMedium) }
                item {
                    OutlinedTextField(
                        value = gpaInput, onValueChange = viewModel::onGpaInputChanged,
                        modifier = Modifier.fillMaxWidth(), label = { Text("GPA") },
                        placeholder = { Text("e.g. 2.5") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                item {
                    Button(onClick = viewModel::onGetRecommendations, modifier = Modifier.fillMaxWidth()) {
                        Text("Apply GPA Filter")
                    }
                }
            }

            when (val state = uiState) {
                is RecommendationsUiState.Idle -> {
                    item { InfoMessage("Choose specialty, academic year, semester and GPA.") }
                }
                is RecommendationsUiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is RecommendationsUiState.Success -> {
                    item {
                        DecisionSupportCard(
                            summary = state.result.decisionSupportSummary,
                            transparencySummary = state.result.transparencySummary,
                            aiAssistantEnabled = aiAssistantEnabled
                        )
                    }
                    item { RecommendationScoreChart(state.result.courses) }
                    if (state.result.courses.isEmpty()) {
                        item { InfoMessage("No subjects found for this selection.") }
                    } else {
                        item {
                            Text(
                                text = "Subjects (${state.result.courses.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val bySemester = state.result.courses.groupBy { it.semester }.toSortedMap()
                        bySemester.forEach { (semester, semCourses) ->
                            item(key = "sem_$semester") {
                                SemesterHeader(semester = semester, count = semCourses.size)
                            }
                            items(semCourses, key = { it.id }) { course ->
                                CourseCard(
                                    course = course,
                                    aiExplanations = aiExplanations,
                                    aiExplanationsLoading = aiExplanationsLoading,
                                    onRequestAiExplanation = viewModel::onRequestAiExplanation
                                )
                            }
                        }
                    }
                }
                is RecommendationsUiState.Error -> {
                    item { InfoMessage(state.message, isError = true) }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun RecommendationScoreChart(courses: List<RecommendedCourseUiModel>) {
    val topCourses = courses.sortedByDescending { it.finalScore.toFloatOrNull() ?: 0f }.take(6)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Recommendation Scores",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            topCourses.forEach { course ->
                val scoreValue = course.finalScore.toFloatOrNull() ?: 0f
                val clampedScore = scoreValue.coerceIn(0f, 1f)
                val barColor = if (course.isHighRisk) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = course.courseCode,
                        modifier = Modifier.width(72.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(clampedScore)
                                .clip(RoundedCornerShape(4.dp))
                                .background(barColor)
                        )
                    }

                    Text(
                        text = course.finalScore,
                        modifier = Modifier.width(32.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem("Good fit", MaterialTheme.colorScheme.primary)
                LegendItem("High risk", MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(10.dp).background(color, RoundedCornerShape(5.dp)))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CourseCard(
    course: RecommendedCourseUiModel,
    aiExplanations: Map<Int, String>,
    aiExplanationsLoading: Set<Int>,
    onRequestAiExplanation: (Int, String, String, String) -> Unit
) {
    val riskColor  = if (course.isHighRisk) Color(0xFFD32F2F) else Color(0xFF2E7D32)
    val bg         = if (course.isHighRisk) Color(0xFFFFF3F3) else MaterialTheme.colorScheme.surfaceVariant

    Card(
        Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = bg),
        border    = if (course.isHighRisk) BorderStroke(2.dp, Color(0xFFD32F2F)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("${course.courseCode} – ${course.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LabelValue("Semester", course.semester.toString())
                LabelValue("Credits", course.credits)
                LabelValue("Contact h", course.contactHours)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LabelValue("Difficulty", course.difficulty)
                LabelValue("Peer score", course.peerScore)
                LabelValue("Peers", course.peerCount)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                LabelValue("Failure rate", course.failureRate)
                Text(course.riskLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = riskColor)
                LabelValue("Score", course.finalScore)
            }
            Spacer(Modifier.height(10.dp))
            TableSection(listOf(
                "Academic formula" to course.academicFormula,
                "Control form"     to course.controlForm,
                "Prerequisites"    to course.prerequisites,
                "Description"      to course.description,
                "Review"           to course.review,
                "Why recommended"  to course.explanationSummary,
                "Reasons"          to course.explanationReasons,
                "Privacy note"     to course.privacyNote
            ))

            Spacer(Modifier.height(12.dp))

            val explanation = aiExplanations[course.id]
            val isLoading = aiExplanationsLoading.contains(course.id)

            if (explanation != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("AI Advisor", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00796B), fontWeight = FontWeight.Bold)
                        Text(explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
            } else {
                OutlinedButton(
                    onClick = { onRequestAiExplanation(course.id, course.title, course.difficulty, course.failureRate) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generate AI explanation")
                }
            }
        }
    }
}

@Composable
private fun TableSection(rows: List<Pair<String, String>>) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { (label, value) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text(value, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun LabelValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun InfoMessage(message: String, isError: Boolean = false) {
    Text(
        message, style = MaterialTheme.typography.bodyLarge,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthCard(
    tab: AuthTab,
    onTabSelected: (AuthTab) -> Unit,
    // sign-in
    studentIdInput: String,
    passwordInput: String,
    onStudentIdInputChanged: (String) -> Unit,
    onPasswordInputChanged: (String) -> Unit,
    onSignIn: () -> Unit,
    // registration
    regStudentId: String,
    regPassword: String,
    regFullName: String,
    regCareer: String,
    regInterests: String,
    regPrivacyMode: PrivacyMode,
    regExplainability: Boolean,
    careerOptions: List<String>,
    privacyModes: List<PrivacyMode>,
    onRegStudentIdChanged: (String) -> Unit,
    onRegPasswordChanged: (String) -> Unit,
    onRegFullNameChanged: (String) -> Unit,
    onRegCareerSelected: (String) -> Unit,
    onRegInterestsChanged: (String) -> Unit,
    onRegPrivacyModeSelected: (PrivacyMode) -> Unit,
    onRegExplainabilityChanged: (Boolean) -> Unit,
    onRegister: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            TabRow(
                selectedTabIndex = tab.ordinal,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Tab(
                    selected = tab == AuthTab.SIGN_IN,
                    onClick  = { onTabSelected(AuthTab.SIGN_IN) },
                    text = { Text("Sign In") }
                )
                Tab(
                    selected = tab == AuthTab.REGISTER,
                    onClick  = { onTabSelected(AuthTab.REGISTER) },
                    text = { Text("Register") }
                )
            }

            Spacer(Modifier.height(4.dp))

            when (tab) {
                AuthTab.SIGN_IN -> {
                    Text(
                        "Enter your student ID and password to sign in.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = studentIdInput,
                        onValueChange = onStudentIdInputChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Student ID") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = onPasswordInputChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
                        Text("Sign In")
                    }
                }

                AuthTab.REGISTER -> {
                    Text(
                        "Create a new student profile.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = regStudentId,
                        onValueChange = onRegStudentIdChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Student ID *") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = regPassword,
                        onValueChange = onRegPasswordChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Password *") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    OutlinedTextField(
                        value = regFullName,
                        onValueChange = onRegFullNameChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Full Name *") },
                        singleLine = true
                    )

                    Text("Career orientation", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp)
                    ) {
                        careerOptions.forEach { option ->
                            val selected = regCareer == option
                            FilterChip(
                                selected = selected,
                                onClick  = { onRegCareerSelected(option) },
                                label    = { Text(option, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = regInterests,
                        onValueChange = onRegInterestsChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Interests (optional)") },
                        placeholder = { Text("AI, databases, robotics") }
                    )

                    Text("Privacy mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp)
                    ) {
                        privacyModes.forEach { mode ->
                            val selected = regPrivacyMode == mode
                            FilterChip(
                                selected = selected,
                                onClick  = { onRegPrivacyModeSelected(mode) },
                                label    = { Text(mode.label) }
                            )
                        }
                    }
                    Text(
                        regPrivacyMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Explainability module", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Show why a course was recommended.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = regExplainability, onCheckedChange = onRegExplainabilityChanged)
                    }

                    Button(onClick = onRegister, modifier = Modifier.fillMaxWidth()) {
                        Text("Create Account")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserProfileCard(
    fullName: String, selectedCareer: String, careerOptions: List<String>,
    interestsInput: String, explainabilityEnabled: Boolean, aiAssistantEnabled: Boolean,
    onProfileNameChanged: (String) -> Unit, onCareerSelected: (String) -> Unit,
    onInterestsChanged: (String) -> Unit, onExplainabilityChanged: (Boolean) -> Unit,
    onAiAssistantChanged: (Boolean) -> Unit, onSaveProfile: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("User profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(value = fullName, onValueChange = onProfileNameChanged,
                modifier = Modifier.fillMaxWidth(), label = { Text("Full name") }, singleLine = true)
            Text("Career orientation", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                careerOptions.forEach { option ->
                    FilterChip(
                        selected = selectedCareer == option,
                        onClick  = { onCareerSelected(option) },
                        label    = { Text(option, style = MaterialTheme.typography.bodySmall) }
                    )
                }
            }
            OutlinedTextField(value = interestsInput, onValueChange = onInterestsChanged,
                modifier = Modifier.fillMaxWidth(), label = { Text("Interests") }, placeholder = { Text("AI, databases, robotics") })
            SettingToggleRow("Explainability module", "Show why a course was recommended.", explainabilityEnabled, onExplainabilityChanged)
            SettingToggleRow("Decision-making AI tool", "Show the top recommendation summary.", aiAssistantEnabled, onAiAssistantChanged)
            Button(onClick = onSaveProfile, modifier = Modifier.fillMaxWidth()) { Text("Save profile") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrivacyDashboardCard(
    selectedPrivacyMode: PrivacyMode, privacyModes: List<PrivacyMode>,
    onPrivacyModeSelected: (PrivacyMode) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Privacy dashboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                privacyModes.forEach { mode ->
                    FilterChip(
                        selected = mode == selectedPrivacyMode,
                        onClick  = { onPrivacyModeSelected(mode) },
                        label    = { Text(mode.label) }
                    )
                }
            }
            Text(selectedPrivacyMode.description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun OptionSelector(options: List<String>, selectedOption: String?, onOptionSelected: (String) -> Unit) {
    if (options.isEmpty()) { Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }; return }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            Button(
                onClick = { onOptionSelected(option) }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor   = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) { Text(option) }
        }
    }
}

@Composable
private fun CollapsedSelectionCard(label: String, value: String, actionLabel: String, onAction: () -> Unit) {
    Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
private fun DecisionSupportCard(summary: String, transparencySummary: String, aiAssistantEnabled: Boolean) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Decision support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(if (aiAssistantEnabled) summary else "AI decision helper is disabled.", style = MaterialTheme.typography.bodyMedium)
            Text(transparencySummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SemesterSelector(semesters: List<Int>, selectedSemester: Int?, onSemesterSelected: (Int?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        semesters.forEach { s ->
            FilterChip(
                selected = s == selectedSemester,
                onClick  = { onSemesterSelected(s) },
                label    = { Text("Sem $s") }
            )
        }
    }
}

@Composable
private fun SemesterHeader(semester: Int, count: Int) {
    Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)).padding(14.dp, 10.dp)) {
        Text("Semester $semester ($count courses)", style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
    }
}
