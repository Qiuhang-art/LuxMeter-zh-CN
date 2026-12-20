package com.example.ui.components

import com.example.R
import com.example.filmLabel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.FilmStock
import com.example.processingLabel
import com.example.sensor.ExposureCalculator
import com.example.sensor.HapticManager

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilmStockPickerSheet(
  stocks: List<FilmStock>,
  selectedStock: FilmStock?,
  customIso: Int?,
  pushStops: Int?,
  hapticManager: HapticManager,
  onApply: (FilmStock?, Int, Int?, Boolean) -> Boolean,
  needsConfirmation: (FilmStock?, Int, Int?) -> Boolean,
  onDismiss: () -> Unit,
  onAddCustomFilm: (() -> Unit)? = null,
  newFilmId: Int? = null
) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showIsoMenu by rememberSaveable { mutableStateOf(false) }
  var detailsFilmId by rememberSaveable { mutableStateOf<Int?>(null) }
  var draftStockId by rememberSaveable { mutableStateOf(selectedStock?.id) }
  var draftIso by rememberSaveable { mutableIntStateOf(customIso ?: selectedStock?.iso ?: 400) }
  var draftPushStops by rememberSaveable { mutableStateOf(pushStops) }
  var showConfirmation by rememberSaveable { mutableStateOf(false) }
  var query by rememberSaveable { mutableStateOf("") }
  var filmType by rememberSaveable { mutableStateOf("All") }
  var showAll by rememberSaveable { mutableStateOf(false) }
  var selectedNewFilmId by rememberSaveable { mutableStateOf<Int?>(null) }
  val draftStock = stocks.firstOrNull { it.id == draftStockId }
    ?: selectedStock?.takeIf { it.id == draftStockId }
  val validSettings = draftIso in 1..102400 && (draftStock == null || draftStock.iso > 0) &&
    (draftPushStops?.let { it in 0..4 && (it == 0 || draftStock?.isoForPush(it) != null) } ?: true)
  val view = LocalView.current
  val filteredStocks = stocks.filter { film ->
    val matchesType = when (filmType) {
      "Color" -> film.type == "Color Negative" || film.type == "Tungsten Cine"
      "B&W" -> film.type == "Black & White"
      "Slide" -> film.type == "Color Slide"
      else -> true
    }
    matchesType && "${film.brand} ${film.name} ${film.iso} ${res.filmLabel(film.type)}".contains(query.trim(), ignoreCase = true)
  }
  val visibleStocks = if (showAll) filteredStocks else filteredStocks.take(9)

  LaunchedEffect(newFilmId, stocks) {
    stocks.firstOrNull { newFilmId != null && newFilmId != selectedNewFilmId && it.id == newFilmId }?.let { film ->
      selectedNewFilmId = film.id
      draftStockId = film.id
      draftIso = film.iso
      draftPushStops = 0
      query = film.name
      filmType = "All"
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(Modifier.fillMaxWidth().fillMaxHeight(0.9f).padding(horizontal = 24.dp)) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(res.getString(R.string.film_speed), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = res.getString(R.string.close_film_picker)) }
      }
      LazyVerticalGrid(
        columns = GridCells.Adaptive(96.dp * LocalDensity.current.fontScale),
        modifier = Modifier.weight(1f).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
      ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(res.getString(R.string.film_presets, stocks.size), style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (onAddCustomFilm != null) {
              OutlinedButton(onClick = onAddCustomFilm, modifier = Modifier.fillMaxWidth()) {
                Text(res.getString(R.string.add_custom_film))
              }
            }
            TextField(
              value = query,
              onValueChange = { query = it; showAll = false },
              modifier = Modifier.fillMaxWidth().semantics { contentDescription = res.getString(R.string.search_films) },
              placeholder = { Text(res.getString(R.string.search_films)) },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
              trailingIcon = if (query.isNotEmpty()) ({
                IconButton(onClick = { query = ""; showAll = false }) {
                  Icon(Icons.Default.Close, contentDescription = res.getString(R.string.clear_film_search))
                }
              }) else null,
              singleLine = true,
              shape = MaterialTheme.shapes.small,
              colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
              )
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("All", "Color", "B&W", "Slide").forEach { type ->
                FilterChip(
                  selected = filmType == type,
                  onClick = { filmType = type; showAll = false },
                  label = { Text(res.filmLabel(type)) }
                )
              }
            }
          }
        }
        items(visibleStocks, key = { it.id }) { film ->
          val selected = draftStockId == film.id
          Column(
            modifier = Modifier.fillMaxWidth()
              .selectable(selected = selected, role = Role.RadioButton, onClick = {
                hapticManager.performDialClick(view)
                if (draftStockId != film.id) {
                  draftStockId = film.id
                  draftIso = film.iso
                  draftPushStops = 0
                }
              })
              .semantics {
                contentDescription = "${res.filmLabel(film.brand)} ${film.name} · ISO ${film.iso} · ${res.filmLabel(film.type)} · ${film.correctionLabel(res)}"
              },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Box(
              Modifier.fillMaxWidth().height(104.dp).background(
                if (selected) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow,
                MaterialTheme.shapes.medium
              ),
              contentAlignment = Alignment.Center
            ) {
              CartoonFilmRoll(stock = film, size = 76.dp, isSelected = selected)
              IconButton(onClick = { detailsFilmId = film.id },
                modifier = Modifier.align(Alignment.TopEnd).size(40.dp)) {
                Icon(Icons.Default.Info, contentDescription = res.getString(R.string.details_for, film.name),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
              }
              if (selected) {
                Icon(Icons.Default.Check, contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape).padding(3.dp).size(12.dp))
              }
            }
            Text(film.name, style = MaterialTheme.typography.labelLarge,
              textAlign = TextAlign.Center)
            Text("${res.filmLabel(film.brand)} · ISO ${film.iso}", style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center)
          }
        }
        if (filteredStocks.size > 9) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            TextButton(onClick = { showAll = !showAll }, modifier = Modifier.fillMaxWidth()) {
              Text(if (showAll) res.getString(R.string.show_fewer_films) else res.getString(R.string.view_all_films, filteredStocks.size))
            }
          }
        }
        if (filteredStocks.isEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Text(if (stocks.isEmpty()) res.getString(R.string.your_film_library_is_loading) else res.getString(R.string.no_matching_films),
              style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 20.dp))
          }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalDivider()
            draftStock?.let {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(if (it.name.startsWith(it.brand, ignoreCase = true)) it.name else "${res.filmLabel(it.brand)} ${it.name}",
                    style = MaterialTheme.typography.titleMedium)
                  Text(res.getString(R.string.box_iso_2, it.iso, res.filmLabel(it.type)), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(it.correctionLabel(res), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { detailsFilmId = it.id }) {
                  Icon(Icons.Default.Info, contentDescription = res.getString(R.string.selected_film_details))
                }
              }
            }
          }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(res.getString(R.string.push_processing), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              (0..4).forEach { stops ->
                val quickIso = if (stops == 0) draftStock?.isoForPush(0) ?: draftIso else draftStock?.isoForPush(stops)
                FilterChip(
                  selected = draftPushStops == stops && draftIso == quickIso,
                  enabled = quickIso != null,
                  onClick = {
                    quickIso?.let {
                      hapticManager.performDialClick(view)
                      draftIso = it
                      draftPushStops = stops
                    }
                  },
                  label = { Text(if (stops == 0) res.getString(R.string.normal) else "+$stops") }
                )
              }
            }
          }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(res.getString(R.string.meter_at_ei, draftIso), style = MaterialTheme.typography.titleLarge)
            Text(if (draftPushStops == null) res.processingLabel(null) else res.getString(R.string.ask_lab, res.processingLabel(draftPushStops)),
              style = MaterialTheme.typography.bodyMedium)
            Text(res.getString(R.string.development_applies_to_the_whole_roll), style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (draftStock == null) {
              Text(res.getString(R.string.choose_a_film_to_use_push_choices), style = MaterialTheme.typography.bodyMedium)
            } else if (draftStock.isoForPush(4) == null) {
              Text(res.getString(R.string.some_choices_exceed_the_meter_s_iso_limit), style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Text(res.getString(R.string.shooting_iso), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
              Box {
                OutlinedButton(onClick = { showIsoMenu = true }) { Text("ISO $draftIso") }
                DropdownMenu(expanded = showIsoMenu, onDismissRequest = { showIsoMenu = false }) {
                  (ExposureCalculator.STANDARD_ISOS + listOfNotNull(draftIso, draftStock?.iso)).distinct().sorted().forEach { value ->
                    DropdownMenuItem(
                      text = { Text("ISO $value") },
                      onClick = {
                        hapticManager.performDialClick(view)
                        draftIso = value
                        showIsoMenu = false
                      }
                    )
                  }
                }
              }
            }
            Text(res.getString(R.string.custom_iso_changes_metering_development_stays_as_shown), style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (draftStock != null && draftIso != draftStock.iso) {
              TextButton(onClick = { draftIso = draftStock.iso }) { Text(res.getString(R.string.use_box_speed_iso, draftStock.iso)) }
            }
          }
        }
      }
      Button(
        enabled = validSettings,
        onClick = {
          if (needsConfirmation(draftStock, draftIso, draftPushStops)) showConfirmation = true
          else if (onApply(draftStock, draftIso, draftPushStops, false)) onDismiss()
        },
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).heightIn(min = 54.dp)
      ) { Text(res.getString(R.string.use_for_this_roll)) }
    }
  }
  if (showConfirmation) {
    FilmSettingsConfirmation(draftIso, draftPushStops,
      onConfirm = {
        if (onApply(draftStock, draftIso, draftPushStops, true)) {
          showConfirmation = false
          onDismiss()
        }
      },
      onDismiss = { showConfirmation = false }
    )
  }
  stocks.firstOrNull { it.id == detailsFilmId }?.let { film ->
    FilmDetailsDialog(stock = film, onDismiss = { detailsFilmId = null })
  }
}

@Composable
internal fun FilmSettingsConfirmation(iso: Int, pushStops: Int?, onConfirm: () -> Unit, onDismiss: () -> Unit) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(res.getString(R.string.change_this_roll)) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(res.getString(R.string.meter_at_ei_2, iso, res.processingLabel(pushStops)))
        Text(res.getString(R.string.this_changes_the_roll_s_metering_and_development_settings))
      }
    },
    confirmButton = {
      // Material 3 1.3.0 clips wrapped actions when its reversed rows have unequal heights.
      Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onConfirm) { Text(res.getString(R.string.apply_to_whole_roll)) }
        TextButton(onClick = onDismiss) { Text(res.getString(R.string.keep_current_settings)) }
      }
    }
  )
}
