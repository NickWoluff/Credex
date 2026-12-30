package com.nickwoluff.credex

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RefreshLeaseTest {
    @Test
    fun cancelledLeaseRejectsLaterCommitSection() {
        val lease = RefreshLease()
        var committed = false

        assertTrue(lease.isActive())
        lease.cancel()
        val result = lease.runIfActive {
            committed = true
        }

        assertNull(result)
        assertFalse(committed)
        assertFalse(lease.isActive())
    }
}
