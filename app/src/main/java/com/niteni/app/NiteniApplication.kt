package com.niteni.app

import android.app.Application
import com.niteni.app.data.local.NiteniDatabase
import com.niteni.app.data.preferences.UserPreferencesRepository
import com.niteni.app.data.repository.NiteniRepository

class NiteniApplication : Application() {

    val database: NiteniDatabase by lazy { NiteniDatabase.getInstance(this) }
    val repository: NiteniRepository by lazy { NiteniRepository(database) }
    val userPreferences: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
}
