package com.littlebridge.samplecodebase.core.domain.usecase

import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.domain.model.Post
import com.littlebridge.samplecodebase.core.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow

/**
 * Encapsulates a single unit of business logic. Feature ViewModels depend on
 * use cases rather than repositories directly.
 */
class ObservePostsUseCase(
    private val repository: PostRepository,
) {
    operator fun invoke(): Flow<ApiState<List<Post>>> = repository.observePosts()

    suspend fun refresh(): ApiState<Unit> = repository.refresh()
}
