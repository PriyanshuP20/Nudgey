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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.outlined.Spa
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.common.AppError
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.common.AppLog
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.validation.ValidationError
import com.littlebridge.nudgey.core.common.UrlOpener
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlobalStatusBanner
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.feature.auth.resources.Res as AuthRes
import com.littlebridge.nudgey.feature.auth.resources.auth_background
import com.littlebridge.nudgey.feature.auth.resources.google_g
import com.littlebridge.nudgey.localization.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/** A dismissed or stalled Google sheet should never leave the form spinning. */
private const val GOOGLE_PROMPT_TIMEOUT_MS = 90_000L

internal sealed interface GoogleTokenResult {
    data class Token(val value: String) : GoogleTokenResult
    object Cancelled : GoogleTokenResult
    object Error : GoogleTokenResult
}

/** A timeout is an error, never a user cancellation; real cancellation stays distinct. */
internal suspend fun requestGoogleToken(
    onRequestGoogleIdToken: suspend () -> String?,
    onError: () -> Unit,
    timeoutMs: Long = GOOGLE_PROMPT_TIMEOUT_MS,
): GoogleTokenResult = try {
    withTimeout(timeoutMs) {
        val token = onRequestGoogleIdToken()
        if (token != null) GoogleTokenResult.Token(token) else GoogleTokenResult.Cancelled
    }
} catch (_: TimeoutCancellationException) {
    onError()
    GoogleTokenResult.Error
} catch (e: CancellationException) {
    throw e
} catch (_: Throwable) {
    onError()
    GoogleTokenResult.Error
}

private val CardShape = RoundedCornerShape(NudgeyRadius.XXLarge)
private val FieldShape = RoundedCornerShape(17.dp)
private val PillShape = NudgeyRadius.PillShape
private val GoogleWhite = Color(0xFFF2F4F1) // theme-allow: Google-branded button surface
private val GoogleInk = Color(0xFF111A14) // theme-allow: Google-branded button ink

