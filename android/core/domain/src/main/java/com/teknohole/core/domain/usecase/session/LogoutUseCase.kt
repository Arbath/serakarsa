package com.teknohole.core.domain.usecase.session

import com.teknohole.core.common.error.Error
import com.teknohole.core.common.result.Resource
import com.teknohole.core.domain.repository.SessionRepository
import com.teknohole.core.domain.usecase.push.UnregisterPushDeviceUseCase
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
    suspend operator fun invoke(refreshToken: String): Resource<Unit, Error> {
        unregisterPushDeviceUseCase()
        return repository.logout(refreshToken)
    }
}