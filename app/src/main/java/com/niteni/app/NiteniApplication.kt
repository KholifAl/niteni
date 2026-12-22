package com.niteni.app

import android.app.Application
import com.niteni.app.data.local.NiteniDatabase
import com.niteni.app.data.preferences.UserPreferencesRepository
import com.niteni.app.data.repository.NiteniRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NiteniApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: NiteniDatabase by lazy { NiteniDatabase.getInstance(this) }
    val repository: NiteniRepository by lazy { NiteniRepository(database) }
    val userPreferences: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.ensureSeeded()
        }
    }
}
