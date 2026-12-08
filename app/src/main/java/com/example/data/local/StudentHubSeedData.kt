package com.example.data.local

import com.example.domain.SecurityUtils

object StudentHubSeedData {

    fun defaultUsers(): List<UserEntity> = listOf(
        UserEntity(
            id = 1,
            fullName = "Abebe Kebede",
            emailOrPhone = "abebe@gmail.com",
            passwordHash = SecurityUtils.hashPassword("student123"),
            role = "STUDENT",
            universityCode = "AAU",
            academicTrack = "FRESHMAN",
            isPremium = true,
            subscriptionPlan = "Premium Monthly (Telebirr)",
            languageCode = "EN",
            twoFactorEnabled = true
        ),
        UserEntity(
            id = 2,
            fullName = "Marta Girma",
            emailOrPhone = "marta@student.edu.et",
            passwordHash = SecurityUtils.hashPassword("student123"),
            role = "STUDENT",
            universityCode = "JU",
            academicTrack = "FRESHMAN",
            isPremium = false,
            subscriptionPlan = "Free Basic Access",
            languageCode = "EN",
            twoFactorEnabled = false
        ),
        UserEntity(
            id = 3,
            fullName = "Dr. Alemu Tesfaye",
            emailOrPhone = "admin@studenthub.et",
            passwordHash = SecurityUtils.hashPassword("admin123"),
            role = "ADMIN",
            universityCode = "AAU",
            academicTrack = "FRESHMAN",
            isPremium = true,
            subscriptionPlan = "Faculty & Admin Access",
            languageCode = "EN",
            twoFactorEnabled = true
        )
    )

    fun defaultUniversities(): List<UniversityEntity> = listOf(
        UniversityEntity("AAU", "Addis Ababa University", "አዲስ አበባ ዩኒቨርሲቲ", "Yuunivarsiitii Finfinnee", "Addis Ababa", "48,000+ Students"),
        UniversityEntity("JU", "Jimma University", "ጅማ ዩኒቨርሲቲ", "Yuunivarsiitii Jimmaa", "Jimma", "42,000+ Students"),
        UniversityEntity("BDU", "Bahir Dar University", "ባሕር ዳር ዩኒቨርሲቲ", "Yuunivarsiitii Baahir Daar", "Bahir Dar", "45,000+ Students"),
        UniversityEntity("MU", "Mekelle University", "መቐለ ዩኒቨርሲቲ", "Yuunivarsiitii Maqalee", "Mekelle", "35,000+ Students"),
        UniversityEntity("HU", "Hawassa University", "ሀዋሳ ዩኒቨርሲቲ", "Yuunivarsiitii Hawaasaa", "Hawassa", "40,000+ Students"),
        UniversityEntity("HRU", "Haramaya University", "ሐረማያ ዩኒቨርሲቲ", "Yuunivarsiitii Haramaayaa", "Haramaya", "32,000+ Students"),
        UniversityEntity("ASTU", "Adama Science & Technology University", "አዳማ ሳይንስና ቴክኖሎጂ ዩኒቨርሲቲ", "Yuunivarsiitii Saayinsii fi Teeknooloojii Adaamaa", "Adama", "24,000+ Students"),
        UniversityEntity("AASTU", "Addis Ababa Science & Technology University", "አዲስ አበባ ሳይንስና ቴክኖሎጂ ዩኒቨርሲቲ", "AASTU Finfinnee", "Addis Ababa", "22,000+ Students"),
        UniversityEntity("UOG", "University of Gondar", "ጎንደር ዩኒቨርሲቲ", "Yuunivarsiitii Gondar", "Gondar", "38,000+ Students"),
        UniversityEntity("AMU", "Arba Minch University", "አርባ ምንጭ ዩኒቨርሲቲ", "Yuunivarsiitii Arbaa Minch", "Arba Minch", "34,000+ Students")
    )

