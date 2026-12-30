package com.nickwoluff.credex

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class RearDisplayPayloadTest {
    @Test
    fun codexSelectionHidesBalanceServices() {
        val quota = QuotaState(weeklyRemaining = 64, weeklyReset = "09-01 00:00")
        val balance = BalanceService(id = "deepseek", name = "DeepSeek", endpoint = "")

        val payload = rearDisplayPayload(quota, RearDisplayPreferences.CODEX_ID, listOf(balance))

        assertEquals(quota, payload.quota)
        assertTrue(payload.balances.isEmpty())
        assertEquals("codex", payload.sourceId)
        assertEquals("codex", payload.sourceKind)
        assertEquals("OpenAI Codex", payload.sourceName)
        assertEquals("signed_out", payload.sourceHealth)
    }

    @Test
    fun balanceSelectionHidesCodexQuota() {
        val quota = QuotaState(weeklyRemaining = 64, weeklyReset = "09-01 00:00")
        val balance = BalanceService(
            id = "deepseek",
            name = "DeepSeek",
            endpoint = "",
            status = "已连接",
            updatedAt = "12:30",
        )

        val payload = rearDisplayPayload(quota, balance.id, listOf(balance))

        assertEquals(-1, payload.quota.fiveHourRemaining)
        assertEquals(-1, payload.quota.weeklyRemaining)
        assertEquals("已连接", payload.quota.status)
        assertEquals("未知日期 12:30", payload.quota.updatedAt)
        assertEquals("未知日期 12:30", payload.balances.single().updatedAt)
        assertEquals("deepseek", payload.sourceId)
        assertEquals("balance", payload.sourceKind)
        assertEquals("DeepSeek", payload.sourceName)
        assertEquals("not_connected", payload.sourceHealth)
    }

    @Test
    fun preciseTimestampIsFormattedOnlyOnce() {
        val noon = LocalDate.now().atTime(LocalTime.NOON).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val updatedAt = LastUpdatedTime.timestamp(noon)
        val balance = BalanceService(
            id = "today",
            name = "Today",
            endpoint = "",
            updatedAt = updatedAt,
            status = "已连接",
        )

        val payload = rearDisplayPayload(QuotaState(), balance.id, listOf(balance))

        assertEquals("12:00", payload.quota.updatedAt)
        assertEquals("12:00", payload.balances.single().updatedAt)
    }
}
