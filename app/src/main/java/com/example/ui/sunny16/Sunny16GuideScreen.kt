package com.example.ui.sunny16

import com.example.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CameraFormat
import com.example.processingLabel
import com.example.sensor.ExposureCalculator
import com.example.ui.components.FilmSettingsConfirmation
import com.example.ui.meter.LightMeterViewModel
import kotlin.math.abs
import kotlin.math.log2

enum class Sunny16Condition(
  val apertureNumber: Double,
  val apertureLabel: String,
  val title: Int,
  val description: Int,
  val shadowQuality: Int,
  val icon: ImageVector,
  val evAtIso100: Int
) {
  SNOW_SAND(22.0, "f/22", R.string.snow_or_bright_sand, R.string.bright_reflective_ground_in_direct_sun, R.string.very_sharp_shadows, Icons.Default.LightMode, 16),
  SUNNY(16.0, "f/16", R.string.full_sun, R.string.direct_unobstructed_sunlight, R.string.sharp_shadows, Icons.Default.WbSunny, 15),
  HAZY_SUN(11.0, "f/11", R.string.hazy_sun, R.string.sunlight_through_thin_cloud, R.string.soft_edged_shadows, Icons.Default.CloudQueue, 14),
  OVERCAST(8.0, "f/8", R.string.overcast, R.string.light_grey_clouds_cover_the_sky, R.string.faint_shadows, Icons.Default.WbCloudy, 13),
  HEAVY_OVERCAST(5.6, "f/5.6", R.string.heavy_cloud_or_open_shade, R.string.dark_cloud_or_shade_beneath_an_open_sky, R.string.no_distinct_shadows, Icons.Default.Cloud, 12),
  DEEP_SHADE(4.0, "f/4", R.string.deep_shade, R.string.dense_trees_a_porch_or_a_sheltered_alley, R.string.very_little_daylight, Icons.Default.Nightlight, 11)
}

@Composable
fun Sunny16GuideScreen(
  viewModel: LightMeterViewModel,
  onApplyPreset: ((Sunny16Condition, CameraFormat, Int) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val format by viewModel.selectedFormat.collectAsStateWithLifecycle()
  val stock by viewModel.selectedFilmStock.collectAsStateWithLifecycle()
  val pushStops by viewModel.pushStops.collectAsStateWithLifecycle()
  val initialIso = rememberSaveable { viewModel.activeIso }
  var iso by rememberSaveable { mutableIntStateOf(initialIso) }
  var conditionName by rememberSaveable { mutableStateOf(Sunny16Condition.SUNNY.name) }
  var showIsoMenu by rememberSaveable { mutableStateOf(false) }
  var showExplanation by rememberSaveable { mutableStateOf(false) }
  var showConfirmation by rememberSaveable { mutableStateOf(false) }
  val condition = Sunny16Condition.valueOf(conditionName)
  val shutter = sunny16ShutterForIso(iso)
  val view = LocalView.current
  val applyExposure: (Boolean) -> Unit = { confirmed ->
    if (viewModel.applyFilmSettings(stock, iso, pushStops, confirmed)) {
      viewModel.hapticManager.performDialClick(view)
      // The rule's exact 1/ISO keeps the estimate independent of how the dial label rounds.
      viewModel.applySunny16Preset(condition.apertureLabel, shutter, iso, ruleSeconds = 1.0 / iso)
      onApplyPreset?.invoke(condition, format, iso)
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        item {
          Text(
            res.getString(R.string.estimate_an_exposure_from_the_light_around_you),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        item {
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(res.getString(R.string.shooting_iso), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Box {
              OutlinedButton(onClick = { showIsoMenu = true }) { Text("ISO " + iso) }
              DropdownMenu(expanded = showIsoMenu, onDismissRequest = { showIsoMenu = false }) {
                (ExposureCalculator.STANDARD_ISOS + listOfNotNull(initialIso, stock?.iso, iso)).distinct().sorted().forEach { value ->
                  DropdownMenuItem(
                    text = { Text("ISO " + value) },
                    onClick = { iso = value; showIsoMenu = false }
                  )
                }
              }
            }
          }
          Text(res.getString(R.string.meter_at_ei_2, iso, res.processingLabel(pushStops)), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(res.getString(R.string.changing_iso_keeps_the_roll_s_development_setting), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { Text(res.getString(R.string.choose_the_light), style = MaterialTheme.typography.titleMedium) }
        items(Sunny16Condition.entries) { option ->
          val selected = option == condition
          Surface(
            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().selectable(
              selected = selected,
              role = Role.RadioButton,
              onClick = {
                conditionName = option.name
                viewModel.hapticManager.performDialClick(view)
              }
            )
          ) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(option.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(res.getString(option.title), style = MaterialTheme.typography.titleSmall)
                Text(res.getString(option.shadowQuality), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              RadioButton(selected = selected, onClick = null)
            }
          }
        }
        item {
          TextButton(onClick = { showExplanation = !showExplanation }) {
            Text(if (showExplanation) res.getString(R.string.hide_explanation) else res.getString(R.string.how_sunny_16_works))
          }
          if (showExplanation) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                res.getString(R.string.in_full_sun_use_f_16_and_a_shutter_speed_close_to_1_iso_ch),
                style = MaterialTheme.typography.bodyMedium
              )
              Text(
                res.getString(R.string.this_is_an_estimate_not_a_live_measurement_check_important),
                style = MaterialTheme.typography.bodyMedium
              )
              Text(
                res.getString(R.string.label_35mm_and_120_use_the_same_exposure_settings_medium_format),
                style = MaterialTheme.typography.bodyMedium
              )
              Text(
                res.getString(R.string.for_handheld_shots_a_shutter_speed_around_1_focal_length_i),
                style = MaterialTheme.typography.bodyMedium
              )
            }
          }
        }
      }

      Card(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(res.getString(R.string.estimated_exposure), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          Text(condition.apertureLabel + "  ·  " + shutter, style = MaterialTheme.typography.headlineMedium)
          Button(
            onClick = {
              if (viewModel.needsFilmSettingsConfirmation(stock, iso, pushStops)) showConfirmation = true
              else applyExposure(false)
            },
            modifier = Modifier.fillMaxWidth()
          ) { Text(res.getString(R.string.use_this_exposure)) }
        }
      }
    }
  }
  if (showConfirmation) {
    FilmSettingsConfirmation(iso, pushStops,
      onConfirm = { showConfirmation = false; applyExposure(true) },
      onDismiss = { showConfirmation = false }
    )
  }
}

internal fun sunny16ShutterForIso(iso: Int): String {
  require(iso > 0)
  val index = ExposureCalculator.SHUTTER_SECONDS.indices.minBy {
    abs(log2(ExposureCalculator.SHUTTER_SECONDS[it] * iso))
  }
  return ExposureCalculator.SHUTTER_LABELS[index]
}
