package com.sreeram.tryout.reminder.data.di

import android.content.Context
import com.sreeram.tryout.reminder.data.local.ReminderDao
import com.sreeram.tryout.reminder.data.local.ReminderDatabase
import com.sreeram.tryout.reminder.data.repository.ReminderRepositoryImpl
import com.sreeram.tryout.reminder.domain.repository.ReminderRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@InstallIn(SingletonComponent::class)
@Module
object DataModule {

    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext context: Context): ReminderDatabase{
        return ReminderDatabase.getInstance(context)
    }

    @Provides
    fun provideReminderDao(database: ReminderDatabase): ReminderDao = database.getReminderDao()

    @Provides
    fun provideReminderRepository(reminderDao: ReminderDao): ReminderRepository = ReminderRepositoryImpl(reminderDao)

}