package io.cosgriff.glovebox.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VehicleDetailsTest {
    @Test
    fun `typed text is trimmed, single-spaced and capped`() {
        assertEquals("Old Blue", VehicleText.clean("  Old   Blue \n", VehicleText.MAX_NICKNAME))
        assertEquals("abcde", VehicleText.clean("abcde fghij", 6))
        assertNull(VehicleText.clean("   ", VehicleText.MAX_NICKNAME))
    }

    @Test
    fun `title leaves out what the decode didn't give`() {
        assertEquals("2019 Toyota 4Runner SR5", VehicleText.title(2019, "TOYOTA", "4Runner", "SR5"))
        assertEquals("2019 Toyota 4Runner", VehicleText.title(2019, "TOYOTA", "4Runner", null))
        assertEquals("4Runner", VehicleText.title(0, "Unknown", "4Runner", " "))
        assertNull(VehicleText.title(0, "Unknown", "Unknown", null))
    }

    @Test
    fun `schedule summary counts tracked items, and how they are driven over the items severe use changes`() {
        val oil = ScheduleSummaries.Item(tracked = true, severe = Interval(5_000, null), severeOnly = false, useSevere = false)
        val diff = ScheduleSummaries.Item(tracked = true, severe = null, severeOnly = true, useSevere = false)
        val rotation = ScheduleSummaries.Item(tracked = true, severe = null, severeOnly = false, useSevere = false)
        val untracked = oil.copy(tracked = false, useSevere = true)

        val normal = ScheduleSummaries.of(listOf(oil, diff, rotation, untracked))
        assertEquals(ScheduleSummary(tracked = 3, changed = 2, severe = 0), normal)
        assertEquals(DrivingUse.NORMAL, normal.use)
        // Severe when every item it changes is on it; an item it changes nothing on stays on normal use (#643).
        val severe = ScheduleSummaries.of(listOf(oil.copy(useSevere = true), diff.copy(useSevere = true), rotation, untracked))
        assertEquals(ScheduleSummary(tracked = 3, changed = 2, severe = 2), severe)
        assertEquals(DrivingUse.SEVERE, severe.use)
        assertEquals(DrivingUse.MIXED, ScheduleSummaries.of(listOf(oil.copy(useSevere = true), diff, rotation)).use)
        // A flag left on an item severe use changes nothing on is no part of it, either way.
        assertEquals(DrivingUse.NORMAL, ScheduleSummaries.of(listOf(oil, diff, rotation.copy(useSevere = true))).use)
        assertEquals(DrivingUse.SEVERE, ScheduleSummaries.of(listOf(oil.copy(useSevere = true), diff.copy(useSevere = true), rotation.copy(useSevere = true))).use)
        // Nothing tracked, or nothing severe use changes, reads as normal driving rather than "all severe".
        assertEquals(DrivingUse.NORMAL, ScheduleSummaries.of(listOf(untracked)).use)
        assertEquals(DrivingUse.NORMAL, ScheduleSummaries.of(listOf(rotation.copy(useSevere = true))).use)
    }

    @Test
    fun `photos shrink to the longest edge and never grow`() {
        assertEquals(1600 to 1200, PhotoSizing.fit(4000, 3000))
        assertEquals(1200 to 1600, PhotoSizing.fit(3000, 4000))
        assertEquals(800 to 600, PhotoSizing.fit(800, 600))
        assertEquals(1600 to 1, PhotoSizing.fit(16000, 2))
    }
}
