package com.sigil.app

import android.app.Application
import com.sigil.app.di.sigilModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SigilApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SigilApplication)
            modules(sigilModule)
        }
    }
}