/** Shared Google token acquisition: timeout and error/cancel handling for both auth screens. */
@Composable
private fun rememberGoogleTokenRequester(
    viewModel: LoginViewModel,
    onRequestGoogleIdToken: suspend () -> String?,
): suspend () -> GoogleTokenResult = remember(viewModel, onRequestGoogleIdToken) {
    { requestGoogleToken(onRequestGoogleIdToken, viewModel::onGoogleError) }
}

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onRequestGoogleIdToken: suspend () -> String? = { null },
    viewModel: LoginViewModel = koinViewModel(),
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    var signUpMode by remember { mutableStateOf(false) }
    val requestGoogleToken = rememberGoogleTokenRequester(viewModel, onRequestGoogleIdToken)

    Box(modifier = modifier.fillMaxSize().testTag("login_screen")) {
        if (theme.id.isFire) {
            // Emberlands sits behind the glass form; the light scrim keeps the
            // header copy and error rows readable without flattening the scene.
            EmberlandsScene(
                variant = EmberlandsSceneVariant.LOGIN,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.screenOverlayTop.copy(alpha = 0.32f),
                                palette.screenOverlayMid.copy(alpha = 0.52f),
                                palette.screenOverlayBottom.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )
        } else {
            when (
                val backdrop = themedBackdrop(
                    BackdropSlot.LOGIN,
                    painterResource(AuthRes.drawable.auth_background),
                )
            ) {
                is ThemedBackdrop.Artwork -> {
                    Image(
                        painter = backdrop.painter,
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
                                        palette.screenOverlayTop,
                                        palette.screenOverlayMid,
                                        palette.screenOverlayBottom,
                                    ),
                                ),
                            ),
                    )
                }

                is ThemedBackdrop.Gradient -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(backdrop.colors)),
                    )
                }
            }
        }

        AuthFormColumn(
            beforeHeader = {
                // Unauthenticated screens have no shell top bar; the authenticated
                // shell renders this banner itself, so do not duplicate it there.
                NudgeyGlobalStatusBanner(
                    modifier = Modifier.padding(bottom = NudgeySpacing.Small),
                )
            },
            header = {
                Spacer(Modifier.height(22.dp))
                NudgeyLogo(
                    size = 70.dp,
                    modifier = Modifier
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(NudgeyRadius.Large),
                            ambientColor = palette.accent.copy(alpha = 0.30f),
                            spotColor = palette.accent.copy(alpha = 0.18f),
                        )
                        .border(1.dp, palette.glassBorderTop, RoundedCornerShape(NudgeyRadius.Large)),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.brand_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textHigh,
                )
                Spacer(Modifier.height(22.dp))
                Text(
                    text = stringResource(Res.string.auth_stay_mindful),
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.textHigh,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.auth_screen_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
            },
            card = {
                AuthCard(
                    state = uiState,
                    showNameField = signUpMode,
                    passwordVisible = passwordVisible,
                    onTogglePassword = { passwordVisible = !passwordVisible },
                    onNameChange = viewModel::onNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    continueLabel = stringResource(
                        if (signUpMode) Res.string.auth_create_account else Res.string.auth_sign_in,
                    ),
                    caption = stringResource(
                        if (signUpMode) Res.string.auth_signup_caption else Res.string.auth_signin_caption,
                    ),
                    onForgotPassword = viewModel::requestPasswordReset,
                    onSubmit = { viewModel.submit(signUpMode) },
                )
            },
            toggleLabel = stringResource(
                if (signUpMode) Res.string.auth_toggle_sign_in else Res.string.auth_toggle_sign_up,
            ),
            onToggle = {
                signUpMode = !signUpMode
                viewModel.clearError()
            },
            toggleEnabled = !uiState.isLoading,
            dividerTopSpacing = 20.dp,
            googleLabel = stringResource(Res.string.auth_continue_google),
            googleLoading = uiState.action == LoginAction.GOOGLE,
            googleEnabled = !uiState.isLoading,
            onGoogleClick = {
                if (viewModel.beginGooglePrompt()) {
                    scope.launch {
                        when (val result = requestGoogleToken()) {
                            is GoogleTokenResult.Token -> viewModel.signInWithGoogle(result.value)
                            GoogleTokenResult.Cancelled -> viewModel.onGoogleCancelled()
                            GoogleTokenResult.Error -> Unit // Error already surfaced by the requester.
                        }
                    }
                }
            },
            betweenGoogleAndFeatures = {
                Spacer(Modifier.height(12.dp))
                GuestButton(
                    loading = uiState.action == LoginAction.GUEST,
                    enabled = !uiState.isLoading,
                    onClick = viewModel::continueAsGuest,
                )
                Spacer(Modifier.height(26.dp))
            },
        )
    }

    if (uiState.googleLinkRequired) {
        GoogleLinkDialog(
            email = uiState.email,
            password = uiState.password,
            loading = uiState.isLoading,
            error = uiState.error,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirm = viewModel::connectGoogleToPasswordAccount,
            onCancel = viewModel::cancelGoogleLink,
        )
    }
}