    /**
     * Initially activate ONLY Freshman courses.
     * Display "Coming Soon" for Grade 9-12, 2nd-Final Year, Entrance Exam, and Exit Exam.
     * Admin can dynamically activate any of these in the Admin Dashboard.
     */
    fun defaultAcademicTracks(): List<AcademicTrackConfigEntity> = listOf(
        AcademicTrackConfigEntity(
            trackId = "FRESHMAN",
            titleEn = "University Freshman",
            titleAm = "የዩኒቨርሲቲ ፍሬሽማን (Freshman)",
            titleOm = "Freshman Yuunivarsiitii",
            subtitleEn = "MoE Standard Natural & Social Science Modules",
            courseCountLabel = "12 Courses • Active",
            isActivated = true,
            badgeColorHex = "#10B981"
        ),
        AcademicTrackConfigEntity(
            trackId = "GRADE_9_12",
            titleEn = "Grade 9 – 12 High School",
            titleAm = "ከ9ኛ – 12ኛ ክፍል ትምህርቶች",
            titleOm = "Kutaa 9 – 12 Mana Barumsaa",
            subtitleEn = "New Curriculum Textbooks, Notes & Practice",
            courseCountLabel = "Coming Soon",
            isActivated = false,
            badgeColorHex = "#F59E0B"
        ),
        AcademicTrackConfigEntity(
            trackId = "SECOND_TO_FINAL",
            titleEn = "2nd Year – Final Year",
            titleAm = "ከ2ኛ ዓመት – መመረቂያ ዓመት",
            titleOm = "Waggaa 2ffaa – Waggaa Xumuraa",
            subtitleEn = "Engineering, Medicine, Computing & Business",
            courseCountLabel = "Coming Soon",
            isActivated = false,
            badgeColorHex = "#6366F1"
        ),
        AcademicTrackConfigEntity(
            trackId = "ENTRANCE_EXAM",
            titleEn = "Entrance Exam (ESSLCE)",
            titleAm = "የ12ኛ ክፍል ብሔራዊ ፈተና (Entrance)",
            titleOm = "Qormaata Seensa Yuunivarsiitii",
            subtitleEn = "Past 10 Years National Exam Papers & AI Explanations",
            courseCountLabel = "Coming Soon",
            isActivated = false,
            badgeColorHex = "#EC4899"
        ),
        AcademicTrackConfigEntity(
            trackId = "EXIT_EXAM",
            titleEn = "University Exit Exam",
            titleAm = "የዩኒቨርሲቲ መውጫ ፈተና (Exit Exam)",
            titleOm = "Qormaata Bahiinsa Yuunivarsiitii",
            subtitleEn = "MoE Blueprint Mock Exams by Department",
            courseCountLabel = "Coming Soon",
            isActivated = false,
            badgeColorHex = "#06B6D4"
        )
    )

