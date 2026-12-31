package com.zfl.launcher.island

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.zfl.launcher.settings.BadgeStyle
import com.zfl.launcher.settings.LauncherSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Counts notifications per app for icon badges, only while badges are on. Nothing is stored. */
class IslandListenerService : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val badges = BadgeTracker(this)

    override fun onCreate() {
        super.onCreate()
        val settings = LauncherSettings.get(this).state
        scope.launch {
            settings.map { it.badges != BadgeStyle.Off }.distinctUntilChanged().collect { enabled ->
                badges.enabled(enabled) { runCatching { activeNotifications }.getOrNull() }
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        badges.connected(runCatching { activeNotifications }.getOrNull())
        IslandAccess.connection(this, true)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        badges.posted(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        badges.removed(sbn)
    }

    override fun onNotificationRankingUpdate(rankingMap: RankingMap) {
        badges.rankingChanged()
    }

    override fun onListenerDisconnected() {
        badges.disconnected()
        IslandAccess.connection(this, false)
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        badges.disconnected()
        scope.cancel()
        IslandAccess.connection(this, false)
        super.onDestroy()
    }
}
