package com.littlebridge.nudgey.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.common.AppError
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LoginContent(
        state = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onToggleMode = viewModel::toggleMode,
        onSubmit = viewModel::submit,
        modifier = modifier,
    )
}

@Composable
private fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (state.isSignUp) {
                stringResource(Res.string.auth_create_account)
            } else {
                stringResource(Res.string.auth_welcome)
            },
            style = MaterialTheme.typography.headlineSmall,
        )

        if (state.onDevice) {
            Text(
                text = stringResource(Res.string.auth_on_device_hint),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (state.isSignUp) {
            OutlinedTextField(
                value = state.displayName,
                onValueChange = onDisplayNameChange,
                label = { Text(stringResource(Res.string.auth_name_optional)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            )
        }

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(Res.string.auth_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )

        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(Res.string.auth_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )

        state.error?.let { error ->
            Text(
                text = authErrorText(error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .nudgeyStaticGlass(
                        shape = RoundedCornerShape(12.dp),
                        tintTop = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        tintBottom = MaterialTheme.colorScheme.error.copy(alpha = 0.06f),
                        shadowRadius = 4.dp,
                        sheenAlpha = 0.04f,
                    )
                    .padding(10.dp),
            )
        }

        Button(
            onClick = onSubmit,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    if (state.isSignUp) {
                        stringResource(Res.string.auth_sign_up)
                    } else {
                        stringResource(Res.string.auth_sign_in)
                    },
                )
            }
        }

        TextButton(
            onClick = onToggleMode,
            enabled = !state.isLoading,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Text(
                if (state.isSignUp) {
                    stringResource(Res.string.auth_toggle_sign_in)
                } else {
                    stringResource(Res.string.auth_toggle_sign_up)
                },
            )
        }
    }
}

@Composable
private fun authErrorText(error: AppError): String = when (error) {
    is AuthError.Validation -> stringResource(Res.string.validation_email_password_required)
    is AuthError.InvalidCredentials -> stringResource(Res.string.error_invalid_credentials)
    is AuthError.EmailInUse -> stringResource(Res.string.error_email_in_use)
    is AuthError.WeakPassword -> stringResource(Res.string.error_weak_password)
    is AuthError.UserNotFound -> stringResource(Res.string.error_user_not_found)
    is AuthError.SessionExpired -> stringResource(Res.string.error_session_expired)
    is AuthError.Network -> stringResource(Res.string.error_network)
    is AuthError.Unknown -> stringResource(Res.string.error_generic)
    is AppError.Network -> stringResource(Res.string.error_network)
    is AppError.Storage -> stringResource(Res.string.error_storage)
    is AppError.Serialization -> stringResource(Res.string.error_serialization)
    else -> stringResource(Res.string.error_generic)
}