    fun defaultCourses(): List<CourseEntity> = listOf(
        CourseEntity(
            id = 1,
            code = "Math 1011",
            titleEn = "Mathematics",
            titleAm = "ሒሳብ (Mathematics for Natural Science)",
            titleOm = "Herrega (Mathematics)",
            trackId = "FRESHMAN",
            levelLabel = "Freshman • 12 Units",
            creditHours = 3,
            description = "Build your problem solving skills with complete lessons, notes, videos and practice questions covering Logic, Real Numbers, Functions, Analytic Geometry, and Matrices.",
            totalUnits = 4,
            completedUnits = 1,
            colorHex = "#2563EB",
            iconKey = "MATH"
        ),
        CourseEntity(
            id = 2,
            code = "Phys 1011",
            titleEn = "General Physics",
            titleAm = "ጠቅላላ ፊዚክስ (General Physics)",
            titleOm = "Fiiziksii Waliigalaa",
            trackId = "FRESHMAN",
            levelLabel = "Freshman • 10 Units",
            creditHours = 3,
            description = "Mechanics, kinematics, Newtonian dynamics, work & energy, fluid mechanics, thermodynamics, and electromagnetism for Ethiopian university freshmen.",
            totalUnits = 4,
            completedUnits = 1,
            colorHex = "#3B82F6",
            iconKey = "PHYSICS"
        ),
        CourseEntity(
            id = 3,
            code = "LoCT 1011",
            titleEn = "Logic & Critical Thinking",
            titleAm = "ሎጂክ እና ሂሳዊ አስተሳሰብ",
            titleOm = "Loojikii fi Yaada Xiinxalaa",
            trackId = "FRESHMAN",
            levelLabel = "Freshman • 9 Units",
            creditHours = 3,
            description = "Philosophy, deductive and inductive arguments, informal fallacies, categorical propositions, and critical reasoning for university exams.",
            totalUnits = 3,
            completedUnits = 1,
            colorHex = "#6366F1",
            iconKey = "LOGIC"
        ),
        CourseEntity(
            id = 4,
            code = "Psyc 1011",
            titleEn = "General Psychology",
            titleAm = "ጠቅላላ ሳይኮሎጂ (Psychology)",
            titleOm = "Saayikooloojii Waliigalaa",
            trackId = "FRESHMAN",
            levelLabel = "Freshman • 8 Units",
            creditHours = 3,
            description = "Sensation & perception, learning theories (classical & operant conditioning), memory, motivation, personality, and life skills.",
            totalUnits = 3,
            completedUnits = 0,
            colorHex = "#10B981",
            iconKey = "BIOLOGY"
        ),
        CourseEntity(
            id = 5,
            code = "Flen 1011",
            titleEn = "Communicative English",
            titleAm = "ኮሚዩኒኬቲቭ እንግሊዝኛ",
            titleOm = "Afaan Ingilizii Quunnamtii",
            trackId = "FRESHMAN",
            levelLabel = "Freshman • 7 Units",
            creditHours = 3,
            description = "Academic reading comprehension, grammar structures, active listening, essay writing, and vocabulary building for freshman success.",
            totalUnits = 3,
            completedUnits = 1,
            colorHex = "#F43F5E",
            iconKey = "ENGLISH"
        ),
        CourseEntity(
            id = 6,
            code = "EmTe 1012",
            titleEn = "Computer Science & Emerging Tech",
            titleAm = "ኮምፒውተር ሳይንስ እና አዳዲስ ቴክኖሎጂዎች",
            titleOm = "Saayinsii Kompiitaraa fi Teeknooloojii Haaraa",
            trackId = "FRESHMAN",
            levelLabel = "Freshman • 10 Units",
            creditHours = 3,
            description = "Introduction to Data Science, Artificial Intelligence, IoT, Cloud Computing, Blockchain, Cybersecurity, and Python programming foundations.",
            totalUnits = 3,
            completedUnits = 1,
            colorHex = "#0EA5E9",
            iconKey = "CS"
        ),
        // Grade 9-12 & Exam preview courses (shown when filtered or when activated by Admin)
        CourseEntity(
            id = 7,
            code = "Chem G11",
            titleEn = "Chemistry (Grade 9–12)",
            titleAm = "ኬሚስትሪ (9ኛ–12ኛ ክፍል)",
            titleOm = "Keemistirii (Kutaa 9–12)",
            trackId = "GRADE_9_12",
            levelLabel = "Grade 9–12 • 9 Courses",
            creditHours = 4,
            description = "Atomic structure, chemical bonding, stoichiometry, electrochemistry, and organic chemistry aligned with the Ethiopian secondary curriculum.",
            totalUnits = 3,
            completedUnits = 0,
            colorHex = "#8B5CF6",
            iconKey = "CHEMISTRY"
        ),
        CourseEntity(
            id = 8,
            code = "ESSLCE-2026",
            titleEn = "National Entrance Exam Prep",
            titleAm = "የ12ኛ ክፍል መግቢያ ፈተና ዝግጅት",
            titleOm = "Qophii Qormaata Seensa Yuunivarsiitii",
            trackId = "ENTRANCE_EXAM",
            levelLabel = "Entrance Exam • 6 Subjects",
            creditHours = 4,
            description = "Comprehensive ESSLCE past exam simulation, timed mock tests, and formula sheets.",
            totalUnits = 2,
            completedUnits = 0,
            colorHex = "#EC4899",
            iconKey = "MATH"
        )
    )

