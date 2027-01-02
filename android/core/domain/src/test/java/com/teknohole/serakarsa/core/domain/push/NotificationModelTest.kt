package com.teknohole.serakarsa.core.domain.push

import com.teknohole.serakarsa.core.domain.model.notification.NotificationCategory
import com.teknohole.serakarsa.core.domain.model.notification.NotificationDeepLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationModelTest {

    @Test
    fun fromRaw_mapsKnownTypes() {
        assertEquals(NotificationCategory.PROMO, NotificationCategory.fromRaw("promo"))
        assertEquals(NotificationCategory.PROMO, NotificationCategory.fromRaw("PROMO"))
        assertEquals(NotificationCategory.PERSONAL, NotificationCategory.fromRaw("personal"))
        assertEquals(NotificationCategory.SYSTEM, NotificationCategory.fromRaw("system"))
    }

    @Test
    fun fromRaw_fallsBackToSystem() {
        assertEquals(NotificationCategory.SYSTEM, NotificationCategory.fromRaw(null))
        assertEquals(NotificationCategory.SYSTEM, NotificationCategory.fromRaw(""))
        assertEquals(NotificationCategory.SYSTEM, NotificationCategory.fromRaw("unknown-type"))
    }

    @Test
    fun deepLink_fromScreen_ignoresUnknownValues() {
        assertEquals(NotificationDeepLink.PROMO_DETAIL, NotificationDeepLink.fromScreen("promo-detail"))
        assertEquals(NotificationDeepLink.NOTIFICATION, NotificationDeepLink.fromScreen("Notification"))
        assertNull(NotificationDeepLink.fromScreen("screen-tidak-dikenal"))
        assertNull(NotificationDeepLink.fromScreen(null))
    }
}