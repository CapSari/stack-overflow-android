package com.dvesari.stackoverflow.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dvesari.stackoverflow.domain.model.ThemeMode
import com.dvesari.stackoverflow.domain.repository.ThemePreferenceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.themeDataStore by preferencesDataStore(name = "settings")
private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")

@Singleton
class ThemePreferenceRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ThemePreferenceRepository {

    override val themeMode: Flow<ThemeMode> = context.themeDataStore.data.map { preferences ->
        preferences[THEME_MODE_KEY]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = mode.name
        }
    }
}
