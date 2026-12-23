package com.example.data.local

import com.example.data.security.PasswordHasher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DemoDataSeeder {
    const val DEMO_ADMIN_EMAIL = "admin@progressview.edu"
    const val DEMO_ADMIN_TEST_EMAIL = "admin@progressview.test"
    const val DEMO_ADMIN_PASS = "admin123"
    const val DEMO_TEACHER_EMAIL = "meena.cs@progressview.edu"
    const val DEMO_TEACHER_TEST_EMAIL = "teacher@progressview.test"
    const val DEMO_TEACHER_PASS = "teacher123"
    const val DEMO_STUDENT_EMAIL = "jayaprasanth@progressview.edu"
    const val DEMO_STUDENT_TEST_EMAIL = "student@progressview.test"
    const val DEMO_STUDENT_PASS = "student123"

    private val seedMutex = Mutex()

    suspend fun seedIfEmpty(dao: ProgressViewDao) = seedMutex.withLock {
        if (dao.countUsers() > 0) {
            ensureTestAccounts(dao)
            return@withLock
        }
        if (dao.countDepartments() > 0) {
            clearAll(dao)
        }
        seedAll(dao)
    }

    private suspend fun ensureTestAccounts(dao: ProgressViewDao) {
        val now = System.currentTimeMillis()
        if (dao.findUserByIdentifier(DEMO_ADMIN_TEST_EMAIL) == null) {
            val salt = PasswordHasher.generateSalt()
            runCatching {
                dao.insertUser(
                    UserEntity(
                        username = "admin_test",
                        email = DEMO_ADMIN_TEST_EMAIL,
                        passwordHash = PasswordHasher.hashPassword(DEMO_ADMIN_PASS, salt),
                        salt = salt,
                        role = UserRole.ADMIN.name,
                        displayName = "Demo Admin",
                        linkedEntityId = null,
                        lastLoginAt = now - 3600_000L
                    )
                )
            }
        }
        if (dao.findUserByIdentifier(DEMO_TEACHER_TEST_EMAIL) == null) {
            val salt = PasswordHasher.generateSalt()
            val linkedTeacherId = dao.findUserByIdentifier(DEMO_TEACHER_EMAIL)?.linkedEntityId
            runCatching {
                dao.insertUser(
                    UserEntity(
                        username = "teacher_test",
                        email = DEMO_TEACHER_TEST_EMAIL,
                        passwordHash = PasswordHasher.hashPassword(DEMO_TEACHER_PASS, salt),
                        salt = salt,
                        role = UserRole.TEACHER.name,
                        displayName = "Dr. Meena Nair (Demo)",
                        linkedEntityId = linkedTeacherId,
                        lastLoginAt = now - 7200_000L
                    )
                )
            }
        }
        if (dao.findUserByIdentifier(DEMO_STUDENT_TEST_EMAIL) == null) {
            val salt = PasswordHasher.generateSalt()
            val linkedStudentId = dao.findUserByIdentifier(DEMO_STUDENT_EMAIL)?.linkedEntityId
            runCatching {
                dao.insertUser(
                    UserEntity(
                        username = "student_test",
                        email = DEMO_STUDENT_TEST_EMAIL,
                        passwordHash = PasswordHasher.hashPassword(DEMO_STUDENT_PASS, salt),
                        salt = salt,
                        role = UserRole.STUDENT.name,
                        displayName = "Jayaprasanth (Demo)",
                        linkedEntityId = linkedStudentId,
                        lastLoginAt = now - 1800_000L
                    )
                )
            }
        }
    }

    suspend fun resetAndSeed(dao: ProgressViewDao) = seedMutex.withLock {
        clearAll(dao)
        seedAll(dao)
    }

    private suspend fun clearAll(dao: ProgressViewDao) {
        dao.clearAuditLogs()
        dao.clearNotifications()
        dao.clearAchievements()
        dao.clearPlacements()
        dao.clearTimetable()
        dao.clearMarks()
        dao.clearAttendance()
        dao.clearSubjects()
        dao.clearStudents()
        dao.clearTeachers()
        dao.clearDepartments()
        dao.clearUsers()
    }

    private suspend fun seedAll(dao: ProgressViewDao) {
        val now = System.currentTimeMillis()
        val deptIds = dao.insertDepartments(
            listOf(
                DepartmentEntity(code = "BCA", name = "Bachelor of Computer Applications", hodName = "Dr. Meena Nair", totalSeats = 120, establishedYear = 2008),
                DepartmentEntity(code = "BSC-CS", name = "B.Sc Computer Science", hodName = "Dr. Rajesh Verma", totalSeats = 90, establishedYear = 2005),
                DepartmentEntity(code = "MCA", name = "Master of Computer Applications", hodName = "Dr. Kavitha Rao", totalSeats = 60, establishedYear = 2012),
                DepartmentEntity(code = "BCOM", name = "Bachelor of Commerce", hodName = "Prof. Arvind Menon", totalSeats = 120, establishedYear = 2001),
                DepartmentEntity(code = "BBA", name = "Bachelor of Business Admin", hodName = "Dr. Priya Subramanian", totalSeats = 90, establishedYear = 2010)
            )
        ).map { it.toInt() }
        val bcaId = deptIds[0]
        val bscId = deptIds[1]
        val mcaId = deptIds[2]
        val bcomId = deptIds[3]
        val bbaId = deptIds[4]

        val teacherIds = dao.insertTeachers(
            listOf(
                TeacherEntity(teacherCode = "FAC-101", name = "Dr. Meena Nair", email = DEMO_TEACHER_EMAIL, phone = "+91 98401 22310", departmentId = bcaId, designation = "Associate Professor & HOD", officeRoom = "CS-Block 204", experienceYears = 12),
                TeacherEntity(teacherCode = "FAC-102", name = "Prof. Karthik Raman", email = "karthik.r@progressview.edu", phone = "+91 98401 22311", departmentId = bcaId, designation = "Assistant Professor", officeRoom = "CS-Block 208", experienceYears = 7),
                TeacherEntity(teacherCode = "FAC-103", name = "Dr. Rajesh Verma", email = "rajesh.v@progressview.edu", phone = "+91 98401 22312", departmentId = bscId, designation = "Professor & HOD", officeRoom = "IT-Block 102", experienceYears = 15),
                TeacherEntity(teacherCode = "FAC-104", name = "Dr. Kavitha Rao", email = "kavitha.r@progressview.edu", phone = "+91 98401 22313", departmentId = mcaId, designation = "Associate Professor", officeRoom = "PG-Block 301", experienceYears = 11),
                TeacherEntity(teacherCode = "FAC-105", name = "Prof. Arvind Menon", email = "arvind.m@progressview.edu", phone = "+91 98401 22314", departmentId = bcomId, designation = "Senior Lecturer", officeRoom = "CM-Block 105", experienceYears = 9),
                TeacherEntity(teacherCode = "FAC-106", name = "Dr. Priya Subramanian", email = "priya.s@progressview.edu", phone = "+91 98401 22315", departmentId = bbaId, designation = "Associate Professor", officeRoom = "MG-Block 210", experienceYears = 10)
            )
        ).map { it.toInt() }

        val studentList = listOf(
            StudentEntity(registerNo = "24BCA001", name = "Jayaprasanth", dob = "2005-03-26", gender = "Male", departmentId = bcaId, semester = 3, section = "A", email = DEMO_STUDENT_EMAIL, phone = "+91 98405 10248", address = "42 Anna Nagar West, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Shortlisted"),
            StudentEntity(registerNo = "24BCA002", name = "Ananya Krishnan", dob = "2005-07-14", gender = "Female", departmentId = bcaId, semester = 3, section = "A", email = "ananya.k@progressview.edu", phone = "+91 98405 10249", address = "18 Velachery Main Rd, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Selected"),
            StudentEntity(registerNo = "24BCA003", name = "Rohan Deshmukh", dob = "2005-01-09", gender = "Male", departmentId = bcaId, semester = 3, section = "A", email = "rohan.d@progressview.edu", phone = "+91 98405 10250", address = "7 T. Nagar, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Eligible"),
            StudentEntity(registerNo = "24BCA004", name = "Divya Bharathi", dob = "2005-11-22", gender = "Female", departmentId = bcaId, semester = 3, section = "A", email = "divya.b@progressview.edu", phone = "+91 98405 10251", address = "91 Adyar Canal Rd, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Interviewed"),
            StudentEntity(registerNo = "24BCA005", name = "Siddharth Iyer", dob = "2005-05-03", gender = "Male", departmentId = bcaId, semester = 3, section = "B", email = "siddharth.i@progressview.edu", phone = "+91 98405 10252", address = "15 Mylapore High Rd, Chennai", admissionYear = 2024, academicStatus = "Probation", placementStatus = "Not Eligible"),
            StudentEntity(registerNo = "24BCA006", name = "Harini Natarajan", dob = "2005-09-18", gender = "Female", departmentId = bcaId, semester = 3, section = "B", email = "harini.n@progressview.edu", phone = "+91 98405 10253", address = "63 Porur Garden, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Eligible"),
            StudentEntity(registerNo = "24BSC001", name = "Vikram Aditya", dob = "2005-04-11", gender = "Male", departmentId = bscId, semester = 5, section = "A", email = "vikram.a@progressview.edu", phone = "+91 98405 10254", address = "22 OMR Sholinganallur, Chennai", admissionYear = 2023, academicStatus = "Active", placementStatus = "Selected"),
            StudentEntity(registerNo = "24BSC002", name = "Meghna Patel", dob = "2005-08-30", gender = "Female", departmentId = bscId, semester = 5, section = "A", email = "meghna.p@progressview.edu", phone = "+91 98405 10255", address = "55 Guindy Estate, Chennai", admissionYear = 2023, academicStatus = "Active", placementStatus = "Interviewed"),
            StudentEntity(registerNo = "24MCA001", name = "Arjun Malhotra", dob = "2002-12-05", gender = "Male", departmentId = mcaId, semester = 3, section = "A", email = "arjun.m@progressview.edu", phone = "+91 98405 10256", address = "88 Tambaram East, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Selected"),
            StudentEntity(registerNo = "24MCA002", name = "Neha Sundaram", dob = "2003-02-19", gender = "Female", departmentId = mcaId, semester = 3, section = "A", email = "neha.s@progressview.edu", phone = "+91 98405 10257", address = "14 Chromepet, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Shortlisted"),
            StudentEntity(registerNo = "24COM001", name = "Kavin Raj", dob = "2005-06-21", gender = "Male", departmentId = bcomId, semester = 3, section = "A", email = "kavin.r@progressview.edu", phone = "+91 98405 10258", address = "31 Kodambakkam, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Eligible"),
            StudentEntity(registerNo = "24BBA001", name = "Shruti Menon", dob = "2005-10-08", gender = "Female", departmentId = bbaId, semester = 3, section = "A", email = "shruti.m@progressview.edu", phone = "+91 98405 10259", address = "76 Nungambakkam, Chennai", admissionYear = 2024, academicStatus = "Active", placementStatus = "Applied")
        )
        val studentIds = dao.insertStudents(studentList).map { it.toInt() }
        val jayaId = studentIds[0]

        // Users with salted SHA-256 hashes
        val adminSalt = PasswordHasher.generateSalt()
        val teacherSalt = PasswordHasher.generateSalt()
        val studentSalt = PasswordHasher.generateSalt()
        dao.insertUser(
            UserEntity(
                username = "admin",
                email = DEMO_ADMIN_EMAIL,
                passwordHash = PasswordHasher.hashPassword(DEMO_ADMIN_PASS, adminSalt),
                salt = adminSalt,
                role = UserRole.ADMIN.name,
                displayName = "Dr. S. Venkatesh (Admin)",
                linkedEntityId = null,
                lastLoginAt = now - 3600_000L
            )
        )
        dao.insertUser(
            UserEntity(
                username = "meena.cs",
                email = DEMO_TEACHER_EMAIL,
                passwordHash = PasswordHasher.hashPassword(DEMO_TEACHER_PASS, teacherSalt),
                salt = teacherSalt,
                role = UserRole.TEACHER.name,
                displayName = "Dr. Meena Nair",
                linkedEntityId = teacherIds[0],
                lastLoginAt = now - 7200_000L
            )
        )
        dao.insertUser(
            UserEntity(
                username = "jayaprasanth",
                email = DEMO_STUDENT_EMAIL,
                passwordHash = PasswordHasher.hashPassword(DEMO_STUDENT_PASS, studentSalt),
                salt = studentSalt,
                role = UserRole.STUDENT.name,
                displayName = "Jayaprasanth",
                linkedEntityId = jayaId,
                lastLoginAt = now - 1800_000L
            )
        )
        ensureTestAccounts(dao)

        // Subjects (BCA Sem 3 has 6 core subjects)
        val subjectIds = dao.insertSubjects(
            listOf(
                SubjectEntity(code = "BCA301", name = "Data Structures & Algorithms", departmentId = bcaId, semester = 3, credits = 4, teacherId = teacherIds[0]),
                SubjectEntity(code = "BCA302", name = "Database Management Systems", departmentId = bcaId, semester = 3, credits = 4, teacherId = teacherIds[0]),
                SubjectEntity(code = "BCA303", name = "Java Programming", departmentId = bcaId, semester = 3, credits = 4, teacherId = teacherIds[1]),
                SubjectEntity(code = "BCA304", name = "Discrete Mathematics", departmentId = bcaId, semester = 3, credits = 3, teacherId = teacherIds[1]),
                SubjectEntity(code = "BCA305", name = "Operating Systems", departmentId = bcaId, semester = 3, credits = 4, teacherId = teacherIds[0]),
                SubjectEntity(code = "BCA306", name = "Web Technology Lab", departmentId = bcaId, semester = 3, credits = 3, teacherId = teacherIds[1]),
                SubjectEntity(code = "BSC501", name = "Cloud Architecture", departmentId = bscId, semester = 5, credits = 4, teacherId = teacherIds[2]),
                SubjectEntity(code = "MCA301", name = "Distributed Systems", departmentId = mcaId, semester = 3, credits = 4, teacherId = teacherIds[3]),
                SubjectEntity(code = "COM301", name = "Corporate Accounting", departmentId = bcomId, semester = 3, credits = 4, teacherId = teacherIds[4]),
                SubjectEntity(code = "BBA301", name = "Business Analytics", departmentId = bbaId, semester = 3, credits = 4, teacherId = teacherIds[5])
            )
        ).map { it.toInt() }

        // Marks records — tuned so Jayaprasanth has ~82% academic, ~78% internal, ~84% overall!
        val marksBatch = mutableListOf<MarksEntity>()
        val jayaMarks = listOf(
            Triple(20, 21, 66) to listOf(64, 8, 44, 43), // DSA
            Triple(21, 20, 67) to listOf(65, 9, 45, 44), // DBMS
            Triple(19, 20, 64) to listOf(63, 8, 43, 42), // Java
            Triple(16, 17, 54) to listOf(52, 7, 36, 35), // Math (slightly lower — triggers insight!)
            Triple(19, 20, 62) to listOf(60, 8, 41, 41), // OS
            Triple(21, 22, 68) to listOf(66, 9, 46, 45)  // Web Tech
        )
        for (i in 0..5) {
            val (t, rest) = jayaMarks[i]
            marksBatch.add(
                MarksEntity(
                    studentId = jayaId,
                    subjectId = subjectIds[i],
                    internal1 = t.first,
                    internal2 = t.second,
                    modelExam = t.third,
                    universityExam = rest[0],
                    assignment = rest[1],
                    practical = rest[2],
                    project = rest[3]
                )
            )
        }
        // Other BCA students
        val offsets = listOf(
            studentIds[1] to 2,   // Ananya (topper)
            studentIds[2] to -3,  // Rohan
            studentIds[3] to 0,   // Divya
            studentIds[4] to -8,  // Siddharth (needs attention)
            studentIds[5] to -2   // Harini
        )
        offsets.forEach { (sid, delta) ->
            for (i in 0..5) {
                val (t, rest) = jayaMarks[i]
                marksBatch.add(
                    MarksEntity(
                        studentId = sid,
                        subjectId = subjectIds[i],
                        internal1 = (t.first + delta / 2).coerceIn(8, 25),
                        internal2 = (t.second + delta / 2).coerceIn(8, 25),
                        modelExam = (t.third + delta * 2).coerceIn(24, 74),
                        universityExam = (rest[0] + delta * 2).coerceIn(22, 74),
                        assignment = (rest[1] + delta / 3).coerceIn(4, 10),
                        practical = (rest[2] + delta).coerceIn(20, 50),
                        project = (rest[3] + delta).coerceIn(20, 50)
                    )
                )
            }
        }
        // Other dept students (each gets their dept subject)
        marksBatch.add(MarksEntity(studentId = studentIds[6], subjectId = subjectIds[6], internal1 = 22, internal2 = 23, modelExam = 68, universityExam = 67, assignment = 9, practical = 46, project = 45))
        marksBatch.add(MarksEntity(studentId = studentIds[7], subjectId = subjectIds[6], internal1 = 20, internal2 = 19, modelExam = 60, universityExam = 58, assignment = 8, practical = 40, project = 41))
        marksBatch.add(MarksEntity(studentId = studentIds[8], subjectId = subjectIds[7], internal1 = 23, internal2 = 22, modelExam = 69, universityExam = 68, assignment = 10, practical = 47, project = 46))
        marksBatch.add(MarksEntity(studentId = studentIds[9], subjectId = subjectIds[7], internal1 = 21, internal2 = 20, modelExam = 64, universityExam = 63, assignment = 9, practical = 43, project = 42))
        marksBatch.add(MarksEntity(studentId = studentIds[10], subjectId = subjectIds[8], internal1 = 18, internal2 = 19, modelExam = 55, universityExam = 54, assignment = 8, practical = 38, project = 37))
        marksBatch.add(MarksEntity(studentId = studentIds[11], subjectId = subjectIds[9], internal1 = 20, internal2 = 21, modelExam = 63, universityExam = 62, assignment = 9, practical = 44, project = 43))
        dao.upsertMarksBatch(marksBatch)

        // Attendance records (past 15 working days so percentages reflect realistic variation)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val dates = mutableListOf<String>()
        while (dates.size < 15) {
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            if (dow != Calendar.SUNDAY) {
                dates.add(sdf.format(cal.time))
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        val attBatch = mutableListOf<AttendanceEntity>()
        // BCA students across 6 subjects x 15 days (compact deterministic distribution)
        val presentRates = mapOf(
            studentIds[0] to 0.87f, // Jayaprasanth -> ~87%
            studentIds[1] to 0.96f, // Ananya -> Excellent
            studentIds[2] to 0.72f, // Rohan -> Warning (below 75%)
            studentIds[3] to 0.84f, // Divya -> Good
            studentIds[4] to 0.62f, // Siddharth -> Critical (below 75%)
            studentIds[5] to 0.79f  // Harini -> Good
        )
        presentRates.forEach { (sid, rate) ->
            for (subIdx in 0..5) {
                // Make Discrete Math slightly lower for everyone
                val adjustedRate = if (subIdx == 3) (rate - 0.08f).coerceAtLeast(0.50f) else if (subIdx == 5) (rate + 0.06f).coerceAtMost(0.99f) else rate
                dates.forEachIndexed { dIdx, date ->
                    val slot = ((sid * 7 + subIdx * 5 + dIdx * 3) % 100) / 100f
                    val status = when {
                        slot < adjustedRate -> AttendanceStatus.PRESENT.name
                        slot < adjustedRate + 0.04f -> AttendanceStatus.LATE.name
                        else -> AttendanceStatus.ABSENT.name
                    }
                    attBatch.add(
                        AttendanceEntity(
                            studentId = sid,
                            subjectId = subjectIds[subIdx],
                            date = date,
                            period = (subIdx % 6) + 1,
                            status = status
                        )
                    )
                }
            }
        }
        // Other department students
        listOf(
            studentIds[6] to (subjectIds[6] to 0.92f),
            studentIds[7] to (subjectIds[6] to 0.82f),
            studentIds[8] to (subjectIds[7] to 0.90f),
            studentIds[9] to (subjectIds[7] to 0.86f),
            studentIds[10] to (subjectIds[8] to 0.70f), // low attendance
            studentIds[11] to (subjectIds[9] to 0.88f)
        ).forEach { (sid, pair) ->
            dates.forEachIndexed { dIdx, date ->
                val slot = ((sid * 11 + dIdx * 13) % 100) / 100f
                val status = if (slot < pair.second) AttendanceStatus.PRESENT.name else AttendanceStatus.ABSENT.name
                attBatch.add(AttendanceEntity(studentId = sid, subjectId = pair.first, date = date, period = 1, status = status))
            }
        }
        dao.upsertAttendanceBatch(attBatch)

        // Timetable (Mon–Sat for BCA Sem 3 A)
        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val periods = listOf(
            Triple(1, "09:00", "09:50"),
            Triple(2, "09:55", "10:45"),
            Triple(3, "11:00", "11:50"),
            Triple(4, "11:55", "12:45"),
            Triple(5, "13:30", "14:20")
        )
        val rooms = listOf("Lab-301", "Room-204", "Lab-102", "Room-206", "Room-201", "Lab-305")
        val timetableEntries = mutableListOf<TimetableEntity>()
        days.forEachIndexed { dIdx, day ->
            val maxPeriods = if (day == "Saturday") 3 else 5
            for (pIdx in 0 until maxPeriods) {
                val sIdx = (dIdx + pIdx) % 6
                val teacherId = if (sIdx == 2 || sIdx == 3 || sIdx == 5) teacherIds[1] else teacherIds[0]
                timetableEntries.add(
                    TimetableEntity(
                        departmentId = bcaId,
                        semester = 3,
                        section = "A",
                        dayOfWeek = day,
                        period = periods[pIdx].first,
                        startTime = periods[pIdx].second,
                        endTime = periods[pIdx].third,
                        subjectId = subjectIds[sIdx],
                        teacherId = teacherId,
                        room = rooms[sIdx]
                    )
                )
            }
        }
        dao.insertTimetableBatch(timetableEntries)

        // Placements
        dao.insertPlacements(
            listOf(
                PlacementEntity(
                    companyName = "Zoho Corporation",
                    roleTitle = "Software Developer Trainee",
                    packageLpa = "8.4 LPA",
                    minPctRequired = 70,
                    minAttendanceRequired = 75,
                    driveDate = "2027-01-18",
                    location = "Chennai",
                    description = "Product engineering track covering Java, data structures, SQL, and web architecture.",
                    interviewDate = "2027-01-25",
                    appliedStudentIdsCsv = "${studentIds[0]},${studentIds[1]},${studentIds[6]}",
                    selectedStudentIdsCsv = "${studentIds[1]}"
                ),
                PlacementEntity(
                    companyName = "TCS Digital",
                    roleTitle = "Systems Engineer",
                    packageLpa = "7.0 LPA",
                    minPctRequired = 65,
                    minAttendanceRequired = 75,
                    driveDate = "2027-01-28",
                    location = "Chennai / Bengaluru",
                    description = "Full-stack enterprise modernization and cloud engineering bootcamp.",
                    interviewDate = "2027-02-04",
                    appliedStudentIdsCsv = "${studentIds[0]},${studentIds[3]},${studentIds[8]}",
                    selectedStudentIdsCsv = "${studentIds[8]}"
                ),
                PlacementEntity(
                    companyName = "Infosys Specialist",
                    roleTitle = "Specialist Programmer",
                    packageLpa = "9.5 LPA",
                    minPctRequired = 75,
                    minAttendanceRequired = 80,
                    driveDate = "2027-02-12",
                    location = "Mysuru / Hyderabad",
                    description = "High-impact engineering role focusing on algorithms and distributed platforms.",
                    interviewDate = "2027-02-20",
                    appliedStudentIdsCsv = "${studentIds[1]},${studentIds[6]}",
                    selectedStudentIdsCsv = "${studentIds[6]}"
                ),
                PlacementEntity(
                    companyName = "Cognizant GenC",
                    roleTitle = "Analyst Trainee",
                    packageLpa = "4.5 LPA",
                    minPctRequired = 60,
                    minAttendanceRequired = 70,
                    driveDate = "2027-02-26",
                    location = "Coimbatore / Chennai",
                    description = "Digital engineering and QA automation analyst role for final-year graduates.",
                    interviewDate = "2027-03-05",
                    appliedStudentIdsCsv = "${studentIds[3]},${studentIds[7]},${studentIds[11]}",
                    selectedStudentIdsCsv = ""
                ),
                PlacementEntity(
                    companyName = "Freshworks",
                    roleTitle = "Associate Frontend Engineer",
                    packageLpa = "10.2 LPA",
                    minPctRequired = 75,
                    minAttendanceRequired = 80,
                    driveDate = "2027-03-10",
                    location = "Chennai",
                    description = "Build delightful SaaS UI experiences with modern web frameworks and APIs.",
                    interviewDate = "2027-03-18",
                    appliedStudentIdsCsv = "${studentIds[9]}",
                    selectedStudentIdsCsv = ""
                )
            )
        )

        // Achievements (Rich gallery for Jayaprasanth & peers)
        dao.insertAchievements(
            listOf(
                AchievementEntity(studentId = jayaId, title = "Academic Excellence", category = "Academics", description = "Scored 80%+ across three consecutive internal assessments.", badgeType = "ACADEMIC", earnedDate = "2026-11-18", points = 250),
                AchievementEntity(studentId = jayaId, title = "Attendance Champion", category = "Discipline", description = "Maintained 87% overall attendance in Semester 3.", badgeType = "ATTENDANCE", earnedDate = "2026-11-28", points = 150),
                AchievementEntity(studentId = jayaId, title = "Coding Marathon Finalist", category = "Technical", description = "Top 5 finalist in the Inter-Collegiate Java & SQL Hackathon.", badgeType = "CODING", earnedDate = "2026-10-12", points = 300),
                AchievementEntity(studentId = jayaId, title = "SQL & DBMS Certification", category = "Credential", description = "Completed Relational Database Design honors badge with distinction.", badgeType = "CERTIFICATION", earnedDate = "2026-09-25", points = 200),
                AchievementEntity(studentId = jayaId, title = "Mini Project Lead", category = "Innovation", description = "Architected ProgressView 3D Academic Monitoring System.", badgeType = "PROJECT", earnedDate = "2026-12-05", points = 350),
                AchievementEntity(studentId = jayaId, title = "Debugging Sprint Winner", category = "Competition", description = "1st place in department algorithm debugging challenge.", badgeType = "COMPETITION", earnedDate = "2026-08-30", points = 220),
                AchievementEntity(studentId = studentIds[1], title = "Department Rank 1", category = "Academics", description = "Highest CGPA in BCA Semester 3.", badgeType = "ACADEMIC", earnedDate = "2026-11-30", points = 400),
                AchievementEntity(studentId = studentIds[6], title = "Cloud Architect Badge", category = "Credential", description = "Certified in cloud-native deployment fundamentals.", badgeType = "CERTIFICATION", earnedDate = "2026-10-20", points = 250)
            )
        )

        // Notifications
        dao.insertNotifications(
            listOf(
                NotificationEntity(title = "Zoho Campus Drive Open", message = "Registrations for Software Developer Trainee (8.4 LPA) close Jan 15. Eligible students can apply directly from Placement Center.", targetRole = "STUDENT", priority = NotificationPriority.URGENT.name, category = "Placement", timestamp = now - 1800_000L),
                NotificationEntity(title = "Internal 2 Marks Published", message = "Semester 3 Internal 2 marks for BCA301–BCA306 have been updated. Review your performance breakdown.", targetRole = "ALL", priority = NotificationPriority.IMPORTANT.name, category = "Marks", timestamp = now - 5400_000L),
                NotificationEntity(title = "Low Attendance Alert", message = "Three students across BCA & B.Com have attendance below 75%. Faculty advisors are requested to review.", targetRole = "TEACHER", priority = NotificationPriority.URGENT.name, category = "Attendance", timestamp = now - 9200_000L),
                NotificationEntity(title = "Model Exam Timetable Released", message = "Model examinations begin January 8, 2027. Check your department schedule for hall details.", targetRole = "ALL", priority = NotificationPriority.IMPORTANT.name, category = "Exam", timestamp = now - 86400_000L),
                NotificationEntity(title = "Timetable Updated — BCA Sem 3", message = "Saturday Web Technology Lab shifted to Lab-305 at 11:00 AM.", targetRole = "STUDENT", priority = NotificationPriority.NORMAL.name, category = "Timetable", timestamp = now - 140000_000L),
                NotificationEntity(title = "Achievement Unlocked: Mini Project Lead", message = "Congratulations Jayaprasanth! You earned 350 XP for the ProgressView 3D project badge.", targetRole = "STUDENT", priority = NotificationPriority.NORMAL.name, category = "Achievement", timestamp = now - 190000_000L),
                NotificationEntity(title = "Monthly Analytics Snapshot Ready", message = "Institutional attendance & placement funnel reports are ready for export in the Admin Reports Center.", targetRole = "ADMIN", priority = NotificationPriority.NORMAL.name, category = "Report", timestamp = now - 250000_000L)
            )
        )

        // Audit Logs
        dao.insertAuditLogs(
            listOf(
                AuditLogEntity(actorName = "Dr. S. Venkatesh (Admin)", actorRole = "ADMIN", action = "SEED_DEMO_DB", targetEntity = "System Database", details = "Initialized sample academic dataset (5 departments, 6 faculty, 12 students).", timestamp = now - 300000_000L),
                AuditLogEntity(actorName = "Dr. Meena Nair", actorRole = "TEACHER", action = "MARKS_UPDATE", targetEntity = "BCA302 DBMS", details = "Published Internal 2 scores for BCA Semester 3 Section A.", timestamp = now - 86000_000L),
                AuditLogEntity(actorName = "Dr. Meena Nair", actorRole = "TEACHER", action = "ATTENDANCE_SAVE", targetEntity = "BCA301 DSA", details = "Recorded attendance for Period 1 — 5 Present, 1 Absent.", timestamp = now - 42000_000L),
                AuditLogEntity(actorName = "Jayaprasanth", actorRole = "STUDENT", action = "PLACEMENT_APPLY", targetEntity = "Zoho Corporation", details = "Submitted campus drive application for Software Developer Trainee.", timestamp = now - 16000_000L),
                AuditLogEntity(actorName = "Dr. S. Venkatesh (Admin)", actorRole = "ADMIN", action = "SECURITY_AUDIT", targetEntity = "Auth Policy", details = "Verified salted SHA-256 hashing & role-based route isolation.", timestamp = now - 3600_000L)
            )
        )
    }
}