@Composable
private fun AuthCard(
    state: LoginUiState,
    showNameField: Boolean,
    passwordVisible: Boolean,
    onTogglePassword: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    continueLabel: String,
    caption: String,
    onForgotPassword: (() -> Unit)? = null,
    onSubmit: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .nudgeyStaticGlass(
                shape = CardShape,
                tintTop = palette.glassTintTop,
                tintBottom = palette.glassTintBottom,
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop,
                        palette.glassBorderBottom,
                    ),
                ),
                borderWidth = 1.dp,
                shadowRadius = 24.dp,
                shadowColor = Color.Black.copy(alpha = 0.45f),
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.Large),
    ) {
        val focusManager = LocalFocusManager.current
        val submit = {
            focusManager.clearFocus()
            onSubmit()
        }
        if (showNameField) {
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
                error = when (state.nameError) {
                    ValidationError.BLANK -> stringResource(Res.string.validation_name_required)
                    ValidationError.TOO_LONG -> stringResource(Res.string.validation_name_long)
                    else -> null
                },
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
            error = when (state.emailError) {
                ValidationError.BLANK -> stringResource(Res.string.validation_email_required)
                ValidationError.INVALID_EMAIL -> stringResource(Res.string.validation_email_invalid)
                else -> null
            },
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
            error = when (state.passwordError) {
                ValidationError.BLANK -> stringResource(Res.string.validation_password_required)
                ValidationError.WEAK_PASSWORD -> stringResource(Res.string.validation_password_short)
                else -> null
            },
        )

        if (!showNameField && onForgotPassword != null) {
            TextButton(
                onClick = onForgotPassword,
                enabled = !state.isLoading,
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("auth_forgot_password"),
            ) {
                Text(
                    text = stringResource(Res.string.auth_forgot_password),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                )
            }
        }

        state.error?.let { error ->
            Spacer(Modifier.height(10.dp))
            val message = authErrorText(error)
            // Field errors already announce themselves; keep only one live region active.
            val hasFieldErrors = (showNameField && state.nameError != null) ||
                state.emailError != null ||
                state.passwordError != null
            Text(
                text = message,
                color = palette.danger,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = message
                        if (!hasFieldErrors) {
                            liveRegion = LiveRegionMode.Polite
                        }
                    }
                    .nudgeyStaticGlass(
                        shape = RoundedCornerShape(NudgeyRadius.Small),
                        tintTop = palette.danger.copy(alpha = 0.13f),
                        tintBottom = palette.danger.copy(alpha = 0.05f),
                        sheenAlpha = palette.glassSheen.alpha,
                        shadowRadius = 2.dp,
                    )
                    .padding(horizontal = NudgeySpacing.Medium, vertical = NudgeySpacing.Small),
            )
        }

        Spacer(Modifier.height(16.dp))
        ContinueButton(
            label = continueLabel,
            loading = state.action == LoginAction.EMAIL,
            enabled = !state.isLoading,
            onClick = submit,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textLow,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.resetSent) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.auth_reset_sent),
                style = MaterialTheme.typography.bodySmall,
                color = palette.accentInk,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_reset_sent")
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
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
    error: String? = null,
) {
    val palette = nudgeyTheme().palette
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        isError = error != null,
        supportingText = if (error != null) {
            {
                Text(
                    text = error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        } else {
            null
        },
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textFaint,
            )
        },
        leadingIcon = leading,
        trailingIcon = trailing,
        singleLine = true,
        shape = FieldShape,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textHigh),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.textHigh,
            unfocusedTextColor = palette.textHigh,
            disabledTextColor = palette.textMid,
            focusedContainerColor = palette.glassTintTop.copy(alpha = 0.20f),
            unfocusedContainerColor = palette.glassTintTop.copy(alpha = 0.14f),
            disabledContainerColor = palette.glassTintTop.copy(alpha = 0.10f),
            cursorColor = palette.accent,
            focusedBorderColor = palette.accent.copy(alpha = 0.55f),
            unfocusedBorderColor = palette.controlBorder,
            disabledBorderColor = palette.glassBorderBottom,
            errorBorderColor = MaterialTheme.colorScheme.error,
            errorContainerColor = palette.glassTintTop.copy(alpha = 0.20f),
            focusedLeadingIconColor = palette.textHigh,
            unfocusedLeadingIconColor = palette.textLow,
            disabledLeadingIconColor = palette.textFaint,
            focusedTrailingIconColor = palette.textHigh,
            unfocusedTrailingIconColor = palette.textLow,
            disabledTrailingIconColor = palette.textFaint,
            focusedPlaceholderColor = palette.textLow,
            unfocusedPlaceholderColor = palette.textLow,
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
    val palette = nudgeyTheme().palette
    val actionBrush = Brush.horizontalGradient(
        if (enabled) {
            palette.actionGradient
        } else {
            palette.actionGradient.map { it.copy(alpha = 0.55f) }
        },
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(PillShape)
            .background(actionBrush),
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = palette.onAccent,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = palette.onAccent.copy(alpha = 0.65f),
            ),
            contentPadding = PaddingValues(horizontal = NudgeySpacing.XLarge),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxWidth()) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(22.dp),
                        color = palette.onAccent,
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
}

