package app.aemu.ui

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.aemu.R
import app.aemu.core.BluetoothDeviceAccess

@Composable
internal fun BluetoothManagerDialog(allowed: Set<String>?, onDismiss: () -> Unit, onSave: (Set<String>?) -> Unit) {
    val ctx = LocalContext.current
    var restricted by remember { mutableStateOf(allowed != null) }
    var selected by remember { mutableStateOf(allowed.orEmpty()) }
    fun hasPermission() = Build.VERSION.SDK_INT < 31 ||
        ctx.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    var permitted by remember { mutableStateOf(hasPermission()) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitted = hasPermission() }
    val adapter = remember(ctx) { ctx.getSystemService(BluetoothManager::class.java)?.adapter }
    val paired = remember(adapter, permitted) {
        if (!permitted) emptyMap() else runCatching {
            adapter?.bondedDevices.orEmpty().mapNotNull { device ->
                BluetoothDeviceAccess.normalize(device.address)?.let { address -> address to device.name.orEmpty() }
            }.toMap()
        }.getOrDefault(emptyMap())
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.bt_manager)) },
        text = {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.bt_manager_hint))
                ListItem(
                    headlineContent = { Text(stringResource(R.string.bt_manager_restrict)) },
                    leadingContent = { Checkbox(checked = restricted, onCheckedChange = null) },
                    modifier = Modifier.fillMaxWidth().toggleable(restricted, role = Role.Checkbox) { restricted = it },
                )
                if (restricted) {
                    if (!permitted) {
                        TextButton(onClick = { permission.launch(Manifest.permission.BLUETOOTH_CONNECT) }) {
                            Text(stringResource(R.string.bt_manager_permission))
                        }
                    }
                    if (permitted && paired.isEmpty()) Text(stringResource(R.string.bt_manager_no_paired))
                    for (address in (paired.keys + selected + allowed.orEmpty()).sorted()) {
                        val checked = address in selected
                        ListItem(
                            headlineContent = { Text(paired[address].orEmpty().ifBlank { address }) },
                            supportingContent = if (paired[address].isNullOrBlank()) null else ({ Text(address) }),
                            leadingContent = { Checkbox(checked = checked, onCheckedChange = null) },
                            modifier = Modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox) {
                                selected = if (it) selected + address else selected - address
                            },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selected.takeIf { restricted }) }) { Text(stringResource(R.string.ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
