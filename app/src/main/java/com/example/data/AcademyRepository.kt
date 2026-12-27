package com.example.data

import android.content.Context
import com.example.R
import com.example.auth.ADMIN_BOOTSTRAP_EMAIL
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

class AcademyRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
    }

    private fun <T> Flow<T>.logStreamError(path: String, op: OperationType, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: (error as? Exception)
            if (root != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    // --- Profile & Admin Check ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logStreamError("users/$userId", OperationType.GET, userId)

    suspend fun ensureUserProfile(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName ?: user.email?.substringBefore("@") ?: "Student")
                    .trim()
                    .take(80)
                    .ifBlank { "Student" }
                val safeEmail = (user.email ?: "student@local").trim().take(160)
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "targetExam" to ExamCategory.BPSC.name,
                    "language" to "HI",
                    "role" to "STUDENT",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun updateProfile(displayName: String, targetExam: String, language: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(displayName.trim().length in 1..80) { "Name must be between 1 and 80 characters." }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim(),
                    "targetExam" to ExamCategory.fromRaw(targetExam).name,
                    "language" to if (language == "EN") "EN" else "HI",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Catalog Streams (Query-Aligned with firestore.rules) ---
    fun observeCourses(userId: String, includeDrafts: Boolean = false): Flow<List<Course>> {
        val query = if (includeDrafts) db.collection("courses")
        else db.collection("courses").whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<Course> { it.popular }.thenByDescending { it.createdAt ?: Timestamp(0, 0) })
            }
            .logStreamError("courses", OperationType.LIST, userId)
    }

    fun observeLessonsForCourse(userId: String, courseId: String, includeDrafts: Boolean = false): Flow<List<Lesson>> {
        val base = db.collection("lessons").whereEqualTo("courseId", courseId)
        val query = if (includeDrafts) base else base.whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(Lesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.chapterNumber }
            }
            .logStreamError("lessons", OperationType.LIST, userId)
    }

    fun observeMaterials(userId: String, includeDrafts: Boolean = false): Flow<List<StudyMaterial>> {
        val query = if (includeDrafts) db.collection("materials")
        else db.collection("materials").whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("materials", OperationType.LIST, userId)
    }

    fun observeAnnouncements(userId: String, includeDrafts: Boolean = false): Flow<List<Announcement>> {
        val query = if (includeDrafts) db.collection("announcements")
        else db.collection("announcements").whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("announcements", OperationType.LIST, userId)
    }

    fun observeTests(userId: String, includeDrafts: Boolean = false): Flow<List<MockTest>> {
        val query = if (includeDrafts) db.collection("tests")
        else db.collection("tests").whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(MockTest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("tests", OperationType.LIST, userId)
    }

    suspend fun fetchQuestionsForTest(testId: String, includeDrafts: Boolean = false): Result<List<TestQuestion>> {
        return try {
            val base = db.collection("test_questions").whereEqualTo("testId", testId)
            val query = if (includeDrafts) base else base.whereEqualTo("published", true)
            val snap = query.get().await()
            val list = snap.toObjects(TestQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.questionOrder }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "test_questions")
            Result.failure(e)
        }
    }

    // --- Student Scoped Streams ---
    fun observeEnrollments(userId: String): Flow<List<Enrollment>> =
        db.collection("users").document(userId).collection("enrollments")
            .snapshots()
            .map { snap ->
                snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }
            .logStreamError("users/$userId/enrollments", OperationType.LIST, userId)

    fun observeSavedNotes(userId: String): Flow<List<SavedNote>> =
        db.collection("users").document(userId).collection("saved_notes")
            .snapshots()
            .map { snap ->
                snap.toObjects(SavedNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.savedAt ?: Timestamp(0, 0) }
            }
            .logStreamError("users/$userId/saved_notes", OperationType.LIST, userId)

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> =
        db.collection("users").document(userId).collection("test_attempts")
            .snapshots()
            .map { snap ->
                snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("users/$userId/test_attempts", OperationType.LIST, userId)

    fun observeMyPaymentOrders(userId: String): Flow<List<PaymentOrder>> =
        db.collection("payment_orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("payment_orders", OperationType.LIST, userId)

    // --- Admin Streams ---
    fun observeAllPaymentOrders(adminUid: String): Flow<List<PaymentOrder>> =
        db.collection("payment_orders")
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("payment_orders", OperationType.LIST, adminUid)

    fun observeAllStudents(adminUid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logStreamError("users", OperationType.LIST, adminUid)

    // --- Student Actions ---
    suspend fun enrollFreeCourse(course: Course): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/enrollments/${course.id}"
        return try {
            require(course.priceInr == 0L) { "Paid courses require verified payment approval." }
            require(course.id.isNotBlank()) { "Invalid course ID" }
            val payload = mapOf(
                "userId" to uid,
                "courseId" to course.id,
                "courseTitle" to course.title.take(140),
                "accessType" to "FREE",
                "paymentOrderId" to "",
                "completedLessons" to emptyList<String>(),
                "progressPercent" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("users").document(uid).collection("enrollments").document(course.id)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonComplete(
        courseId: String,
        lessonId: String,
        currentCompleted: List<String>,
        totalLessonsInCourse: Int,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/enrollments/$courseId"
        return try {
            val updated = if (lessonId in currentCompleted) currentCompleted - lessonId else (currentCompleted + lessonId).distinct().take(200)
            val denom = totalLessonsInCourse.coerceAtLeast(1)
            val pct = ((updated.size * 100f) / denom).roundToInt().coerceIn(0, 100)
            db.collection("users").document(uid).collection("enrollments").document(courseId)
                .update(
                    mapOf(
                        "completedLessons" to updated,
                        "progressPercent" to pct,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPendingPaymentOrder(course: Course, userRefNote: String): Result<String> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("payment_orders").document()
        return try {
            require(course.priceInr > 0L) { "Use free enrollment for free courses." }
            val safeRef = userRefNote.trim().take(128).ifBlank { "AWAITING_GATEWAY" }
            val payload = mapOf(
                "userId" to user.uid,
                "userEmail" to (user.email ?: "student@local").take(160),
                "courseId" to course.id,
                "courseTitle" to course.title.take(140),
                "amountInr" to course.priceInr.toInt(),
                "gatewayRef" to safeRef,
                "status" to "PENDING_GATEWAY_VERIFICATION",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelPaymentOrder(orderId: String): Result<Unit> {
        val path = "payment_orders/$orderId"
        return try {
            db.collection("payment_orders").document(orderId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveNoteBookmark(material: StudyMaterial): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/saved_notes/${material.id}"
        return try {
            val payload = mapOf(
                "userId" to uid,
                "materialId" to material.id,
                "title" to material.title.take(140),
                "materialType" to material.materialType,
                "category" to material.category,
                "savedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("saved_notes").document(material.id)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeSavedNote(materialId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/saved_notes/$materialId"
        return try {
            db.collection("users").document(uid).collection("saved_notes").document(materialId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitTestAttempt(attempt: TestAttempt): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("test_attempts").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "testId" to attempt.testId,
                "testTitle" to attempt.testTitle.take(140),
                "category" to attempt.category,
                "totalQuestions" to attempt.totalQuestions.toInt(),
                "answeredCount" to attempt.answeredCount.toInt(),
                "correctCount" to attempt.correctCount.toInt(),
                "incorrectCount" to attempt.incorrectCount.toInt(),
                "unansweredCount" to attempt.unansweredCount.toInt(),
                "score" to attempt.score,
                "totalMarks" to attempt.totalMarks.toInt().coerceAtLeast(1),
                "accuracyPercent" to attempt.accuracyPercent.toInt().coerceIn(0, 100),
                "timeTakenSeconds" to attempt.timeTakenSeconds.toInt().coerceIn(0, 36000),
                "selectedAnswers" to attempt.selectedAnswers.map { it.toInt() },
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Admin Actions ---
    suspend fun verifyPaymentAndGrantAccess(order: PaymentOrder, verifiedRef: String): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            val orderRef = db.collection("payment_orders").document(order.id)
            batch.update(
                orderRef,
                mapOf(
                    "status" to "VERIFIED",
                    "gatewayRef" to verifiedRef.trim().take(128).ifBlank { order.gatewayRef },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val enrollmentRef = db.collection("users").document(order.userId)
                .collection("enrollments").document(order.courseId)
            batch.set(
                enrollmentRef,
                mapOf(
                    "userId" to order.userId,
                    "courseId" to order.courseId,
                    "courseTitle" to order.courseTitle.take(140),
                    "accessType" to "PAID_VERIFIED",
                    "paymentOrderId" to order.id,
                    "completedLessons" to emptyList<String>(),
                    "progressPercent" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "payment_orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun createCourse(course: Course): Result<Unit> {
        val docRef = db.collection("courses").document()
        return try {
            requireUserId()
            val payload = courseToCreateMap(course)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleCoursePublished(courseId: String, published: Boolean): Result<Unit> =
        try {
            requireUserId()
            db.collection("courses").document(courseId).update(
                mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "courses/$courseId")
            Result.failure(e)
        }

    suspend fun updateCoursePrice(courseId: String, priceInr: Long): Result<Unit> =
        try {
            requireUserId()
            val safePrice = priceInr.coerceIn(0L, 100000L).toInt()
            db.collection("courses").document(courseId).update(
                mapOf("priceInr" to safePrice, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "courses/$courseId")
            Result.failure(e)
        }

    suspend fun deleteCourse(courseId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("courses").document(courseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "courses/$courseId")
            Result.failure(e)
        }

    suspend fun createLesson(lesson: Lesson): Result<Unit> {
        val docRef = db.collection("lessons").document()
        return try {
            requireUserId()
            docRef.set(lessonToCreateMap(lesson)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createMaterial(material: StudyMaterial): Result<Unit> {
        val docRef = db.collection("materials").document()
        return try {
            requireUserId()
            docRef.set(materialToCreateMap(material)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createAnnouncement(announcement: Announcement): Result<Unit> {
        val docRef = db.collection("announcements").document()
        return try {
            requireUserId()
            docRef.set(announcementToCreateMap(announcement)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("announcements").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "announcements/$id")
            Result.failure(e)
        }

    suspend fun createTest(test: MockTest): Result<String> {
        val docRef = db.collection("tests").document()
        return try {
            requireUserId()
            docRef.set(testToCreateMap(test)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createQuestion(question: TestQuestion): Result<Unit> {
        val docRef = db.collection("test_questions").document()
        return try {
            requireUserId()
            docRef.set(questionToCreateMap(question)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedStarterAcademyContent(): Result<Unit> =
        try {
            requireUserId()
            val batch = db.batch()
            StarterContent.courses.forEach { (id, c) ->
                batch.set(db.collection("courses").document(id), courseToCreateMap(c))
            }
            StarterContent.lessons.forEach { (id, l) ->
                batch.set(db.collection("lessons").document(id), lessonToCreateMap(l))
            }
            StarterContent.materials.forEach { (id, m) ->
                batch.set(db.collection("materials").document(id), materialToCreateMap(m))
            }
            StarterContent.announcements.forEach { (id, a) ->
                batch.set(db.collection("announcements").document(id), announcementToCreateMap(a))
            }
            StarterContent.tests.forEach { (id, t) ->
                batch.set(db.collection("tests").document(id), testToCreateMap(t))
            }
            StarterContent.questions.forEach { (id, q) ->
                batch.set(db.collection("test_questions").document(id), questionToCreateMap(q))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "starter_seed_batch")
            Result.failure(e)
        }

    // --- Map Builders (Strict Parity with firestore.rules, NO @DocumentId 'id') ---
    private fun courseToCreateMap(c: Course): Map<String, Any> = mapOf(
        "title" to c.title.trim().take(120),
        "titleHi" to c.titleHi.trim().take(140).ifBlank { c.title.trim().take(140) },
        "category" to ExamCategory.fromRaw(c.category).name,
        "batchType" to BatchType.fromRaw(c.batchType).name,
        "subject" to SubjectArea.fromRaw(c.subject).name,
        "description" to c.description.trim().take(1200).ifBlank { "Complete exam preparation batch." },
        "instructorName" to c.instructorName.trim().take(80).ifBlank { "Khushbu Kumari" },
        "priceInr" to c.priceInr.coerceIn(0L, 100000L).toInt(),
        "originalPriceInr" to c.originalPriceInr.coerceIn(0L, 200000L).toInt(),
        "durationLabel" to c.durationLabel.trim().take(40).ifBlank { "6 Months" },
        "lessonCount" to c.lessonCount.coerceIn(0L, 1000L).toInt(),
        "testCount" to c.testCount.coerceIn(0L, 500L).toInt(),
        "popular" to c.popular,
        "published" to c.published,
        "imageKey" to if (c.imageKey == "gs") "gs" else "bpsc",
        "syllabusHighlights" to c.syllabusHighlights.take(10).map { it.take(120) },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun lessonToCreateMap(l: Lesson): Map<String, Any> = mapOf(
        "courseId" to l.courseId.trim(),
        "chapterNumber" to l.chapterNumber.coerceIn(1L, 500L).toInt(),
        "chapterTitle" to l.chapterTitle.trim().take(120).ifBlank { "Chapter 1" },
        "title" to l.title.trim().take(140),
        "durationMinutes" to l.durationMinutes.coerceIn(1L, 600L).toInt(),
        "videoType" to if (l.videoType == "LIVE") "LIVE" else "RECORDED",
        "videoUrl" to l.videoUrl.trim().take(500),
        "scheduledLabel" to l.scheduledLabel.trim().take(80),
        "freePreview" to l.freePreview,
        "published" to l.published,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun materialToCreateMap(m: StudyMaterial): Map<String, Any> = mapOf(
        "courseId" to m.courseId.trim().take(128),
        "category" to ExamCategory.fromRaw(m.category).name,
        "subject" to SubjectArea.fromRaw(m.subject).name,
        "materialType" to MaterialType.fromRaw(m.materialType).name,
        "title" to m.title.trim().take(140),
        "summary" to m.summary.trim().take(800).ifBlank { "Concise study material." },
        "pages" to m.pages.coerceIn(1L, 2000L).toInt(),
        "resourceUrl" to m.resourceUrl.trim().take(500),
        "freeAccess" to m.freeAccess,
        "published" to m.published,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun announcementToCreateMap(a: Announcement): Map<String, Any> = mapOf(
        "title" to a.title.trim().take(140),
        "body" to a.body.trim().take(1000),
        "tag" to (a.tag.takeIf { it in setOf("EXAM_UPDATE", "NEW_BATCH", "TEST_SERIES", "FREE_CLASS", "RESULT") } ?: "EXAM_UPDATE"),
        "published" to a.published,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun testToCreateMap(t: MockTest): Map<String, Any> = mapOf(
        "title" to t.title.trim().take(140),
        "category" to ExamCategory.fromRaw(t.category).name,
        "subject" to SubjectArea.fromRaw(t.subject).name,
        "testType" to TestType.fromRaw(t.testType).name,
        "durationMinutes" to t.durationMinutes.coerceIn(1L, 300L).toInt(),
        "questionCount" to t.questionCount.coerceIn(1L, 200L).toInt(),
        "totalMarks" to t.totalMarks.coerceIn(1L, 1000L).toInt(),
        "negativeMarking" to t.negativeMarking.coerceIn(0.0, 5.0),
        "freeAccess" to t.freeAccess,
        "published" to t.published,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun questionToCreateMap(q: TestQuestion): Map<String, Any> = mapOf(
        "testId" to q.testId.trim(),
        "questionOrder" to q.questionOrder.coerceIn(1L, 300L).toInt(),
        "questionText" to q.questionText.trim().take(600),
        "questionTextHi" to q.questionTextHi.trim().take(600),
        "options" to q.options.take(4).let { opts -> if (opts.size == 4) opts else listOf("A", "B", "C", "D") },
        "correctOptionIndex" to q.correctOptionIndex.coerceIn(0L, 3L).toInt(),
        "explanation" to q.explanation.trim().take(800),
        "subject" to q.subject.trim().take(80).ifBlank { "General Studies" },
        "published" to q.published,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}
