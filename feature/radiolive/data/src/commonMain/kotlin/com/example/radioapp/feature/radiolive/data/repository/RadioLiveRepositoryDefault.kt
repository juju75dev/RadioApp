package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.feature.radiolive.data.remote.RadioFranceApi
import com.example.radioapp.feature.radiolive.data.remote.dto.BrandDto
import com.example.radioapp.feature.radiolive.data.remote.mapper.toRadios
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import kotlinx.coroutines.CancellationException
import org.koin.core.annotation.Singleton

@Singleton(binds = [RadioLiveRepository::class])
internal class RadioLiveRepositoryDefault(
    private val api: RadioFranceApi,
) : RadioLiveRepository {

    override suspend fun getRadios(): Result<List<Radio>> = try {
        Result.success(api.getBrands().flatMap(BrandDto::toRadios))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
