package com.example.smartparking.di

import com.example.smartparking.data.repository.ParkingRepositoryImpl
import com.example.smartparking.domain.repository.ParkingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindParkingRepository(
        impl: ParkingRepositoryImpl
    ): ParkingRepository
}