@Composable
private fun GoogleButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = GoogleWhite,
            contentColor = GoogleInk,
            disabledContainerColor = GoogleWhite.copy(alpha = 0.65f),
            disabledContentColor = GoogleInk.copy(alpha = 0.6f),
        ),
        border = BorderStroke(1.dp, GoogleWhite.copy(alpha = 0.65f)),
        contentPadding = PaddingValues(horizontal = NudgeySpacing.XLarge),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .height(56.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = GoogleInk,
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
    val palette = nudgeyTheme().palette
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.glassBorderBottom.copy(alpha = 0.055f),
            contentColor = palette.textHigh,
            disabledContainerColor = palette.glassBorderBottom.copy(alpha = 0.035f),
            disabledContentColor = palette.textLow,
        ),
        border = BorderStroke(1.dp, palette.glassBorderTop),
        contentPadding = PaddingValues(horizontal = NudgeySpacing.XLarge),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .height(56.dp)
            .testTag("auth_guest_button"),
    ) {
        if (loading) {
            NudgeyCircularLoader(
                size = 20.dp,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = palette.accent,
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
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = palette.glassBorderTop,
        )
        Text(
            text = stringResource(Res.string.auth_or),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = palette.textLow,
            modifier = Modifier.padding(horizontal = NudgeySpacing.Large),
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = palette.glassBorderTop,
        )
    }
}

@Composable
private fun FeatureRow() {
    val palette = nudgeyTheme().palette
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
                .background(palette.glassBorderTop),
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
    val palette = nudgeyTheme().palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp),
            color = palette.textHigh,
            modifier = Modifier.widthIn(max = 120.dp),
        )
    }
}

@Composable
private fun LegalFooter(
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(Res.string.auth_legal_prefix),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall, Alignment.CenterHorizontally)) {
            Text(
                text = stringResource(Res.string.auth_terms),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textHigh,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onTerms),
            )
            Text(
                text = stringResource(Res.string.auth_legal_and),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
            )
            Text(
                text = stringResource(Res.string.auth_privacy) + ".",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textHigh,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onPrivacy),
            )
        }
    }
}

@Composable
private fun authErrorText(error: AppError): String = when (error) {
    is AuthError.Validation -> stringResource(Res.string.validation_email_password_required)
    is AuthError.InvalidCredentials -> stringResource(Res.string.error_invalid_credentials)
    is AuthError.EmailInUse -> stringResource(Res.string.error_email_in_use)
    is AuthError.DifferentSignInMethod -> stringResource(Res.string.error_different_sign_in_method)
    is AuthError.WeakPassword -> stringResource(Res.string.error_weak_password)
    // Sign-in must not disclose whether an account exists.
    is AuthError.UserNotFound -> stringResource(Res.string.error_invalid_credentials)
    is AuthError.SessionExpired -> stringResource(Res.string.error_session_expired)
    is AuthError.Network -> stringResource(Res.string.error_network)
    is AuthError.Unknown -> stringResource(Res.string.error_generic)
    is AppError.Network -> stringResource(Res.string.error_network)
    is AppError.Storage -> stringResource(Res.string.error_storage)
    is AppError.Serialization -> stringResource(Res.string.error_serialization)
    else -> stringResource(Res.string.error_generic)
}

