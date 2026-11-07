package com.example

import com.example.data.model.ChannelType
import com.example.data.model.DefectSeverity
import com.example.data.model.DefectStatus
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.Priority
import com.example.data.model.TestType
import com.example.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TestTrackLogicTest {

    @Test
    fun testMpesaChannelsPlatformMapping() {
        // Consumer platform channels
        assertEquals(PlatformType.CONSUMER, ChannelType.CONSUMER_USSD.platform)
        assertEquals("*334#", ChannelType.CONSUMER_USSD.shortCode)
        assertEquals("Consumer USSD", ChannelType.CONSUMER_USSD.displayName)

        assertEquals(PlatformType.CONSUMER, ChannelType.CONSUMER_APP.platform)
        assertEquals("Consumer App", ChannelType.CONSUMER_APP.displayName)

        // Merchant platform channels
        assertEquals(PlatformType.MERCHANT, ChannelType.MERCHANT_USSD.platform)
        assertEquals("*234#", ChannelType.MERCHANT_USSD.shortCode)
        assertEquals("Merchant USSD", ChannelType.MERCHANT_USSD.displayName)

        assertEquals(PlatformType.MERCHANT, ChannelType.MERCHANT_APP.platform)
        assertEquals("Merchant App", ChannelType.MERCHANT_APP.displayName)
    }

    @Test
    fun testPriorityWeightsAndLabels() {
        assertTrue(Priority.CRITICAL.weight > Priority.HIGH.weight)
        assertTrue(Priority.HIGH.weight > Priority.MEDIUM.weight)
        assertTrue(Priority.MEDIUM.weight > Priority.LOW.weight)
    }

    @Test
    fun testDefectStatuses() {
        assertEquals("New / Open", DefectStatus.NEW.label)
        assertEquals("Resolved", DefectStatus.RESOLVED.label)
        assertEquals("Closed", DefectStatus.CLOSED.label)
    }

    @Test
    fun testUserRoles() {
        assertEquals("QA Engineer", UserRole.QA_ENGINEER.label)
        assertEquals("QA Lead", UserRole.QA_LEAD.label)
        assertEquals("Test Manager", UserRole.TEST_MANAGER.label)
    }
}
