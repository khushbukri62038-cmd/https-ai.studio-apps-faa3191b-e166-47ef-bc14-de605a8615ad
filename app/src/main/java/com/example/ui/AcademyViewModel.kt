package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.data.Announcement
import com.example.data.Course
import com.example.data.Enrollment
import com.example.data.ExamCategory
import com.example.data.Lesson
import com.example.data.MockTest
import com.example.data.PaymentOrder
import com.example.data.SavedNote
import com.example.data.StudyMaterial
import com.example.data.TestAttempt
import com.example.data.TestQuestion
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class TestResultDetail(
    val attempt: TestAttempt,
    val test: MockTest,
    val questions: List<TestQuestion>,
    val selectedAnswers: Map<Int, Int>,
)

data class ActiveTestSession(
    val test: MockTest,
    val questions: List<TestQuestion>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val remainingSeconds: Int = 600,
    val elapsedSeconds: Int = 0,
    val isSubmitting: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AcademyViewModel(
    private val repo: AcademyRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _isHindi = MutableStateFlow(true)
    val isHindi: StateFlow<Boolean> = _isHindi.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Search & filter states shared smoothly across tabs
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<ExamCategory?>(null)
    val selectedPriceFilter = MutableStateFlow("ALL") // ALL, FREE, PAID

    // Active course detail & lessons
    private val _activeCourseId = MutableStateFlow<String?>(null)
    val activeCourseLessons: StateFlow<UiState<List<Lesson>>> = _activeCourseId
        .flatMapLatest { cid ->
            if (cid.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
            else _isAdmin.flatMapLatest { admin ->
                repo.observeLessonsForCourse(currentUserId, cid, includeDrafts = admin).toUiState("lessons")
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    // Real-time streams
    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repo.observeUserProfile(currentUserId)
            .toUiState("profile")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val coursesState: StateFlow<UiState<List<Course>>> =
        _isAdmin.flatMapLatest { admin ->
            repo.observeCourses(currentUserId, includeDrafts = admin).toUiState("courses")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val materialsState: StateFlow<UiState<List<StudyMaterial>>> =
        _isAdmin.flatMapLatest { admin ->
            repo.observeMaterials(currentUserId, includeDrafts = admin).toUiState("materials")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        _isAdmin.flatMapLatest { admin ->
            repo.observeAnnouncements(currentUserId, includeDrafts = admin).toUiState("announcements")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val testsState: StateFlow<UiState<List<MockTest>>> =
        _isAdmin.flatMapLatest { admin ->
            repo.observeTests(currentUserId, includeDrafts = admin).toUiState("tests")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val enrollmentsState: StateFlow<UiState<List<Enrollment>>> =
        repo.observeEnrollments(currentUserId)
            .toUiState("enrollments")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val savedNotesState: StateFlow<UiState<List<SavedNote>>> =
        repo.observeSavedNotes(currentUserId)
            .toUiState("saved_notes")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val testAttemptsState: StateFlow<UiState<List<TestAttempt>>> =
        repo.observeTestAttempts(currentUserId)
            .toUiState("test_attempts")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val myOrdersState: StateFlow<UiState<List<PaymentOrder>>> =
        repo.observeMyPaymentOrders(currentUserId)
            .toUiState("payment_orders")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminOrdersState: StateFlow<UiState<List<PaymentOrder>>> =
        _isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repo.observeAllPaymentOrders(currentUserId).toUiState("admin_orders")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminStudentsState: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repo.observeAllStudents(currentUserId).toUiState("admin_students")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    // Timed MCQ Test Session
    private val _activeTest = MutableStateFlow<ActiveTestSession?>(null)
    val activeTest: StateFlow<ActiveTestSession?> = _activeTest.asStateFlow()

    private val _latestTestResult = MutableStateFlow<TestResultDetail?>(null)
    val latestTestResult: StateFlow<TestResultDetail?> = _latestTestResult.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repo.ensureUserProfile()
            val admin = repo.checkIsAdmin()
            _isAdmin.value = admin
        }
        viewModelScope.launch {
            userProfileState.collect { st ->
                if (st is UiState.Success && st.data != null) {
                    _isHindi.value = st.data.language != "EN"
                }
            }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(friendlyFirestoreMessage(root, _isHindi.value)))
            }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun toggleLanguage() {
        val nextHindi = !_isHindi.value
        _isHindi.value = nextHindi
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repo.updateProfile(
                displayName = profile.displayName.ifBlank { "Student" },
                targetExam = profile.targetExam,
                language = if (nextHindi) "HI" else "EN"
            )
        }
    }

    fun selectCourseForDetail(courseId: String?) {
        _activeCourseId.value = courseId
    }

    fun updateProfile(displayName: String, targetExam: String) {
        runAction(
            successMsg = if (_isHindi.value) "प्रोफ़ाइल अपडेट हो गई।" else "Profile updated."
        ) {
            repo.updateProfile(displayName, targetExam, if (_isHindi.value) "HI" else "EN")
        }
    }

    fun enrollInFreeCourse(course: Course) {
        runAction(
            successMsg = if (_isHindi.value) "निःशुल्क कोर्स में नामांकन सफल रहा।" else "Enrolled in free course!"
        ) {
            repo.enrollFreeCourse(course)
        }
    }

    fun toggleLessonComplete(courseId: String, lessonId: String, totalLessons: Int) {
        val current = (enrollmentsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.courseId == courseId } ?: return
        viewModelScope.launch {
            val res = repo.toggleLessonComplete(
                courseId = courseId,
                lessonId = lessonId,
                currentCompleted = current.completedLessons,
                totalLessonsInCourse = totalLessons
            )
            res.onFailure { _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value) }
        }
    }

    fun createPendingPaymentOrder(course: Course, referenceNote: String, onCreated: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.createPendingPaymentOrder(course, referenceNote)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = if (_isHindi.value)
                    "पेमेंट ऑर्डर 'सत्यापन लंबित' के रूप में दर्ज हुआ। एडमिन सत्यापन के बाद कोर्स अनलॉक होगा।"
                else
                    "Payment order recorded as Pending Verification. Course unlocks once verified."
                onCreated()
            }.onFailure {
                _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value)
            }
        }
    }

    fun cancelOrder(orderId: String) {
        runAction(
            successMsg = if (_isHindi.value) "पेमेंट ऑर्डर रद्द कर दिया गया।" else "Payment order cancelled."
        ) {
            repo.cancelPaymentOrder(orderId)
        }
    }

    fun toggleSaveNote(material: StudyMaterial, alreadySaved: Boolean) {
        viewModelScope.launch {
            val res = if (alreadySaved) repo.removeSavedNote(material.id) else repo.saveNoteBookmark(material)
            res.onSuccess {
                _statusMessage.value = if (alreadySaved) {
                    if (_isHindi.value) "नोट बुकमार्क से हटाया गया।" else "Removed from saved notes."
                } else {
                    if (_isHindi.value) "नोट डैशबोर्ड में सहेजा गया।" else "Saved to your dashboard notes."
                }
            }.onFailure {
                _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value)
            }
        }
    }

    // --- Online Test Series Runner ---
    fun startTest(test: MockTest) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.fetchQuestionsForTest(test.id, includeDrafts = _isAdmin.value)
            _isBusy.value = false
            res.onSuccess { questions ->
                if (questions.isEmpty()) {
                    _statusMessage.value = if (_isHindi.value)
                        "इस टेस्ट में अभी कोई प्रश्न जोड़ा नहीं गया है।"
                    else
                        "No questions have been added to this test yet."
                    return@onSuccess
                }
                _latestTestResult.value = null
                _activeTest.value = ActiveTestSession(
                    test = test,
                    questions = questions,
                    currentIndex = 0,
                    selectedAnswers = emptyMap(),
                    remainingSeconds = (test.durationMinutes.coerceIn(1, 300) * 60).toInt(),
                    elapsedSeconds = 0
                )
                startTimer()
            }.onFailure {
                _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value)
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _activeTest.value ?: break
                if (session.isSubmitting) break
                val nextRemaining = (session.remainingSeconds - 1).coerceAtLeast(0)
                val nextElapsed = session.elapsedSeconds + 1
                _activeTest.value = session.copy(
                    remainingSeconds = nextRemaining,
                    elapsedSeconds = nextElapsed
                )
                if (nextRemaining == 0) {
                    submitActiveTest()
                    break
                }
            }
        }
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        val session = _activeTest.value ?: return
        _activeTest.value = session.copy(
            selectedAnswers = session.selectedAnswers + (questionIndex to optionIndex)
        )
    }

    fun clearAnswer(questionIndex: Int) {
        val session = _activeTest.value ?: return
        _activeTest.value = session.copy(
            selectedAnswers = session.selectedAnswers - questionIndex
        )
    }

    fun goToQuestion(index: Int) {
        val session = _activeTest.value ?: return
        val clamped = index.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
        _activeTest.value = session.copy(currentIndex = clamped)
    }

    fun exitActiveTest() {
        timerJob?.cancel()
        _activeTest.value = null
    }

    fun dismissTestResult() {
        _latestTestResult.value = null
    }

    fun submitActiveTest() {
        val session = _activeTest.value ?: return
        if (session.isSubmitting) return
        timerJob?.cancel()
        _activeTest.value = session.copy(isSubmitting = true)

        val questions = session.questions
        val answers = session.selectedAnswers
        var correct = 0
        var incorrect = 0
        val marksPerQuestion = if (questions.isNotEmpty()) session.test.totalMarks.toDouble() / questions.size else 1.0
        val selectedList = mutableListOf<Long>()

        questions.forEachIndexed { idx, q ->
            val picked = answers[idx]
            selectedList.add((picked ?: -1).toLong())
            if (picked != null) {
                if (picked == q.correctOptionIndex.toInt()) correct++
                else incorrect++
            }
        }
        val answered = correct + incorrect
        val unanswered = (questions.size - answered).coerceAtLeast(0)
        val rawScore = (correct * marksPerQuestion) - (incorrect * session.test.negativeMarking)
        val score = ((rawScore * 100.0).roundToInt() / 100.0)
        val accuracy = if (answered > 0) ((correct * 100f) / answered).roundToInt() else 0

        val attempt = TestAttempt(
            userId = currentUserId,
            testId = session.test.id,
            testTitle = session.test.title,
            category = session.test.category,
            totalQuestions = questions.size.toLong(),
            answeredCount = answered.toLong(),
            correctCount = correct.toLong(),
            incorrectCount = incorrect.toLong(),
            unansweredCount = unanswered.toLong(),
            score = score,
            totalMarks = session.test.totalMarks.coerceAtLeast(1L),
            accuracyPercent = accuracy.toLong(),
            timeTakenSeconds = session.elapsedSeconds.toLong(),
            selectedAnswers = selectedList
        )

        viewModelScope.launch {
            val res = repo.submitTestAttempt(attempt)
            _activeTest.value = null
            _latestTestResult.value = TestResultDetail(
                attempt = attempt,
                test = session.test,
                questions = questions,
                selectedAnswers = answers
            )
            res.onFailure {
                _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value)
            }
        }
    }

    // --- Admin Actions ---
    fun seedStarterCatalog() {
        runAction(
            successMsg = if (_isHindi.value)
                "प्रारंभिक पाठ्यक्रम, वीडियो, नोट्स और मॉक टेस्ट जोड़ दिए गए।"
            else
                "Original Khushbu Study Academy starter catalog published!"
        ) {
            repo.seedStarterAcademyContent()
        }
    }

    fun adminCreateCourse(course: Course) = runAction(
        successMsg = if (_isHindi.value) "नया कोर्स जोड़ा गया।" else "Course created."
    ) { repo.createCourse(course) }

    fun adminToggleCoursePublished(courseId: String, published: Boolean) = runAction(
        successMsg = if (_isHindi.value) "कोर्स स्थिति अपडेट हुई।" else "Course visibility updated."
    ) { repo.toggleCoursePublished(courseId, published) }

    fun adminUpdateCoursePrice(courseId: String, priceInr: Long) = runAction(
        successMsg = if (_isHindi.value) "कोर्स शुल्क अपडेट हुआ।" else "Course price updated."
    ) { repo.updateCoursePrice(courseId, priceInr) }

    fun adminDeleteCourse(courseId: String) = runAction(
        successMsg = if (_isHindi.value) "कोर्स हटाया गया।" else "Course deleted."
    ) { repo.deleteCourse(courseId) }

    fun adminCreateLesson(lesson: Lesson) = runAction(
        successMsg = if (_isHindi.value) "वीडियो क्लास जोड़ी गई।" else "Video lesson added."
    ) { repo.createLesson(lesson) }

    fun adminCreateMaterial(material: StudyMaterial) = runAction(
        successMsg = if (_isHindi.value) "अध्ययन सामग्री जोड़ी गई।" else "Study material added."
    ) { repo.createMaterial(material) }

    fun adminCreateAnnouncement(announcement: Announcement) = runAction(
        successMsg = if (_isHindi.value) "घोषणा प्रकाशित की गई।" else "Announcement published."
    ) { repo.createAnnouncement(announcement) }

    fun adminDeleteAnnouncement(id: String) = runAction(
        successMsg = if (_isHindi.value) "घोषणा हटाई गई।" else "Announcement removed."
    ) { repo.deleteAnnouncement(id) }

    fun adminCreateTest(test: MockTest, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.createTest(test)
            _isBusy.value = false
            res.onSuccess { id ->
                _statusMessage.value = if (_isHindi.value) "नया मॉक टेस्ट तैयार।" else "Mock test created."
                onCreated(id)
            }.onFailure {
                _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value)
            }
        }
    }

    fun adminCreateQuestion(question: TestQuestion) = runAction(
        successMsg = if (_isHindi.value) "प्रश्न जोड़ा गया।" else "MCQ question added."
    ) { repo.createQuestion(question) }

    fun adminVerifyPayment(order: PaymentOrder, refCode: String) = runAction(
        successMsg = if (_isHindi.value)
            "पेमेंट सत्यापित हुआ और छात्र को कोर्स एक्सेस दे दिया गया।"
        else
            "Payment verified and student course access granted."
    ) { repo.verifyPaymentAndGrantAccess(order, refCode) }

    private fun runAction(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = successMsg
            }.onFailure {
                _statusMessage.value = friendlyFirestoreMessage(it, _isHindi.value)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "AcademyVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
