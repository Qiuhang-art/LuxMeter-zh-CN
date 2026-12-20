package com.example.ui.components

import com.example.R
import com.example.filmLabel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FilmStock
import com.example.sensor.ExposureCalculator
import java.text.NumberFormat
import java.text.ParsePosition
import java.util.Locale
import kotlin.math.pow

@Composable
fun AddFilmDialog(saving: Boolean, onDismiss: () -> Unit, onAdd: (FilmStock) -> Unit) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  var name by rememberSaveable { mutableStateOf("") }
  var brand by rememberSaveable { mutableStateOf("") }
  var isoText by rememberSaveable { mutableStateOf("400") }
  var type by rememberSaveable { mutableStateOf("Color Negative") }
  var showTypes by rememberSaveable { mutableStateOf(false) }
  var hasProfile by rememberSaveable { mutableStateOf(false) }
  var exponentText by rememberSaveable { mutableStateOf(NumberFormat.getNumberInstance().format(1.25)) }
  val iso = isoText.toIntOrNull()
  val exponent = parseReciprocityExponent(exponentText)
  val film = createUnlistedFilm(name, brand, iso, type, hasProfile, exponent)

  AlertDialog(
    onDismissRequest = { if (!saving) onDismiss() },
    title = { Text(res.getString(R.string.add_unlisted_film)) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text(res.getString(R.string.film_name)) }, singleLine = true, enabled = !saving)
        OutlinedTextField(brand, { brand = it }, label = { Text(res.getString(R.string.brand_optional)) }, singleLine = true, enabled = !saving)
        OutlinedTextField(
          isoText, { isoText = it }, label = { Text(res.getString(R.string.box_iso)) }, singleLine = true, enabled = !saving,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          isError = iso == null || iso !in 1..12800,
          supportingText = if (iso != null && iso in 1..12800) null else { { Text(res.getString(R.string.enter_an_iso_from_1_to_12_800)) } }
        )
        Box {
          OutlinedButton(onClick = { showTypes = true }, enabled = !saving) { Text(res.filmLabel(type)) }
          DropdownMenu(expanded = showTypes, onDismissRequest = { showTypes = false }) {
            listOf("Color Negative", "Black & White", "Color Slide", "Tungsten Cine").forEach { value ->
              DropdownMenuItem(text = { Text(res.filmLabel(value)) }, onClick = { type = value; showTypes = false })
            }
          }
        }
        Row(
          Modifier.fillMaxWidth().toggleable(
            value = hasProfile, enabled = !saving, role = Role.Checkbox, onValueChange = { hasProfile = it }
          ),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Checkbox(checked = hasProfile, onCheckedChange = null, enabled = !saving)
          Text(res.getString(R.string.i_have_a_tested_long_exposure_profile), Modifier.weight(1f).padding(start = 8.dp))
        }
        if (hasProfile) {
          OutlinedTextField(
            exponentText, { exponentText = it }, label = { Text(res.getString(R.string.reciprocity_exponent)) },
            singleLine = true, enabled = !saving, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = !isValidReciprocityExponent(exponent),
            supportingText = { Text(res.getString(R.string.use_your_tested_t_exponent_corrected_exposures_must_stay_w)) }
          )
        } else Text(res.getString(R.string.film_correction_unknown_metered_settings_are_available_rec), style = MaterialTheme.typography.bodyMedium)
      }
    },
    confirmButton = {
      TextButton(enabled = !saving && film != null, onClick = {
        if (!saving && film != null) onAdd(film)
      }) { Text(if (saving) res.getString(R.string.saving_film) else res.getString(R.string.save_film)) }
    },
    dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text(res.getString(R.string.cancel)) } }
  )
}

internal fun isValidReciprocityExponent(exponent: Double?): Boolean =
  exponent != null && exponent.isFinite() && exponent >= 1.0 &&
    ExposureCalculator.SHUTTER_SECONDS.max().pow(exponent) <= ExposureCalculator.MAX_EXPOSURE_SECONDS

internal fun parseReciprocityExponent(text: String, locale: Locale = Locale.getDefault()): Double? {
  val input = text.trim()
  val format = NumberFormat.getNumberInstance(locale).apply { isGroupingUsed = false }
  val position = ParsePosition(0)
  val number = format.parse(input, position)?.toDouble() ?: return null
  return number.takeIf { position.index == input.length && it.isFinite() }
}

internal fun createUnlistedFilm(
  name: String, brand: String, iso: Int?, type: String, hasProfile: Boolean, exponent: Double?
): FilmStock? {
  if (name.isBlank() || iso == null || iso !in 1..12800 ||
    type !in listOf("Color Negative", "Black & White", "Color Slide", "Tungsten Cine") ||
    (hasProfile && !isValidReciprocityExponent(exponent))) return null
  return FilmStock(
    name = name.trim(), brand = brand.trim().ifBlank { "Custom" }, iso = iso, type = type,
    reciprocityFactor = if (hasProfile) exponent!! else 1.0,
    description = if (hasProfile) "Custom tested film profile" else "Unlisted film",
    badgeStyle = "CUSTOM", isCustom = true, hasReciprocityProfile = hasProfile
  )
}
