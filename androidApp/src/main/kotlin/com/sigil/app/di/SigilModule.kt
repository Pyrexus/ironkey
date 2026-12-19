package com.sigil.app.di

import androidx.room.Room
import com.sigil.app.data.db.SigilDatabase
import com.sigil.app.data.prefs.SettingsRepository
import com.sigil.app.data.repository.AccountRepository
import com.sigil.app.security.ClipboardHelper
import com.sigil.app.security.KeystoreCrypto
import com.sigil.app.ui.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val sigilModule = module {
    single { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    single { KeystoreCrypto() }
    single { ClipboardHelper(androidContext(), get()) }
    single {
        Room.databaseBuilder(
            androidContext(),
            SigilDatabase::class.java,
            "sigil_vault.db",
        ).build()
    }
    single { get<SigilDatabase>().accountDao() }
    single { AccountRepository(get(), get()) }
    single { SettingsRepository(androidContext()) }
    viewModel { MainViewModel(get(), get(), get()) }
}
