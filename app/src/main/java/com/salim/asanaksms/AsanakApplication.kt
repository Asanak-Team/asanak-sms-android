package com.salim.asanaksms

import android.app.Application
import com.salim.asanaksms.data.local.CredentialsStore
import com.salim.asanaksms.data.repository.AsanakRepository

class AsanakApplication : Application() {
    lateinit var credentialsStore: CredentialsStore
        private set
    lateinit var repository: AsanakRepository
        private set

    override fun onCreate() {
        super.onCreate()
        credentialsStore = CredentialsStore(this)
        repository = AsanakRepository()
    }
}