/** Shared scaffold for the login and guest-upgrade auth forms. */
@Composable
private fun AuthFormColumn(
    beforeHeader: @Composable () -> Unit = {},
    header: @Composable () -> Unit,
    card: @Composable () -> Unit,
    toggleLabel: String,
    onToggle: () -> Unit,
    toggleEnabled: Boolean,
    dividerTopSpacing: Dp,
    googleLabel: String,
    googleLoading: Boolean,
    googleEnabled: Boolean,
    onGoogleClick: () -> Unit,
    betweenGoogleAndFeatures: @Composable () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val urlOpener = koinInject<UrlOpener>()
    val linkOpenFailed = stringResource(Res.string.error_link_open)
    var linkError by remember { mutableStateOf(false) }
    fun openLink(url: String) {
        linkError = !urlOpener.open(url)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = NudgeySpacing.XXLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        beforeHeader()
        header()
        card()
        TextButton(onClick = onToggle, enabled = toggleEnabled) {
            Text(
                text = toggleLabel,
                color = palette.accent,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Spacer(Modifier.height(dividerTopSpacing))
        OrDivider()
        Spacer(Modifier.height(16.dp))
        GoogleButton(
            label = googleLabel,
            loading = googleLoading,
            enabled = googleEnabled,
            onClick = onGoogleClick,
        )
        betweenGoogleAndFeatures()
        FeatureRow()
        Spacer(Modifier.height(18.dp))
        LegalFooter(
            onTerms = { openLink(AppLinks.TERMS) },
            onPrivacy = { openLink(AppLinks.PRIVACY) },
        )
        if (linkError) {
            Text(
                text = linkOpenFailed,
                style = MaterialTheme.typography.labelSmall,
                color = palette.danger,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = NudgeySpacing.Small)
                    .testTag("auth_link_error")
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun GuestUpgradeScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onUpgraded: () -> Unit,
    onRequestGoogleIdToken: suspend () -> String? = { null },
    viewModel: LoginViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val guestThemeId = nudgeyTheme().id
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var signInMode by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showEmailChoice by remember { mutableStateOf(false) }
    var showGoogleChoice by remember { mutableStateOf(false) }
    var showCollision by remember { mutableStateOf(false) }
    var pendingGoogleToken by remember { mutableStateOf<String?>(null) }
    val requestGoogleToken = rememberGoogleTokenRequester(viewModel, onRequestGoogleIdToken)

    var readyForCompletion by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.resetCompletion()
        readyForCompletion = true
        AppLog.debug("NudgeyAuth: guest upgrade opened")
    }
    LaunchedEffect(uiState.completed, readyForCompletion) {
        if (readyForCompletion && uiState.completed) {
            AppLog.debug("NudgeyAuth: guest upgrade completed")
            onUpgraded()
        }
    }
    LaunchedEffect(uiState.linkCollision) {
        if (uiState.linkCollision) showCollision = true
    }

    fun requestGoogle() {
        if (!viewModel.beginGooglePrompt()) return
        scope.launch {
            when (val result = requestGoogleToken()) {
                is GoogleTokenResult.Token -> {
                    // Google signs in (or creates) its own identity; linking it
                    // to the anonymous guest fails with credential-already-in-use
                    // when that Google account exists. The choice dialog decides
                    // what happens to the guest progress instead.
                    pendingGoogleToken = result.value
                    showGoogleChoice = true
                }
                GoogleTokenResult.Cancelled -> viewModel.onGoogleCancelled()
                GoogleTokenResult.Error -> Unit // Error already surfaced by the requester.
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (
            val backdrop = themedBackdrop(
                BackdropSlot.LOGIN,
                painterResource(AuthRes.drawable.auth_background),
            )
        ) {
            is ThemedBackdrop.Artwork -> {
                Image(
                    painter = backdrop.painter,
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
                                    palette.screenOverlayTop,
                                    palette.screenOverlayMid,
                                    palette.screenOverlayBottom,
                                ),
                            ),
                        ),
                )
            }

            is ThemedBackdrop.Gradient -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(backdrop.colors)),
                )
            }
        }

        AuthFormColumn(
            beforeHeader = {
                // Wave 2 Account Transplant: the guest seedling takes root in
                // an account (living worlds only, and only while creating —
                // in sign-in mode the choice dialog below decides carry-over,
                // so the framing must not promise it). Purely additive.
                if (!signInMode && (guestThemeId.isForest || guestThemeId.isOcean)) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.16f))
                            .border(2.dp, palette.accent, CircleShape)
                            .testTag("guest_transplant_glyph"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Spa,
                            contentDescription = null,
                            tint = palette.accentInk,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            },
            header = {
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("login_back")
                            .clip(NudgeyRadius.PillShape)
                            .background(palette.glassSheen)
                            .border(1.dp, palette.glassBorderTop, NudgeyRadius.PillShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(Res.string.auth_back),
                            tint = palette.textHigh,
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
                            shape = RoundedCornerShape(NudgeyRadius.Large),
                            ambientColor = palette.accent.copy(alpha = 0.28f),
                            spotColor = palette.accent.copy(alpha = 0.16f),
                        )
                        .border(1.dp, palette.glassBorderTop, RoundedCornerShape(NudgeyRadius.Large)),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.brand_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textHigh,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(Res.string.auth_guest_upgrade_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.textHigh,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.auth_guest_upgrade_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textMid,
                    textAlign = TextAlign.Center,
                )
                // Same gate as the glyph above: living worlds, create mode only.
                if (!signInMode && (guestThemeId.isForest || guestThemeId.isOcean)) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.auth_guest_transplant_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.accentInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("guest_transplant_hint"),
                    )
                }
                Spacer(Modifier.height(18.dp))

                if (signInMode) {
                    Text(
                        text = stringResource(Res.string.auth_guest_signin_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.danger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 430.dp)
                            .nudgeyStaticGlass(
                                shape = RoundedCornerShape(NudgeyRadius.Medium),
                                tintTop = palette.danger.copy(alpha = 0.14f),
                                tintBottom = palette.danger.copy(alpha = 0.05f),
                                sheenAlpha = palette.glassSheen.alpha,
                                shadowRadius = 4.dp,
                            )
                            .padding(horizontal = NudgeySpacing.Large, vertical = 10.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(Res.string.auth_guest_google_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 430.dp)
                            .padding(horizontal = NudgeySpacing.XSmall),
                    )
                    Spacer(Modifier.height(12.dp))
                }
            },
            card = {
                AuthCard(
                    state = uiState,
                    showNameField = !signInMode,
                    passwordVisible = passwordVisible,
                    onTogglePassword = { passwordVisible = !passwordVisible },
                    onNameChange = viewModel::onNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    continueLabel = stringResource(
                        if (signInMode) Res.string.auth_sign_in else Res.string.auth_create_account,
                    ),
                    caption = stringResource(
                        if (signInMode) {
                            Res.string.auth_guest_signin_caption
                        } else {
                            Res.string.auth_guest_create_caption
                        },
                    ),
                    onSubmit = {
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
                    },
                )
            },
            toggleLabel = stringResource(
                if (signInMode) Res.string.auth_create_new_instead else Res.string.auth_sign_in_existing,
            ),
            onToggle = {
                signInMode = !signInMode
                viewModel.clearError()
                pendingGoogleToken = null
                viewModel.clearError()
                viewModel.clearLinkCollision()
            },
            toggleEnabled = !uiState.isLoading,
            dividerTopSpacing = 4.dp,
            googleLabel = stringResource(
                if (signInMode) Res.string.auth_guest_google_signin else Res.string.auth_continue_google,
            ),
            googleLoading = uiState.action == LoginAction.GOOGLE,
            googleEnabled = !uiState.isLoading,
            onGoogleClick = { requestGoogle() },
            betweenGoogleAndFeatures = { Spacer(Modifier.height(24.dp)) },
        )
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
                viewModel.onGoogleCancelled()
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
                    requestGoogle()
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

    if (uiState.googleLinkRequired) {
        GoogleLinkDialog(
            email = uiState.email,
            password = uiState.password,
            loading = uiState.isLoading,
            error = uiState.error,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirm = viewModel::connectGoogleToPasswordAccount,
            onCancel = viewModel::cancelGoogleLink,
        )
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
    val palette = nudgeyTheme().palette
    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.XLarge)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = palette.glassTintTop,
                    tintBottom = palette.glassTintBottom,
                    borderBrush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(NudgeySpacing.XLarge)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(Res.string.auth_guest_signin_confirm_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textHigh,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.auth_guest_signin_confirm_body),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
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
                accent = palette.accent,
                onClick = onBringGuestProgress,
            )
            Spacer(Modifier.height(10.dp))
            GuestProgressOption(
                title = stringResource(Res.string.auth_guest_choice_keep),
                description = stringResource(Res.string.auth_guest_choice_keep_desc),
                accent = palette.danger,
                onClick = onKeepAccountProgress,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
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
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .background(palette.glassBorderBottom)
            .border(1.dp, palette.glassBorderBottom.copy(alpha = 0.10f), RoundedCornerShape(NudgeyRadius.Large))
            .padding(NudgeySpacing.Large),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.BarChart,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.auth_guest_progress_guest_label),
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
            )
        }
        Spacer(Modifier.height(5.dp))
        if (summary == null) {
            Text(
                text = stringResource(Res.string.auth_guest_progress_loading),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        } else if (summary.focusSessions == 0 && summary.activities == 0) {
            Text(
                text = stringResource(Res.string.auth_guest_progress_empty),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        } else {
            Text(
                text = pluralStringResource(
                    Res.plurals.auth_guest_progress_sessions,
                    summary.focusSessions,
                    summary.focusSessions,
                ) + " · " + stringResource(Res.string.focus_minutes_value, summary.focusMinutes),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textHigh,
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
                color = palette.textLow,
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = palette.glassBorderBottom.copy(alpha = 0.10f))
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = palette.textMid,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.auth_guest_progress_account_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMid,
                )
                if (accountEmail.isNotBlank()) {
                    Text(
                        text = accountEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textHigh,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = stringResource(Res.string.auth_guest_progress_account_safe),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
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
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(NudgeyRadius.Large))
            .clickable(onClick = onClick)
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.textHigh,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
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
private fun GoogleLinkDialog(
    email: String,
    password: String,
    loading: Boolean,
    error: AppError?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    Dialog(onDismissRequest = { if (!loading) onCancel() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.XLarge)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = palette.glassTintTop,
                    tintBottom = palette.glassTintBottom,
                    borderBrush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(NudgeySpacing.XLarge)
                .verticalScroll(rememberScrollState())
                .testTag("google_link_dialog"),
        ) {
            Text(
                text = stringResource(Res.string.auth_google_link_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textHigh,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.auth_google_link_body),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
            Spacer(Modifier.height(16.dp))
            AuthField(
                value = email,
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
                enabled = !loading,
                modifier = Modifier.testTag("google_link_email"),
            )
            Spacer(Modifier.height(10.dp))
            AuthField(
                value = password,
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
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.Visibility
                            } else {
                                Icons.Outlined.VisibilityOff
                            },
                            contentDescription = stringResource(
                                if (passwordVisible) {
                                    Res.string.auth_hide_password
                                } else {
                                    Res.string.auth_show_password
                                },
                            ),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onConfirm()
                    },
                ),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                enabled = !loading,
                modifier = Modifier.testTag("google_link_password"),
            )
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = authErrorText(error),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.danger,
                    modifier = Modifier.testTag("google_link_error"),
                )
            }
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(PillShape)
                    .background(
                        Brush.horizontalGradient(
                            if (loading) {
                                palette.actionGradient.map { it.copy(alpha = 0.55f) }
                            } else {
                                palette.actionGradient
                            },
                        ),
                    ),
            ) {
                Button(
                    onClick = onConfirm,
                    enabled = !loading,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = palette.onAccent,
                        disabledContainerColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("google_link_confirm"),
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = palette.onAccent,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.auth_google_link_action),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            TextButton(
                onClick = onCancel,
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("google_link_cancel"),
                colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
            ) {
                Text(stringResource(Res.string.auth_google_link_cancel))
            }
        }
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
    val palette = nudgeyTheme().palette
    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.XLarge)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = palette.glassTintTop,
                    tintBottom = palette.glassTintBottom,
                    borderBrush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shadowRadius = 20.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(NudgeySpacing.XLarge),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textHigh,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
            Spacer(Modifier.height(16.dp))
            TextButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = palette.textMid),
            ) {
                Text(stringResource(Res.string.auth_cancel))
            }
            Spacer(Modifier.height(4.dp))
            if (secondaryLabel != null && onSecondary != null) {
                TextButton(
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.accent),
                ) {
                    Text(secondaryLabel, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
            }
            Button(
                onClick = onConfirm,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (destructive) palette.danger else palette.accent,
                    contentColor = if (destructive) palette.onDanger else palette.onAccent,
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
