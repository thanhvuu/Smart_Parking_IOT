package com.example.smartparking.data.repository

import com.example.smartparking.core.common.Resource
import com.example.smartparking.data.local.CardPreferencesDataSource
import com.example.smartparking.data.mapper.ParkingMapper
import com.example.smartparking.data.remote.source.FirebaseParkingDataSource
import com.example.smartparking.domain.model.GateDecision
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates remote Firebase Realtime Database state with local DataStore card preferences.
 */
@Singleton
class ParkingRepositoryImpl @Inject constructor(
    private val remoteDataSource: FirebaseParkingDataSource,
    private val localDataSource: CardPreferencesDataSource,
    private val mapper: ParkingMapper
) : ParkingRepository {

    override fun observeParkingSlots(): Flow<Resource<List<ParkingSlot>>> {
        return remoteDataSource.observeParkingSlots().map { resource ->
            when (resource) {
                is Resource.Loading -> Resource.Loading
                is Resource.Error -> resource
                is Resource.Success -> {
                    val mapped = resource.data.mapNotNull(mapper::mapSlot)
                    Resource.Success(mapped)
                }
            }
        }
    }

    override fun observePendingExit(): Flow<Resource<ParkingSession?>> {
        return remoteDataSource.observeCurrentExit().map { resource ->
            when (resource) {
                is Resource.Loading -> Resource.Loading
                is Resource.Error -> resource
                is Resource.Success -> Resource.Success(resource.data?.let(mapper::mapSession))
            }
        }
    }

    override suspend fun processGateDecision(
        uid: String,
        decision: GateDecision,
        clearViolations: Boolean
    ): Resource<Unit> {
        return remoteDataSource.sendGateDecision(
            uid = uid,
            decision = decision,
            clearViolations = clearViolations
        )
    }

    override fun observeVehicleByCard(uid: String): Flow<Resource<ParkingSession?>> {
        val targetUid = uid.trim()
        return remoteDataSource.observeSessions().map { resource ->
            when (resource) {
                is Resource.Loading -> Resource.Loading
                is Resource.Error -> resource
                is Resource.Success -> {
                    val activeSession = resource.data
                        .mapNotNull(mapper::mapSession)
                        .firstOrNull { session ->
                            session.uid.equals(targetUid, ignoreCase = true) && session.isInsideLot
                        }
                    Resource.Success(activeSession)
                }
            }
        }
    }

    override fun observeSavedCardUid(): Flow<String?> {
        return localDataSource.savedCardUid
    }

    override suspend fun saveCardUid(uid: String) {
        localDataSource.saveCardUid(uid)
    }

    override suspend fun clearSavedCardUid() {
        localDataSource.clearCardUid()
    }
}