    fun defaultLessonUnits(): List<LessonUnitEntity> = listOf(
        // Course 1: Mathematics (Freshman)
        LessonUnitEntity(
            id = 1,
            courseId = 1,
            unitNumber = 1,
            title = "Unit 1: Real Numbers & Set Theory",
            lessonCount = 5,
            durationLabel = "2h 30m",
            summaryText = "Real numbers include natural numbers, integers, rational and irrational numbers. They can be represented on a continuous number line and satisfy field and completeness axioms.",
            studyNotesText = """
                • 1.1 Propositional Logic & Quantifiers:
                  - Conjunction (p ∧ q): True only when both p and q are true.
                  - Disjunction (p ∨ q): False only when both p and q are false.
                  - Implication (p → q): Equivalent to ¬p ∨ q. Contrapositive is ¬q → ¬p.
                • 1.2 The Real Number System (ℝ):
                  - Natural Numbers (ℕ) ⊂ Integers (ℤ) ⊂ Rational Numbers (ℚ) ⊂ Real Numbers (ℝ).
                  - Every rational number has a terminating or repeating decimal expansion (e.g., 1/3 = 0.333...).
                  - Irrational numbers (e.g., √2, √3, π, e) have non-terminating, non-repeating decimals.
                • 1.3 Completeness Axiom:
                  - Every non-empty subset S ⊂ ℝ that is bounded above has a least upper bound (supremum, sup S) in ℝ.
            """.trimIndent(),
            teacherNotesText = """
                ★ EXAM FOCUS (Dr. Alemu Tesfaye — AAU Math Dept):
                1. Midterm Question Alert: Expect 2 questions on proving √2 or √3 is irrational by contradiction, and 1 question finding the Supremum & Infimum of sets like S = { (-1)^n + 1/n : n ∈ ℕ }.
                2. Common Student Trap: Remember that sup(S) does NOT have to belong to S! If sup(S) ∈ S, then it is also max(S).
                3. Mathematical Induction Template: Always clearly write Base Case (n=1), Inductive Hypothesis (assume true for n=k), and Inductive Step (prove for n=k+1).
            """.trimIndent(),
            pdfPagesDelimited = """
                PAGE 1 OF 3 — MoE FRESHMAN MATHEMATICS (MATH 1011)
                CHAPTER 1: THE REAL NUMBER SYSTEM & LOGIC
                
                Definition 1.1 (Rational Numbers):
                A number r is rational if r = p/q where p, q ∈ ℤ and q ≠ 0, with gcd(p, q) = 1.
                
                Theorem 1.1: √2 is Irrational.
                Proof: Suppose √2 = p/q in lowest terms. Then 2q² = p², so p² is even ⇒ p = 2k.
                Substituting gives 2q² = 4k² ⇒ q² = 2k² ⇒ q is also even, contradicting gcd(p,q)=1. ∎
                |||
                PAGE 2 OF 3 — UPPER BOUNDS, SUPREMUM & INFIMUM
                
                Definition 1.2 (Upper Bound & Supremum):
                Let A be a non-empty subset of ℝ.
                1. u ∈ ℝ is an upper bound of A if ∀x ∈ A, x ≤ u.
                2. α = sup(A) if α is an upper bound of A AND for every ε > 0, ∃x ∈ A such that x > α - ε.
                
                Worked Example:
                Let A = { x ∈ ℝ : 0 ≤ x < 5 }.
                • Infimum: inf(A) = 0, and min(A) = 0 (since 0 ∈ A).
                • Supremum: sup(A) = 5, while max(A) does not exist (since 5 ∉ A).
                |||
                PAGE 3 OF 3 — COMPLEX NUMBERS (ℂ) OVERVIEW
                
                • Standard Form: z = a + bi, where i² = -1.
                • Conjugate: z̄ = a - bi, and z · z̄ = a² + b² = |z|².
                • Polar Form: z = r(cos θ + i sin θ) = r·e^(iθ).
                • De Moivre's Theorem: [r(cos θ + i sin θ)]ⁿ = rⁿ(cos nθ + i sin nθ).
            """.trimIndent(),
            videoTitle = "Lecture 1.1: Real Numbers, Rationality & Completeness Axiom",
            videoDurationLabel = "25:30",
            videoDurationSec = 1530,
            videoKeyFormulas = "ℕ ⊂ ℤ ⊂ ℚ ⊂ ℝ|p → q ≡ ¬p ∨ q|α = sup(S) ⇔ ∀ε>0, ∃x∈S: x > α-ε|z = r(cos θ + i sin θ)",
            isCompleted = true,
            isSavedOffline = true,
            offlineFileName = "Mathematics_Unit1_Notes.pdf",
            offlineFileSizeLabel = "12 MB"
        ),
        LessonUnitEntity(
            id = 2,
            courseId = 1,
            unitNumber = 2,
            title = "Unit 2: Algebra, Equations & Functions",
            lessonCount = 6,
            durationLabel = "3h 12m",
            summaryText = "Polynomial, rational, exponential, logarithmic, and hyperbolic functions, along with domain, range, bijectivity, and inverse functions.",
            studyNotesText = """
                • 2.1 Functions & Inverse Functions:
                  - A function f: A → B is injective (one-to-one) if f(x₁) = f(x₂) ⇒ x₁ = x₂.
                  - Surjective (onto) if Range(f) = B. Bijective = Injective + Surjective.
                • 2.2 Polynomials & Rational Functions:
                  - Remainder Theorem: When P(x) is divided by (x - c), the remainder is P(c).
                  - Horizontal, Vertical, and Oblique Asymptotes of R(x) = P(x)/Q(x).
            """.trimIndent(),
            teacherNotesText = """
                ★ TEACHER TIP (Dr. Alemu Tesfaye):
                When finding the inverse of y = (ax + b)/(cx + d), swap x and y and solve for y. Notice the shortcut: f⁻¹(x) = (-dx + b)/(cx - a). Always state the restricted domain!
            """.trimIndent(),
            pdfPagesDelimited = """
                PAGE 1 OF 2 — CHAPTER 2: FUNCTIONS & GRAPHS
                • Domain and Range of Radical and Rational Functions.
                • Composition of Functions: (f ∘ g)(x) = f(g(x)).
                |||
                PAGE 2 OF 2 — LOGARITHMIC & HYPERBOLIC IDENTITIES
                • sinh(x) = (eˣ - e⁻ˣ)/2,  cosh(x) = (eˣ + e⁻ˣ)/2
                • Fundamental Identity: cosh²(x) - sinh²(x) = 1.
            """.trimIndent(),
            videoTitle = "Lecture 2.1: Algebraic Expressions, Rational Asymptotes & Inverses",
            videoDurationLabel = "28:45",
            videoDurationSec = 1725,
            videoKeyFormulas = "(f ∘ g)(x) = f(g(x))|P(x) = (x - c)Q(x) + P(c)|cosh²x - sinh²x = 1",
            isCompleted = false,
            isSavedOffline = false,
            offlineFileName = "Math_Unit2_Algebra.pdf",
            offlineFileSizeLabel = "15 MB"
        ),
        LessonUnitEntity(
            id = 3,
            courseId = 1,
            unitNumber = 3,
            title = "Unit 3: Analytic Geometry & Conic Sections",
            lessonCount = 5,
            durationLabel = "2h 45m",
            summaryText = "Distance between point and line, circles, parabolas, ellipses, and hyperbolas with eccentricity and shifted axes.",
            studyNotesText = """
                • Circle: (x - h)² + (y - k)² = r²
                • Parabola: (y - k)² = 4p(x - h) or (x - h)² = 4p(y - k)
                • Ellipse: (x - h)²/a² + (y - k)²/b² = 1, where c² = a² - b², eccentricity e = c/a < 1.
                • Hyperbola: (x - h)²/a² - (y - k)²/b² = 1, where c² = a² + b², eccentricity e = c/a > 1.
            """.trimIndent(),
            teacherNotesText = """
                ★ FINAL EXAM BLUEPRINT:
                Completing the square on Ax² + Cy² + Dx + Ey + F = 0 to classify the conic section and find foci/directrix is guaranteed on every Ethiopian university final exam!
            """.trimIndent(),
            pdfPagesDelimited = "PAGE 1 OF 2 — CONIC SECTIONS SUMMARY\nCircles, Parabolas, Ellipses, and Hyperbolas.|||PAGE 2 OF 2 — WORKED FINAL EXAM PROBLEMS\nFind vertices and foci of 9x² + 16y² - 18x + 64y - 71 = 0.",
            videoTitle = "Lecture 3.1: Mastering Conic Sections — Parabola, Ellipse & Hyperbola",
            videoDurationLabel = "31:10",
            videoDurationSec = 1870,
            videoKeyFormulas = "(x-h)²/a² + (y-k)²/b² = 1|c² = a² - b² (Ellipse)|c² = a² + b² (Hyperbola)",
            isCompleted = false,
            isSavedOffline = false,
            offlineFileName = "Math_Unit3_Geometry.pdf",
            offlineFileSizeLabel = "18 MB"
        ),
        LessonUnitEntity(
            id = 4,
            courseId = 1,
            unitNumber = 4,
            title = "Unit 4: Trigonometry & Intro to Calculus",
            lessonCount = 6,
            durationLabel = "3h 20m",
            summaryText = "Trigonometric identities, limits, continuity, derivatives, tangent lines, and definite integration applications.",
            studyNotesText = """
                • Fundamental Limit: lim(x→0) [sin(x)/x] = 1
                • Derivative Definition: f'(x) = lim(h→0) [f(x+h) - f(x)] / h
                • Chain Rule: d/dx [f(g(x))] = f'(g(x)) · g'(x)
            """.trimIndent(),
            teacherNotesText = "★ Watch out for piecewise continuity questions where you must equate left-hand and right-hand limits at x = a.",
            pdfPagesDelimited = "PAGE 1 OF 1 — LIMITS, DERIVATIVES & INTEGRALS\nL'Hôpital's rule, extrema, and area under curves.",
            videoTitle = "Lecture 4.1: Limits, Continuity & Differentiation Shortcuts",
            videoDurationLabel = "29:00",
            videoDurationSec = 1740,
            videoKeyFormulas = "lim(x→0) sin(x)/x = 1|f'(x) = lim [f(x+h)-f(x)]/h|∫ₐᵇ f(x)dx = F(b) - F(a)",
            isCompleted = false,
            isSavedOffline = false,
            offlineFileName = "Math_Unit4_Calculus.pdf",
            offlineFileSizeLabel = "16 MB"
        ),
        // Course 2: General Physics
        LessonUnitEntity(
            id = 5,
            courseId = 2,
            unitNumber = 1,
            title = "Unit 1: Kinematics, Vectors & Newtonian Mechanics",
            lessonCount = 6,
            durationLabel = "2h 50m",
            summaryText = "Vector cross/dot products, projectile motion, Newton's three laws, friction, and conservation of momentum.",
            studyNotesText = """
                • Dot Product: A · B = |A||B| cos θ (Scalar)
                • Projectile Range: R = (v₀² sin 2θ) / g, Max Height: H = (v₀² sin²θ) / (2g)
                • Work-Energy Theorem: W_net = ΔK = ½mv_f² - ½mv_i²
            """.trimIndent(),
            teacherNotesText = "★ Remember: On inclined plane problems with friction, N = mg cos θ, not mg!",
            pdfPagesDelimited = "PAGE 1 OF 2 — GENERAL PHYSICS (PHYS 1011) MECHANICS\nVectors, Projectiles & Newton's Laws.|||PAGE 2 OF 2 — WORK, ENERGY & MOMENTUM\nElastic vs Inelastic collisions.",
            videoTitle = "Physics Video Lecture: Projectile Motion & Free Body Diagrams",
            videoDurationLabel = "24:15",
            videoDurationSec = 1455,
            videoKeyFormulas = "F_net = ma|R = v₀² sin(2θ) / g|W = ΔK = ½mv²",
            isCompleted = true,
            isSavedOffline = true,
            offlineFileName = "Physics_Video_Lecture.mp4",
            offlineFileSizeLabel = "40 MB"
        ),
        // Course 3: Logic & Critical Thinking
        LessonUnitEntity(
            id = 6,
            courseId = 3,
            unitNumber = 1,
            title = "Unit 1: Basic Concepts of Logic & Arguments",
            lessonCount = 4,
            durationLabel = "2h 10m",
            summaryText = "Distinguishing arguments from non-arguments, deductive validity/soundness vs inductive strength/cogency.",
            studyNotesText = """
                • Deductive Argument: Claims premises guarantee the conclusion (Valid / Invalid, Sound = Valid + All True Premises).
                • Inductive Argument: Claims premises support conclusion with probability (Strong / Weak, Cogent = Strong + All True Premises).
            """.trimIndent(),
            teacherNotesText = "★ Every Midterm has 5 questions asking you to classify passages as Explanation, Conditional Statement, Illustration, or Argument!",
            pdfPagesDelimited = "PAGE 1 OF 1 — LOGIC & CRITICAL THINKING (LOCT 1011)\nValidity, Soundness, Strength, and Cogency Table.",
            videoTitle = "Logic Lecture 1: Deductive Validity vs Inductive Cogency",
            videoDurationLabel = "21:40",
            videoDurationSec = 1300,
            videoKeyFormulas = "Sound = Valid + True Premises|Cogent = Strong + True Premises",
            isCompleted = true,
            isSavedOffline = true,
            offlineFileName = "Logic_Critical_Thinking_Quiz.zip",
            offlineFileSizeLabel = "5 MB"
        )
    )

