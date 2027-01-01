package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.GmpLogic
import com.example.model.ChecklistStep
import com.example.model.DefaultGmpData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Gummy Tracker", appName)
    }

    @Test
    fun `same person guardrail catches matching initials`() {
        assertTrue(GmpLogic.checkSamePersonInitials("JD", "jd "))
        assertFalse(GmpLogic.checkSamePersonInitials("JD", "SP"))
        assertFalse(GmpLogic.checkSamePersonInitials("", ""))
    }

    @Test
    fun `out of spec validator handles ranges and tolerances`() {
        assertFalse(GmpLogic.checkOutOfSpec("82–88°C", "85.0°C"))
        assertTrue(GmpLogic.checkOutOfSpec("82–88°C", "90.5"))
        assertFalse(GmpLogic.checkOutOfSpec("40.0 g ± 2.0 g", "41.5 g"))
        assertTrue(GmpLogic.checkOutOfSpec("40.0 g ± 2.0 g", "37.2 g"))
    }

    @Test
    fun `combined tumbler weight sums and normalizes units`() {
        val steps = listOf(
            ChecklistStep("1", "Pectin", "9.00 kg / pot", "Dry Blend Tumbler"),
            ChecklistStep("2", "Sugar", "14.00 kg / pot", "Dry Blend Tumbler")
        )
        assertEquals("23.00 kg", GmpLogic.calculateCombinedWeights(steps, 1))
        assertEquals("230.00 kg", GmpLogic.calculateCombinedWeights(steps, 10))
    }

    @Test
    fun `sample demo batch populates two active lines with progress`() {
        val demo = DefaultGmpData.applySampleDemoBatch(DefaultGmpData.createDefaultState())
        assertEquals(2, demo.lineSchedule.count { it.active })
        assertTrue(GmpLogic.calculateCompletionPct(demo) > 0)
        assertTrue(GmpLogic.calculateWarehouseShiftTotals(demo).isNotEmpty())
    }
}
