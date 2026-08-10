package com.andersonps.cashly.di

import com.andersonps.cashly.data.repository.CashlyRepositoryImpl
import com.andersonps.cashly.data.repository.CurrencyRepositoryImpl
import com.andersonps.cashly.data.repository.UserPreferencesRepositoryImpl
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.repository.CurrencyRepository
import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import com.andersonps.cashly.domain.service.NotificationService
import com.andersonps.cashly.presentation.util.NotificationServiceImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCashlyRepository(
        cashlyRepositoryImpl: CashlyRepositoryImpl
    ): CashlyRepository

    @Binds
    @Singleton
    abstract fun bindCurrencyRepository(
        currencyRepositoryImpl: CurrencyRepositoryImpl
    ): CurrencyRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        userPreferencesRepositoryImpl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindNotificationService(
        notificationServiceImpl: NotificationServiceImpl
    ): NotificationService

    companion object {
        @Provides
        fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
    }
}
