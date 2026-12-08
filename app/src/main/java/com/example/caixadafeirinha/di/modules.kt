package com.example.caixadafeirinha.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.caixadafeirinha.data.local.AppDatabse
import com.example.caixadafeirinha.data.repository.ExpenseRepositoryImpl
import com.example.caixadafeirinha.data.repository.FeiraRepositoryImpl
import com.example.caixadafeirinha.data.repository.ProducRepositoryImpl
import com.example.caixadafeirinha.data.repository.SaleRepositoryImpl
import com.example.caixadafeirinha.data.repository.SettingsRepositoryImpl
import com.example.caixadafeirinha.data.storage.ImageStorageRepositoryImpl
import com.example.caixadafeirinha.domain.repository.ExpenseRepository
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.repository.ImageStorage
import com.example.caixadafeirinha.domain.repository.ProductRepository
import com.example.caixadafeirinha.domain.repository.SaleRepository
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.jvm.java

private  val Context.settingsDataStore by preferencesDataStore(name =
    "settings ")

@Module
@InstallIn(SingletonComponent::class)
object DataModule{
    @Provides @Singleton
    fun provideDatabase( @ApplicationContext ctx: Context): AppDatabse =
        Room.databaseBuilder(ctx, AppDatabse::class.java,
            "caixa_feirinha.db").build()

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context):
            DataStore<Preferences> =
        ctx.settingsDataStore
}
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule{
    @Binds @Singleton abstract fun feira(impl: FeiraRepositoryImpl):
            FeiraRepository
    @Binds @Singleton abstract fun product(impl: ProducRepositoryImpl):
            ProductRepository
    @Binds @Singleton abstract fun sale(impl: SaleRepositoryImpl):
            SaleRepository
    @Binds @Singleton abstract fun expense(impl: ExpenseRepositoryImpl):
            ExpenseRepository
    @Binds @Singleton abstract fun settings(impl: SettingsRepositoryImpl):
            SettingsRepository
    @Binds @Singleton abstract fun images(impl: ImageStorageRepositoryImpl):
            ImageStorage
}
