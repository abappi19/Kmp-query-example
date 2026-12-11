package com.github.abappi19.kmp_query_example.core.query

import com.russhwolf.settings.Settings
import dev.axonpack.kmpquery.QueryPersistor

// kmp-query stores each persisted query as a JSON string. multiplatform-settings maps to
// SharedPreferences, NSUserDefaults, java Preferences or localStorage depending on the platform.
class SettingsPersistor(private val settings: Settings = Settings()) : QueryPersistor {
    override suspend fun getItem(key: String): String? = settings.getStringOrNull(key)
    override suspend fun setItem(key: String, value: String) = settings.putString(key, value)
    override suspend fun removeItem(key: String) = settings.remove(key)
}
