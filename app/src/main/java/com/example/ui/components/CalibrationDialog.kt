package com.example.ui.components

import com.example.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sensor.ExposureCalculator
import com.example.ui.meter.LightMeterViewModel
import com.example.ui.meter.MeasurementSource
import com.example.ui.meter.ReadingStatus
import java.util.Locale

@Composable
fun CalibrationDialog(viewModel: LightMeterViewModel, onDismiss: () -> Unit) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val sourceName = rememberSaveable { viewModel.measurementSource.value.name }
  val source = MeasurementSource.valueOf(sourceName)
  val activeSource by viewModel.measurementSource.collectAsStateWithLifecycle()
  val readingStatus by viewModel.readingStatus.collectAsStateWithLifecycle()
  val measuredEv by viewModel.measuredEv100.collectAsStateWithLifecycle()
  val readingMessage by viewModel.readingMessage.collectAsStateWithLifecycle()
  val saving by viewModel.isSaving.collectAsStateWithLifecycle()
  var apertureText by rememberSaveable { mutableStateOf("") }
  var shutterText by rememberSaveable { mutableStateOf("") }
  var isoText by rememberSaveable { mutableStateOf(viewModel.activeIso.toString()) }
  val supportedSource = source != MeasurementSource.SUNNY_16
  val sameSource = activeSource == source
  val validReading = supportedSource && sameSource && measuredEv?.isFinite() == true &&
    (readingStatus == ReadingStatus.LIVE || readingStatus == ReadingStatus.HELD)
  val held = validReading && readingStatus == ReadingStatus.HELD
  val aperture = parseLocalizedDecimal(apertureText)
  val seconds = parseReferenceSeconds(shutterText)
  val iso = isoText.trim().toIntOrNull()
  val apertureValid = aperture != null && aperture in 1.0..64.0
  val isoValid = iso != null && iso in 1..102400
  val referenceValid = apertureValid && seconds != null && isoValid
  val proposed = if (held && referenceValid) viewModel.proposeCalibrationOffset(aperture!!, seconds!!, iso!!) else null
  val sourceLabel = if (source == MeasurementSource.CAMERA) res.getString(R.string.camera) else res.getString(R.string.light_sensor)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (supportedSource) res.getString(R.string.calibrate, sourceLabel) else res.getString(R.string.guided_calibration)) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
          !supportedSource -> Text(res.getString(R.string.sunny_16_is_an_estimate_and_cannot_be_calibrated_on_meter))
          !sameSource -> Text(res.getString(R.string.the_measuring_source_changed_close_this_dialog_and_restart))
          !validReading -> {
            Text(res.getString(R.string.label_1_capture_a_reading), style = MaterialTheme.typography.titleMedium)
            Text(res.getString(R.string.on_meter_compare_the_with_a_trusted_meter_in_steady_light, sourceLabel))
            readingMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
          }
          !held -> {
            Text(res.getString(R.string.label_1_hold_the_reading), style = MaterialTheme.typography.titleMedium)
            Text(if (source == MeasurementSource.CAMERA)
              res.getString(R.string.aim_both_meters_at_the_same_evenly_lit_neutral_subject_kee)
            else res.getString(R.string.place_the_phone_and_reference_meter_in_the_same_steady_lig))
            Button(onClick = viewModel::toggleHold, enabled = !saving) { Text(res.getString(R.string.hold_reading)) }
          }
          else -> {
            Text(res.getString(R.string.label_1_reading_held), style = MaterialTheme.typography.titleMedium)
            Text(String.format(Locale.getDefault(), res.getString(R.string.current_calibration_1f_ev), viewModel.calibrationOffsetFor(source)))
            Text(res.getString(R.string.label_2_enter_the_reference_reading), style = MaterialTheme.typography.titleMedium)
            Text(res.getString(R.string.use_the_trusted_meter_s_settings_for_the_same_light_before))
            OutlinedTextField(
              apertureText, { apertureText = it }, label = { Text(res.getString(R.string.reference_aperture_f_number)) },
              modifier = Modifier.fillMaxWidth(), singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              isError = apertureText.isNotBlank() && !apertureValid,
              supportingText = { Text(res.getString(R.string.enter_a_value_from_1_to_64)) }
            )
            OutlinedTextField(
              shutterText, { shutterText = it }, label = { Text(res.getString(R.string.reference_shutter_speed)) },
              placeholder = { Text("1/125") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
              isError = shutterText.isNotBlank() && seconds == null,
              supportingText = { Text(res.getString(R.string.use_a_fraction_or_seconds_up_to_one_day)) }
            )
            OutlinedTextField(
              isoText, { isoText = it }, label = { Text(res.getString(R.string.reference_iso)) },
              modifier = Modifier.fillMaxWidth(), singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              isError = isoText.isNotBlank() && !isoValid,
              supportingText = { Text("1–102,400") }
            )
            if (referenceValid) {
              if (proposed != null) {
                Text(res.getString(R.string.label_3_apply_calibration), style = MaterialTheme.typography.titleMedium)
                Text(String.format(Locale.getDefault(), "%+.1f EV", proposed), style = MaterialTheme.typography.headlineMedium)
                Text(res.getString(R.string.this_replaces_the_offset_on_this_phone_check_it_in_another, sourceLabel))
              } else {
                Text(res.getString(R.string.the_difference_is_beyond_3_ev_check_the_reference_settings), color = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }
    },
    confirmButton = {
      if (held) TextButton(enabled = proposed != null && !saving, onClick = {
        if (!viewModel.isSaving.value && viewModel.measurementSource.value == source &&
          viewModel.readingStatus.value == ReadingStatus.HELD && referenceValid) {
          viewModel.proposeCalibrationOffset(aperture!!, seconds!!, iso!!)?.let { offset ->
            viewModel.setCalibrationOffset(offset, source)
            onDismiss()
          }
        }
      }) { Text(res.getString(R.string.apply_calibration)) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(if (held || validReading) res.getString(R.string.cancel) else res.getString(R.string.close)) } }
  )
}

internal fun parseReferenceSeconds(text: String, locale: Locale = Locale.getDefault()): Double? {
  val parts = text.trim().removeSuffix("s").split('/')
  val seconds = when (parts.size) {
    1 -> parseLocalizedDecimal(parts[0], locale)
    2 -> parseLocalizedDecimal(parts[0], locale)?.let { numerator ->
      parseLocalizedDecimal(parts[1], locale)?.takeIf { it > 0.0 }?.let { numerator / it }
    }
    else -> null
  }
  return seconds?.takeIf { it.isFinite() && it > 0.0 && it <= ExposureCalculator.MAX_EXPOSURE_SECONDS }
}
