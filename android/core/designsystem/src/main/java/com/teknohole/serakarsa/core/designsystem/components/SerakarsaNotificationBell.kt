package com.teknohole.serakarsa.core.designsystem.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.teknohole.serakarsa.core.designsystem.icons.MaterialSymbolsNotifications

/** Ikon lonceng dengan badge jumlah item belum dibaca (0 = tanpa badge). */
@Composable
fun SerakarsaNotificationBell(unreadCount: Int) {
    BadgedBox(
        badge = {
            if (unreadCount > 0) {
                Badge {
                    Text(text = if (unreadCount > 99) "99+" else unreadCount.toString())
                }
            }
        }
    ) {
        Icon(imageVector = MaterialSymbolsNotifications, contentDescription = null)
    }
}