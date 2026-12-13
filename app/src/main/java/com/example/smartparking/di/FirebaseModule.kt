package com.example.smartparking.di

import android.content.Context
import androidx.annotation.Nullable
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    @Nullable
    fun provideFirebaseDatabase(
        @ApplicationContext context: Context
    ): FirebaseDatabase? {
        return runCatching {
            val app = FirebaseApp.getApps(context).firstOrNull()
                ?: FirebaseApp.initializeApp(context)
            app?.let { FirebaseDatabase.getInstance(it) }
        }.getOrNull()
    }
}
