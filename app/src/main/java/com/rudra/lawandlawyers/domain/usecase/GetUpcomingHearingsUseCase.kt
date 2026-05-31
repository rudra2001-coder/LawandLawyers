package com.rudra.lawandlawyers.domain.usecase

import com.rudra.lawandlawyers.data.repository.HearingRepository
import com.rudra.lawandlawyers.domain.model.Hearing
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUpcomingHearingsUseCase @Inject constructor(
    private val hearingRepository: HearingRepository
) {
    operator fun invoke(): Flow<List<Hearing>> = hearingRepository.getAllHearings()
}
