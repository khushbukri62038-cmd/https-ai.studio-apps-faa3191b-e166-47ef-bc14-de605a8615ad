package com.example.data

data class SeedCourse(val id: String, val course: Course)
data class SeedLesson(val id: String, val lesson: Lesson)
data class SeedMaterial(val id: String, val material: StudyMaterial)
data class SeedAnnouncement(val id: String, val announcement: Announcement)
data class SeedTest(val id: String, val test: MockTest)
data class SeedQuestion(val id: String, val question: TestQuestion)

object StarterContent {
    val courses: List<SeedCourse> = listOf(
        SeedCourse(
            id = "course_bpsc_71_foundation",
            course = Course(
                title = "71st BPSC Prelims Foundation Batch",
                titleHi = "71वीं BPSC प्रारंभिक फाउंडेशन बैच",
                category = ExamCategory.BPSC.name,
                batchType = BatchType.FOUNDATION.name,
                subject = SubjectArea.ALL_SUBJECTS.name,
                description = "Comprehensive Hindi & English medium batch covering History, Geography, Polity, Economics, General Science, Current Affairs, and Bihar Special GK with chapter-wise tests.",
                instructorName = "Khushbu Kumari",
                priceInr = 1999L,
                originalPriceInr = 3999L,
                durationLabel = "6 Months",
                lessonCount = 4,
                testCount = 2,
                popular = true,
                published = true,
                imageKey = "bpsc",
                syllabusHighlights = listOf(
                    "Complete Bihar Special History & Geography",
                    "NCERT-based General Studies Foundation",
                    "Weekly Live Doubt Resolution Sessions",
                    "Previous Year Questions Analysis (60th–70th BPSC)"
                )
            )
        ),
        SeedCourse(
            id = "course_bpsc_mains_aw",
            course = Course(
                title = "BPSC 70th/71st Mains Answer Writing",
                titleHi = "BPSC मुख्य परीक्षा उत्तर लेखन बैच",
                category = ExamCategory.BPSC.name,
                batchType = BatchType.MAINS.name,
                subject = SubjectArea.GENERAL_STUDIES.name,
                description = "Structured GS Paper-I, GS Paper-II, and Essay writing practice focusing on Bihar-specific case studies, data interpretation, and model frameworks.",
                instructorName = "Dr. Rajesh Verma",
                priceInr = 2499L,
                originalPriceInr = 4999L,
                durationLabel = "4 Months",
                lessonCount = 2,
                testCount = 1,
                popular = true,
                published = true,
                imageKey = "bpsc",
                syllabusHighlights = listOf(
                    "GS-I: Art, Culture & Modern History of Bihar",
                    "GS-II: Polity, Economy & Science-Tech",
                    "Essay Frameworks & Hindi Drafting",
                    "Data Interpretation (DI) Practice Sets"
                )
            )
        ),
        SeedCourse(
            id = "course_bihar_gk_free",
            course = Course(
                title = "Bihar Special GK Complete Free Series",
                titleHi = "बिहार स्पेशल GK संपूर्ण निःशुल्क बैच",
                category = ExamCategory.BPSC.name,
                batchType = BatchType.SUBJECT_WISE.name,
                subject = SubjectArea.BIHAR_GK.name,
                description = "High-yield Bihar Special GK covering ancient Magadha, 1857 revolt, Champaran Satyagraha, rivers, soil, census, and Bihar economy — completely free for all aspirants.",
                instructorName = "Khushbu Kumari",
                priceInr = 0L,
                originalPriceInr = 0L,
                durationLabel = "45 Days",
                lessonCount = 3,
                testCount = 1,
                popular = true,
                published = true,
                imageKey = "bpsc",
                syllabusHighlights = listOf(
                    "Ancient, Medieval & Modern History of Bihar",
                    "Rivers, Plains & Agro-Climatic Zones",
                    "Bihar Census & Key Welfare Schemes"
                )
            )
        ),
        SeedCourse(
            id = "course_current_affairs_free",
            course = Course(
                title = "Daily Current Affairs & Bihar Budget",
                titleHi = "दैनिक करेंट अफेयर्स एवं बिहार बजट",
                category = ExamCategory.BPSC.name,
                batchType = BatchType.CURRENT_AFFAIRS.name,
                subject = SubjectArea.CURRENT_AFFAIRS.name,
                description = "Focused national, international, and Bihar state current affairs updates with Economic Survey, Union Budget, and monthly revision PDFs.",
                instructorName = "Ananya Sinha",
                priceInr = 0L,
                originalPriceInr = 0L,
                durationLabel = "Daily Live",
                lessonCount = 2,
                testCount = 1,
                popular = true,
                published = true,
                imageKey = "gs",
                syllabusHighlights = listOf(
                    "Daily 15-Minute Current Affairs Briefings",
                    "Union & Bihar State Budget Highlights",
                    "Sports, Awards, Indices & Summits"
                )
            )
        ),
        SeedCourse(
            id = "course_upsc_gs_core",
            course = Course(
                title = "UPSC CSE Prelims Core GS Batch",
                titleHi = "UPSC सिविल सेवा प्रारंभिक GS बैच",
                category = ExamCategory.UPSC.name,
                batchType = BatchType.PRELIMS.name,
                subject = SubjectArea.POLITY.name,
                description = "Concept-driven UPSC Prelims preparation emphasizing Indian Polity, Modern History, Geography, Environment, and Economics with elimination strategies.",
                instructorName = "Vikramaditya Singh",
                priceInr = 3999L,
                originalPriceInr = 7999L,
                durationLabel = "9 Months",
                lessonCount = 2,
                testCount = 1,
                popular = true,
                published = true,
                imageKey = "bpsc",
                syllabusHighlights = listOf(
                    "Laxmikanth-aligned Indian Polity Mastery",
                    "Environment & Ecology Current Linkage",
                    "Statement-based UPSC Mock Practice"
                )
            )
        ),
        SeedCourse(
            id = "course_bihar_police_target",
            course = Course(
                title = "Bihar Police SI & Constable Target",
                titleHi = "बिहार पुलिस दारोगा व सिपाही टारगेट बैच",
                category = ExamCategory.BIHAR_POLICE.name,
                batchType = BatchType.PRELIMS.name,
                subject = SubjectArea.GENERAL_STUDIES.name,
                description = "Targeted practice batch for Bihar Police Daroga (SI) and Constable covering General Knowledge, General Science, Hindi grammar, and reasoning drills.",
                instructorName = "Rohan Prakash",
                priceInr = 799L,
                originalPriceInr = 1599L,
                durationLabel = "3 Months",
                lessonCount = 2,
                testCount = 1,
                popular = false,
                published = true,
                imageKey = "gs",
                syllabusHighlights = listOf(
                    "Rapid GK/GS Revision for SI & Constable",
                    "Physics, Chemistry & Biology One-Liners",
                    "50 & 100 Question Practice Sets"
                )
            )
        ),
        SeedCourse(
            id = "course_ssc_rrb_express",
            course = Course(
                title = "SSC CGL & Railway RRB NTPC Express",
                titleHi = "SSC CGL एवं रेलवे RRB NTPC एक्सप्रेस",
                category = ExamCategory.RRB_NTPC.name,
                batchType = BatchType.FOUNDATION.name,
                subject = SubjectArea.SCIENCE.name,
                description = "Combined high-speed preparation for SSC CGL, CHSL, and RRB NTPC featuring Static GK, General Science, Indian Polity, and Geography shortcuts.",
                instructorName = "Neha Kumari",
                priceInr = 999L,
                originalPriceInr = 1999L,
                durationLabel = "4 Months",
                lessonCount = 2,
                testCount = 1,
                popular = false,
                published = true,
                imageKey = "gs",
                syllabusHighlights = listOf(
                    "High-Frequency Static GK Capsules",
                    "Railway General Science PYQ Drills",
                    "Polity Articles & Constitutional Amendments"
                )
            )
        ),
        SeedCourse(
            id = "course_bssc_tre_free",
            course = Course(
                title = "BSSC & Bihar Teacher (TRE) General Paper",
                titleHi = "BSSC एवं बिहार शिक्षक (TRE) निःशुल्क बैच",
                category = ExamCategory.BIHAR_TEACHER.name,
                batchType = BatchType.PRELIMS.name,
                subject = SubjectArea.HISTORY.name,
                description = "Free general studies booster tailored for BSSC Inter/CGL and Bihar Teacher Recruitment Exams (TRE) with focus on National Movement and Bihar Geography.",
                instructorName = "Khushbu Kumari",
                priceInr = 0L,
                originalPriceInr = 0L,
                durationLabel = "30 Days",
                lessonCount = 2,
                testCount = 1,
                popular = false,
                published = true,
                imageKey = "gs",
                syllabusHighlights = listOf(
                    "Indian National Movement (1885–1947)",
                    "SCERT-aligned Science & Social Studies",
                    "Bihar Teacher TRE PYQ Discussion"
                )
            )
        )
    )

