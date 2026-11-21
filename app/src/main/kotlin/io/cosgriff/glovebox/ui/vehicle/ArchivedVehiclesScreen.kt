package io.cosgriff.glovebox.ui.vehicle

import io.cosgriff.glovebox.ui.screenState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import io.cosgriff.glovebox.data.log.VehicleLogs
import io.cosgriff.glovebox.ui.service.nicknameOrModel
import io.cosgriff.glovebox.ui.components.InkOutlinedButton
import io.cosgriff.glovebox.ui.components.Pill
import io.cosgriff.glovebox.ui.components.ScreenHeader
import androidx.compose.ui.platform.LocalResources
import io.cosgriff.glovebox.ui.service.asNumber
import androidx.compose.ui.res.pluralStringResource
import io.cosgriff.glovebox.R
import androidx.compose.ui.res.stringResource
import io.cosgriff.glovebox.ui.service.unit
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import io.cosgriff.glovebox.ui.export.ExportSheet
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.cosgriff.glovebox.data.db.VehicleEntity
import io.cosgriff.glovebox.domain.VehicleText
import io.cosgriff.glovebox.ui.service.asDistance
import io.cosgriff.glovebox.ui.service.longDate
import io.cosgriff.glovebox.ui.theme.statusColors
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArchivedVehicle(
    val vehicle: VehicleEntity,
    /** The highest reading on record; null if the vehicle never had one. */
    val finalOdometer: Int?,
    val records: Int,
    /** Receipt and parts photos across its records. */
    val photos: Int,
)

@HiltViewModel
class ArchivedVehiclesViewModel @Inject constructor(
    logs: VehicleLogs,
    private val archiver: VehicleArchiver,
) : ViewModel() {
    /** Most recently sold first. Null while loading. */
    val archived: StateFlow<List<ArchivedVehicle>?> = logs.observeArchived().map { list ->
        list.map { log ->
            ArchivedVehicle(
                vehicle = log.vehicle,
                finalOdometer = log.odometer,
                records = log.records.size,
                photos = log.records.sumOf { it.photos.size },
            )
        }
    }.screenState(viewModelScope, null)

    /** [onMoved] gets the Undo, which archives it again with the same sold date. */
    fun moveBack(v: VehicleEntity, onMoved: (undo: () -> Unit) -> Unit) = viewModelScope.launch {
        val soldOn = v.archivedOn ?: return@launch
        archiver.moveBack(v.id)
        onMoved { archiver.archiveAgain(v.id, soldOn) }
    }
}

/** Design: 4f · Archived vehicles. */
@Composable
fun ArchivedVehiclesScreen(
    onBack: () -> Unit,
    onViewHistory: (vehicleId: Long) -> Unit,
    /** A sold vehicle's import: service history only (#605). */
    onImport: (vehicleId: Long) -> Unit,
    onDelete: (vehicleId: Long) -> Unit,
    /** Shows a message with one action on the app's snackbar. */
    onMessage: (message: String, actionLabel: String, onAction: () -> Unit) -> Unit,
    vm: ArchivedVehiclesViewModel = hiltViewModel(),
) {
    val archived = vm.archived.collectAsStateWithLifecycle().value ?: return // first frame while loading
    var exporting by rememberSaveable { mutableStateOf<Long?>(null) }
    exporting?.let { id -> ExportSheet(vehicleId = id, onDismiss = { exporting = null }) }
    val res = LocalResources.current
    ArchivedVehiclesContent(
        archived,
        onBack = onBack,
        onViewHistory = onViewHistory,
        onImport = onImport,
        onExport = { exporting = it },
        onMoveBack = { v -> vm.moveBack(v) { undo -> onMessage(res.getString(R.string.archived_moved_back, v.nicknameOrModel()), res.getString(R.string.undo), undo) } },
        onDelete = onDelete,
    )
}

/** Archived vehicles as given, with no ViewModel: what [ArchivedVehiclesScreen] shows, and what the screenshot tests draw. */
@Composable
internal fun ArchivedVehiclesContent(
    archived: List<ArchivedVehicle>,
    onBack: () -> Unit,
    onViewHistory: (vehicleId: Long) -> Unit,
    onImport: (vehicleId: Long) -> Unit,
    onExport: (vehicleId: Long) -> Unit,
    onMoveBack: (VehicleEntity) -> Unit,
    onDelete: (vehicleId: Long) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(stringResource(R.string.archived_title), onBack)
        }
        item {
            Text(
                stringResource(if (archived.isEmpty()) R.string.archived_empty else R.string.archived_intro),
                Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(archived, key = { it.vehicle.id }) { a ->
            ArchivedCard(
                a,
                onViewHistory = { onViewHistory(a.vehicle.id) },
                onImport = { onImport(a.vehicle.id) },
                onExport = { onExport(a.vehicle.id) },
                onMoveBack = { onMoveBack(a.vehicle) },
                onDelete = { onDelete(a.vehicle.id) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun ArchivedCard(
    a: ArchivedVehicle,
    onViewHistory: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onMoveBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val v = a.vehicle
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = scheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        Column(Modifier.padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        VehicleText.title(v.year, v.make, v.model, trim = null) ?: stringResource(R.string.unknown_vehicle),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        listOfNotNull(
                            v.nickname,
                            v.archivedOn?.let { stringResource(R.string.archived_sold_on, it.format(longDate)) },
                            a.finalOdometer?.let { stringResource(R.string.archived_final, it.asDistance(v.unit)) },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Pill(stringResource(R.string.archived_sold_tag), scheme.surfaceVariant, statusColors().soon)
            }
            Text(
                listOfNotNull(
                    pluralStringResource(R.plurals.service_records, a.records, a.records.asNumber()),
                    a.photos.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.photos, it, it.asNumber()) },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = statusColors().soon,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(stringResource(R.string.archived_view_history) to onViewHistory, stringResource(R.string.export) to onExport).forEach { (label, action) ->
                        InkOutlinedButton(onClick = action, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text(label)
                        }
                    }
                }
                // Settings has no import (#605): a sold vehicle's service history comes in from here.
                InkOutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.details_import))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(
                    onClick = onMoveBack,
                    modifier = Modifier.heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text(stringResource(R.string.archived_move_back), fontWeight = FontWeight.SemiBold)
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = scheme.error),
                ) {
                    Text(stringResource(R.string.delete), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
