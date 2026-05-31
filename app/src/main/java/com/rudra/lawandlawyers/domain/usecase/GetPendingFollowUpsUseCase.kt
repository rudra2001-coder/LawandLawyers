package com.rudra.lawandlawyers.domain.usecase

import com.rudra.lawandlawyers.data.repository.FollowUpRepository
import com.rudra.lawandlawyers.domain.model.FollowUp
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPendingFollowUpsUseCase @Inject constructor(
    private val followUpRepository: FollowUpRepository
) {
    operator fun invoke(): Flow<List<FollowUp>> = followUpRepository.getPendingFollowUps()
}