    fun defaultQuizQuestions(): List<QuizQuestionEntity> = listOf(
        // Matches the exact screenshot question first!
        QuizQuestionEntity(
            id = 1,
            courseId = 1,
            examType = "QUIZ",
            questionText = "Which of the following is a rational number?",
            optionA = "√2",
            optionB = "0.333...",
            optionC = "π",
            optionD = "√3",
            correctIndex = 1,
            explanation = "0.333... is a repeating decimal equal to 1/3, which is a ratio of two integers (p/q with q ≠ 0). √2, π, and √3 are irrational numbers."
        ),
        QuizQuestionEntity(
            id = 2,
            courseId = 1,
            examType = "QUIZ",
            questionText = "What is the supremum (least upper bound) of the set S = { x ∈ ℝ : 1 ≤ x < 4 }?",
            optionA = "1",
            optionB = "3.99",
            optionC = "4",
            optionD = "Does not exist",
            correctIndex = 2,
            explanation = "4 is an upper bound of S, and any number smaller than 4 is exceeded by elements in S. Note that sup(S) = 4 even though 4 ∉ S."
        ),
        QuizQuestionEntity(
            id = 3,
            courseId = 1,
            examType = "QUIZ",
            questionText = "Which proposition is logically equivalent to the implication p → q?",
            optionA = "p ∧ ¬q",
            optionB = "¬p ∨ q",
            optionC = "q → p",
            optionD = "¬p → ¬q",
            correctIndex = 1,
            explanation = "By truth table equivalence, p → q is false only when p is true and q is false, which matches ¬p ∨ q (and contrapositive ¬q → ¬p)."
        ),
        QuizQuestionEntity(
            id = 4,
            courseId = 1,
            examType = "MIDTERM",
            questionText = "[Midterm] Find the domain of the real-valued function f(x) = √(x - 2) / (x - 5).",
            optionA = "[2, ∞)",
            optionB = "[2, 5) ∪ (5, ∞)",
            optionC = "(2, 5)",
            optionD = "ℝ \\ {5}",
            correctIndex = 1,
            explanation = "The radicand requires x - 2 ≥ 0 ⇒ x ≥ 2, and the denominator requires x - 5 ≠ 0 ⇒ x ≠ 5. Combining gives [2, 5) ∪ (5, ∞)."
        ),
        QuizQuestionEntity(
            id = 5,
            courseId = 1,
            examType = "MIDTERM",
            questionText = "[Midterm] What is the modulus |z| of the complex number z = 3 - 4i?",
            optionA = "7",
            optionB = "25",
            optionC = "5",
            optionD = "1",
            correctIndex = 2,
            explanation = "|z| = √(a² + b²) = √(3² + (-4)²) = √(9 + 16) = √25 = 5."
        ),
        QuizQuestionEntity(
            id = 6,
            courseId = 1,
            examType = "FINAL",
            questionText = "[Final Exam] Find the eccentricity e of the ellipse x²/25 + y²/16 = 1.",
            optionA = "3/5",
            optionB = "4/5",
            optionC = "5/3",
            optionD = "9/25",
            correctIndex = 0,
            explanation = "For an ellipse, a² = 25 (a = 5), b² = 16 (b = 4), and c² = a² - b² = 25 - 16 = 9 ⇒ c = 3. Thus eccentricity e = c/a = 3/5."
        ),
        QuizQuestionEntity(
            id = 7,
            courseId = 2,
            examType = "QUIZ",
            questionText = "[Physics] At what launch angle θ does a projectile achieve maximum horizontal range on level ground (ignoring air resistance)?",
            optionA = "30°",
            optionB = "45°",
            optionC = "60°",
            optionD = "90°",
            correctIndex = 1,
            explanation = "Since R = (v₀² sin 2θ)/g, R is maximized when sin(2θ) = 1 ⇒ 2θ = 90° ⇒ θ = 45°."
        ),
        QuizQuestionEntity(
            id = 8,
            courseId = 3,
            examType = "QUIZ",
            questionText = "[Logic] A deductive argument that is valid AND has all true premises is called:",
            optionA = "Cogent",
            optionB = "Strong",
            optionC = "Sound",
            optionD = "Inductive",
            correctIndex = 2,
            explanation = "By definition in Logic (LoCT 1011), Sound Argument = Valid Deductive Argument + All True Premises."
        )
    )