    val lessons: List<SeedLesson> = listOf(
        SeedLesson("les_bpsc_1", Lesson(courseId = "course_bpsc_71_foundation", chapterNumber = 1, chapterTitle = "Chapter 1: Bihar History", title = "Indus Valley to Magadha Empire", durationMinutes = 52, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = true)),
        SeedLesson("les_bpsc_2", Lesson(courseId = "course_bpsc_71_foundation", chapterNumber = 2, chapterTitle = "Chapter 2: Modern Bihar", title = "Champaran Satyagraha & 1942 Movement", durationMinutes = 48, videoType = "LIVE", scheduledLabel = "Live • 7:00 PM IST", freePreview = false)),
        SeedLesson("les_bpsc_3", Lesson(courseId = "course_bpsc_71_foundation", chapterNumber = 3, chapterTitle = "Chapter 3: Indian Polity", title = "Preamble, Fundamental Rights & DPSP", durationMinutes = 60, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = false)),
        SeedLesson("les_bpsc_4", Lesson(courseId = "course_bpsc_71_foundation", chapterNumber = 4, chapterTitle = "Chapter 4: Economics", title = "Bihar Budget & Economic Survey Overview", durationMinutes = 45, videoType = "LIVE", scheduledLabel = "Live • Tomorrow 8:00 AM", freePreview = false)),
        SeedLesson("les_mains_1", Lesson(courseId = "course_bpsc_mains_aw", chapterNumber = 1, chapterTitle = "GS Paper I", title = "Mauryan & Pala Art Answer Structuring", durationMinutes = 55, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = true)),
        SeedLesson("les_mains_2", Lesson(courseId = "course_bpsc_mains_aw", chapterNumber = 2, chapterTitle = "GS Paper II", title = "Centre-State Relations & Governor Role", durationMinutes = 58, videoType = "LIVE", scheduledLabel = "Live • 6:30 PM IST", freePreview = false)),
        SeedLesson("les_bgk_1", Lesson(courseId = "course_bihar_gk_free", chapterNumber = 1, chapterTitle = "Ancient Bihar", title = "Buddhism, Jainism & Nalanda University", durationMinutes = 40, videoType = "RECORDED", scheduledLabel = "Free Class", freePreview = true)),
        SeedLesson("les_bgk_2", Lesson(courseId = "course_bihar_gk_free", chapterNumber = 2, chapterTitle = "Bihar Geography", title = "Ganga Plains, Kosi Basin & Soils", durationMinutes = 38, videoType = "RECORDED", scheduledLabel = "Free Class", freePreview = true)),
        SeedLesson("les_bgk_3", Lesson(courseId = "course_bihar_gk_free", chapterNumber = 3, chapterTitle = "Modern History", title = "Kunwar Singh & 1857 Revolt in Bihar", durationMinutes = 42, videoType = "LIVE", scheduledLabel = "Live • Free Session", freePreview = true)),
        SeedLesson("les_ca_1", Lesson(courseId = "course_current_affairs_free", chapterNumber = 1, chapterTitle = "National & State", title = "Weekly Current Affairs Rapid Revision", durationMinutes = 25, videoType = "LIVE", scheduledLabel = "Live • Daily 7:30 AM", freePreview = true)),
        SeedLesson("les_ca_2", Lesson(courseId = "course_current_affairs_free", chapterNumber = 2, chapterTitle = "Economy Brief", title = "Key Schemes & Global Indices Summary", durationMinutes = 30, videoType = "RECORDED", scheduledLabel = "Free Class", freePreview = true)),
        SeedLesson("les_upsc_1", Lesson(courseId = "course_upsc_gs_core", chapterNumber = 1, chapterTitle = "Polity Core", title = "Constitutional Amendments & Basic Structure", durationMinutes = 65, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = true)),
        SeedLesson("les_upsc_2", Lesson(courseId = "course_upsc_gs_core", chapterNumber = 2, chapterTitle = "Geography", title = "Indian Monsoon & Ocean Currents", durationMinutes = 54, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = false)),
        SeedLesson("les_bp_1", Lesson(courseId = "course_bihar_police_target", chapterNumber = 1, chapterTitle = "General Science", title = "Human Body Systems One-Shot", durationMinutes = 44, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = true)),
        SeedLesson("les_bp_2", Lesson(courseId = "course_bihar_police_target", chapterNumber = 2, chapterTitle = "Static GK", title = "National Parks, Rivers & Dams", durationMinutes = 36, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = false)),
        SeedLesson("les_rrb_1", Lesson(courseId = "course_ssc_rrb_express", chapterNumber = 1, chapterTitle = "Physics & Chemistry", title = "SI Units, Optics & Periodic Table", durationMinutes = 47, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = true)),
        SeedLesson("les_rrb_2", Lesson(courseId = "course_ssc_rrb_express", chapterNumber = 2, chapterTitle = "Static GK", title = "Indian Railways & Transport Network", durationMinutes = 33, videoType = "RECORDED", scheduledLabel = "Recorded HD", freePreview = false)),
        SeedLesson("les_tre_1", Lesson(courseId = "course_bssc_tre_free", chapterNumber = 1, chapterTitle = "National Movement", title = "1885–1947 Important Sessions & Leaders", durationMinutes = 46, videoType = "RECORDED", scheduledLabel = "Free Class", freePreview = true)),
        SeedLesson("les_tre_2", Lesson(courseId = "course_bssc_tre_free", chapterNumber = 2, chapterTitle = "Bihar Geography", title = "Minerals, Agriculture & Census Facts", durationMinutes = 39, videoType = "RECORDED", scheduledLabel = "Free Class", freePreview = true)),
    )

