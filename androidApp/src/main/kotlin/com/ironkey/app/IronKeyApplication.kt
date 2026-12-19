package com.ironkey.app

import android.app.Application
import com.ironkey.app.di.ironkeyModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class IronKeyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@IronKeyApplication)
            modules(IronKeyModule)
        }
    }
}
