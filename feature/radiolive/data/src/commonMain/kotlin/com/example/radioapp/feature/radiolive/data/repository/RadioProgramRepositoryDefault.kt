package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.feature.radiolive.data.remote.GraphQlException
import com.example.radioapp.feature.radiolive.data.remote.RadioFranceApi
import com.example.radioapp.feature.radiolive.data.remote.mapper.toProgram
import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import com.example.radioapp.feature.radiolive.domain.repository.RadioProgramRepository
import kotlinx.coroutines.CancellationException
import org.koin.core.annotation.Singleton
import kotlin.time.Clock

@Singleton(binds = [RadioProgramRepository::class])
internal class RadioProgramRepositoryDefault(
    private val api: RadioFranceApi,
) : RadioProgramRepository {

    override suspend fun currentProgram(radioId: String): Result<RadioProgram?> = try {
        Result.success(api.getRadioLiveShow(radioId)?.toProgram(nowSeconds = Clock.System.now().epochSeconds))
    } catch (e: CancellationException) {
        throw e
    } catch (_: GraphQlException) {
        Result.success(null)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