    fun defaultGpaEntries(): List<GpaCourseEntryEntity> = listOf(
        // Semester I
        GpaCourseEntryEntity(1, 1, "Year 1 • Semester I", "Mathematics for Natural Sci (Math 1011)", 3, "A"),
        GpaCourseEntryEntity(2, 1, "Year 1 • Semester I", "General Physics (Phys 1011)", 3, "A-"),
        GpaCourseEntryEntity(3, 1, "Year 1 • Semester I", "Logic & Critical Thinking (LoCT 1011)", 3, "A+"),
        GpaCourseEntryEntity(4, 1, "Year 1 • Semester I", "General Psychology (Psyc 1011)", 3, "B+"),
        GpaCourseEntryEntity(5, 1, "Year 1 • Semester I", "Communicative English I (Flen 1011)", 3, "A"),
        // Semester II
        GpaCourseEntryEntity(6, 1, "Year 1 • Semester II", "Applied Mathematics I (Math 1012)", 4, "A"),
        GpaCourseEntryEntity(7, 1, "Year 1 • Semester II", "Intro to Emerging Tech (EmTe 1012)", 3, "A+"),
        GpaCourseEntryEntity(8, 1, "Year 1 • Semester II", "Social Anthropology (Anth 1012)", 2, "B+")
    )

