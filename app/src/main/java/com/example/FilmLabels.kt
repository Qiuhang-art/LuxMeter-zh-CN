package com.example

import android.content.res.Resources

// Database identifiers stay in the original language for filtering and CSV export.
internal fun Resources.filmLabel(value: String): String = when (value) {
  "All" -> getString(R.string.all)
  "Color" -> getString(R.string.color)
  "B&W" -> getString(R.string.b_w)
  "Slide" -> getString(R.string.slide)
  "Color Negative" -> getString(R.string.color_negative)
  "Color Slide" -> getString(R.string.color_slide)
  "Tungsten Cine" -> getString(R.string.tungsten_cine)
  "Black & White" -> getString(R.string.black_white)
  "Custom" -> getString(R.string.custom)
  else -> value
}

internal fun Resources.filmName(name: String): String = when {
  name == "Unlisted film" -> getString(R.string.unlisted_film)
  name.startsWith("Custom (ISO ") -> getString(R.string.custom) + " " + name.removePrefix("Custom ")
  else -> name
}

internal fun Resources.processingLabel(stops: Int?): String = when (stops) {
  0 -> getString(R.string.normal_processing)
  1 -> getString(R.string.push_one)
  in 2..4 -> getString(R.string.push_multiple, stops)
  else -> getString(R.string.processing_not_specified)
}
