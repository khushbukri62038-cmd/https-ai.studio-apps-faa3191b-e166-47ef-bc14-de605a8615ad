package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ExamCategory(val labelEn: String, val labelHi: String) {
    BPSC("BPSC 70th/71st/72nd", "BPSC 70वीं/71वीं/72वीं"),
    UPSC("UPSC CSE", "UPSC सिविल सेवा"),
    BIHAR_POLICE("Bihar Police", "बिहार पुलिस"),
    SSC("SSC CGL/CHSL", "SSC परीक्षाएं"),
    RRB_NTPC("Railway RRB NTPC", "रेलवे RRB NTPC"),
    BSSC("BSSC Inter/CGL", "BSSC परीक्षाएं"),
    BIHAR_TEACHER("Bihar Teacher", "बिहार शिक्षक भर्ती");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
    companion object {
        fun fromRaw(raw: String): ExamCategory = entries.firstOrNull { it.name == raw } ?: BPSC
    }
}

enum class BatchType(val labelEn: String, val labelHi: String) {
    PRELIMS("Prelims", "प्रारंभिक (PT)"),
    MAINS("Mains", "मुख्य परीक्षा"),
    FOUNDATION("Foundation", "फाउंडेशन बैच"),
    CURRENT_AFFAIRS("Current Affairs", "करेंट अफेयर्स"),
    SUBJECT_WISE("Subject-wise", "विषयवार बैच");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
    companion object {
        fun fromRaw(raw: String): BatchType = entries.firstOrNull { it.name == raw } ?: FOUNDATION
    }
}

enum class SubjectArea(val labelEn: String, val labelHi: String) {
    ALL_SUBJECTS("All Subjects", "सभी विषय"),
    GENERAL_STUDIES("General Studies", "सामान्य अध्ययन"),
    HISTORY("History", "इतिहास"),
    GEOGRAPHY("Geography", "भूगोल"),
    POLITY("Indian Polity", "भारतीय राजव्यवस्था"),
    ECONOMICS("Economics", "अर्थशास्त्र"),
    SCIENCE("General Science", "सामान्य विज्ञान"),
    BIHAR_GK("Bihar Special GK", "बिहार स्पेशल GK"),
    CURRENT_AFFAIRS("Current Affairs", "करेंट अफेयर्स");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
    companion object {
        fun fromRaw(raw: String): SubjectArea = entries.firstOrNull { it.name == raw } ?: GENERAL_STUDIES
    }
}

enum class MaterialType(val labelEn: String, val labelHi: String) {
    NOTES("Chapter Notes", "अध्याय नोट्स"),
    PDF("PDF Material", "PDF अध्ययन सामग्री"),
    PYQ("Previous Year Qs", "पिछले वर्ष के प्रश्न"),
    PRACTICE_SET("Practice Set", "प्रैक्टिस सेट"),
    CURRENT_AFFAIRS("Daily Current Affairs", "दैनिक करेंट अफेयर्स");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
    companion object {
        fun fromRaw(raw: String): MaterialType = entries.firstOrNull { it.name == raw } ?: NOTES
    }
}

enum class TestType(val labelEn: String, val labelHi: String) {
    DAILY_MCQ("Daily MCQ", "दैनिक MCQ"),
    CHAPTER_WISE("Chapter-wise", "अध्यायवार टेस्ट"),
    SUBJECT_WISE("Subject-wise", "विषयवार टेस्ट"),
    MOCK_50("50-Q Mock Test", "50 प्रश्न मॉक टेस्ट"),
    MOCK_100("100-Q Mock Test", "100 प्रश्न मॉक टेस्ट");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
    companion object {
        fun fromRaw(raw: String): TestType = entries.firstOrNull { it.name == raw } ?: DAILY_MCQ
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val targetExam: String = ExamCategory.BPSC.name,
    val language: String = "HI",
    val role: String = "STUDENT",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val category: String = ExamCategory.BPSC.name,
    val batchType: String = BatchType.FOUNDATION.name,
    val subject: String = SubjectArea.ALL_SUBJECTS.name,
    val description: String = "",
    val instructorName: String = "",
    val priceInr: Long = 0L,
    val originalPriceInr: Long = 0L,
    val durationLabel: String = "",
    val lessonCount: Long = 0L,
    val testCount: Long = 0L,
    val popular: Boolean = false,
    val published: Boolean = true,
    val imageKey: String = "bpsc",
    val syllabusHighlights: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun displayTitle(isHindi: Boolean): String = if (isHindi && titleHi.isNotBlank()) titleHi else title
    fun isFree(): Boolean = priceInr == 0L
}

@Keep
@IgnoreExtraProperties
data class Lesson(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val chapterNumber: Long = 1L,
    val chapterTitle: String = "",
    val title: String = "",
    val durationMinutes: Long = 30L,
    val videoType: String = "RECORDED",
    val videoUrl: String = "",
    val scheduledLabel: String = "",
    val freePreview: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val category: String = ExamCategory.BPSC.name,
    val subject: String = SubjectArea.GENERAL_STUDIES.name,
    val materialType: String = MaterialType.NOTES.name,
    val title: String = "",
    val summary: String = "",
    val pages: Long = 1L,
    val resourceUrl: String = "",
    val freeAccess: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val tag: String = "EXAM_UPDATE",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MockTest(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = ExamCategory.BPSC.name,
    val subject: String = SubjectArea.GENERAL_STUDIES.name,
    val testType: String = TestType.DAILY_MCQ.name,
    val durationMinutes: Long = 15L,
    val questionCount: Long = 10L,
    val totalMarks: Long = 10L,
    val negativeMarking: Double = 0.25,
    val freeAccess: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TestQuestion(
    @DocumentId val id: String = "",
    val testId: String = "",
    val questionOrder: Long = 1L,
    val questionText: String = "",
    val questionTextHi: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctOptionIndex: Long = 0L,
    val explanation: String = "",
    val subject: String = "General Studies",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun displayQuestion(isHindi: Boolean): String = if (isHindi && questionTextHi.isNotBlank()) questionTextHi else questionText
}

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val accessType: String = "FREE",
    val paymentOrderId: String = "",
    val completedLessons: List<String> = emptyList(),
    val progressPercent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val materialId: String = "",
    val title: String = "",
    val materialType: String = MaterialType.NOTES.name,
    val category: String = ExamCategory.BPSC.name,
    @ServerTimestamp val savedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val category: String = ExamCategory.BPSC.name,
    val totalQuestions: Long = 0L,
    val answeredCount: Long = 0L,
    val correctCount: Long = 0L,
    val incorrectCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val score: Double = 0.0,
    val totalMarks: Long = 0L,
    val accuracyPercent: Long = 0L,
    val timeTakenSeconds: Long = 0L,
    val selectedAnswers: List<Long> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val amountInr: Long = 0L,
    val gatewayRef: String = "",
    val status: String = "PENDING_GATEWAY_VERIFICATION",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