    fun defaultChatThreads(): List<ChatThreadEntity> = listOf(
        ChatThreadEntity(
            id = 1,
            title = "Saved Messages",
            roleOrMembersLabel = "Your saved notes, links and files",
            category = "SAVED",
            avatarInitials = "🔖",
            avatarColorHex = "#2563EB",
            isOnline = true,
            lastMessage = "Saved Formula: sup(S) & Conic Eccentricity e = c/a",
            lastMessageTime = "9:41",
            unreadCount = 0
        ),
        ChatThreadEntity(
            id = 2,
            title = "Abebe Kebede",
            roleOrMembersLabel = "AAU Freshman • Online",
            category = "CONTACT",
            avatarInitials = "AK",
            avatarColorHex = "#0EA5E9",
            isOnline = true,
            lastMessage = "Did you solve Question 4 on the Math 1011 sheet?",
            lastMessageTime = "9:38",
            unreadCount = 2
        ),
        ChatThreadEntity(
            id = 3,
            title = "Alemu Tesfaye (Teacher)",
            roleOrMembersLabel = "Teacher • Online",
            category = "TEACHER",
            avatarInitials = "AT",
            avatarColorHex = "#10B981",
            isOnline = true,
            lastMessage = "Office hours for Midterm review are open today!",
            lastMessageTime = "9:20",
            unreadCount = 1
        ),
        ChatThreadEntity(
            id = 4,
            title = "Marta Girma",
            roleOrMembersLabel = "Jimma Univ • Online",
            category = "CONTACT",
            avatarInitials = "MG",
            avatarColorHex = "#EC4899",
            isOnline = true,
            lastMessage = "Let's compare our Physics lab reports tonight.",
            lastMessageTime = "8:55",
            unreadCount = 0
        ),
        ChatThreadEntity(
            id = 5,
            title = "Statistics & Math Class 1A",
            roleOrMembersLabel = "93 members • 18 online",
            category = "GROUP",
            avatarInitials = "M1",
            avatarColorHex = "#3B82F6",
            isOnline = true,
            lastMessage = "Dawit: Here is the step-by-step solution for Unit 2!",
            lastMessageTime = "9:32",
            unreadCount = 5
        ),
        ChatThreadEntity(
            id = 6,
            title = "Freshman Study Buddies",
            roleOrMembersLabel = "12 members • Active",
            category = "GROUP",
            avatarInitials = "SB",
            avatarColorHex = "#10B981",
            isOnline = true,
            lastMessage = "Quiz practice session starts at 8:00 PM EAT.",
            lastMessageTime = "8:17",
            unreadCount = 0
        ),
        ChatThreadEntity(
            id = 7,
            title = "Daily Study Tips",
            roleOrMembersLabel = "5.4K subscribers",
            category = "CHANNEL",
            avatarInitials = "💡",
            avatarColorHex = "#F43F5E",
            isOnline = true,
            lastMessage = "Tip #42: Use active recall & spaced repetition for Logic fallacies!",
            lastMessageTime = "7:45",
            unreadCount = 1
        ),
        ChatThreadEntity(
            id = 8,
            title = "Math & Statistics News",
            roleOrMembersLabel = "3.2K subscribers",
            category = "CHANNEL",
            avatarInitials = "∑",
            avatarColorHex = "#4F46E5",
            isOnline = true,
            lastMessage = "New Freshman Midterm Mock Exam uploaded for all universities.",
            lastMessageTime = "6:20",
            unreadCount = 0
        )
    )

