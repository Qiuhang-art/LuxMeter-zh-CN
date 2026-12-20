package com.example.data.model

import com.example.R
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Ignore
import com.example.sensor.ExposureCalculator
import kotlin.math.ln
import kotlin.math.pow

@Entity(tableName = "film_stocks")
data class FilmStock(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  val name: String,
  val brand: String,
  val iso: Int,
  val type: String, // "Color Negative", "Black & White", "Color Slide", "Tungsten Cine"
  val reciprocityFactor: Double, // Used for custom power-law profiles; built-ins use published guidance.
  val reciprocityThresholdSec: Double = 1.0,
  val description: String,
  val badgeStyle: String, // Film family used by the canister artwork; custom stocks use "CUSTOM".
  val isCustom: Boolean = false,
  @ColumnInfo(defaultValue = "1") val hasReciprocityProfile: Boolean = true
) {
  @get:Ignore
  val isBlackAndWhite: Boolean
    get() = type == "Black & White"

  fun isoForPush(stops: Int): Int? {
    if (iso <= 0 || stops !in 0..4) return null
    return (iso.toLong() * (1L shl stops)).takeIf { it <= 102400L }?.toInt()
  }

  private fun profile(): String = if (isCustom) "custom" else "$brand/$name"

  @get:Ignore
  val correctionLabel: String
    get() = correctionLabel(null)

  fun correctionLabel(res: android.content.res.Resources?): String = when {
      !hasReciprocityProfile -> (res?.getString(R.string.unknown_correction) ?: "Unknown correction")
      isCustom -> (res?.getString(R.string.your_profile) ?: "Your profile")
      profile() == "Kodak/ColorPlus 200" -> (res?.getString(R.string.short_exposure_estimate) ?: "Short-exposure estimate")
      profile() == "CineStill/50D" || profile() == "CineStill/400D" -> (res?.getString(R.string.short_exposure_guidance) ?: "Short-exposure guidance")
      profile() == "CineStill/CineStill 800T" -> (res?.getString(R.string.estimate) ?: "Estimate")
      profile() == "Kodak/Tri-X 400" -> (res?.getString(R.string.manufacturer_table_interpolation_estimated) ?: "Manufacturer table · interpolation estimated")
      sourceUrl != null -> (res?.getString(R.string.manufacturer_guidance) ?: "Manufacturer guidance")
      else -> (res?.getString(R.string.unknown_correction) ?: "Unknown correction")
    }

  @get:Ignore
  val sourceUrl: String?
    get() = when (profile()) {
      "Ilford/HP5 Plus 400", "Ilford/Delta 3200", "Ilford/FP4 Plus", "Ilford/Delta 100",
      "Ilford/Delta 400", "Ilford/Pan F Plus", "Ilford/XP2 Super", "Ilford/SFX 200", "Ilford/Ortho Plus",
      "Kentmere/Pan 100", "Kentmere/Pan 400" ->
        "https://www.ilfordphoto.com/wp/wp-content/uploads/2024/05/Reciprocity-Failure-Compensation-v2.pdf"
      "Kentmere/Pan 200" -> "https://www.ilfordphoto.com/wp/wp-content/uploads/2025/05/KENTMERE-PAN-200-260325.pdf"
      "Kodak/Tri-X 400" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/f4017_TriX.pdf"
      "CineStill/CineStill 800T", "CineStill/50D", "CineStill/400D" -> "https://help.cinestillfilm.com/hc/en-us/articles/4407453578893-What-are-the-reciprocity-failure-details-for-CineStill-films"
      "Kodak/Portra 400" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/e4050_portra_400.pdf"
      "Kodak/Portra 160" -> "https://www.kodakprofessional.com/sites/default/files/2025-07/e4051.pdf"
      "Kodak/Portra 800" -> "https://www.kodakprofessional.com/sites/default/files/2025-07/e4040.pdf"
      "Kodak/UltraMax 400" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/E7023_max_400.pdf"
      "Kodak/ColorPlus 200" -> "https://kodakprofessional.com/sites/default/files/files/resources/Kodak%20Catalogue%20-%20Final%20-%20High%20Res%20%28Print%29.pdf"
      "Kodak/Ektachrome" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/e4000_ektachrome_100.pdf"
      "Kodak/T-MAX 100" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/f4016_TMax_100.pdf"
      "Kodak/T-MAX 400" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/f4043_TMax_400.pdf"
      "Kodak/Gold 200" -> "https://www.kodakprofessional.com/sites/default/files/wysiwyg/pro/resources/E7022_Gold_200.pdf"
      "Kodak/Ektar 100" -> "https://www.kodakprofessional.com/sites/default/files/2025-07/e4046.pdf"
      "Fujifilm/Superia X-TRA 400" -> "https://asset.fujifilm.com/www/us/files/2025-06/8abba3dd9d004f44d1e9c7fdbdf5c520/films_superia-xtra400_datasheet_01.pdf"
      "Fujifilm/Velvia 50" -> "https://www.fujifilm.com.hk/products/professional_films/pdf/velvia_50_datasheet.pdf"
      "Fujifilm/Acros II" -> "https://asset.fujifilm.com/www/us/files/2020-08/73080443d0289b1a7b116add14a9bdfc/films_neopan100acros2_135_01_0.pdf"
      "Foma/Fomapan 100" -> "https://www.foma.cz/en/fomapan-100"
      "Foma/Fomapan 200" -> "https://www.foma.cz/en/fomapan-200"
      "Foma/Fomapan 400" -> "https://www.foma.cz/en/fomapan-400"
      "Foma/Retropan 320" -> "https://www.foma.cz/en/retropan320"
      "Foma/Ortho 400" -> "https://www.foma.cz/en/fomaortho"
      "Foma/Fomapan R 100" -> "https://www.foma.cz/en/fomapan-R-100"
      "Rollei/RPX 25" -> "https://www.rolleianalog.com/products/rollei-rpx-25/?lang=en"
      "Rollei/RPX 100" -> "https://www.rolleianalog.com/products/rollei-rpx-100/?lang=en"
      "Rollei/RPX 400" -> "https://www.rolleianalog.com/products/rollei-rpx-400/?lang=en"
      "Rollei/Retro 80S" -> "https://www.rolleianalog.com/products/rollei-retro-80s/?lang=en"
      "Rollei/Retro 400S" -> "https://www.rolleianalog.com/products/rollei-retro-400s/?lang=en"
      "Rollei/Superpan 200" -> "https://www.rolleianalog.com/products/rollei-superpan-200/?lang=en"
      "Rollei/Infrared 400" -> "https://www.rolleianalog.com/rollei-infrared/?lang=en"
      "Rollei/Ortho 25 Plus" -> "https://www.rolleianalog.com/products/rollei-ortho-25-plus/?lang=en"
      "CineStill/BwXX" -> "https://help.cinestillfilm.com/hc/en-us/articles/360025489552-What-is-CineStill-BwXX-and-what-EI-ISO-should-I-rate-it-at"
      "Harman/Phoenix II 200" -> "https://www.harmanphoto.co.uk/amfile/file/download/file/1968/product/2208/"
      "Harman/Phoenix 125" -> "https://www.harmanphoto.co.uk/amfile/file/download/file/1973/product/2277/"
      "Harman/RED 125" -> "https://www.harmanphoto.co.uk/amfile/file/download/file/1965/product/2170/"
      "Harman/Switch Azure 125" -> "https://www.harmanphoto.co.uk/amfile/file/download/file/1969/product/2229/"
      "Lomography/Color Negative 100", "Lomography/Color Negative 400", "Lomography/Color Negative 800" ->
        "https://www.lomography.com/magazine/346332-a-guide-for-newbies-using-lomography-films-effectively-pt-ii"
      "Lomography/Earl Grey 100", "Lomography/Lady Grey 400", "Lomography/Potsdam Kino 100", "Lomography/Berlin Kino 400" ->
        "https://www.lomography.com/magazine/357064-tipster-lomography-black-white-film-comparison-guide"
      else -> null
    }

  @get:Ignore
  val rangeText: String
    get() = rangeText(null)

  fun rangeText(res: android.content.res.Resources?): String = when {
      !hasReciprocityProfile -> (res?.getString(R.string.no_timed_correction_supplied_you_can_record_the_settings_y) ?: "No timed correction supplied. You can record the settings you choose.")
      isCustom -> (res?.getString(R.string.your_t_correction_above_s_the_app_limits_timing_to_one_day, reciprocityFactor, reciprocityThresholdSec) ?: "Your t^$reciprocityFactor correction above ${reciprocityThresholdSec}s; the app limits timing to one day.")
      else -> when (profile()) {
        "Ilford/HP5 Plus 400", "Ilford/Delta 3200", "Ilford/SFX 200", "Ilford/Ortho Plus",
        "Ilford/FP4 Plus", "Ilford/Delta 100", "Ilford/Delta 400", "Ilford/Pan F Plus", "Ilford/XP2 Super",
        "Kentmere/Pan 100", "Kentmere/Pan 400" ->
          (res?.getString(R.string.no_correction_through_1s_manufacturer_s_power_correction_a) ?: "No correction through 1s; manufacturer's power correction above 1s. App limit: one day.")
        "Kentmere/Pan 200", "Harman/Phoenix II 200", "Harman/Switch Azure 125" ->
          (res?.getString(R.string.no_correction_from_1_10_000s_to_1s_manufacturer_s_power_co) ?: "No correction from 1/10,000s to 1s; manufacturer's power correction above 1s. App limit: one day.")
        "Kodak/Tri-X 400" -> (res?.getString(R.string.timed_correction_for_1_1000s_100s_metered_development_chan) ?: "Timed correction for 1/1000s–100s metered. Development changes may also be needed.")
        "CineStill/CineStill 800T" -> (res?.getString(R.string.approximate_t_1_3_above_1s_bracket_exposures_this_is_not_a) ?: "Approximate t^1.3 above 1s. Bracket exposures; this is not a validated time table.")
        "Kodak/Portra 400", "Kodak/Gold 200", "Kodak/Ektar 100", "Kodak/Portra 160", "Kodak/Portra 800", "Kodak/UltraMax 400" ->
          (res?.getString(R.string.no_correction_from_1_10_000s_to_1s_test_longer_exposures_n) ?: "No correction from 1/10,000s to 1s. Test longer exposures; no timed correction is published.")
        "Kodak/ColorPlus 200" -> (res?.getString(R.string.the_app_assumes_ordinary_exposure_through_1s_kodak_supplie) ?: "The app assumes ordinary exposure through 1s. Kodak supplies no reciprocity range; the source confirms ISO only. Longer timed correction is unavailable.")
        "Kodak/Ektachrome" -> (res?.getString(R.string.no_correction_from_1_10_000s_to_10s_in_daylight_with_norma) ?: "No correction from 1/10,000s to 10s in daylight with normal processing. Longer exposures need color-filter guidance.")
        "Kodak/T-MAX 100" -> (res?.getString(R.string.no_correction_from_1_1000s_to_1_10s_between_kodak_s_publis) ?: "No correction from 1/1000s to 1/10s, between Kodak's published table points. Other exposures need its exposure and development table; longer timed correction is not included.")
        "Kodak/T-MAX 400" -> (res?.getString(R.string.no_correction_from_1_10_000s_to_1s_between_kodak_s_publish) ?: "No correction from 1/10,000s to 1s, between Kodak's published table points. Longer timed correction is not included; check its exposure and development table.")
        "CineStill/50D", "CineStill/400D" -> (res?.getString(R.string.ordinary_exposure_through_1s_following_cinestill_s_short_e) ?: "Ordinary exposure through 1s, following CineStill's short-exposure guidance. Longer timed correction is not included; bracket and test exposures.")
        "Foma/Fomapan 100", "Foma/Fomapan 200", "Foma/Fomapan 400", "Foma/Retropan 320", "Foma/Ortho 400" ->
          (res?.getString(R.string.no_correction_from_1_1000s_to_1_2s_longer_timed_correction) ?: "No correction from 1/1000s to 1/2s. Longer timed correction is not included; check Foma's exposure table.")
        "Fujifilm/Acros II" -> (res?.getString(R.string.no_correction_below_120s_at_120s_and_longer_consult_fujifi) ?: "No correction below 120s. At 120s and longer, consult Fujifilm's aperture-correction guidance; no timed correction is included.")
        "Fujifilm/Superia X-TRA 400" -> (res?.getString(R.string.no_correction_from_1_4000s_to_2s_longer_exposures_need_fuj) ?: "No correction from 1/4000s to 2s. Longer exposures need Fujifilm's aperture guidance.")
        "Fujifilm/Velvia 50" -> (res?.getString(R.string.no_correction_from_1_4000s_to_1s_longer_exposures_need_ape) ?: "No correction from 1/4000s to 1s. Longer exposures need aperture and magenta-filter guidance.")
        else -> (res?.getString(R.string.no_published_correction_is_linked_to_this_film) ?: "No published correction is linked to this film.")
      }
    }

  /** Null means the exposure is outside the film's supported or explicitly assumed range. */
  fun calculateCorrectedExposure(rawSeconds: Double): Double? = exposure(rawSeconds, inverse = false)

  /** Converts an actual shutter duration back to the equivalent metered exposure. */
  fun calculateMeteredExposure(actualSeconds: Double): Double? = exposure(actualSeconds, inverse = true)

  private fun exposure(seconds: Double, inverse: Boolean): Double? {
    if (!hasReciprocityProfile) return null
    if (!seconds.isFinite() || seconds <= 0.0 || seconds > ExposureCalculator.MAX_EXPOSURE_SECONDS) return null
    val result = when (profile()) {
      "custom" -> powerExposure(seconds, inverse, reciprocityFactor, reciprocityThresholdSec)
      // Ilford's published Tc = Tm^P factors apply above one second.
      "Ilford/HP5 Plus 400" -> powerExposure(seconds, inverse, 1.31)
      "Ilford/Delta 3200" -> powerExposure(seconds, inverse, 1.33)
      "Ilford/SFX 200" -> powerExposure(seconds, inverse, 1.43)
      "Ilford/Ortho Plus" -> powerExposure(seconds, inverse, 1.25)
      "Ilford/Pan F Plus" -> powerExposure(seconds, inverse, 1.33)
      "Ilford/FP4 Plus", "Ilford/Delta 100", "Kentmere/Pan 100" -> powerExposure(seconds, inverse, 1.26)
      "Ilford/Delta 400" -> powerExposure(seconds, inverse, 1.41)
      "Ilford/XP2 Super" -> powerExposure(seconds, inverse, 1.31)
      "Kentmere/Pan 400" -> powerExposure(seconds, inverse, 1.30)
      "Kentmere/Pan 200" -> if (seconds >= 0.0001) powerExposure(seconds, inverse, 1.26) else null
      "Harman/Phoenix II 200", "Harman/Switch Azure 125" ->
        if (seconds >= 0.0001) powerExposure(seconds, inverse, 1.31) else null
      "CineStill/CineStill 800T" -> powerExposure(seconds, inverse, 1.3)
      "Kodak/Tri-X 400" -> triXExposure(seconds, inverse)
      "Kodak/Portra 400", "Kodak/Gold 200", "Kodak/Ektar 100", "Kodak/Portra 160", "Kodak/Portra 800",
      "Kodak/UltraMax 400", "Kodak/T-MAX 400" -> seconds.takeIf { it in 0.0001..1.0 }
      // shortcut: ColorPlus has no published range, replace this labeled short-exposure assumption when Kodak supplies one.
      "Kodak/ColorPlus 200" -> seconds.takeIf { it <= 1.0 }
      "Kodak/Ektachrome" -> seconds.takeIf { it in 0.0001..10.0 }
      "Kodak/T-MAX 100" -> seconds.takeIf { it in 0.001..0.1 }
      "CineStill/50D", "CineStill/400D" -> seconds.takeIf { it <= 1.0 }
      "Foma/Fomapan 100", "Foma/Fomapan 200", "Foma/Fomapan 400", "Foma/Retropan 320", "Foma/Ortho 400" ->
        seconds.takeIf { it in 0.001..0.5 }
      "Fujifilm/Acros II" -> seconds.takeIf { it < 120.0 }
      "Fujifilm/Superia X-TRA 400" -> seconds.takeIf { it in 0.00025..2.0 }
      "Fujifilm/Velvia 50" -> seconds.takeIf { it in 0.00025..1.0 }
      else -> null
    }
    return result?.takeIf { it.isFinite() && it > 0.0 && it <= ExposureCalculator.MAX_EXPOSURE_SECONDS }
  }

  fun reciprocityGuidance(rawSeconds: Double, res: android.content.res.Resources? = null): String? {
    if (!hasReciprocityProfile) return (res?.getString(R.string.reciprocity_correction_is_unknown_for_this_film_record_you) ?: "Reciprocity correction is unknown for this film. Record your chosen settings manually; no timed recommendation is available.")
    if (!rawSeconds.isFinite() || rawSeconds <= 0.0 || rawSeconds > ExposureCalculator.MAX_EXPOSURE_SECONDS) {
      return (res?.getString(R.string.exposure_is_outside_the_supported_range) ?: "Exposure is outside the supported range.")
    }
    return when (profile()) {
      "Kodak/Portra 400", "Kodak/Gold 200", "Kodak/Ektar 100", "Kodak/Portra 160", "Kodak/Portra 800", "Kodak/UltraMax 400" ->
        if (calculateCorrectedExposure(rawSeconds) == null) (res?.getString(R.string.kodak_provides_no_timed_correction_outside_1_10_000s_1s_te) ?: "Kodak provides no timed correction outside 1/10,000s–1s. Test and bracket exposures.") else null
      "Kodak/ColorPlus 200" ->
        if (rawSeconds <= 1.0) (res?.getString(R.string.short_exposure_estimate_ordinary_exposure_is_assumed_throu) ?: "Short-exposure estimate: ordinary exposure is assumed through 1s; Kodak supplies no reciprocity range. The source confirms ISO only.")
        else (res?.getString(R.string.kodak_supplies_no_reciprocity_range_for_colorplus_200_no_t) ?: "Kodak supplies no reciprocity range for ColorPlus 200. No timed recommendation is available above the app's assumed 1s limit.")
      "Kodak/Ektachrome", "Kodak/T-MAX 100", "Kodak/T-MAX 400", "Ilford/FP4 Plus", "Ilford/Delta 100",
      "Ilford/Delta 400", "Ilford/Pan F Plus", "Ilford/XP2 Super", "Kentmere/Pan 100", "Kentmere/Pan 400",
      "CineStill/50D", "CineStill/400D", "Foma/Fomapan 100", "Fujifilm/Acros II",
      "Foma/Fomapan 200", "Foma/Fomapan 400", "Foma/Retropan 320", "Foma/Ortho 400",
      "Ilford/SFX 200", "Ilford/Ortho Plus", "Kentmere/Pan 200", "Harman/Phoenix II 200", "Harman/Switch Azure 125" ->
        if (calculateCorrectedExposure(rawSeconds) == null) rangeText(res) else null
      "Fujifilm/Superia X-TRA 400" ->
        if (calculateCorrectedExposure(rawSeconds) == null) (res?.getString(R.string.outside_fujifilm_s_uncorrected_1_4000s_2s_range_use_its_ap) ?: "Outside Fujifilm's uncorrected 1/4000s–2s range. Use its aperture correction table; no timed correction is supplied.") else null
      "Fujifilm/Velvia 50" ->
        if (calculateCorrectedExposure(rawSeconds) == null) (res?.getString(R.string.outside_fujifilm_s_uncorrected_1_4000s_1s_range_long_expos) ?: "Outside Fujifilm's uncorrected 1/4000s–1s range. Long exposures need its aperture and magenta-filter corrections; 64s is not recommended.") else null
      "CineStill/CineStill 800T" ->
        if (calculateCorrectedExposure(rawSeconds) == null) (res?.getString(R.string.the_estimated_exposure_exceeds_the_supported_one_day_limit) ?: "The estimated exposure exceeds the supported one-day limit.")
        else if (rawSeconds > 1.0) (res?.getString(R.string.estimate_using_cinestill_s_t_1_3_guideline_bracket_exposur) ?: "Estimate using CineStill's t^1.3 guideline. Bracket exposures; color shifts are possible.") else null
      "Kodak/Tri-X 400" -> when {
        calculateCorrectedExposure(rawSeconds) == null -> (res?.getString(R.string.outside_kodak_s_supported_timed_correction_range_1_1000s_1) ?: "Outside Kodak's supported timed-correction range (1/1000s–100s metered). Check its exposure and development table.")
        rawSeconds == 0.001 -> (res?.getString(R.string.kodak_specifies_10_more_development_at_1_1000s_no_exposure) ?: "Kodak specifies 10% more development at 1/1000s. No exposure correction is needed.")
        rawSeconds > 0.1 -> (res?.getString(R.string.based_on_kodak_s_time_table_values_between_published_point) ?: "Based on Kodak's time table; values between published points are estimates. Development adjustment is also required.")
        else -> null
      }
      else -> if (calculateCorrectedExposure(rawSeconds) == null) (res?.getString(R.string.no_supported_timed_correction_for_this_film_and_exposure) ?: "No supported timed correction for this film and exposure.") else null
    }
  }

  private fun powerExposure(seconds: Double, inverse: Boolean, factor: Double, threshold: Double = 1.0): Double? {
    if (!factor.isFinite() || factor < 1.0 || !threshold.isFinite() || threshold < 1.0) return null
    if (seconds <= threshold) return seconds
    // Scale from the threshold so the correction is continuous where it begins: Tc = T * (Tm / T)^P.
    return threshold * (seconds / threshold).pow(if (inverse) 1.0 / factor else factor)
  }

  private fun triXExposure(seconds: Double, inverse: Boolean): Double? {
    // Kodak F-4017: metered 0.1/1/10/100s -> actual 0.1/2/50/1200s.
    val metered = doubleArrayOf(0.1, 1.0, 10.0, 100.0)
    val corrected = doubleArrayOf(0.1, 2.0, 50.0, 1200.0)
    val input = if (inverse) corrected else metered
    val output = if (inverse) metered else corrected
    if (seconds < 0.001 || seconds > input.last()) return null
    if (seconds <= input.first()) return seconds
    for (index in 1..input.lastIndex) {
      if (seconds <= input[index]) {
        val slope = ln(output[index] / output[index - 1]) / ln(input[index] / input[index - 1])
        return output[index - 1] * (seconds / input[index - 1]).pow(slope)
      }
    }
    return null
  }
}
