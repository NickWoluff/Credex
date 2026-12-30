package com.nickwoluff.credex

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RefreshSchedulingTest {
    @Test
    fun nonForcedRequestSharesExistingAutomaticRefresh() {
        assertFalse(shouldScheduleImmediate(force = false, pendingForce = false, runningForce = null))
        assertFalse(shouldScheduleImmediate(force = false, pendingForce = true, runningForce = null))
        assertFalse(shouldScheduleImmediate(force = false, pendingForce = null, runningForce = false))
    }

    @Test
    fun forcedRequestReplacesNonForcedAutomaticRefresh() {
        assertTrue(shouldScheduleImmediate(force = true, pendingForce = false, runningForce = null))
        assertTrue(shouldScheduleImmediate(force = true, pendingForce = null, runningForce = false))
        assertTrue(shouldScheduleImmediate(force = true, pendingForce = null, runningForce = null))
    }

    @Test
    fun forcedRequestSharesExistingForcedRefresh() {
        assertFalse(shouldScheduleImmediate(force = true, pendingForce = true, runningForce = null))
        assertFalse(shouldScheduleImmediate(force = true, pendingForce = null, runningForce = true))
    }
}
