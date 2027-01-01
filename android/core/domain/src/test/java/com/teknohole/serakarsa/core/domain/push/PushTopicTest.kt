package com.teknohole.serakarsa.core.domain.push

import com.teknohole.serakarsa.core.domain.model.notification.PushTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PushTopicTest {

    @Test
    fun personalTopic_usesUserIdVerbatim() {
        assertEquals("0193b6b2-7d2e-7000-8000-123456789abc", PushTopic.personal("0193b6b2-7d2e-7000-8000-123456789abc"))
    }

    @Test
    fun isValid_acceptsAllowedCharacters() {
        listOf("user-1", "Promo", "system", "a.b_c~d%e", "0193b6b2-7d2e").forEach { topic ->
            assertTrue("$topic seharusnya valid", PushTopic.isValid(topic))
        }
    }

    @Test
    fun isValid_rejectsDisallowedCharacters() {
        listOf("user id", "user@mail.com", "user/1", "topic!", "", null).forEach { topic ->
            assertFalse("$topic seharusnya tidak valid", PushTopic.isValid(topic))
        }
    }

    @Test
    fun isValid_rejectsTopicLongerThanFcmLimit() {
        assertFalse(PushTopic.isValid("a".repeat(901)))
        assertTrue(PushTopic.isValid("a".repeat(900)))
    }

    @Test
    fun defaultTopics_arePromoAndSystem() {
        assertEquals(listOf("promo", "system"), PushTopic.defaultTopics())
    }
}