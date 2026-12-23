package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DemoDataSeeder
import com.example.data.local.ProgressViewDatabase
import com.example.data.local.UserRole
import com.example.data.repository.AuthResult
import com.example.data.repository.ProgressViewRepository
import com.example.viewmodel.AppDataState
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppStartupTest {

    private lateinit var db: ProgressViewDatabase
    private lateinit var repo: ProgressViewRepository

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, ProgressViewDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = ProgressViewRepository(db.dao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `concurrent seeding is race-free and provisions edu and test accounts`() = runBlocking {
        listOf(
            async { repo.ensureSeeded() },
            async { repo.ensureSeeded() },
            async { repo.ensureSeeded() },
            async { repo.ensureSeeded() }
        ).awaitAll()

        // Calling ensureSeeded again is idempotent
        repo.ensureSeeded()

        assertEquals(6, db.dao().countUsers())
        assertEquals(5, db.dao().countDepartments())
    }

    @Test
    fun `all demo role accounts log in with strict role isolation`() = runBlocking {
        repo.ensureSeeded()

        // Legacy .edu demo accounts
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_ADMIN_EMAIL, DemoDataSeeder.DEMO_ADMIN_PASS, UserRole.ADMIN) is AuthResult.Success)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_TEACHER_EMAIL, DemoDataSeeder.DEMO_TEACHER_PASS, UserRole.TEACHER) is AuthResult.Success)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_STUDENT_EMAIL, DemoDataSeeder.DEMO_STUDENT_PASS, UserRole.STUDENT) is AuthResult.Success)

        // Safe .test demo accounts
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_ADMIN_TEST_EMAIL, DemoDataSeeder.DEMO_ADMIN_PASS, UserRole.ADMIN) is AuthResult.Success)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_TEACHER_TEST_EMAIL, DemoDataSeeder.DEMO_TEACHER_PASS, UserRole.TEACHER) is AuthResult.Success)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_STUDENT_TEST_EMAIL, DemoDataSeeder.DEMO_STUDENT_PASS, UserRole.STUDENT) is AuthResult.Success)

        // Role mismatches must be rejected
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_ADMIN_TEST_EMAIL, DemoDataSeeder.DEMO_ADMIN_PASS, UserRole.STUDENT) is AuthResult.Error)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_STUDENT_TEST_EMAIL, DemoDataSeeder.DEMO_STUDENT_PASS, UserRole.ADMIN) is AuthResult.Error)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_TEACHER_TEST_EMAIL, DemoDataSeeder.DEMO_TEACHER_PASS, UserRole.ADMIN) is AuthResult.Error)
    }

    @Test
    fun `invalid and blank credentials return error without crashing`() = runBlocking {
        repo.ensureSeeded()

        assertTrue(repo.authenticate("", "", UserRole.STUDENT) is AuthResult.Error)
        assertTrue(repo.authenticate("unknown@progressview.test", "wrongpass", UserRole.ADMIN) is AuthResult.Error)
        assertTrue(repo.authenticate(DemoDataSeeder.DEMO_STUDENT_TEST_EMAIL, "wrongpass", UserRole.STUDENT) is AuthResult.Error)
    }

    @Test
    fun `registration validates inputs and handles duplicates safely`() = runBlocking {
        repo.ensureSeeded()

        assertTrue(repo.registerStudentAccount("A", "24BCA099", "new@progressview.test", "999", "secret1", 1, 3) is AuthResult.Error)
        assertTrue(repo.registerStudentAccount("New User", "24BCA099", "bad-email", "999", "secret1", 1, 3) is AuthResult.Error)
        assertTrue(repo.registerStudentAccount("New User", "24BCA099", "new@progressview.test", "999", "123", 1, 3) is AuthResult.Error)
        assertTrue(repo.registerStudentAccount("New User", "24BCA099", "new@progressview.test", "999", "secret1", 0, 3) is AuthResult.Error)

        val dup = repo.registerStudentAccount("Dup", "24BCA001", DemoDataSeeder.DEMO_STUDENT_TEST_EMAIL, "999", "secret1", 1, 3)
        assertTrue(dup is AuthResult.Error)

        val created = repo.registerStudentAccount("Test Student", "24BCA099", "fresh@progressview.test", "9876543210", "secret123", 1, 3)
        assertTrue(created is AuthResult.Success)
    }

    @Test
    fun `empty state calculations never return NaN or Infinity`() {
        val empty = AppDataState(isReady = true)
        assertFalse(empty.overallAvgAttendance().isNaN())
        assertFalse(empty.overallAvgPerformance().isNaN())
        assertFalse(empty.placementRate().isNaN())
        assertFalse(empty.studentAttendancePct(999).isNaN())
        assertFalse(empty.studentInternalAvg(999).isNaN())
        assertFalse(empty.studentAcademicAvg(999).isNaN())
        assertFalse(empty.studentOverallScore(999).isNaN())
        assertFalse(empty.subjectAverage(999).isNaN())
        assertFalse(empty.departmentAttendance(999).isNaN())
        assertFalse(empty.departmentPerformance(999).isNaN())
        assertEquals(0f, empty.overallAvgAttendance(), 0.001f)
    }

    @Test
    fun `audit logging during logout completes safely`() = runBlocking {
        repo.ensureSeeded()
        val login = repo.authenticate(DemoDataSeeder.DEMO_ADMIN_TEST_EMAIL, DemoDataSeeder.DEMO_ADMIN_PASS, UserRole.ADMIN)
        assertTrue(login is AuthResult.Success)
        val user = (login as AuthResult.Success).user
        repo.logAction(user, "LOGOUT", user.email, "Test sign-out")
    }

    @Test
    fun `peer hub parsers handle malformed entries safely`() {
        val rooms = com.example.ui.shared.parseCustomRooms(
            setOf("bad", "", "r1|DBMS Prep|CS301|notanumber", "r2|DSA Lab|CS302|5")
        )
        assertEquals(2, rooms.size)
        assertEquals(1, rooms.first { it.id == "r1" }.members)
        assertEquals(5, rooms.first { it.id == "r2" }.members)

        val questions = com.example.ui.shared.parseCustomQuestions(
            setOf("corrupt", "q1|How does BCNF work?|Ananya|oops", "q2|What is Room Flow?|Vikram|3")
        )
        assertEquals(2, questions.size)
        assertEquals(1, questions.first { it.id == "q1" }.baseUpvotes)
        assertEquals(3, questions.first { it.id == "q2" }.baseUpvotes)
    }
}
