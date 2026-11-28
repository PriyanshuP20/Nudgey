package com.littlebridge.nudgey.account

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.data.account.AccountLifecycleManager
import com.littlebridge.nudgey.core.data.account.ExportManager
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.settings_import_done
import com.littlebridge.nudgey.localization.settings_import_failed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

/** Account export/import/delete actions extracted from the app shell. */
data class AccountTransferController(
    val importPreview: CsvImportPreview?,
    val importing: Boolean,
    val onExportData: () -> Unit,
    val onExportCsv: () -> Unit,
    val onImportData: () -> Unit,
    val onConfirmImport: () -> Unit,
    val onCancelImport: () -> Unit,
    val onDeleteData: () -> Unit,
    val onDeleteAccount: () -> Unit,
)

@Composable
fun rememberAccountTransferController(
    userDataManager: UserDataManager,
    exportManager: ExportManager,
    accountLifecycle: AccountLifecycleManager,
    authRepository: AuthRepository,
    profileAvatarStore: ProfileAvatarStore,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    exportFailedMessage: String,
    exportShareTitle: String,
    dataDeletedMessage: String,
    accountDeletedMessage: String,
    accountDeleteFailedMessage: String,
    shareActivity: (String, String) -> Unit,
): AccountTransferController {
    val context = LocalContext.current
    val importFailedMessage = stringResource(Res.string.settings_import_failed)

    var csvExportContent by remember { mutableStateOf<String?>(null) }
    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val content = csvExportContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) }
            }.onFailure {
                scope.launch { snackbarHostState.showSnackbar(exportFailedMessage) }
            }
        }
        csvExportContent = null
    }

    var importContent by remember { mutableStateOf<String?>(null) }
    var importPreview by remember { mutableStateOf<CsvImportPreview?>(null) }
    var importResult by remember { mutableStateOf<com.littlebridge.nudgey.core.domain.backup.CsvImportResult?>(null) }
    var importing by remember { mutableStateOf(false) }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                importing = true
                try {
                    val text = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        }.getOrNull()
                    }
                    if (text == null) {
                        snackbarHostState.showSnackbar(importFailedMessage)
                    } else {
                        importContent = text
                        val preview = withContext(Dispatchers.IO) {
                            runCatching { userDataManager.previewImport(text) }.getOrNull()
                        }
                        if (preview == null) {
                            importContent = null
                            snackbarHostState.showSnackbar(importFailedMessage)
                        } else {
                            importPreview = preview
                        }
                    }
                } finally {
                    importing = false
                }
            }
        }
    }

    val importDoneText = importResult?.let { result ->
        stringResource(
            Res.string.settings_import_done,
            result.importedSessions,
            result.importedReflections,
            result.skippedDuplicates,
        )
    }
    LaunchedEffect(importDoneText) {
        if (!importDoneText.isNullOrBlank()) {
            snackbarHostState.showSnackbar(importDoneText)
            importResult = null
        }
    }

    return AccountTransferController(
        importPreview = importPreview,
        importing = importing,
        onExportData = {
            scope.launch {
                val json = runCatching { exportManager.combinedExport() }.getOrNull()
                if (json != null) {
                    shareActivity(exportShareTitle, json)
                } else {
                    snackbarHostState.showSnackbar(exportFailedMessage)
                }
            }
        },
        onExportCsv = {
            scope.launch {
                csvExportContent = withContext(Dispatchers.IO) { userDataManager.exportCsv() }
                csvExportLauncher.launch("nudgey-sessions.csv")
            }
        },
        onImportData = {
            importLauncher.launch(
                arrayOf(
                    "text/csv",
                    "text/comma-separated-values",
                    "application/json",
                    "text/plain",
                ),
            )
        },
        onConfirmImport = {
            val content = importContent
            if (content != null) {
                scope.launch {
                    importPreview = null
                    importContent = null
                    importing = true
                    try {
                        val result = withContext(Dispatchers.IO) {
                            runCatching { userDataManager.importData(content) }.getOrNull()
                        }
                        if (result != null) {
                            importResult = result
                        } else {
                            snackbarHostState.showSnackbar(importFailedMessage)
                        }
                    } finally {
                        importing = false
                    }
                }
            }
        },
        onCancelImport = {
            importPreview = null
            importContent = null
        },
        onDeleteData = {
            scope.launch {
                runCatching { userDataManager.deleteAll() }
                    .onSuccess { snackbarHostState.showSnackbar(dataDeletedMessage) }
                    .onFailure { snackbarHostState.showSnackbar(exportFailedMessage) }
            }
        },
        onDeleteAccount = {
            val userId = (authRepository.authState.value as? AuthState.Authenticated)
                ?.session?.user?.id
            scope.launch {
                accountLifecycle.deleteAccount("Deleted from Settings")
                    .onSuccess {
                        userId?.let { profileAvatarStore.clear(it) }
                        snackbarHostState.showSnackbar(accountDeletedMessage)
                    }
                    .onFailure { snackbarHostState.showSnackbar(accountDeleteFailedMessage) }
            }
        },
    )
}
