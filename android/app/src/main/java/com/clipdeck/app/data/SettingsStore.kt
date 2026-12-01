package com.clipdeck.app.data

import android.content.Context

// SharedPreferences. No DataStore dependency for Phase 3.
class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("clipdeck", Context.MODE_PRIVATE)

    var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    var retention: RetentionPreset
        get() = runCatching { RetentionPreset.valueOf(prefs.getString(KEY_RETENTION, "FOREVER")!!) }
            .getOrDefault(RetentionPreset.FOREVER)
        set(value) = prefs.edit().putString(KEY_RETENTION, value.name).apply()

    var retentionDays: Int
        get() = prefs.getInt(KEY_RETENTION_DAYS, 30)
        set(value) = prefs.edit().putInt(KEY_RETENTION_DAYS, value).apply()

    var retentionCount: Int
        get() = prefs.getInt(KEY_RETENTION_COUNT, 1000)
        set(value) = prefs.edit().putInt(KEY_RETENTION_COUNT, value).apply()

    var excludedPackages: Set<String>
        get() = prefs.getStringSet(KEY_EXCLUDED, emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_EXCLUDED, value).apply()

    var bubbleEnabled: Boolean
        get() = prefs.getBoolean(KEY_BUBBLE, false)
        set(value) = prefs.edit().putBoolean(KEY_BUBBLE, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME, "SYSTEM") ?: "SYSTEM"
        set(value) = prefs.edit().putString(KEY_THEME, value).apply()

    /** ClipDescription timestamp of the last clipboard the app read itself (non-root capture). */
    var lastLocalClipAt: Long
        get() = prefs.getLong(KEY_LAST_LOCAL_CLIP, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_LOCAL_CLIP, value).apply()

    fun asRetention(): Retention = when (retention) {
        RetentionPreset.FOREVER -> Retention.Forever
        RetentionPreset.MAX_AGE -> Retention.MaxAge(retentionDays)
        RetentionPreset.MAX_COUNT -> Retention.MaxCount(retentionCount)
    }

    enum class RetentionPreset { FOREVER, MAX_AGE, MAX_COUNT }

    companion object {
        private const val KEY_ONBOARDING = "onboarding_done"
        private const val KEY_RETENTION = "retention"
        private const val KEY_RETENTION_DAYS = "retention_days"
        private const val KEY_RETENTION_COUNT = "retention_count"
        private const val KEY_EXCLUDED = "excluded_packages"
        private const val KEY_BUBBLE = "bubble_enabled"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LAST_LOCAL_CLIP = "last_local_clip_at"
    }
}
