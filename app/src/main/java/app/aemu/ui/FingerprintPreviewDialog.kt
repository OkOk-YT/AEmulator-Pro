package app.aemu.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.aemu.R
import app.aemu.core.FingerprintPreview
import app.aemu.core.FingerprintPreview.Action
import app.aemu.core.FingerprintPreview.Result

@Composable
internal fun FingerprintPreviewDialog(state: FingerprintPreview, onAction: (Action) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fp_preview_title)) },
        text = {
            Column {
                Text(stringResource(R.string.fp_preview_hint))
                Text(stringResource(when (state.result) {
                    Result.NONE -> R.string.fp_preview_empty
                    Result.ENROLLED -> R.string.fp_preview_enrolled
                    Result.MATCHED -> R.string.fp_preview_matched
                    Result.REJECTED -> R.string.fp_preview_rejected
                    Result.CLEARED -> R.string.fp_preview_cleared
                }))
                for ((action, label) in listOf(
                    Action.ENROLL to R.string.fp_preview_enroll,
                    Action.MATCH to R.string.fp_preview_match,
                    Action.REJECT to R.string.fp_preview_reject,
                    Action.CLEAR to R.string.fp_preview_clear,
                )) {
                    TextButton(onClick = { onAction(action) }, modifier = Modifier.fillMaxWidth(),
                        enabled = if (action == Action.ENROLL) !state.enrolled else state.enrolled) {
                        Text(stringResource(label))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}