    fun defaultChatMessages(): List<ChatMessageEntity> = listOf(
        ChatMessageEntity(1, 1, "You", true, false, "Saved Formula: For any ellipse x²/a² + y²/b² = 1 (a > b), c² = a² - b² and eccentricity e = c/a.", "9:41", isPinned = true),
        ChatMessageEntity(2, 2, "Abebe Kebede", false, false, "Selam! Have you started studying Unit 1 Real Numbers for the quiz?", "9:35"),
        ChatMessageEntity(3, 2, "You", true, false, "Yes! I just finished watching the in-app lecture and reading the PDF notes.", "9:36"),
        ChatMessageEntity(4, 2, "Abebe Kebede", false, false, "Did you solve Question 4 on the Math 1011 sheet?", "9:38"),
        ChatMessageEntity(5, 3, "Alemu Tesfaye (Teacher)", false, true, "Welcome to Freshman Mathematics! Feel free to send your questions on Supremum, Infimum, or Mathematical Induction here.", "9:15", isPinned = true),
        ChatMessageEntity(6, 3, "Alemu Tesfaye (Teacher)", false, true, "Office hours for Midterm review are open today!", "9:20"),
        ChatMessageEntity(7, 5, "Dawit T.", false, false, "Hello classmates! Remember our Math 1011 quiz covers Propositional Logic and Real Numbers.", "9:30"),
        ChatMessageEntity(8, 5, "Dawit T.", false, false, "Here is the step-by-step solution for Unit 2!", "9:32"),
        ChatMessageEntity(9, 7, "Daily Study Tips", false, true, "Tip #42: Use active recall & spaced repetition for Logic fallacies! Test yourself using the Student Hub Quiz module after each unit.", "7:45", isPinned = true)
    )

    fun defaultNotifications(): List<NotificationEntity> = listOf(
        NotificationEntity(1, "Freshman Midterm Mock Unlocked", "Practice the new Math 1011 & Logic 1011 timed midterm exams now.", "EXAM", "10m ago", false),
        NotificationEntity(2, "New Teacher Notes Added", "Dr. Alemu Tesfaye posted exam focus notes for Unit 1: Real Numbers.", "COURSE", "1h ago", false),
        NotificationEntity(3, "Free GPA Calculator Updated", "All 10 Ethiopian university grading scales are ready for Semester I & II.", "SYSTEM", "Yesterday", true)
    )
}