    val materials: List<SeedMaterial> = listOf(
        SeedMaterial("mat_bihar_hist_notes", StudyMaterial(courseId = "course_bihar_gk_free", category = ExamCategory.BPSC.name, subject = SubjectArea.BIHAR_GK.name, materialType = MaterialType.NOTES.name, title = "बिहार का आधुनिक इतिहास — संक्षिप्त नोट्स (Modern Bihar History)", summary = "1857 की क्रांति, वीर कुंवर सिंह, चंपारण सत्याग्रह, किसान सभा एवं भारत छोड़ो आंदोलन पर परीक्षा-उपयोगी बिंदुवार नोट्स।", pages = 24, freeAccess = true)),
        SeedMaterial("mat_polity_articles", StudyMaterial(courseId = "course_bpsc_71_foundation", category = ExamCategory.UPSC.name, subject = SubjectArea.POLITY.name, materialType = MaterialType.PDF.name, title = "Important Constitutional Articles & Amendments Handbook", summary = "Complete quick-revision handbook covering Articles 1–395, Schedules 1–12, and landmark Constitutional Amendments.", pages = 36, freeAccess = true)),
        SeedMaterial("mat_bpsc_pyq", StudyMaterial(courseId = "course_bpsc_71_foundation", category = ExamCategory.BPSC.name, subject = SubjectArea.GENERAL_STUDIES.name, materialType = MaterialType.PYQ.name, title = "BPSC Prelims Previous Year Questions (65th–70th)", summary = "Topic-wise solved trend analysis of History, Bihar GK, Science, and Polity questions asked in recent BPSC exams.", pages = 52, freeAccess = false)),
        SeedMaterial("mat_daily_ca", StudyMaterial(courseId = "course_current_affairs_free", category = ExamCategory.BPSC.name, subject = SubjectArea.CURRENT_AFFAIRS.name, materialType = MaterialType.CURRENT_AFFAIRS.name, title = "दैनिक करेंट अफेयर्स बुलेटिन — राष्ट्रीय व बिहार विशेष", summary = "Top daily exam-oriented headlines, government schemes, sports winners, summits, and Bihar state updates.", pages = 10, freeAccess = true)),
        SeedMaterial("mat_science_set", StudyMaterial(courseId = "course_ssc_rrb_express", category = ExamCategory.RRB_NTPC.name, subject = SubjectArea.SCIENCE.name, materialType = MaterialType.PRACTICE_SET.name, title = "General Science 100 One-Liner Practice Set", summary = "High-yield Physics, Chemistry, and Biology rapid drill questions crafted for RRB NTPC, SSC, and Bihar Police.", pages = 18, freeAccess = true)),
        SeedMaterial("mat_economy_bihar", StudyMaterial(courseId = "course_bpsc_mains_aw", category = ExamCategory.BPSC.name, subject = SubjectArea.ECONOMICS.name, materialType = MaterialType.NOTES.name, title = "Bihar Economic Survey & Budget Key Figures", summary = "Concise charts and bullet highlights on GSDP growth, agriculture, education allocation, and social sector initiatives.", pages = 16, freeAccess = false)),
        SeedMaterial("mat_tre_geo", StudyMaterial(courseId = "course_bssc_tre_free", category = ExamCategory.BIHAR_TEACHER.name, subject = SubjectArea.GEOGRAPHY.name, materialType = MaterialType.NOTES.name, title = "Indian & Bihar Geography SCERT Summary", summary = "Physiographic divisions, Himalayan & Peninsular rivers, monsoon mechanism, and Bihar agro-climatic zones.", pages = 22, freeAccess = true)),
    )

