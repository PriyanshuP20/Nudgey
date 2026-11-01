package com.littlebridge.nudgey.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.common.AppError
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.SoftCoral
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.auth.resources.Res as AuthRes
import com.littlebridge.nudgey.feature.auth.resources.auth_background
import com.littlebridge.nudgey.feature.auth.resources.google_g
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val CardShape = RoundedCornerShape(28.dp)
private val FieldShape = RoundedCornerShape(17.dp)
private val PillShape = RoundedCornerShape(50)
private val GoogleWhite = Color(0xFFF2F4F1)
private val CardInk = Color(0xFF081A10)

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onRequestGoogleIdToken: suspend () -> String? = { null },
    viewModel: LoginViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    var legalDocument by remember { mutableStateOf<LegalDocument?>(null) }
    var signUpMode by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(AuthRes.drawable.auth_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x8A04150F),
                            Color(0xB304150F),
                            Color(0xE605130E),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(22.dp))
            NudgeyLogo(
                size = 70.dp,
                modifier = Modifier
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = ElectricLime.copy(alpha = 0.30f),
                        spotColor = ElectricLime.copy(alpha = 0.18f),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(20.dp)),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.brand_name),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(Res.string.auth_stay_mindful),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.auth_screen_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.70f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            AuthCard(
                state = uiState,
                signUpMode = signUpMode,
                passwordVisible = passwordVisible,
                onTogglePassword = { passwordVisible = !passwordVisible },
                onNameChange = viewModel::onNameChange,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onSubmit = { viewModel.submit(signUpMode) },
            )
            TextButton(
                onClick = {
                    signUpMode = !signUpMode
                    viewModel.clearError()
                },
                enabled = !uiState.isLoading,
            ) {
                Text(
                    text = stringResource(
                        if (signUpMode) Res.string.auth_toggle_sign_in else Res.string.auth_toggle_sign_up,
                    ),
                    color = ElectricLime,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(20.dp))
            OrDivider()
            Spacer(Modifier.height(16.dp))
            GoogleButton(
                label = stringResource(Res.string.auth_continue_google),
                loading = uiState.action == LoginAction.GOOGLE,
                enabled = !uiState.isLoading,
                onClick = {
                    if (!uiState.isLoading) {
                        scope.launch {
                            val token = try {
                                onRequestGoogleIdToken()
                            } catch (_: Throwable) {
                                viewModel.onGoogleError()
                                null
                            }
                            if (token != null) viewModel.signInWithGoogle(token)
                        }
                    }
                },
            )
            Spacer(Modifier.height(12.dp))
            GuestButton(
                loading = uiState.action == LoginAction.GUEST,
                enabled = !uiState.isLoading,
                onClick = viewModel::continueAsGuest,
            )
            Spacer(Modifier.height(26.dp))
            FeatureRow()
            Spacer(Modifier.height(18.dp))
            LegalFooter(
                onTerms = { legalDocument = LegalDocument.Terms },
                onPrivacy = { legalDocument = LegalDocument.Privacy },
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    legalDocument?.let { document ->
        val title = when (document) {
            LegalDocument.Terms -> stringResource(Res.string.auth_terms_title)
            LegalDocument.Privacy -> stringResource(Res.string.auth_privacy_title)
        }
        val body = when (document) {
            LegalDocument.Terms -> stringResource(Res.string.auth_terms_body)
            LegalDocument.Privacy -> stringResource(Res.string.auth_privacy_body)
        }
        LegalDialog(
            title = title,
            body = body,
            onDismiss = { legalDocument = null },
        )
    }
}

@Composable
private fun AuthCard(
    state: LoginUiState,
    signUpMode: Boolean,
    passwordVisible: Boolean,
    onTogglePassword: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .nudgeyStaticGlass(
                shape = CardShape,
                tintTop = Color(0xE60A2419),
                tintBottom = Color(0xF0051A12),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.04f),
                    ),
                ),
                borderWidth = 1.dp,
                shadowRadius = 24.dp,
                shadowColor = Color.Black.copy(alpha = 0.45f),
                sheenAlpha = 0.10f,
            )
            .padding(16.dp),
    ) {
        val focusManager = LocalFocusManager.current
        val submit = {
            focusManager.clearFocus()
            onSubmit()
        }
        if (signUpMode) {
            AuthField(
                value = state.name,
                onValueChange = onNameChange,
                placeholder = stringResource(Res.string.auth_name),
                leading = {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(10.dp))
        }
        AuthField(
            value = state.email,
            onValueChange = onEmailChange,
            placeholder = stringResource(Res.string.auth_email),
            leading = {
                Icon(
                    imageVector = Icons.Outlined.MailOutline,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
            enabled = !state.isLoading,
        )
        Spacer(Modifier.height(10.dp))
        AuthField(
            value = state.password,
            onValueChange = onPasswordChange,
            placeholder = stringResource(Res.string.auth_password),
            leading = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailing = {
                IconButton(onClick = onTogglePassword, enabled = !state.isLoading) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.Visibility
                        } else {
                            Icons.Outlined.VisibilityOff
                        },
                        contentDescription = stringResource(
                            if (passwordVisible) Res.string.auth_hide_password else Res.string.auth_show_password,
                        ),
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            enabled = !state.isLoading,
        )

        state.error?.let { error ->
            Spacer(Modifier.height(10.dp))
            Text(
                text = authErrorText(error),
                color = SoftCoral,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .nudgeyStaticGlass(
                        shape = RoundedCornerShape(12.dp),
                        tintTop = SoftCoral.copy(alpha = 0.13f),
                        tintBottom = SoftCoral.copy(alpha = 0.05f),
                        sheenAlpha = 0.02f,
                        shadowRadius = 2.dp,
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
        ContinueButton(
            label = stringResource(
                if (signUpMode) Res.string.auth_create_account else Res.string.auth_continue,
            ),
            loading = state.action == LoginAction.EMAIL,
            enabled = !state.isLoading,
            onClick = submit,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(
                if (signUpMode) Res.string.auth_signup_caption else Res.string.auth_auto_account,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.58f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.48f),
            )
        },
        leadingIcon = leading,
        trailingIcon = trailing,
        singleLine = true,
        shape = FieldShape,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.White.copy(alpha = 0.7f),
            focusedContainerColor = Color(0x33133728),
            unfocusedContainerColor = Color(0x24133728),
            disabledContainerColor = Color(0x1A133728),
            cursorColor = ElectricLime,
            focusedBorderColor = ElectricLime.copy(alpha = 0.55f),
            unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
            disabledBorderColor = Color.White.copy(alpha = 0.10f),
            focusedLeadingIconColor = Color.White.copy(alpha = 0.82f),
            unfocusedLeadingIconColor = Color.White.copy(alpha = 0.58f),
            disabledLeadingIconColor = Color.White.copy(alpha = 0.4f),
            focusedTrailingIconColor = Color.White.copy(alpha = 0.82f),
            unfocusedTrailingIconColor = Color.White.copy(alpha = 0.58f),
            disabledTrailingIconColor = Color.White.copy(alpha = 0.4f),
            focusedPlaceholderColor = Color.White.copy(alpha = 0.52f),
            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.48f),
        ),
    )
}

@Composable
private fun ContinueButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ElectricLime,
            contentColor = CardInk,
            disabledContainerColor = ElectricLime.copy(alpha = 0.55f),
            disabledContentColor = CardInk.copy(alpha = 0.65f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(22.dp),
                    color = CardInk,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun GoogleButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = GoogleWhite,
            contentColor = Color(0xFF111A14),
            disabledContainerColor = GoogleWhite.copy(alpha = 0.65f),
            disabledContentColor = Color(0xFF111A14).copy(alpha = 0.6f),
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .height(56.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color(0xFF111A14),
                strokeWidth = 2.dp,
            )
        } else {
            Image(
                painter = painterResource(AuthRes.drawable.google_g),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun GuestButton(
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.055f),
            contentColor = Color.White,
            disabledContainerColor = Color.White.copy(alpha = 0.035f),
            disabledContentColor = Color.White.copy(alpha = 0.55f),
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .height(56.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = ElectricLime,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = ElectricLime,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(Res.string.auth_continue_guest),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color.White.copy(alpha = 0.15f),
        )
        Text(
            text = stringResource(Res.string.auth_or),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = Color.White.copy(alpha = 0.55f),
            modifier = Modifier.padding(horizontal = 14.dp),
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color.White.copy(alpha = 0.15f),
        )
    }
}

@Composable
private fun FeatureRow() {
    Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 430.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FeatureItem(
            icon = Icons.Outlined.CloudQueue,
            title = stringResource(Res.string.auth_progress_synced),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(32.dp)
                .background(Color.White.copy(alpha = 0.14f)),
        )
        FeatureItem(
            icon = Icons.Outlined.PhoneAndroid,
            title = stringResource(Res.string.auth_across_devices),
        )
    }
}

@Composable
private fun FeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ElectricLime,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp),
            color = Color.White.copy(alpha = 0.82f),
            modifier = Modifier.widthIn(max = 120.dp),
        )
    }
}

