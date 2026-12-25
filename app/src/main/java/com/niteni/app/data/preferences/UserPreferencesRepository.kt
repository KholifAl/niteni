package com.niteni.app.data.preferences

import android.content.Context
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UserPreferences(
    val userName: String = "",
    val hasCompletedOnboarding: Boolean = false,
    val profilePhotoPath: String? = null,
    val profilePhotoVersion: Long = 0L,
    val isPrivacyMode: Boolean = false,
    val showQuickActions: Boolean = false,
    val defaultPeriodMode: DashboardPeriodMode = DashboardPeriodMode.DAILY,
    val lastBackupMillis: Long? = null,
    val connectedDriveEmail: String? = null,
    val connectedDriveName: String? = null
)

class UserPreferencesRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _preferences = MutableStateFlow(readFromPrefs())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun readFromPrefs(): UserPreferences {
        val periodName = prefs.getString(KEY_DEFAULT_PERIOD_MODE, DashboardPeriodMode.DAILY.name)
        val periodMode = runCatching {
            DashboardPeriodMode.valueOf(periodName ?: DashboardPeriodMode.DAILY.name)
        }.getOrDefault(DashboardPeriodMode.DAILY)

        val backupMillisRaw = prefs.getLong(KEY_LAST_BACKUP_MILLIS, -1L)
        val lastBackup = if (backupMillisRaw > 0L) backupMillisRaw else null

        val savedUserName = prefs.getString(KEY_USER_NAME, "") ?: ""
        val onboardingDone = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false) || savedUserName.isNotBlank()

        return UserPreferences(
            userName = savedUserName,
            hasCompletedOnboarding = onboardingDone,
            profilePhotoPath = prefs.getString(KEY_PROFILE_PHOTO_PATH, null)?.takeIf { it.isNotBlank() },
            profilePhotoVersion = prefs.getLong(KEY_PROFILE_PHOTO_VERSION, 0L),
            isPrivacyMode = prefs.getBoolean(KEY_PRIVACY_MODE, false),
            showQuickActions = prefs.getBoolean(KEY_SHOW_QUICK_ACTIONS, false),
            defaultPeriodMode = periodMode,
            lastBackupMillis = lastBackup,
            connectedDriveEmail = prefs.getString(KEY_DRIVE_EMAIL, null)?.takeIf { it.isNotBlank() },
            connectedDriveName = prefs.getString(KEY_DRIVE_NAME, null)?.takeIf { it.isNotBlank() }
        )
    }

    fun setUserName(name: String) {
        val clean = name.trim().take(32)
        prefs.edit().putString(KEY_USER_NAME, clean).apply()
        _preferences.update { it.copy(userName = clean) }
    }

    fun completeOnboarding(name: String) {
        val clean = name.trim().take(32)
        prefs.edit()
            .putString(KEY_USER_NAME, clean)
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .apply()
        _preferences.update {
            it.copy(
                userName = clean,
                hasCompletedOnboarding = true
            )
        }
    }

    fun setProfilePhoto(path: String?) {
        val cleanPath = path?.takeIf { it.isNotBlank() }
        val version = System.currentTimeMillis()
        prefs.edit()
            .putString(KEY_PROFILE_PHOTO_PATH, cleanPath)
            .putLong(KEY_PROFILE_PHOTO_VERSION, version)
            .apply()
        _preferences.update {
            it.copy(
                profilePhotoPath = cleanPath,
                profilePhotoVersion = version
            )
        }
    }

    fun setPrivacyMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PRIVACY_MODE, enabled).apply()
        _preferences.update { it.copy(isPrivacyMode = enabled) }
    }

    fun togglePrivacyMode() {
        setPrivacyMode(!_preferences.value.isPrivacyMode)
    }

    fun setShowQuickActions(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_QUICK_ACTIONS, enabled).apply()
        _preferences.update { it.copy(showQuickActions = enabled) }
    }

    fun setConnectedDriveAccount(email: String?, displayName: String? = null) {
        val cleanEmail = email?.trim()?.takeIf { it.isNotEmpty() }
        val cleanName = displayName?.trim()?.takeIf { it.isNotEmpty() }
        prefs.edit()
            .putString(KEY_DRIVE_EMAIL, cleanEmail)
            .putString(KEY_DRIVE_NAME, cleanName)
            .apply()
        _preferences.update {
            it.copy(
                connectedDriveEmail = cleanEmail,
                connectedDriveName = cleanName
            )
        }
    }

    fun setDefaultPeriodMode(mode: DashboardPeriodMode) {
        prefs.edit().putString(KEY_DEFAULT_PERIOD_MODE, mode.name).apply()
        _preferences.update { it.copy(defaultPeriodMode = mode) }
    }

    fun setLastBackupMillis(millis: Long?) {
        prefs.edit().putLong(KEY_LAST_BACKUP_MILLIS, millis ?: -1L).apply()
        _preferences.update { it.copy(lastBackupMillis = millis) }
    }

    companion object {
        private const val PREFS_NAME = "niteni_user_prefs"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_PROFILE_PHOTO_PATH = "profile_photo_path"
        private const val KEY_PROFILE_PHOTO_VERSION = "profile_photo_version"
        private const val KEY_PRIVACY_MODE = "privacy_mode"
        private const val KEY_SHOW_QUICK_ACTIONS = "show_quick_actions"
        private const val KEY_DEFAULT_PERIOD_MODE = "default_period_mode"
        private const val KEY_LAST_BACKUP_MILLIS = "last_backup_millis"
        private const val KEY_DRIVE_EMAIL = "connected_drive_email"
        private const val KEY_DRIVE_NAME = "connected_drive_name"
    }
}
