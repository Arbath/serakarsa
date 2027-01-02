package com.teknohole.serakarsa.core.domain.usecase.session

import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.domain.repository.SessionRepository
import com.teknohole.serakarsa.core.domain.usecase.push.UnregisterPushDeviceUseCase
import javax.inject.Inject

/**
 * Urutan wajib: bersihkan push (butuh auth) **sebelum** [SessionRepository.logout]
 * menghapus token sesi. Pembersihan push bersifat best-effort, jadi hasil logout
 * tidak pernah berubah karena kegagalan FCM/backend push.
 */
class LogoutUseCase @Inject constructor(
    private val repository: SessionRepository,
    private val unregisterPushDeviceUseCase: UnregisterPushDeviceUseCase
) {
    suspend operator fun invoke(refreshToken: String?): Resource<Unit, Error> {
        unregisterPushDeviceUseCase()
        if (refreshToken.isNullOrBlank()) return Resource.Success(Unit)
        return repository.logout(refreshToken)
    }
}