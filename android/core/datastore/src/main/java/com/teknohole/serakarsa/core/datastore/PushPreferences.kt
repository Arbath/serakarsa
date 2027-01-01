package com.teknohole.serakarsa.core.datastore

/**
 * Status sinkronisasi push lokal. Dipakai untuk membuat sinkronisasi idempotent
 * dan untuk mengulang langkah yang gagal saat backend belum tersedia.
 */
interface PushPreferences {
    suspend fun getToken(): String?
    suspend fun saveToken(token: String?)

    /** Nilai [token] yang sudah diterima server lewat endpoint register device. */
    suspend fun getRegisteredToken(): String?
    suspend fun saveRegisteredToken(token: String?)

    /** device_id hasil registrasi; dibutuhkan endpoint unregister. */
    suspend fun getRegisteredDeviceId(): String?
    suspend fun saveRegisteredDeviceId(deviceId: String?)

    /** User id yang token-nya sudah terdaftar di server. */
    suspend fun getRegisteredUserId(): String?
    suspend fun saveRegisteredUserId(userId: String?)

    suspend fun getSubscribedTopics(): Set<String>
    suspend fun saveSubscribedTopics(topics: Set<String>)

    suspend fun isPending(): Boolean
    suspend fun setPending(pending: Boolean)

    /** Flag izin POST_NOTIFICATIONS sudah pernah diminta agar tidak berulang. */
    suspend fun isPermissionRequested(): Boolean
    suspend fun setPermissionRequested(requested: Boolean)

    /** Hapus seluruh state push (dipanggil saat logout). */
    suspend fun clear()
}