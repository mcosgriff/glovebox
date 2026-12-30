package io.cosgriff.glovebox.ui.export

import io.cosgriff.glovebox.ui.AppText
import io.cosgriff.glovebox.ui.service.asNumber
import io.cosgriff.glovebox.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.cosgriff.glovebox.domain.WrittenFile
import io.cosgriff.glovebox.ui.components.ActionButtonGroup
import io.cosgriff.glovebox.ui.components.GroupAction

/**
 * "Import a file" and "Export a file" side by side as one group, the way the torque specs page has them (#604,
 * #650), with [caption] under them saying what each does. [write] builds the file the export holds when its button
 * is tapped; [onSave] gets its text once the user has gone ahead. With no [write] there is nothing to export yet
 * and the import stands alone.
 *
 * A file never claims to hold more than it does: when something on the screen can't be written
 * (`WrittenFile.leftOut`), each one is listed with the reason before anything is saved, and the user
 * chooses whether the rest is worth having.
 */
@Composable
fun ImportExportFile(
    caption: String,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
    write: (() -> WrittenFile)? = null,
    onSave: (text: String) -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val save = rememberSaveImportFile(write ?: { WrittenFile(null, 0) }, onSave)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionButtonGroup(
            listOfNotNull(
                GroupAction(stringResource(R.string.import_file_button), onImport),
                GroupAction(stringResource(R.string.export_file_button), save).takeIf { write != null },
            ),
        )
        Text(caption, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
    }
}

/**
 * What tapping "Save as an import file" does, for a screen that draws its own button: saves, or first
 * lists what the file can't hold, as [ImportExportFile] does. Holds that dialog while it is open.
 */
@Composable
fun rememberSaveImportFile(write: () -> WrittenFile, onSave: (text: String) -> Unit): () -> Unit {
    val scheme = MaterialTheme.colorScheme
    var asking by remember { mutableStateOf<WrittenFile?>(null) }

    asking?.let { file ->
        val text = file.text
        AlertDialog(
            onDismissRequest = { asking = null },
            title = { Text(if (text == null) stringResource(R.string.save_file_nothing) else pluralStringResource(R.plurals.save_file_left_out, file.leftOut.size, file.leftOut.size.asNumber())) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    file.leftOut.forEach { left ->
                        Column {
                            Text(left.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(left.why.replaceFirstChar { it.uppercase(AppText.locale) }, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        if (text == null) {
                            stringResource(R.string.save_file_stricter)
                        } else {
                            pluralStringResource(R.plurals.save_file_rest, file.leftOut.size, pluralStringResource(R.plurals.save_file_others, file.count, file.count.asNumber()))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                if (text != null) {
                    TextButton(
                        onClick = {
                            asking = null
                            onSave(text)
                        },
                    ) { Text(stringResource(R.string.save_file_rest_button)) }
                }
            },
            dismissButton = { TextButton(onClick = { asking = null }) { Text(stringResource(if (text == null) R.string.ok else R.string.cancel)) } },
        )
    }

    return {
        val file = write()
        val text = file.text
        if (text != null && file.leftOut.isEmpty()) onSave(text) else asking = file
    }
}
