package com.example.ui.components

import com.example.R
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sensor.ExposureCalculator
import coil.compose.AsyncImage
import java.text.NumberFormat
import java.text.ParsePosition
import java.util.Locale

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun ManualExposureDialog(
  initialAperture: Double,
  initialSeconds: Double,
  saving: Boolean,
  onSave: (Double, Double, String) -> Unit,
  onDismiss: () -> Unit,
  rollSummary: String? = null,
  onSaveWithPhoto: ((Double, Double, String, Uri?) -> Unit)? = null
) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  var apertureText by rememberSaveable { mutableStateOf(formatExposureInput(initialAperture)) }
  var secondsText by rememberSaveable { mutableStateOf(if (initialSeconds > 0) formatExposureInput(initialSeconds) else "") }
  var notes by rememberSaveable { mutableStateOf("") }
  var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) photoUri = uri.toString()
  }
  val aperture = parseExposureInput(apertureText)
  val seconds = parseReferenceSeconds(secondsText)
  val apertureValid = aperture != null && aperture in 1.0..64.0
  val secondsValid = seconds != null && seconds > 0.0 && seconds <= ExposureCalculator.MAX_EXPOSURE_SECONDS
  AlertDialog(
    onDismissRequest = { if (!saving) onDismiss() },
    title = { Text(res.getString(R.string.record_manual_exposure)) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rollSummary?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
        Text(res.getString(R.string.enter_the_settings_you_used_this_records_your_choice_witho), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
          value = apertureText, onValueChange = { apertureText = it },
          label = { Text(res.getString(R.string.aperture_f_number)) }, singleLine = true, enabled = !saving,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          isError = !apertureValid,
          supportingText = { if (!apertureValid) Text(res.getString(R.string.enter_an_f_number_from_1_to_64)) }
        )
        OutlinedTextField(
          value = secondsText, onValueChange = { secondsText = it },
          label = { Text(res.getString(R.string.actual_shutter_time_seconds)) }, singleLine = true, enabled = !saving,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
          isError = secondsText.isNotEmpty() && !secondsValid,
          supportingText = { Text(if (secondsText.isNotEmpty() && !secondsValid) res.getString(R.string.enter_more_than_0_and_at_most_86_400_seconds) else res.getString(R.string.enter_1_125_0_008_or_a_longer_time_in_seconds)) }
        )
        OutlinedTextField(
          value = notes, onValueChange = { notes = it }, label = { Text(res.getString(R.string.notes_optional)) },
          enabled = !saving, minLines = 2, maxLines = 4, isError = notes.length > 5000,
          supportingText = { if (notes.length > 5000) Text(res.getString(R.string.keep_notes_within_5_000_characters)) }
        )
        if (onSaveWithPhoto != null) {
          photoUri?.let { uri ->
            AsyncImage(model = Uri.parse(uri), contentDescription = res.getString(R.string.selected_reference_photo),
              modifier = Modifier.fillMaxWidth().height(120.dp), contentScale = ContentScale.Fit)
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(enabled = !saving, onClick = {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text(if (photoUri == null) res.getString(R.string.add_photo) else res.getString(R.string.replace_photo)) }
            if (photoUri != null) TextButton(enabled = !saving, onClick = { photoUri = null }) { Text(res.getString(R.string.remove_photo)) }
          }
          Text(res.getString(R.string.photo_is_optional_reference_photos_are_not_included_in_clo), style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      TextButton(enabled = !saving && apertureValid && secondsValid && notes.length <= 5000, onClick = {
        if (apertureValid && secondsValid) {
          if (onSaveWithPhoto != null) onSaveWithPhoto(aperture!!, seconds!!, notes.trim(), photoUri?.let(Uri::parse))
          else onSave(aperture!!, seconds!!, notes.trim())
        }
      }) { Text(if (saving) res.getString(R.string.saving) else res.getString(R.string.save_manual_record)) }
    },
    dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text(res.getString(R.string.cancel)) } }
  )
}

internal fun parseExposureInput(text: String, locale: Locale = Locale.getDefault()): Double? {
  val input = text.trim()
  val position = ParsePosition(0)
  val number = NumberFormat.getNumberInstance(locale).apply { isGroupingUsed = false }.parse(input, position)?.toDouble()
  return number?.takeIf { position.index == input.length && it.isFinite() }
}

internal fun formatExposureInput(value: Double): String = NumberFormat.getNumberInstance().apply {
  isGroupingUsed = false
  maximumFractionDigits = 6
}.format(value)