@Composable
private fun LegalFooter(
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(Res.string.auth_legal_prefix),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.55f),
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.Center) {
            Text(
                text = stringResource(Res.string.auth_terms),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onTerms),
            )
            Text(
                text = " and ",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.55f),
            )
            Text(
                text = stringResource(Res.string.auth_privacy) + ".",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onPrivacy),
            )
        }
    }
}

@Composable
private fun LegalDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(24.dp),
                    tintTop = Color(0xF20A2419),
                    tintBottom = Color(0xF2051A12),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.05f),
                        ),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = 0.08f,
                )
                .padding(20.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(16.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.textButtonColors(contentColor = ElectricLime),
            ) {
                Text(stringResource(Res.string.auth_close))
            }
        }
    }
}

private enum class LegalDocument { Terms, Privacy }

@Composable
private fun authErrorText(error: AppError): String = when (error) {
    is AuthError.Validation -> stringResource(Res.string.validation_email_password_required)
    is AuthError.InvalidCredentials -> stringResource(Res.string.error_invalid_credentials)
    is AuthError.EmailInUse -> stringResource(Res.string.error_email_in_use)
    is AuthError.DifferentSignInMethod -> stringResource(Res.string.error_different_sign_in_method)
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


@Composable
fun GuestUpgradeScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onUpgraded: () -> Unit,
    onRequestGoogleIdToken: suspend () -> String? = { null },
    viewModel: LoginViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var signInMode by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var legalDocument by remember { mutableStateOf<LegalDocument?>(null) }
    var showEmailChoice by remember { mutableStateOf(false) }
    var showGoogleChoice by remember { mutableStateOf(false) }
    var showCollision by remember { mutableStateOf(false) }
    var pendingGoogleToken by remember { mutableStateOf<String?>(null) }

    var readyForCompletion by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.resetCompletion()
        readyForCompletion = true
        println("NudgeyAuth: guest upgrade opened")
    }
    LaunchedEffect(uiState.completed, readyForCompletion) {
        if (readyForCompletion && uiState.completed) {
            println("NudgeyAuth: guest upgrade completed")
            onUpgraded()
        }
    }
    LaunchedEffect(uiState.linkCollision) {
        if (uiState.linkCollision) showCollision = true
    }

    fun requestGoogle(signIn: Boolean) {
        if (uiState.isLoading) return
        scope.launch {
            val token = try {
                onRequestGoogleIdToken()
            } catch (_: Throwable) {
                viewModel.onGoogleError()
                null
            }
            if (token != null) {
                pendingGoogleToken = token
                if (signIn) {
                    showGoogleChoice = true
                } else {
                    viewModel.linkWithGoogle(token)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(AuthRes.drawable.auth_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x8A04150F), Color(0xB304150F), Color(0xE605130E)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(Res.string.auth_back),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            NudgeyLogo(
                size = 64.dp,
                modifier = Modifier
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = ElectricLime.copy(alpha = 0.28f),
                        spotColor = ElectricLime.copy(alpha = 0.16f),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(18.dp)),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.brand_name),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(Res.string.auth_guest_upgrade_title),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.auth_guest_upgrade_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.70f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))

            if (signInMode) {
                Text(
                    text = stringResource(Res.string.auth_guest_signin_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftCoral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 430.dp)
                        .nudgeyStaticGlass(
                            shape = RoundedCornerShape(16.dp),
                            tintTop = SoftCoral.copy(alpha = 0.14f),
                            tintBottom = SoftCoral.copy(alpha = 0.05f),
                            sheenAlpha = 0.02f,
                            shadowRadius = 4.dp,
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.auth_guest_google_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.60f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 430.dp)
                        .padding(horizontal = 4.dp),
                )
                Spacer(Modifier.height(12.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp)
                    .nudgeyStaticGlass(
                        shape = CardShape,
                        tintTop = Color(0xE60A2419),
                        tintBottom = Color(0xF0051A12),
                        borderBrush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.04f)),
                        ),
                        borderWidth = 1.dp,
                        shadowRadius = 24.dp,
                        shadowColor = Color.Black.copy(alpha = 0.45f),
                        sheenAlpha = 0.10f,
                    )
                    .padding(16.dp),
            ) {
                val focusManager = LocalFocusManager.current
                val submit = {
                    focusManager.clearFocus()
                    pendingGoogleToken = null
                    if (signInMode) {
                        if (uiState.email.isBlank() || uiState.password.isBlank()) {
                            viewModel.signInExisting()
                        } else {
                            showEmailChoice = true
                        }
                    } else {
                        viewModel.createLinkedAccount()
                    }
                }
                if (!signInMode) {
                    AuthField(
                        value = uiState.name,
                        onValueChange = viewModel::onNameChange,
                        placeholder = stringResource(Res.string.auth_name),
                        leading = {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                        ),
                        enabled = !uiState.isLoading,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                AuthField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = stringResource(Res.string.auth_email),
                    leading = {
                        Icon(
                            imageVector = Icons.Outlined.MailOutline,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                    enabled = !uiState.isLoading,
                )
                Spacer(Modifier.height(10.dp))
                AuthField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = stringResource(Res.string.auth_password),
                    leading = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailing = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = !uiState.isLoading) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Outlined.Visibility
                                } else {
                                    Icons.Outlined.VisibilityOff
                                },
                                contentDescription = stringResource(
                                    if (passwordVisible) Res.string.auth_hide_password else Res.string.auth_show_password,
                                ),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    enabled = !uiState.isLoading,
                )

                uiState.error?.let { error ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = authErrorText(error),
                        color = SoftCoral,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .nudgeyStaticGlass(
                                shape = RoundedCornerShape(12.dp),
                                tintTop = SoftCoral.copy(alpha = 0.13f),
                                tintBottom = SoftCoral.copy(alpha = 0.05f),
                                sheenAlpha = 0.02f,
                                shadowRadius = 2.dp,
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                Spacer(Modifier.height(16.dp))
                ContinueButton(
                    label = stringResource(
                        if (signInMode) Res.string.auth_sign_in else Res.string.auth_create_account,
                    ),
                    loading = uiState.action == LoginAction.EMAIL,
                    enabled = !uiState.isLoading,
                    onClick = submit,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        if (signInMode) {
                            Res.string.auth_guest_signin_caption
                        } else {
                            Res.string.auth_guest_create_caption
                        },
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.58f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            TextButton(
                onClick = {
                    signInMode = !signInMode
                    pendingGoogleToken = null
                    viewModel.clearError()
                    viewModel.clearLinkCollision()
                },
                enabled = !uiState.isLoading,
            ) {
                Text(
                    text = stringResource(
                        if (signInMode) Res.string.auth_create_new_instead else Res.string.auth_sign_in_existing,
                    ),
                    color = ElectricLime,
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(Modifier.height(4.dp))
            OrDivider()
            Spacer(Modifier.height(16.dp))
            GoogleButton(
                label = stringResource(
                    if (signInMode) Res.string.auth_guest_google_signin else Res.string.auth_continue_google,
                ),
                loading = uiState.action == LoginAction.GOOGLE,
                enabled = !uiState.isLoading,
                onClick = { requestGoogle(signInMode) },
            )
            Spacer(Modifier.height(24.dp))
            FeatureRow()
            Spacer(Modifier.height(18.dp))
            LegalFooter(
                onTerms = { legalDocument = LegalDocument.Terms },
                onPrivacy = { legalDocument = LegalDocument.Privacy },
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showEmailChoice) {
        GuestProgressChoiceDialog(
            guestProgress = uiState.guestProgress,
            accountEmail = uiState.email.trim(),
            onBringGuestProgress = {
                showEmailChoice = false
                viewModel.signInExisting(GuestProgressPolicy.MERGE)
            },
            onKeepAccountProgress = {
                showEmailChoice = false
                viewModel.signInExisting(GuestProgressPolicy.DISCARD)
            },
            onCancel = { showEmailChoice = false },
        )
    }

    if (showGoogleChoice) {
        GuestProgressChoiceDialog(
            guestProgress = uiState.guestProgress,
            accountEmail = "",
            onBringGuestProgress = {
                showGoogleChoice = false
                pendingGoogleToken?.let {
                    viewModel.signInWithGoogle(it, GuestProgressPolicy.MERGE)
                }
            },
            onKeepAccountProgress = {
                showGoogleChoice = false
                pendingGoogleToken?.let {
                    viewModel.signInWithGoogle(it, GuestProgressPolicy.DISCARD)
                }
            },
            onCancel = {
                showGoogleChoice = false
                pendingGoogleToken = null
            },
        )
    }

    if (showCollision) {
        GuestConfirmDialog(
            title = stringResource(Res.string.auth_guest_collision_title),
            body = stringResource(Res.string.auth_guest_collision_body),
            confirmLabel = stringResource(Res.string.auth_guest_collision_action),
            destructive = false,
            secondaryLabel = if (pendingGoogleToken == null) {
                stringResource(Res.string.auth_use_google)
            } else {
                null
            },
            onSecondary = if (pendingGoogleToken == null) {
                {
                    showCollision = false
                    viewModel.clearLinkCollision()
                    requestGoogle(signIn = true)
                }
            } else {
                null
            },
            onConfirm = {
                showCollision = false
                viewModel.clearLinkCollision()
                if (pendingGoogleToken != null) {
                    showGoogleChoice = true
                } else {
                    signInMode = true
                    showEmailChoice = true
                }
            },
            onCancel = {
                showCollision = false
                pendingGoogleToken = null
                viewModel.clearLinkCollision()
            },
        )
    }

    legalDocument?.let { document ->
        val title = when (document) {
            LegalDocument.Terms -> stringResource(Res.string.auth_terms_title)
            LegalDocument.Privacy -> stringResource(Res.string.auth_privacy_title)
        }
        val body = when (document) {
            LegalDocument.Terms -> stringResource(Res.string.auth_terms_body)
            LegalDocument.Privacy -> stringResource(Res.string.auth_privacy_body)
        }
        LegalDialog(title = title, body = body, onDismiss = { legalDocument = null })
    }
}

@Composable
private fun GuestProgressChoiceDialog(
    guestProgress: LocalProgressSummary?,
    accountEmail: String,
    onBringGuestProgress: () -> Unit,
    onKeepAccountProgress: () -> Unit,
    onCancel: () -> Unit,
) {
    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(24.dp),
                    tintTop = Color(0xF20A2419),
                    tintBottom = Color(0xF2051A12),
                    borderBrush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f)),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = 0.08f,
                )
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(Res.string.auth_guest_signin_confirm_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.auth_guest_signin_confirm_body),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(14.dp))
            GuestProgressGist(
                summary = guestProgress,
                accountEmail = accountEmail,
            )
            Spacer(Modifier.height(16.dp))
            GuestProgressOption(
                title = stringResource(Res.string.auth_guest_choice_bring),
                description = stringResource(Res.string.auth_guest_choice_bring_desc),
                accent = ElectricLime,
                onClick = onBringGuestProgress,
            )
            Spacer(Modifier.height(10.dp))
            GuestProgressOption(
                title = stringResource(Res.string.auth_guest_choice_keep),
                description = stringResource(Res.string.auth_guest_choice_keep_desc),
                accent = SoftCoral,
                onClick = onKeepAccountProgress,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.75f)),
            ) {
                Text(stringResource(Res.string.auth_cancel))
            }
        }
    }
}

