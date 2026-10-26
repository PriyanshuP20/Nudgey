package com.littlebridge.samplecodebase.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.AppError
import com.littlebridge.samplecodebase.core.designsystem.component.EmptyState
import com.littlebridge.samplecodebase.core.designsystem.component.ErrorState
import com.littlebridge.samplecodebase.core.designsystem.component.LoadingState
import com.littlebridge.samplecodebase.core.domain.model.Post
import com.littlebridge.samplecodebase.localization.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        state = uiState,
        onRefresh = viewModel::refresh,
        onSendNotification = viewModel::sendSampleNotification,
        onLogEvent = viewModel::logDemoEvent,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    state: ApiState<List<Post>>,
    onRefresh: () -> Unit,
    onSendNotification: () -> Unit,
    onLogEvent: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.home_title)) },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(Res.string.home_refresh),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            ShowcaseCard(
                count = state.dataOrNull()?.size ?: 0,
                onRefresh = onRefresh,
                onSendNotification = onSendNotification,
                onLogEvent = onLogEvent,
                onOpenSettings = onOpenSettings,
            )
            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    ApiState.Idle, ApiState.Loading -> LoadingState()
                    is ApiState.Error -> ErrorState(
                        message = state.error.localizedMessage(),
                        onRetry = onRefresh,
                    )
                    is ApiState.Success -> {
                        if (state.data.isEmpty()) {
                            EmptyState(message = stringResource(Res.string.home_empty))
                        } else {
                            PostList(posts = state.data)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppError.localizedMessage(): String = when (this) {
    is AppError.Network -> stringResource(Res.string.error_network)
    is AppError.Storage -> stringResource(Res.string.error_storage)
    is AppError.Serialization -> stringResource(Res.string.error_serialization)
    else -> stringResource(Res.string.error_generic)
}

@Composable
private fun ShowcaseCard(
    count: Int,
    onRefresh: () -> Unit,
    onSendNotification: () -> Unit,
    onLogEvent: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(Res.string.home_showcase_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.home_showcase_pipeline),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = pluralStringResource(Res.plurals.home_loaded_count, count, count),
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRefresh, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.home_action_refresh))
                }
                OutlinedButton(onClick = onSendNotification, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.home_action_notify))
                }
            }
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onLogEvent, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.home_action_log_event))
                }
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.home_action_settings))
                }
            }
        }
    }
}

@Composable
private fun PostList(posts: List<Post>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(posts, key = { it.id }) { post ->
            PostCard(post)
        }
    }
}

@Composable
private fun PostCard(post: Post) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