    val announcements: List<SeedAnnouncement> = listOf(
        SeedAnnouncement("ann_bpsc_71", Announcement(title = "71वीं BPSC प्रारंभिक फाउंडेशन बैच शुरू", body = "Live bilingual classes covering History, Geography, Polity, Science, and Bihar Special GK are now open for enrollment.", tag = "NEW_BATCH")),
        SeedAnnouncement("ann_free_test", Announcement(title = "रविवार विशेष निःशुल्क मॉक टेस्ट सीरीज", body = "Attempt the Daily Bihar Special & Current Affairs MCQ test directly in the Test Series tab with automatic negative-marking analysis.", tag = "TEST_SERIES")),
        SeedAnnouncement("ann_free_bihar_gk", Announcement(title = "बिहार स्पेशल GK निःशुल्क कक्षाएं उपलब्ध", body = "All enrolled students can access chapter-wise free recorded classes and revision notes for Magadha to Modern Bihar.", tag = "FREE_CLASS")),
        SeedAnnouncement("ann_exam_alert", Announcement(title = "आगामी BSSC व Bihar Police परीक्षा अपडेट", body = "Stay updated with structured 50-question practice sets and daily current affairs bulletins tailored for Bihar state exams.", tag = "EXAM_UPDATE")),
    )

    val tests: List<SeedTest> = listOf(
        SeedTest(
            id = "test_bihar_daily_mcq",
            test = MockTest(
                title = "Daily Bihar Special & GK MCQ",
                category = ExamCategory.BPSC.name,
                subject = SubjectArea.BIHAR_GK.name,
                testType = TestType.DAILY_MCQ.name,
                durationMinutes = 10,
                questionCount = 8,
                totalMarks = 8,
                negativeMarking = 0.25,
                freeAccess = true
            )
        ),
        SeedTest(
            id = "test_polity_chapter",
            test = MockTest(
                title = "Indian Polity Chapter-wise Test",
                category = ExamCategory.UPSC.name,
                subject = SubjectArea.POLITY.name,
                testType = TestType.CHAPTER_WISE.name,
                durationMinutes = 10,
                questionCount = 6,
                totalMarks = 6,
                negativeMarking = 0.25,
                freeAccess = true
            )
        ),
        SeedTest(
            id = "test_history_practice",
            test = MockTest(
                title = "Modern History & National Movement",
                category = ExamCategory.BIHAR_TEACHER.name,
                subject = SubjectArea.HISTORY.name,
                testType = TestType.SUBJECT_WISE.name,
                durationMinutes = 10,
                questionCount = 6,
                totalMarks = 6,
                negativeMarking = 0.0,
                freeAccess = true
            )
        ),
        SeedTest(
            id = "test_science_speed",
            test = MockTest(
                title = "SSC & RRB General Science Speed Test",
                category = ExamCategory.RRB_NTPC.name,
                subject = SubjectArea.SCIENCE.name,
                testType = TestType.MOCK_50.name,
                durationMinutes = 8,
                questionCount = 5,
                totalMarks = 5,
                negativeMarking = 0.25,
                freeAccess = true
            )
        ),
    )

