package com.elder.perfilapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("prefs")

object TokenStore {
    private val KEY = stringPreferencesKey("jwt")
    suspend fun save(ctx: Context, token: String) {
        ctx.dataStore.edit { it[KEY] = token }
    }
    suspend fun read(ctx: Context): String? {
        return ctx.dataStore.data.map { it[KEY] }.first()
    }
    suspend fun clear(ctx: Context) {
        ctx.dataStore.edit { it.remove(KEY) }
    }
}