@Composable
private fun GuestProgressGist(
    summary: LocalProgressSummary?,
    accountEmail: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.BarChart,
                contentDescription = null,
                tint = ElectricLime,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.auth_guest_progress_guest_label),
                style = MaterialTheme.typography.labelMedium,
                color = ElectricLime,
            )
        }
        Spacer(Modifier.height(5.dp))
        if (summary == null) {
            Text(
                text = stringResource(Res.string.auth_guest_progress_loading),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.65f),
            )
        } else if (summary.focusSessions == 0 && summary.activities == 0) {
            Text(
                text = stringResource(Res.string.auth_guest_progress_empty),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.65f),
            )
        } else {
            Text(
                text = pluralStringResource(
                    Res.plurals.auth_guest_progress_sessions,
                    summary.focusSessions,
                    summary.focusSessions,
                ) + " · " + stringResource(Res.string.focus_minutes_value, summary.focusMinutes),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = pluralStringResource(
                    Res.plurals.focus_streak_value,
                    summary.currentStreakDays,
                    summary.currentStreakDays,
                ) + " streak · " + pluralStringResource(
                    Res.plurals.activity_result_count,
                    summary.activities,
                    summary.activities,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.62f),
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.auth_guest_progress_account_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.62f),
                )
                if (accountEmail.isNotBlank()) {
                    Text(
                        text = accountEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = stringResource(Res.string.auth_guest_progress_account_safe),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.62f),
                )
            }
        }
    }
}

@Composable
private fun GuestProgressOption(
    title: String,
    description: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.68f),
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun GuestConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(24.dp),
                    tintTop = Color(0xF20A2419),
                    tintBottom = Color(0xF2051A12),
                    borderBrush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f)),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = 0.08f,
                )
                .padding(20.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onConfirm,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (destructive) SoftCoral else ElectricLime,
                    contentColor = ForestNight,
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
            if (secondaryLabel != null && onSecondary != null) {
                TextButton(
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = ElectricLime),
                ) {
                    Text(secondaryLabel, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
            }
            TextButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.75f)),
            ) {
                Text(stringResource(Res.string.auth_cancel))
            }
        }
    }
}