    val questions: List<SeedQuestion> = listOf(
        // Bihar Special MCQ (8 questions)
        SeedQuestion("q_bgk_1", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 1, questionText = "Where did Mahatma Gandhi launch his first Satyagraha in India in 1917?", questionTextHi = "महात्मा गांधी ने 1917 में भारत में अपना पहला सत्याग्रह कहाँ शुरू किया था?", options = listOf("Kheda / खेड़ा", "Champaran / चंपारण", "Ahmedabad / अहमदाबाद", "Bardoli / बारदोली"), correctOptionIndex = 1, explanation = "Gandhiji launched the Champaran Satyagraha in Bihar in April 1917 against the indigo Tinkathia system on the invitation of Rajkumar Shukla.", subject = "Bihar GK")),
        SeedQuestion("q_bgk_2", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 2, questionText = "Which ancient university in Bihar was established by Emperor Kumaragupta I?", questionTextHi = "बिहार के किस प्राचीन विश्वविद्यालय की स्थापना कुमारगुप्त प्रथम ने की थी?", options = listOf("Vikramshila / विक्रमशिला", "Nalanda / नालंदा", "Odantapuri / ओदंतपुरी", "Takshashila / तक्षशिला"), correctOptionIndex = 1, explanation = "Nalanda Mahavihara was founded in the 5th century CE during the Gupta period under Emperor Kumaragupta I.", subject = "Bihar GK")),
        SeedQuestion("q_bgk_3", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 3, questionText = "Who led the 1857 Revolt in Jagdishpur (Arrah), Bihar?", questionTextHi = "बिहार के जगदीशपुर (आरा) में 1857 के विद्रोह का नेतृत्व किसने किया था?", options = listOf("Birsa Munda / बिरसा मुंडा", "Veer Kunwar Singh / वीर कुंवर सिंह", "Tantia Tope / तात्या टोपे", "Peer Ali / पीर अली"), correctOptionIndex = 1, explanation = "Babu Veer Kunwar Singh of Jagdishpur bravely led the 1857 revolt in Bihar against British rule.", subject = "Bihar GK")),
        SeedQuestion("q_bgk_4", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 4, questionText = "Which river is traditionally known as the 'Sorrow of Bihar'?", questionTextHi = "किस नदी को 'बिहार का शोक' कहा जाता है?", options = listOf("Gandak / गंडक", "Kosi / कोसी", "Son / सोन", "Punpun / पुनपुन"), correctOptionIndex = 1, explanation = "The Kosi river frequently changes its course and causes devastating seasonal floods in North Bihar.", subject = "Geography")),
        SeedQuestion("q_bgk_5", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 5, questionText = "Valmiki National Park is located in which district of Bihar?", questionTextHi = "वाल्मीकि राष्ट्रीय उद्यान बिहार के किस जिले में स्थित है?", options = listOf("West Champaran / पश्चिमी चंपारण", "East Champaran / पूर्वी चंपारण", "Gaya / गया", "Rohtas / रोहतास"), correctOptionIndex = 0, explanation = "Valmiki National Park and Tiger Reserve is located in West Champaran district along the Indo-Nepal border.", subject = "Bihar GK")),
        SeedQuestion("q_bgk_6", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 6, questionText = "Which dynasty had Pataliputra as its famous imperial capital during Ashoka's reign?", questionTextHi = "सम्राट अशोक के शासनकाल में पाटलिपुत्र किस साम्राज्य की राजधानी थी?", options = listOf("Chola / चोल", "Maurya / मौर्य", "Pallava / पल्लव", "Satavahana / सातवाहन"), correctOptionIndex = 1, explanation = "Pataliputra (modern Patna) served as the grand capital of the Mauryan Empire under Chandragupta Maurya and Ashoka.", subject = "History")),
        SeedQuestion("q_bgk_7", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 7, questionText = "Who was the first Chief Minister of independent Bihar?", questionTextHi = "स्वतंत्र बिहार के प्रथम मुख्यमंत्री कौन थे?", options = listOf("Anugrah Narayan Sinha / अनुग्रह नारायण सिन्हा", "Shri Krishna Sinha / श्री कृष्ण सिन्हा", "Dr. Rajendra Prasad / डॉ. राजेंद्र प्रसाद", "Karpoori Thakur / कर्पूरी ठाकुर"), correctOptionIndex = 1, explanation = "Dr. Shri Krishna Sinha (Bihar Kesari) served as the first Chief Minister of Bihar.", subject = "Bihar GK")),
        SeedQuestion("q_bgk_8", TestQuestion(testId = "test_bihar_daily_mcq", questionOrder = 8, questionText = "Which classical site in Bihar is famous for the Mahabodhi Temple?", questionTextHi = "महाबोधि मंदिर बिहार के किस प्रसिद्ध स्थान पर स्थित है?", options = listOf("Rajgir / राजगीर", "Bodh Gaya / बोधगया", "Vaishali / वैशाली", "Pawapuri / पावापुरी"), correctOptionIndex = 1, explanation = "The UNESCO World Heritage Mahabodhi Temple stands at Bodh Gaya, where Gautama Buddha attained enlightenment.", subject = "Bihar GK")),

        // Indian Polity Chapter Test (6 questions)
        SeedQuestion("q_pol_1", TestQuestion(testId = "test_polity_chapter", questionOrder = 1, questionText = "Which Article of the Indian Constitution abolishes untouchability?", questionTextHi = "भारतीय संविधान का कौन सा अनुच्छेद अस्पृश्यता का अंत करता है?", options = listOf("Article 15 / अनुच्छेद 15", "Article 16 / अनुच्छेद 16", "Article 17 / अनुच्छेद 17", "Article 18 / अनुच्छेद 18"), correctOptionIndex = 2, explanation = "Article 17 explicitly abolishes untouchability and forbids its practice in any form.", subject = "Polity")),
        SeedQuestion("q_pol_2", TestQuestion(testId = "test_polity_chapter", questionOrder = 2, questionText = "The 42nd Constitutional Amendment (1976) added which three words to the Preamble?", questionTextHi = "42वें संविधान संशोधन (1976) द्वारा प्रस्तावना में कौन से तीन शब्द जोड़े गए?", options = listOf("Federal, Secular, Integrity", "Socialist, Secular, Integrity", "Democratic, Socialist, Unity", "Sovereign, Secular, Justice"), correctOptionIndex = 1, explanation = "The 42nd Amendment added Socialist, Secular, and Integrity to the Preamble of India.", subject = "Polity")),
        SeedQuestion("q_pol_3", TestQuestion(testId = "test_polity_chapter", questionOrder = 3, questionText = "Who is known as the guardian of Fundamental Rights in India?", questionTextHi = "भारत में मौलिक अधिकारों का संरक्षक किसे कहा जाता है?", options = listOf("Parliament / संसद", "President / राष्ट्रपति", "Supreme Court / सर्वोच्च न्यायालय", "Prime Minister / प्रधानमंत्री"), correctOptionIndex = 2, explanation = "Under Article 32, the Supreme Court acts as the guarantor and protector of Fundamental Rights.", subject = "Polity")),
        SeedQuestion("q_pol_4", TestQuestion(testId = "test_polity_chapter", questionOrder = 4, questionText = "Which Schedule of the Constitution deals with Panchayati Raj?", questionTextHi = "संविधान की कौन सी अनुसूची पंचायती राज से संबंधित है?", options = listOf("9th Schedule / 9वीं अनुसूची", "10th Schedule / 10वीं अनुसूची", "11th Schedule / 11वीं अनुसूची", "12th Schedule / 12वीं अनुसूची"), correctOptionIndex = 2, explanation = "The 11th Schedule was added by the 73rd Amendment Act, 1992 and covers 29 subjects for Panchayats.", subject = "Polity")),
        SeedQuestion("q_pol_5", TestQuestion(testId = "test_polity_chapter", questionOrder = 5, questionText = "What is the minimum age to be eligible for election as President of India?", questionTextHi = "भारत के राष्ट्रपति पद के चुनाव हेतु न्यूनतम आयु कितनी है?", options = listOf("25 years / 25 वर्ष", "30 years / 30 वर्ष", "35 years / 35 वर्ष", "40 years / 40 वर्ष"), correctOptionIndex = 2, explanation = "Under Article 58, a candidate for President of India must have completed 35 years of age.", subject = "Polity")),
        SeedQuestion("q_pol_6", TestQuestion(testId = "test_polity_chapter", questionOrder = 6, questionText = "Which Article empowers Parliament to amend the Constitution?", questionTextHi = "कौन सा अनुच्छेद संसद को संविधान में संशोधन करने की शक्ति देता है?", options = listOf("Article 352 / अनुच्छेद 352", "Article 356 / अनुच्छेद 356", "Article 360 / अनुच्छेद 360", "Article 368 / अनुच्छेद 368"), correctOptionIndex = 3, explanation = "Article 368 in Part XX outlines the procedure for amending the Indian Constitution.", subject = "Polity")),

        // Modern History Practice (6 questions)
        SeedQuestion("q_his_1", TestQuestion(testId = "test_history_practice", questionOrder = 1, questionText = "In which year was the Indian National Congress founded?", questionTextHi = "भारतीय राष्ट्रीय कांग्रेस की स्थापना किस वर्ष हुई थी?", options = listOf("1880", "1885", "1892", "1905"), correctOptionIndex = 1, explanation = "The Indian National Congress was founded in December 1885 in Bombay with W.C. Bonnerjee as its first president.", subject = "History")),
        SeedQuestion("q_his_2", TestQuestion(testId = "test_history_practice", questionOrder = 2, questionText = "Who gave the slogan 'Do or Die' during the Quit India Movement?", questionTextHi = "भारत छोड़ो आंदोलन के दौरान 'करो या मरो' का नारा किसने दिया था?", options = listOf("Subhas Chandra Bose", "Mahatma Gandhi", "Bhagat Singh", "Bal Gangadhar Tilak"), correctOptionIndex = 1, explanation = "Mahatma Gandhi gave the call 'Do or Die' on 8 August 1942 in Bombay.", subject = "History")),
        SeedQuestion("q_his_3", TestQuestion(testId = "test_history_practice", questionOrder = 3, questionText = "The Partition of Bengal in 1905 was ordered by which Viceroy?", questionTextHi = "1905 में बंगाल विभाजन का आदेश किस वायसराय ने दिया था?", options = listOf("Lord Ripon", "Lord Curzon", "Lord Dalhousie", "Lord Mountbatten"), correctOptionIndex = 1, explanation = "Lord Curzon ordered the Partition of Bengal in 1905, sparking the Swadeshi Movement.", subject = "History")),
        SeedQuestion("q_his_4", TestQuestion(testId = "test_history_practice", questionOrder = 4, questionText = "The Dandi March (Salt Satyagraha) began in which year?", questionTextHi = "दांडी मार्च (नमक सत्याग्रह) किस वर्ष शुरू हुआ था?", options = listOf("1920", "1928", "1930", "1942"), correctOptionIndex = 2, explanation = "The Salt March began from Sabarmati Ashram on 12 March 1930 and concluded at Dandi on 6 April 1930.", subject = "History")),
        SeedQuestion("q_his_5", TestQuestion(testId = "test_history_practice", questionOrder = 5, questionText = "Who presided over the historic 1929 Lahore Session of INC?", questionTextHi = "1929 के ऐतिहासिक लाहौर कांग्रेस अधिवेशन की अध्यक्षता किसने की थी?", options = listOf("Sardar Patel", "Jawaharlal Nehru", "C.R. Das", "Maulana Azad"), correctOptionIndex = 1, explanation = "Jawaharlal Nehru presided over the 1929 Lahore Session where Purna Swaraj was declared.", subject = "History")),
        SeedQuestion("q_his_6", TestQuestion(testId = "test_history_practice", questionOrder = 6, questionText = "Who founded the Forward Bloc in 1939?", questionTextHi = "1939 में फॉरवर्ड ब्लॉक की स्थापना किसने की थी?", options = listOf("Lala Lajpat Rai", "Subhas Chandra Bose", "Jayaprakash Narayan", "B.R. Ambedkar"), correctOptionIndex = 1, explanation = "Netaji Subhas Chandra Bose formed the All India Forward Bloc in 1939.", subject = "History")),

        // General Science Speed Test (5 questions)
        SeedQuestion("q_sci_1", TestQuestion(testId = "test_science_speed", questionOrder = 1, questionText = "What is the SI unit of electric current?", questionTextHi = "विद्युत धारा की SI इकाई क्या है?", options = listOf("Volt / वोल्ट", "Ohm / ओम", "Ampere / एम्पीयर", "Watt / वाट"), correctOptionIndex = 2, explanation = "Electric current is measured in amperes (A) in the International System of Units.", subject = "Science")),
        SeedQuestion("q_sci_2", TestQuestion(testId = "test_science_speed", questionOrder = 2, questionText = "Which vitamin deficiency causes scurvy?", questionTextHi = "किस विटामिन की कमी से स्कर्वी रोग होता है?", options = listOf("Vitamin A", "Vitamin B12", "Vitamin C", "Vitamin D"), correctOptionIndex = 2, explanation = "Scurvy is caused by prolonged deficiency of Vitamin C (ascorbic acid).", subject = "Science")),
        SeedQuestion("q_sci_3", TestQuestion(testId = "test_science_speed", questionOrder = 3, questionText = "Which organelle is known as the 'powerhouse of the cell'?", questionTextHi = "किस कोशिकांग को 'कोशिका का पावरहाउस' कहा जाता है?", options = listOf("Ribosome", "Mitochondria", "Golgi Body", "Lysosome"), correctOptionIndex = 1, explanation = "Mitochondria generate most of the cell's ATP energy through cellular respiration.", subject = "Science")),
        SeedQuestion("q_sci_4", TestQuestion(testId = "test_science_speed", questionOrder = 4, questionText = "What is the chemical formula of baking soda?", questionTextHi = "बेकिंग सोडा का रासायनिक सूत्र क्या है?", options = listOf("Na2CO3", "NaHCO3", "CaCO3", "NaCl"), correctOptionIndex = 1, explanation = "Sodium bicarbonate (NaHCO3) is commonly known as baking soda.", subject = "Science")),
        SeedQuestion("q_sci_5", TestQuestion(testId = "test_science_speed", questionOrder = 5, questionText = "Which gas is most abundant in Earth's atmosphere?", questionTextHi = "पृथ्वी के वायुमंडल में कौन सी गैस सर्वाधिक मात्रा में पाई जाती है?", options = listOf("Oxygen (~21%)", "Nitrogen (~78%)", "Argon (~0.9%)", "Carbon Dioxide"), correctOptionIndex = 1, explanation = "Nitrogen makes up roughly 78% of Earth's dry atmosphere.", subject = "Science")),
    )
}
