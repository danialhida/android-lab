package edu.skku.map.finalproject

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate

class ExampleUnitTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun phasesMatchKnownDates() {
        val known = mapOf(
            "2023-10-14" to MoonPhase.NEW, // solar eclipse
            "2024-04-08" to MoonPhase.NEW, // solar eclipse
            "2022-11-08" to MoonPhase.FULL, // lunar eclipse
            "2025-03-14" to MoonPhase.FULL, // lunar eclipse
            "1999-08-11" to MoonPhase.NEW, // solar eclipse, before the reference date
        )
        for ((date, phase) in known) assertEquals(date, phase, MoonPhase.on(LocalDate.parse(date)))
    }

    @Test
    fun accountsSurviveRestartAndHidePasswords() {
        val file = File(folder.root, "users.json")
        assertTrue(UserStore(file).add("mina", "long-password", UserInfo("Mina", 20, "Female")))

        val reopened = UserStore(file)
        assertNotNull(reopened.login("mina", "long-password"))
        assertNull(reopened.login("mina", "wrong"))
        assertFalse(reopened.add("mina", "other-password", UserInfo("Other")))
        assertFalse(file.readText().contains("long-password"))
    }

    @Test
    fun facebookAccountCannotUsePasswordLogin() {
        val store = UserStore(File(folder.root, "users.json"))
        store.add("facebook:1", null, UserInfo("Joon"))
        assertNull(store.login("facebook:1", ""))
    }
}
