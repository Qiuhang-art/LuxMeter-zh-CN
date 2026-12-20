package com.example.ui.settings

import com.example.R
import com.example.filmName
import com.example.filmLabel
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.RollExport
import com.example.data.model.CameraFormat
import com.example.data.model.FilmLogEntry
import com.example.data.model.FilmRoll
import com.example.data.model.FilmStock
import com.example.processingLabel
import coil.compose.AsyncImage
import com.example.sensor.DepthOfFieldCalculator
import com.example.sensor.ExposureCalculator
import com.example.ui.components.AddFilmDialog
import com.example.ui.components.CalibrationDialog
import com.example.ui.components.CameraSetupDialog
import com.example.ui.components.FilmDetailsDialog
import com.example.ui.components.FilmStockPickerSheet
import com.example.ui.components.ManualExposureDialog
import com.example.ui.meter.LightMeterViewModel
import com.example.ui.meter.MeasurementSource
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RollsScreen(viewModel: LightMeterViewModel, modifier: Modifier = Modifier) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val logs by viewModel.allLogs.collectAsStateWithLifecycle()
  val rolls by viewModel.allRolls.collectAsStateWithLifecycle()
  val currentRoll by viewModel.currentRoll.collectAsStateWithLifecycle()
  val ready by viewModel.setupReady.collectAsStateWithLifecycle()
  val saving by viewModel.isSaving.collectAsStateWithLifecycle()
  val format by viewModel.selectedFormat.collectAsStateWithLifecycle()
  val stock by viewModel.selectedFilmStock.collectAsStateWithLifecycle()
  val stocks by viewModel.allStocks.collectAsStateWithLifecycle()
  val customIso by viewModel.customIso.collectAsStateWithLifecycle()
  val camera by viewModel.currentCameraSetup.collectAsStateWithLifecycle()
  val cameras by viewModel.allCameraSetups.collectAsStateWithLifecycle()
  val focalLength by viewModel.focalLengthMm.collectAsStateWithLifecycle()
  val createdRollId by viewModel.createdRollId.collectAsStateWithLifecycle()
  val manualSavedEntry by viewModel.manualSavedEntry.collectAsStateWithLifecycle()
  val addingFilm by viewModel.isAddingFilm.collectAsStateWithLifecycle()
  val filmAddedId by viewModel.filmAddedId.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sharing by remember { mutableStateOf(false) }
  var openRollId by rememberSaveable { mutableStateOf<String?>(null) }
  var showNewRoll by rememberSaveable { mutableStateOf(false) }
  var newRollName by rememberSaveable { mutableStateOf("") }
  var newCapacity by rememberSaveable { mutableStateOf("36") }
  var newPushStops by rememberSaveable { mutableStateOf<Int?>(0) }
  var newFilmId by rememberSaveable { mutableStateOf<Int?>(null) }
  var newCameraId by rememberSaveable { mutableStateOf<Int?>(null) }
  var newFormatName by rememberSaveable { mutableStateOf(CameraFormat.FORMAT_35MM.name) }
  var newFocalLength by rememberSaveable { mutableStateOf("50") }
  var newIso by rememberSaveable { mutableStateOf(400) }
  var showNewRollFilm by rememberSaveable { mutableStateOf(false) }
  var showCameraChoices by rememberSaveable { mutableStateOf(false) }
  var showFormatChoices by rememberSaveable { mutableStateOf(false) }
  var showAddFilm by rememberSaveable { mutableStateOf(false) }
  var manualRollId by rememberSaveable { mutableStateOf<String?>(null) }
  var photoTargetId by rememberSaveable { mutableStateOf<Int?>(null) }
  var showFilmSettings by rememberSaveable { mutableStateOf(false) }
  var requestedNewRoll by rememberSaveable { mutableStateOf(false) }
  var editingNumber by rememberSaveable { mutableStateOf<String?>(null) }
  var numberDraft by rememberSaveable { mutableStateOf("") }
  var submittedNumber by rememberSaveable { mutableStateOf<Int?>(null) }
  var editingEntryId by rememberSaveable { mutableStateOf<Int?>(null) }
  var notesDraft by rememberSaveable { mutableStateOf("") }
  var submittedNotes by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }
  var exportError by rememberSaveable { mutableStateOf<String?>(null) }
  val loadedRoll = currentRoll?.takeUnless { it.isFinished }
  val loadedStock = stocks.firstOrNull { it.id == loadedRoll?.filmStockId }
  val displayedRoll = rolls.firstOrNull { it.id == openRollId }
    ?: currentRoll?.takeIf { it.id == openRollId }
  val entries = logs.filter { it.rollId == openRollId }.sortedBy { it.frameNumber }
  val activeEntry = logs.firstOrNull { it.id == editingEntryId }
  val draftFilm = stocks.firstOrNull { it.id == newFilmId }
  val draftCamera = cameras.firstOrNull { it.id == newCameraId }
  val draftFormat = CameraFormat.entries.firstOrNull { it.name == newFormatName } ?: CameraFormat.FORMAT_35MM
  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) photoTargetId?.let { viewModel.updateLogPhoto(it, uri) }
    photoTargetId = null
  }

  BackHandler(enabled = openRollId != null) { openRollId = null }
  LaunchedEffect(createdRollId, requestedNewRoll) {
    if (requestedNewRoll && createdRollId != null) {
      showNewRoll = false
      requestedNewRoll = false
      openRollId = createdRollId
      viewModel.clearCreatedRollReceipt()
    }
  }
  LaunchedEffect(manualSavedEntry?.id) {
    if (manualSavedEntry?.rollId == manualRollId) manualRollId = null
  }
  LaunchedEffect(filmAddedId, stocks, showAddFilm) {
    if (showAddFilm) stocks.firstOrNull { it.id == filmAddedId }?.let { added ->
      newFilmId = added.id
      newIso = added.iso
      newPushStops = 0
      showAddFilm = false
      viewModel.clearFilmAddedReceipt()
    }
  }
  LaunchedEffect(currentRoll, submittedNumber, saving) {
    val actual = if (editingNumber == "frame") currentRoll?.lastFrameNumber else currentRoll?.frameCapacity
    if (!saving && submittedNumber != null && submittedNumber == actual) {
      editingNumber = null
      submittedNumber = null
    }
  }
  LaunchedEffect(activeEntry?.notes, submittedNotes, saving) {
    if (!saving && submittedNotes != null && activeEntry?.notes == submittedNotes) {
      editingEntryId = null
      submittedNotes = null
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      if (openRollId == null) {
        if (loadedRoll != null) {
          item { RollCard(loadedRoll, res.getString(R.string.current_roll), onClick = { openRollId = loadedRoll.id }) }
        } else {
          item {
            Text(res.getString(R.string.no_roll_loaded), style = MaterialTheme.typography.titleLarge)
            Text(res.getString(R.string.start_a_roll_or_continue_one_below), color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
        item {
          Button(
            onClick = {
              newRollName = res.getString(R.string.roll) + (rolls.size + 1)
              newCapacity = format.standardFramesPerRoll.toString()
              newPushStops = 0
              newFilmId = stock?.id
              newCameraId = camera?.id
              newFormatName = format.name
              newFocalLength = focalLength.toString()
              newIso = stock?.iso ?: customIso ?: 400
              requestedNewRoll = false
              viewModel.clearCreatedRollReceipt()
              showNewRoll = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = ready && !saving
          ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text(res.getString(R.string.start_a_new_roll), Modifier.padding(start = 8.dp))
          }
        }
        val otherLoaded = rolls.filter { !it.isFinished && it.id != loadedRoll?.id }
        if (otherLoaded.isNotEmpty()) {
          item { Text(res.getString(R.string.other_loaded_rolls), style = MaterialTheme.typography.titleMedium) }
          items(otherLoaded, key = { it.id }) { roll ->
            RollCard(roll, res.getString(R.string.ready_to_continue), onClick = { openRollId = roll.id })
          }
        }
        val finished = rolls.filter { it.isFinished }
        if (finished.isNotEmpty()) {
          item { Text(res.getString(R.string.finished_rolls), style = MaterialTheme.typography.titleMedium) }
          items(finished, key = { it.id }) { roll ->
            RollCard(roll, res.getString(R.string.finished_2), onClick = { openRollId = roll.id })
          }
        }
      } else {
        item {
          TextButton(onClick = { openRollId = null }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Text(res.getString(R.string.all_rolls), Modifier.padding(start = 8.dp))
          }
          Text(displayedRoll?.name ?: entries.firstOrNull()?.rollName ?: res.getString(R.string.roll_2), style = MaterialTheme.typography.headlineLarge)
          Text(res.getString(R.string.saved_frames, entries.size), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        displayedRoll?.let { roll ->
          item {
            Text(
              rollFilmSummary(res, roll),
              style = MaterialTheme.typography.bodyLarge
            )
            Text(rollProcessingSummary(res, roll), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Text(
              res.getString(R.string.last_frame_exposed_of, roll.lastFrameNumber, roll.frameCapacity),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!roll.isFinished) {
              Button(
                enabled = ready && !saving && roll.lastFrameNumber < roll.frameCapacity,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                  viewModel.clearManualSavedReceipt()
                  manualRollId = roll.id
                }
              ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(res.getString(R.string.add_shot), Modifier.padding(start = 8.dp))
              }
              if (roll.lastFrameNumber >= roll.frameCapacity) Text(res.getString(R.string.this_roll_is_full), style = MaterialTheme.typography.bodyMedium)
            }
            manualSavedEntry?.takeIf { it.rollId == roll.id }?.let { saved ->
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(res.getString(R.string.frame_saved_manual, saved.frameNumber), Modifier.weight(1f))
                TextButton(enabled = !saving, onClick = viewModel::undoManualSavedExposure) { Text(res.getString(R.string.undo)) }
              }
            }
            if (roll.id == loadedRoll?.id) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(enabled = !saving, onClick = {
                  editingNumber = "frame"
                  numberDraft = roll.lastFrameNumber.toString()
                  submittedNumber = null
                }) { Text(res.getString(R.string.set_frame)) }
                TextButton(enabled = !saving, onClick = {
                  editingNumber = "capacity"
                  numberDraft = roll.frameCapacity.toString()
                  submittedNumber = null
                }) { Text(res.getString(R.string.edit_capacity)) }
              }
              TextButton(enabled = ready && !saving && loadedStock != null, onClick = { showFilmSettings = true }) {
                Text(res.getString(R.string.edit_film_and_processing))
              }
              if (loadedStock == null) Text(
                res.getString(R.string.film_profile_unavailable_this_roll_s_saved_speed_and_proce),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              OutlinedButton(onClick = viewModel::finishCurrentRoll, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                Text(res.getString(R.string.finish_roll))
              }
            } else {
              Button(onClick = { viewModel.continueRoll(roll.id) }, enabled = ready && !saving, modifier = Modifier.fillMaxWidth()) {
                Text(if (roll.isFinished) res.getString(R.string.reopen_roll) else res.getString(R.string.continue_this_roll))
              }
            }
          }
        }
        if (entries.isNotEmpty()) {
          item {
            TextButton(enabled = !sharing && displayedRoll != null, onClick = {
              val rollToShare = displayedRoll ?: return@TextButton
              sharing = true
              scope.launch {
                try {
                  RollExport.share(context, rollToShare, entries)
                } catch (error: Exception) {
                  if (error is CancellationException) throw error
                  exportError = res.getString(R.string.this_roll_could_not_be_shared_try_again)
                } finally { sharing = false }
              }
            }) {
              Icon(Icons.Default.Share, contentDescription = null)
              Text(if (sharing) res.getString(R.string.preparing_csv) else res.getString(R.string.share_roll_as_csv), Modifier.padding(start = 8.dp))
            }
          }
          items(entries, key = { it.id }) { entry ->
            FilmLogRow(
              entry = entry,
              photo = viewModel.photoFile(entry.photoFileName)?.takeIf { it.isFile },
              onOpen = {
                editingEntryId = entry.id
                notesDraft = entry.notes
                submittedNotes = null
              },
              onDelete = { pendingDeleteId = entry.id }
            )
          }
        } else {
          item { Text(res.getString(R.string.no_frames_saved_yet_add_a_shot_here_or_save_an_exposure_fr)) }
        }
      }
    }
  }

  if (showFilmSettings && loadedRoll != null && loadedStock != null) {
    FilmStockPickerSheet(
      stocks = listOf(loadedStock),
      selectedStock = loadedStock,
      customIso = loadedRoll.iso,
      pushStops = loadedRoll.pushStops,
      hapticManager = viewModel.hapticManager,
      onApply = viewModel::applyFilmSettings,
      needsConfirmation = viewModel::needsFilmSettingsConfirmation,
      onDismiss = { showFilmSettings = false }
    )
  }

  val manualRoll = rolls.firstOrNull { it.id == manualRollId } ?: currentRoll?.takeIf { it.id == manualRollId }
  if (manualRoll != null) {
    ManualExposureDialog(
      initialAperture = 8.0,
      initialSeconds = 0.0,
      saving = saving,
      rollSummary = res.getString(R.string.next_frame_ei, manualRoll.name, manualRoll.lastFrameNumber + 1, manualRoll.iso),
      onSave = { aperture, seconds, notes -> viewModel.recordManualExposureForRoll(manualRoll.id, aperture, seconds, notes) },
      onSaveWithPhoto = { aperture, seconds, notes, uri ->
        viewModel.recordManualExposureForRoll(manualRoll.id, aperture, seconds, notes, uri)
      },
      onDismiss = { manualRollId = null }
    )
  }
  if (showNewRollFilm) {
    FilmStockPickerSheet(
      stocks = stocks,
      selectedStock = draftFilm,
      customIso = newIso,
      pushStops = newPushStops,
      hapticManager = viewModel.hapticManager,
      onApply = { chosen, iso, push, _ ->
        newFilmId = chosen?.id
        newIso = iso
        newPushStops = push
        showNewRollFilm = false
        true
      },
      needsConfirmation = { _, _, _ -> false },
      onDismiss = { showNewRollFilm = false },
      onAddCustomFilm = {
        showNewRollFilm = false
        viewModel.clearFilmAddedReceipt()
        showAddFilm = true
      }
    )
  }
  if (showAddFilm) AddFilmDialog(addingFilm, { showAddFilm = false; showNewRollFilm = true }, viewModel::addCustomFilmStock)
  if (showNewRoll && !showNewRollFilm && !showAddFilm) {
    val capacity = newCapacity.toIntOrNull()
    val lens = newFocalLength.toIntOrNull()
    val validName = newRollName.trim().length in 1..100
    AlertDialog(
      onDismissRequest = { if (!saving) { showNewRoll = false; requestedNewRoll = false } },
      modifier = Modifier.safeDrawingPadding(),
      properties = DialogProperties(decorFitsSystemWindows = false),
      title = { Text(res.getString(R.string.start_a_new_roll)) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            newRollName, { newRollName = it }, label = { Text(res.getString(R.string.roll_name)) }, singleLine = true, enabled = !saving,
            isError = newRollName.isNotBlank() && !validName,
            supportingText = if (newRollName.trim().length > 100) { { Text(res.getString(R.string.use_100_characters_or_fewer)) } } else null
          )
          OutlinedButton(enabled = !saving, onClick = { showNewRollFilm = true },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = res.getString(R.string.choose_roll_film) }) {
            Text(draftFilm?.let { res.getString(R.string.film, it.name) } ?: res.getString(R.string.choose_film_iso, newIso))
          }
          Box {
            OutlinedButton(enabled = !saving, onClick = { showCameraChoices = true }) {
              Text(res.getString(R.string.camera_3) + (draftCamera?.name ?: res.getString(R.string.generic_camera)))
            }
            DropdownMenu(expanded = showCameraChoices, onDismissRequest = { showCameraChoices = false }) {
              DropdownMenuItem(text = { Text(res.getString(R.string.generic_camera)) }, onClick = { newCameraId = null; showCameraChoices = false })
              cameras.forEach { choice ->
                DropdownMenuItem(text = { Text(choice.name) }, onClick = {
                  newCameraId = choice.id
                  newFormatName = choice.format
                  newFocalLength = choice.focalLengthMm.toString()
                  newCapacity = (CameraFormat.entries.firstOrNull { it.name == choice.format } ?: CameraFormat.FORMAT_35MM).standardFramesPerRoll.toString()
                  showCameraChoices = false
                })
              }
            }
          }
          if (draftCamera == null) {
            Box {
              OutlinedButton(enabled = !saving, onClick = { showFormatChoices = true }) { Text(res.getString(R.string.format_2, draftFormat.displayName)) }
              DropdownMenu(expanded = showFormatChoices, onDismissRequest = { showFormatChoices = false }) {
                CameraFormat.entries.forEach { choice ->
                  DropdownMenuItem(text = { Text(choice.displayName) }, onClick = {
                    newFormatName = choice.name
                    newCapacity = choice.standardFramesPerRoll.toString()
                    newFocalLength = DepthOfFieldCalculator.getDefaultFocalLength(choice).toString()
                    showFormatChoices = false
                  })
                }
              }
            }
            OutlinedTextField(
              newFocalLength, { newFocalLength = it }, label = { Text(res.getString(R.string.lens_focal_length_mm)) },
              singleLine = true, enabled = !saving, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              isError = lens == null || lens !in 10..1000
            )
          } else Text("${draftFormat.displayName} · ${draftCamera.focalLengthMm} mm", style = MaterialTheme.typography.bodyMedium)
          Text(res.getString(R.string.processing), style = MaterialTheme.typography.titleMedium)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (0..4).forEach { stops ->
              FilterChip(
                selected = newPushStops == stops,
                enabled = !saving && (draftFilm?.isoForPush(stops) != null || (draftFilm == null && stops == 0)),
                onClick = { newPushStops = stops; newIso = draftFilm?.isoForPush(stops) ?: newIso },
                label = { Text(if (stops == 0) res.getString(R.string.normal) else "+" + stops) }
              )
            }
          }
          Text(res.getString(R.string.meter_at_ei, newIso), style = MaterialTheme.typography.titleMedium)
          Text(res.getString(R.string.ask_the_lab) + res.processingLabel(newPushStops), color = MaterialTheme.colorScheme.primary)
          if ((newPushStops ?: 0) > 0) Text(res.getString(R.string.use_this_speed_for_the_whole_roll_confirm_that_your_film_a), style = MaterialTheme.typography.bodyMedium)
          OutlinedTextField(
            newCapacity, { newCapacity = it }, label = { Text(res.getString(R.string.frames_on_this_roll)) },
            singleLine = true, enabled = !saving, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = capacity == null || capacity !in 1..1000
          )
          Text(res.getString(R.string.previous_rolls_and_their_saved_frames_are_kept), style = MaterialTheme.typography.bodyMedium)
        }
      },
      confirmButton = {
        TextButton(
          enabled = !saving && ready && validName && capacity != null && capacity in 1..1000 && lens != null && lens in 10..1000 && newIso in 1..102400,
          onClick = {
            requestedNewRoll = true
            viewModel.createRoll(newRollName.trim(), capacity!!, draftFilm, draftCamera, draftFormat, lens!!, newIso, newPushStops)
          }
        ) { Text(if (saving) res.getString(R.string.starting) else res.getString(R.string.start_roll)) }
      },
      dismissButton = { TextButton(onClick = { showNewRoll = false; requestedNewRoll = false }, enabled = !saving) { Text(res.getString(R.string.cancel)) } }
    )
  }

  if (editingNumber != null && loadedRoll != null) {
    val editingFrame = editingNumber == "frame"
    val number = numberDraft.toIntOrNull()
    val highestSaved = logs.filter { it.rollId == loadedRoll.id }.maxOfOrNull { it.frameNumber } ?: 0
    val minimum = if (editingFrame) highestSaved else loadedRoll.lastFrameNumber.coerceAtLeast(1)
    val maximum = if (editingFrame) loadedRoll.frameCapacity else 1000
    AlertDialog(
      onDismissRequest = { if (!saving) editingNumber = null },
      title = { Text(if (editingFrame) res.getString(R.string.set_physical_frame) else res.getString(R.string.roll_capacity)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            if (editingFrame) res.getString(R.string.enter_the_last_frame_you_exposed_on_the_camera_this_does_n)
            else res.getString(R.string.choose_how_many_exposures_this_roll_holds)
          )
          OutlinedTextField(
            numberDraft, { numberDraft = it },
            label = { Text(if (editingFrame) res.getString(R.string.last_frame_exposed) else res.getString(R.string.frames_on_this_roll)) },
            singleLine = true, enabled = !saving,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = number == null || number !in minimum..maximum,
            supportingText = {
              Text(if (minimum <= maximum) res.getString(R.string.enter_a_number_from_to, minimum, maximum)
              else res.getString(R.string.increase_the_roll_capacity_before_changing_the_frame))
            }
          )
          if (editingFrame && number != null && number in minimum..maximum) {
            Text(if (number < loadedRoll.frameCapacity) res.getString(R.string.the_next_saved_frame_will_be, number + 1)
            else res.getString(R.string.this_roll_is_full_finish_it_or_increase_its_capacity))
          }
        }
      },
      confirmButton = {
        TextButton(enabled = !saving && number != null && number in minimum..maximum, onClick = {
          submittedNumber = number
          if (editingFrame) viewModel.setCurrentFrame(number!!) else viewModel.setCurrentRollFrameCapacity(number!!)
        }) { Text(if (saving) res.getString(R.string.saving) else res.getString(R.string.save)) }
      },
      dismissButton = { TextButton(onClick = { editingNumber = null }, enabled = !saving) { Text(res.getString(R.string.cancel)) } }
    )
  }

  activeEntry?.let { entry ->
    AlertDialog(
      onDismissRequest = { if (!saving) editingEntryId = null },
      title = { Text(res.getString(R.string.frame, entry.frameNumber)) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(entry.apertureText + " · " + ExposureCalculator.formatSeconds(entry.correctedSeconds))
          Text(listOfNotNull(entry.boxIso?.let { res.getString(R.string.box_iso_3) + it }, res.getString(R.string.exposed_at_ei) + entry.iso).joinToString(" · "))
          val photo = viewModel.photoFile(entry.photoFileName)?.takeIf { it.isFile }
          if (photo != null) {
            AsyncImage(model = photo, contentDescription = res.getString(R.string.reference_photo_for_frame, entry.frameNumber),
              modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Fit)
          } else if (entry.photoFileName != null) {
            Text(res.getString(R.string.photo_unavailable_on_this_device), style = MaterialTheme.typography.bodyMedium)
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(enabled = !saving, onClick = {
              photoTargetId = entry.id
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text(if (entry.photoFileName == null) res.getString(R.string.add_photo) else res.getString(R.string.replace_photo)) }
            if (entry.photoFileName != null) TextButton(enabled = !saving, onClick = { viewModel.updateLogPhoto(entry.id, null) }) {
              Text(res.getString(R.string.remove_photo))
            }
          }
          Text(res.getString(R.string.reference_photos_are_not_included_in_cloud_backups_or_csv), style = MaterialTheme.typography.bodySmall)
          OutlinedTextField(
            notesDraft, { notesDraft = it }, label = { Text(res.getString(R.string.note)) },
            placeholder = { Text(res.getString(R.string.subject_filter_location_or_anything_to_remember)) },
            minLines = 3, maxLines = 8, enabled = !saving, modifier = Modifier.fillMaxWidth(),
            isError = notesDraft.length > 5000,
            supportingText = if (notesDraft.length > 5000) { { Text(res.getString(R.string.use_5_000_characters_or_fewer)) } } else null
          )
        }
      },
      confirmButton = {
        TextButton(enabled = !saving && notesDraft.length <= 5000 && notesDraft != entry.notes, onClick = {
          submittedNotes = notesDraft
          viewModel.updateLogNotes(entry.id, notesDraft)
        }) { Text(if (saving) res.getString(R.string.saving) else res.getString(R.string.save_note)) }
      },
      dismissButton = { TextButton(onClick = { editingEntryId = null }, enabled = !saving) { Text(res.getString(R.string.close)) } }
    )
  }

  logs.firstOrNull { it.id == pendingDeleteId }?.let { entry ->
    AlertDialog(
      onDismissRequest = { pendingDeleteId = null },
      title = { Text(res.getString(R.string.delete_frame, entry.frameNumber)) },
      text = { Text(res.getString(R.string.this_removes_the_saved_exposure_from_it_cannot_be_undone, entry.rollName)) },
      confirmButton = {
        TextButton(enabled = !saving, onClick = { viewModel.deleteLogEntry(entry.id); pendingDeleteId = null }) {
          Text(res.getString(R.string.delete_frame_2), color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = { TextButton(onClick = { pendingDeleteId = null }) { Text(res.getString(R.string.keep_frame)) } }
    )
  }
  exportError?.let { message ->
    AlertDialog(onDismissRequest = { exportError = null }, title = { Text(res.getString(R.string.sharing_unavailable)) },
      text = { Text(message) }, confirmButton = { TextButton(onClick = { exportError = null }) { Text(res.getString(R.string.ok)) } })
  }
}

@Composable
private fun RollCard(roll: FilmRoll, state: String, onClick: () -> Unit) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(state, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(roll.name, style = MaterialTheme.typography.titleLarge)
        Text(rollFilmSummary(res, roll), style = MaterialTheme.typography.bodyMedium)
        Text(rollProcessingSummary(res, roll), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        Text(res.getString(R.string.frame_of, roll.lastFrameNumber, roll.frameCapacity), style = MaterialTheme.typography.bodyMedium)
      }
      Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
  }
}

private fun rollFilmSummary(res: android.content.res.Resources, roll: FilmRoll): String = listOfNotNull(
  res.filmName(roll.filmStockName).ifBlank { res.getString(R.string.unlisted_film) },
  roll.boxIso?.let { res.getString(R.string.box_iso_3) + it },
  "EI " + roll.iso,
  formatName(roll.format)
).joinToString(" · ")

private fun rollProcessingSummary(res: android.content.res.Resources, roll: FilmRoll): String =
  if (roll.pushStops == null) res.processingLabel(null) else res.getString(R.string.processing_requested) + res.processingLabel(roll.pushStops)

private fun formatName(name: String): String = CameraFormat.entries.firstOrNull { it.name == name }?.displayName ?: name

@Composable
private fun FilmLogRow(entry: FilmLogEntry, photo: File?, onOpen: () -> Unit, onDelete: () -> Unit) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val date = remember(entry.timestamp) { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.timestamp)) }
  val hasCorrection = !entry.isManual && entry.correctedSeconds.isFinite() &&
    entry.correctedSeconds > 0.0 && entry.correctedSeconds != entry.rawSeconds
  Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
    Row(Modifier.padding(start = 20.dp, top = 16.dp, bottom = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
      if (photo != null) {
        AsyncImage(model = photo, contentDescription = res.getString(R.string.reference_photo_for_frame, entry.frameNumber),
          modifier = Modifier.padding(end = 12.dp).size(64.dp).clip(MaterialTheme.shapes.small), contentScale = ContentScale.Crop)
      }
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(res.getString(R.string.frame, entry.frameNumber), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(entry.apertureText + " · " + ExposureCalculator.formatSeconds(entry.correctedSeconds), style = MaterialTheme.typography.titleLarge)
        if (entry.isManual) Text(res.getString(R.string.manual_record), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        if (entry.photoFileName != null && photo == null) Text(res.getString(R.string.photo_unavailable), style = MaterialTheme.typography.labelMedium)
        if (hasCorrection) Text(
          res.getString(R.string.metered_film_correction_applied, ExposureCalculator.formatSeconds(entry.rawSeconds)),
          style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(listOfNotNull(res.filmName(entry.filmStockName), entry.boxIso?.let { res.getString(R.string.box_iso_3) + it }, res.getString(R.string.exposed_at_ei) + entry.iso, entry.format).joinToString(" · "),
          style = MaterialTheme.typography.bodyMedium)
        if (entry.cameraName.isNotBlank() || entry.focalLengthMm > 0) {
          Text(listOfNotNull(entry.cameraName.takeIf { it.isNotBlank() }, entry.focalLengthMm.takeIf { it > 0 }?.let { "$it mm" }).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
          date + if (entry.hasMeterReading) " · EV " + String.format(Locale.getDefault(), "%.1f", entry.evValue) else "",
          style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(entry.notes.ifBlank { res.getString(R.string.tap_to_add_a_note) }, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis,
          color = if (entry.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
      }
      IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = res.getString(R.string.delete_frame_3, entry.frameNumber)) }
    }
  }
}

@Composable
fun SettingsScreen(
  viewModel: LightMeterViewModel,
  modifier: Modifier = Modifier,
  onOpenSunny16: () -> Unit = {},
  openCameraSetup: Boolean = false
) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val stocks by viewModel.allStocks.collectAsStateWithLifecycle()
  val addingFilm by viewModel.isAddingFilm.collectAsStateWithLifecycle()
  val filmAddedId by viewModel.filmAddedId.collectAsStateWithLifecycle()
  val saving by viewModel.isSaving.collectAsStateWithLifecycle()
  val cameras by viewModel.allCameraSetups.collectAsStateWithLifecycle()
  val currentCamera by viewModel.currentCameraSetup.collectAsStateWithLifecycle()
  val savingCamera by viewModel.isSavingCameraSetup.collectAsStateWithLifecycle()
  val cameraSavedId by viewModel.cameraSetupSavedId.collectAsStateWithLifecycle()
  val activeSource by viewModel.measurementSource.collectAsStateWithLifecycle()
  val offsets by viewModel.calibrationOffsets.collectAsStateWithLifecycle()
  var calibrationSourceName by rememberSaveable {
    mutableStateOf(if (viewModel.measurementSource.value == MeasurementSource.SENSOR) MeasurementSource.SENSOR.name else MeasurementSource.CAMERA.name)
  }
  val calibrationSource = MeasurementSource.valueOf(calibrationSourceName)
  val offset = offsets[calibrationSource] ?: 0f
  var showManualCalibration by rememberSaveable { mutableStateOf(false) }
  var showCalibration by rememberSaveable { mutableStateOf(false) }
  var hapticsEnabled by remember { mutableStateOf(viewModel.hapticManager.isHapticsEnabled) }
  var showAddFilm by rememberSaveable { mutableStateOf(false) }
  var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }
  var filmDetailsId by rememberSaveable { mutableStateOf<Int?>(null) }
  var showCamera by rememberSaveable { mutableStateOf(false) }
  var editingCameraId by rememberSaveable { mutableStateOf<Int?>(null) }
  var cameraOpenHandled by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(filmAddedId) {
    if (filmAddedId != null) { showAddFilm = false; viewModel.clearFilmAddedReceipt() }
  }
  LaunchedEffect(cameraSavedId) {
    if (cameraSavedId != null) { showCamera = false; viewModel.clearCameraSetupSavedReceipt() }
  }
  LaunchedEffect(openCameraSetup) {
    if (openCameraSetup && !cameraOpenHandled) {
      editingCameraId = null
      viewModel.clearCameraSetupSavedReceipt()
      showCamera = true
      cameraOpenHandled = true
    } else if (!openCameraSetup) cameraOpenHandled = false
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(res.getString(R.string.cameras), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
          TextButton(onClick = {
            editingCameraId = null
            viewModel.clearCameraSetupSavedReceipt()
            showCamera = true
          }, enabled = !savingCamera) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text(res.getString(R.string.add_camera_2), Modifier.padding(start = 4.dp))
          }
        }
        if (cameras.isEmpty()) Text(res.getString(R.string.save_your_camera_s_shutter_speeds_and_aperture_range), color = MaterialTheme.colorScheme.onSurfaceVariant)
        else TextButton(onClick = { viewModel.selectCameraSetup(null) }, enabled = !saving) { Text(res.getString(R.string.use_without_a_saved_camera)) }
      }
      items(cameras, key = { it.id }) { camera ->
        Row(Modifier.fillMaxWidth().selectable(
          selected = currentCamera?.id == camera.id, enabled = !saving, role = Role.RadioButton,
          onClick = { viewModel.selectCameraSetup(camera.id) }
        ),
          verticalAlignment = Alignment.CenterVertically) {
          RadioButton(selected = currentCamera?.id == camera.id, onClick = null)
          Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(camera.name, style = MaterialTheme.typography.titleMedium)
            Text(formatName(camera.format) + " · " + camera.focalLengthMm + " mm", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          IconButton(enabled = !savingCamera, onClick = {
            editingCameraId = camera.id
            viewModel.clearCameraSetupSavedReceipt()
            showCamera = true
          }) { Icon(Icons.Default.Edit, contentDescription = res.getString(R.string.edit) + camera.name) }
        }
      }
      item {
        Card(Modifier.fillMaxWidth()) {
          Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(res.getString(R.string.calibration), style = MaterialTheme.typography.titleLarge)
            Text(res.getString(R.string.compare_a_held_reading_with_a_trusted_meter_camera_and_lig),
              style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { showCalibration = true }, enabled = activeSource != MeasurementSource.SUNNY_16 && !saving) {
              Text(res.getString(R.string.compare_with_a_reference_meter))
            }
            if (activeSource == MeasurementSource.SUNNY_16) Text(res.getString(R.string.choose_camera_or_light_sensor_on_the_meter_before_calibrat), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = { showManualCalibration = !showManualCalibration }) {
              Text(if (showManualCalibration) res.getString(R.string.hide_manual_adjustment) else res.getString(R.string.manual_adjustment))
            }
            if (showManualCalibration) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = calibrationSource == MeasurementSource.CAMERA,
                  onClick = { calibrationSourceName = MeasurementSource.CAMERA.name },
                  label = { Text(res.getString(R.string.camera_2)) }, modifier = Modifier.weight(1f)
                )
                FilterChip(
                  selected = calibrationSource == MeasurementSource.SENSOR,
                  onClick = { calibrationSourceName = MeasurementSource.SENSOR.name },
                  label = { Text(res.getString(R.string.light_sensor_2)) }, modifier = Modifier.weight(1f)
                )
              }
              Text(String.format(Locale.getDefault(), "%+.1f EV", offset), style = MaterialTheme.typography.headlineSmall)
              Slider(
                value = offset, onValueChange = { viewModel.setCalibrationOffset(it, calibrationSource) },
                valueRange = -3f..3f, steps = 11, enabled = !saving,
                modifier = Modifier.semantics { contentDescription = res.getString(R.string.calibration_offset_in_ev) }
              )
              TextButton(enabled = offset != 0f && !saving, onClick = { viewModel.setCalibrationOffset(0f, calibrationSource) }) {
                Text(res.getString(R.string.reset_this_source))
              }
            }
          }
        }
      }
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(res.getString(R.string.haptic_feedback), style = MaterialTheme.typography.titleMedium)
            Text(res.getString(R.string.a_small_tick_when_you_adjust_exposure), color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(
            modifier = Modifier.semantics { contentDescription = res.getString(R.string.haptic_feedback) }, checked = hapticsEnabled,
            onCheckedChange = { hapticsEnabled = it; viewModel.setHapticsEnabled(it) }
          )
        }
      }
      item { TextButton(onClick = onOpenSunny16) { Text(res.getString(R.string.sunny_16_guide)) }; HorizontalDivider() }
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(res.getString(R.string.film_library), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
          TextButton(onClick = { viewModel.clearFilmAddedReceipt(); showAddFilm = true }) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text(res.getString(R.string.add_film), Modifier.padding(start = 4.dp))
          }
        }
      }
      items(stocks, key = { it.id }) { film ->
        Row(
          Modifier.fillMaxWidth().clickable { filmDetailsId = film.id },
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(film.name, style = MaterialTheme.typography.titleMedium)
            Text(res.filmLabel(film.brand) + " · ISO " + film.iso + " · " + res.filmLabel(film.type), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(film.correctionLabel(res), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
          }
          if (film.isCustom) {
            IconButton(onClick = { pendingDeleteId = film.id }) { Icon(Icons.Default.DeleteOutline, contentDescription = res.getString(R.string.delete) + film.name) }
          } else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
      }
    }
  }

  if (showCamera) CameraSetupDialog(
    initial = cameras.firstOrNull { it.id == editingCameraId },
    saving = savingCamera,
    onDismiss = { showCamera = false },
    onSave = viewModel::saveCameraSetup
  )
  if (showCalibration) CalibrationDialog(viewModel, onDismiss = { showCalibration = false })
  stocks.firstOrNull { it.id == filmDetailsId }?.let { FilmDetailsDialog(it) { filmDetailsId = null } }
  if (showAddFilm) AddFilmDialog(addingFilm, { showAddFilm = false }, viewModel::addCustomFilmStock)
  stocks.firstOrNull { it.id == pendingDeleteId }?.let { film ->
    AlertDialog(
      onDismissRequest = { pendingDeleteId = null },
      title = { Text(res.getString(R.string.delete_2, film.name)) },
      text = { Text(res.getString(R.string.this_removes_the_custom_film_profile_saved_exposures_are_k)) },
      confirmButton = {
        TextButton(enabled = !saving, onClick = { viewModel.deleteFilmStock(film.id); pendingDeleteId = null }) {
          Text(res.getString(R.string.delete_film), color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = { TextButton(onClick = { pendingDeleteId = null }) { Text(res.getString(R.string.keep_film)) } }
    )
  }
}
