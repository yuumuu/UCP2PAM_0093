package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.HewanApiService

/**
 * Kontrak repository katalog hewan untuk operasi CRUD + sinkronisasi data.
 */
interface HewanRepository {
    suspend fun getAllHewan(): Result<List<HewanDto>>
    suspend fun getHewanById(id: Int): Result<HewanDto>
    suspend fun createHewan(request: HewanRequest): Result<HewanDto>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<HewanDto>
    suspend fun deleteHewan(id: Int): Result<String>
}

/**
 * Implementasi [HewanRepository] menggunakan [HewanApiService].
 */
class HewanRepositoryImpl(
    private val hewanApiService: HewanApiService
) : HewanRepository {

    override suspend fun getAllHewan(): Result<List<HewanDto>> = executeApiCall(
        call = { hewanApiService.getAllHewan() },
        mapper = { it.data }
    )

    override suspend fun getHewanById(id: Int): Result<HewanDto> = executeApiCall(
        call = { hewanApiService.getHewanById(id) },
        mapper = { it.data }
    )

    override suspend fun createHewan(request: HewanRequest): Result<HewanDto> = executeApiCall(
        call = { hewanApiService.createHewan(request) },
        mapper = { it.data }
    )

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<HewanDto> = executeApiCall(
        call = { hewanApiService.updateHewan(id, request) },
        mapper = { it.data }
    )

    override suspend fun deleteHewan(id: Int): Result<String> = executeApiCall(
        call = { hewanApiService.deleteHewan(id) },
        mapper = { it.message }
    )
}
