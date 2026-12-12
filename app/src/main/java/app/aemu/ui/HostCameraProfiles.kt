package app.aemu.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.unit.dp
import app.aemu.R
import app.aemu.core.HostCameraProfile
import app.aemu.core.HostCameraSpec
import java.util.Locale

@Composable
internal fun HostCameraProfileDialog(facing: Int, profile: HostCameraProfile, onDismiss: () -> Unit, onSave: (HostCameraProfile) -> Unit) {
    val ctx = LocalContext.current
    val cameras = remember(ctx, facing) { HostCameraSpec.discover(ctx).filter { it.facing == facing } }
    var draft by remember { mutableStateOf(profile) }
    val lens = cameras.firstOrNull { it.id == draft.id } ?: cameras.firstOrNull()
    val auto = stringResource(R.string.camera_profile_auto)
    val fps = lens?.ranges?.firstOrNull { it.lower == draft.minFps && it.upper == draft.maxFps }
    fun lensName(id: String) = if (id.isEmpty()) auto else ctx.getString(R.string.camera_profile_lens, id)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (facing == 0) R.string.camera_profile_rear else R.string.camera_profile_front)) },
        text = {
            Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.camera_profile_hint))
                if (lens == null) Text(stringResource(R.string.camera_profile_unavailable)) else {
                    CameraOption(lensName(draft.id), listOf("") + cameras.map { it.id }, ::lensName) {
                        draft = HostCameraProfile(id = it)
                    }
                    Text(stringResource(R.string.camera_profile_size))
                    CameraOption(lens.sizes.firstOrNull { it.width == draft.width && it.height == draft.height }
                        ?.let { "${it.width} × ${it.height}" } ?: auto,
                        listOf(null) + lens.sizes, { it?.let { size -> "${size.width} × ${size.height}" } ?: auto }) {
                        draft = draft.copy(width = it?.width ?: 0, height = it?.height ?: 0)
                    }
                    Text(stringResource(R.string.camera_profile_fps))
                    CameraOption(fps?.let { "${it.lower}–${it.upper}" } ?: auto, listOf(null) + lens.ranges,
                        { it?.let { range -> "${range.lower}–${range.upper}" } ?: auto }) {
                        draft = draft.copy(minFps = it?.lower ?: 0, maxFps = it?.upper ?: 0)
                    }
                    if (lens.maxZoom > 1f) {
                        Text(stringResource(R.string.camera_profile_zoom, String.format(Locale.getDefault(), "%.1f", draft.zoom.coerceIn(1f, lens.maxZoom))))
                        Slider(value = draft.zoom.coerceIn(1f, lens.maxZoom), valueRange = 1f..lens.maxZoom,
                            onValueChange = { draft = draft.copy(zoom = it) })
                    }
                    if (lens.autofocus != null) Toggle(stringResource(R.string.camera_profile_af),
                        stringResource(R.string.camera_profile_af_sub), draft.autofocus) { draft = draft.copy(autofocus = it) }
                    if (lens.torch) Toggle(stringResource(R.string.camera_profile_torch),
                        stringResource(R.string.camera_profile_torch_sub), draft.torch) { draft = draft.copy(torch = it) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(draft) }) { Text(stringResource(R.string.ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun <T> CameraOption(current: String, options: List<T>, label: (T) -> String, choose: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) { Text(current) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.heightIn(max = 280.dp)) {
            for (option in options) DropdownMenuItem(text = { Text(label(option)) }, onClick = { open = false; choose(option) })
        }
    }
}
