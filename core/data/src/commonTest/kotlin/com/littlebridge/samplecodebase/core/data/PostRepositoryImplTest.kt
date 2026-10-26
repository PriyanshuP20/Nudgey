package com.littlebridge.samplecodebase.core.data

import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.AppError
import com.littlebridge.samplecodebase.core.data.repository.PostRepositoryImpl
import com.littlebridge.samplecodebase.core.data.source.PostLocalDataSource
import com.littlebridge.samplecodebase.core.data.source.PostRemoteDataSource
import com.littlebridge.samplecodebase.core.domain.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PostRepositoryImplTest {

    private val post = Post(id = 1, userId = 1, title = "Title", body = "Body")

    @Test
    fun refreshPersistsRemotePosts() = runTest {
        val local = FakeLocalDataSource()
        val repository = PostRepositoryImpl(FakeRemoteDataSource(listOf(post)), local)

        val result = repository.refresh()

        assertIs<ApiState.Success<Unit>>(result)
        assertEquals(listOf(post), local.saved)
    }

    @Test
    fun refreshFailureMapsToNetworkError() = runTest {
        val repository = PostRepositoryImpl(
            FakeRemoteDataSource(error = IllegalStateException("boom")),
            FakeLocalDataSource(),
        )

        val result = repository.refresh()

        assertIs<AppError.Network>(assertIs<ApiState.Error>(result).error)
    }

    @Test
    fun observePostsEmitsLocalData() = runTest {
        val local = FakeLocalDataSource().apply { posts.value = listOf(post) }
        val repository = PostRepositoryImpl(FakeRemoteDataSource(emptyList()), local)

        val state = repository.observePosts().first()

        assertEquals(listOf(post), assertIs<ApiState.Success<List<Post>>>(state).data)
    }

    private class FakeRemoteDataSource(
        private val posts: List<Post> = emptyList(),
        private val error: Throwable? = null,
    ) : PostRemoteDataSource {
        override suspend fun getPosts(): List<Post> {
            error?.let { throw it }
            return posts
        }
    }

    private class FakeLocalDataSource : PostLocalDataSource {
        val posts = MutableStateFlow<List<Post>>(emptyList())
        var saved: List<Post>? = null

        override fun observePosts(): Flow<List<Post>> = posts

        override suspend fun savePosts(posts: List<Post>) {
            saved = posts
            this.posts.value = posts
        }

        override suspend fun clear() {
            saved = null
            posts.value = emptyList()
        }
    }
}
