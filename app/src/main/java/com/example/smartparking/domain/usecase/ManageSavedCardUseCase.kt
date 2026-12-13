package com.example.smartparking.domain.usecase

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Manages the resident's saved personal RFID card UID stored locally.
 */
class ManageSavedCardUseCase @Inject constructor(
    private val repository: ParkingRepository
) {
    fun observeSavedCard(): Flow<String?> {
        return repository.observeSavedCardUid()
    }

    suspend fun saveCard(uid: String): Resource<Unit> {
        val normalizedUid = uid.trim()
        if (normalizedUid.isEmpty()) {
            return Resource.Error("Vui lòng nhập mã thẻ trước khi lưu")
        }
        return runCatching {
            repository.saveCardUid(normalizedUid)
            Resource.Success(Unit)
        }.getOrElse { error ->
            Resource.Error(
                message = error.localizedMessage ?: "Không thể lưu mã thẻ",
                throwable = error
            )
        }
    }

    suspend fun clearCard(): Resource<Unit> {
        return runCatching {
            repository.clearSavedCardUid()
            Resource.Success(Unit)
        }.getOrElse { error ->
            Resource.Error(
                message = error.localizedMessage ?: "Không thể xóa mã thẻ đã lưu",
                throwable = error
            )
        }
    }
}
