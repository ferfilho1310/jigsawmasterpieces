package com.games.jigsawmasterpieces.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.OnGold

/** Configurações: avisos, imagem guia e opções de privacidade. */
@Composable
fun SettingsDialog(
    notificationsOn: Boolean,
    guideOn: Boolean,
    darkOn: Boolean,
    hintBank: Int,
    privacyRequired: Boolean,
    onNotifications: (Boolean) -> Unit,
    onGuide: (Boolean) -> Unit,
    onDark: (Boolean) -> Unit,
    onPrivacyOptions: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SettingRow(stringResource(R.string.settings_notifications), stringResource(R.string.settings_notifications_hint), notificationsOn, onNotifications)
                SettingRow(stringResource(R.string.guide), null, guideOn, onGuide)
                SettingRow(stringResource(R.string.settings_dark_theme), stringResource(R.string.settings_dark_theme_hint), darkOn, onDark)
                Text("💡 " + stringResource(R.string.settings_hint_bank, hintBank), style = MaterialTheme.typography.bodyMedium, color = Muted)
                if (privacyRequired) {
                    TextButton(onClick = onPrivacyOptions) { Text(stringResource(R.string.privacy_options)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_close)) } },
    )
}

@Composable
private fun SettingRow(title: String, hint: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (hint != null) Text(hint, style = MaterialTheme.typography.labelMedium, color = Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = OnGold, checkedTrackColor = Gold),
        )
    }
}

/** Convite do próprio jogo antes de pedir a permissão do Android (depois da primeira vitória). */
@Composable
fun NotificationInviteDialog(onYes: () -> Unit, onNotNow: () -> Unit) {
    AlertDialog(
        onDismissRequest = onNotNow,
        title = { Text(stringResource(R.string.notif_invite_title)) },
        text = { Text(stringResource(R.string.notif_invite_message)) },
        confirmButton = { TextButton(onClick = onYes) { Text(stringResource(R.string.notif_invite_yes)) } },
        dismissButton = { TextButton(onClick = onNotNow) { Text(stringResource(R.string.notif_invite_no)) } },
    )
}
