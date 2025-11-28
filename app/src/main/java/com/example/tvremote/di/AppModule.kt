package com.example.tvremote.di

import android.content.Context
import androidx.room.Room
import com.example.tvremote.data.database.TvRemoteDatabase
import com.example.tvremote.data.database.dao.DeviceDao
import com.example.tvremote.data.repository.DeviceRepositoryImpl
import com.example.tvremote.data.repository.IrCodeRepositoryImpl
import com.example.tvremote.domain.repository.DeviceRepository
import com.example.tvremote.domain.repository.IrCodeRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TvRemoteDatabase {
        return Room.databaseBuilder(
            context,
            TvRemoteDatabase::class.java,
            TvRemoteDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideDeviceDao(database: TvRemoteDatabase): DeviceDao {
        return database.deviceDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDeviceRepository(impl: DeviceRepositoryImpl): DeviceRepository

    @Binds
    @Singleton
    abstract fun bindIrCodeRepository(impl: IrCodeRepositoryImpl): IrCodeRepository
}
