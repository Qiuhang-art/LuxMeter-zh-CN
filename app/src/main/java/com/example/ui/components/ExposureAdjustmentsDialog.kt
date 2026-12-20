package com.example.ui.components

import com.example.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExposureAdjustmentsDialog(
  exposureCompensation: Double,
  filterStops: Double,
  onCompensationChanged: (Double) -> Unit,
  onFilterStopsChanged: (Double) -> Unit,
  onReset: () -> Unit,
  onDismiss: () -> Unit
) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  var filterText by rememberSaveable { mutableStateOf(formatExposureInput(filterStops)) }
  LaunchedEffect(filterStops) { filterText = formatExposureInput(filterStops) }
  val filterValue = parseExposureInput(filterText)
  val validFilter = filterValue != null && filterValue in 0.0..16.0
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(res.getString(R.string.exposure_adjustments)) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(res.getString(R.string.exposure_compensation), style = MaterialTheme.typography.titleMedium)
        Text(res.getString(R.string.positive_values_give_more_exposure_adjust_in_stop_steps), style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          IconButton(enabled = exposureCompensation > -3.0, onClick = {
            onCompensationChanged(((exposureCompensation * 3).roundToInt() - 1).coerceAtLeast(-9) / 3.0)
          }) { Icon(Icons.Default.Remove, contentDescription = res.getString(R.string.decrease_exposure_compensation)) }
          Text(formatCompensation(exposureCompensation), style = MaterialTheme.typography.titleLarge)
          IconButton(enabled = exposureCompensation < 3.0, onClick = {
            onCompensationChanged(((exposureCompensation * 3).roundToInt() + 1).coerceAtMost(9) / 3.0)
          }) { Icon(Icons.Default.Add, contentDescription = res.getString(R.string.increase_exposure_compensation)) }
        }
        OutlinedTextField(
          value = filterText,
          onValueChange = { text ->
            filterText = text
            parseExposureInput(text)?.takeIf { it in 0.0..16.0 }?.let(onFilterStopsChanged)
          },
          label = { Text(res.getString(R.string.filter_strength_stops)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          isError = !validFilter,
          supportingText = { Text(if (validFilter) res.getString(R.string.enter_light_lost_to_the_filter_for_example_3_for_an_nd8_fi) else res.getString(R.string.enter_a_filter_strength_from_0_to_16_stops)) }
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(0, 3, 6, 10).forEach { stops ->
            TextButton(onClick = {
              filterText = stops.toString()
              onFilterStopsChanged(stops.toDouble())
            }, modifier = Modifier.heightIn(min = 48.dp)) { Text(if (stops == 0) res.getString(R.string.no_filter) else res.getString(R.string.stops, stops)) }
          }
        }
        Text(res.getString(R.string.changes_apply_to_the_meter_immediately_film_correction_is), style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = {
          onReset()
          filterText = formatExposureInput(0.0)
        }) { Text(res.getString(R.string.reset_adjustments)) }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss, enabled = validFilter) { Text(res.getString(R.string.done)) } }
  )
}

internal fun formatCompensation(value: Double): String = String.format(Locale.getDefault(), "%+.2f EV", value)
