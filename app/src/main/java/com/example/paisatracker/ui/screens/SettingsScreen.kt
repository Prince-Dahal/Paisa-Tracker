package com.example.paisatracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.example.paisatracker.BuildConfig
import com.example.paisatracker.R
import com.example.paisatracker.ui.theme.CanvasBackground
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.IncomeGreen
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted

@Composable
fun SettingsScreen(
    notificationAccessEnabled: Boolean,
    budgetNotificationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    onOpenPaymentReaderSettings: () -> Boolean = { false },
    onOpenAppNotificationSettings: () -> Boolean = { false },
    budgetAlertsEnabled: Boolean = true,
    onBudgetAlertsEnabledChange: (Boolean) -> Unit = {},
    selectedLanguageTag: String = "en",
    onLanguageSelected: (String) -> Unit = {},
) {
    var showReaderPermissionDialog by remember { mutableStateOf(value = false) }
    var readerSettingsError by remember { mutableStateOf<String?>(null) }
    var appSettingsError by remember { mutableStateOf<String?>(null) }
    val readerSettingsErrorMessage = stringResource(R.string.reader_settings_error)
    val appSettingsErrorMessage = stringResource(R.string.app_settings_error)
    val openReaderSettings = {
        if (!onOpenPaymentReaderSettings()) {
            readerSettingsError = readerSettingsErrorMessage
        }
    }
    val openAppSettings = {
        if (!onOpenAppNotificationSettings()) {
            appSettingsError = appSettingsErrorMessage
        }
    }
    val appLabel = stringResource(R.string.app_name)
    val navigationBarBottomInset = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextInk,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.settings_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(Modifier.height(24.dp))
        SettingsSectionHeader(stringResource(R.string.section_notifications))
        SettingsCard {
            Column {
                BudgetAlertsToggleItem(
                    checked = budgetAlertsEnabled,
                    onCheckedChange = onBudgetAlertsEnabledChange
                )
                HorizontalDivider(color = Color(0xFFE7EEE9), modifier = Modifier.padding(horizontal = 18.dp))
                Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PermissionStatusIndicator(
                            enabled = budgetNotificationsEnabled,
                            enabledText = stringResource(R.string.notification_allowed),
                            disabledText = stringResource(R.string.notification_not_allowed)
                        )
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            appSettingsError = null
                            openAppSettings()
                        }) {
                            Text(stringResource(R.string.manage))
                        }
                    }
                    Text(
                        stringResource(R.string.notification_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    appSettingsError?.let { error ->
                        Text(
                            error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SettingsSectionHeader(stringResource(R.string.section_app_preferences))
        SettingsCard {
            LanguageSelectionItem(
                selectedLanguageTag = selectedLanguageTag,
                onLanguageSelected = onLanguageSelected
            )
        }

        Spacer(Modifier.height(24.dp))
        SettingsSectionHeader(stringResource(R.string.section_payments))
        SettingsCard {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SettingsIcon(Icons.Default.Sensors)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.auto_reader_title), color = TextInk, fontWeight = FontWeight.SemiBold)
                        PermissionStatusIndicator(
                            enabled = notificationAccessEnabled,
                            enabledText = stringResource(R.string.permission_enabled),
                            disabledText = stringResource(R.string.permission_required)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.auto_reader_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(8.dp))
                readerSettingsError?.let { error ->
                    Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                TextButton(
                    onClick = {
                        readerSettingsError = null
                        if (notificationAccessEnabled) {
                            openReaderSettings()
                        } else {
                            showReaderPermissionDialog = true
                        }
                    }
                ) {
                    Text(stringResource(if (notificationAccessEnabled) R.string.manage_reader_access else R.string.enable_auto_reader))
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SettingsSectionHeader(stringResource(R.string.section_privacy))
        SettingsCard {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SettingsIcon(Icons.Default.PrivacyTip)
                    Spacer(Modifier.width(14.dp))
                    Text(stringResource(R.string.privacy_title), color = TextInk, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.privacy_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    lineHeight = 19.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SettingsSectionHeader(stringResource(R.string.section_about))
        SettingsCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsIcon(Icons.Default.Info)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(appLabel, color = TextInk, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.version_format, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Text(
                        stringResource(R.string.support_not_configured),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
        Spacer(
            Modifier.height(
                120.dp + navigationBarBottomInset
            )
        )
    }

    if (showReaderPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showReaderPermissionDialog = false },
            title = { Text(stringResource(R.string.reader_dialog_title)) },
            text = {
                Text(
                    stringResource(R.string.reader_dialog_message)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReaderPermissionDialog = false
                    readerSettingsError = null
                    openReaderSettings()
                }) {
                    Text(stringResource(R.string.open_android_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReaderPermissionDialog = false }) {
                    Text(stringResource(R.string.not_now))
                }
            }
        )
    }
}

@Composable
private fun LanguageSelectionItem(
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLanguage = stringResource(
        if (selectedLanguageTag == "ne") R.string.language_nepali else R.string.language_english
    )

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIcon(Icons.Default.Language)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.language_title), color = TextInk, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.language_subtitle), style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Text(selectedLanguage, color = ForestPrimary, fontWeight = FontWeight.SemiBold)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = stringResource(R.string.language_title),
                tint = ForestPrimary
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.language_english)) },
                onClick = {
                    expanded = false
                    onLanguageSelected("en")
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.language_nepali)) },
                onClick = {
                    expanded = false
                    onLanguageSelected("ne")
                }
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextInk,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        content = content
    )
}

@Composable
private fun SettingsIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(shape = CircleShape, color = MintSoft, modifier = Modifier.size(42.dp)) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = ForestPrimary, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
private fun PermissionStatusIndicator(
    enabled: Boolean,
    enabledText: String,
    disabledText: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (enabled) Icons.Default.CheckCircle else Icons.Default.Info,
            contentDescription = null,
            tint = if (enabled) IncomeGreen else TextMuted,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = if (enabled) enabledText else disabledText,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) IncomeGreen else TextMuted
        )
    }
}

@Composable
private fun BudgetAlertsToggleItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val budgetAlertsLabel = stringResource(R.string.budget_alerts)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(budgetAlertsLabel, color = TextInk, fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.budget_alert_description),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics { contentDescription = budgetAlertsLabel }
        )
    }
}
