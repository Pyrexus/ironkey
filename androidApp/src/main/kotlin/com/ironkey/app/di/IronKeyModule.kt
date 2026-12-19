package com.ironkey.app.di

import androidx.room.Room
import com.ironkey.app.data.db.ironkeyDatabase
import com.ironkey.app.data.prefs.SettingsRepository
import com.ironkey.app.data.repository.AccountRepository
import com.ironkey.app.security.ClipboardHelper
import com.ironkey.app.security.KeystoreCrypto
import com.ironkey.app.ui.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val IronKeyModule = module {
    single { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    single { KeystoreCrypto() }
    single { ClipboardHelper(androidContext(), get()) }
    single {
        Room.databaseBuilder(
            androidContext(),
            IronKeyDatabase::class.java,
            "ironkey_vault.db",
        ).build()
    }
    single { get<IronKeyDatabase>().accountDao() }
    single { AccountRepository(get(), get()) }
    single { SettingsRepository(androidContext()) }
    viewModel { MainViewModel(get(), get(), get()) }
}
