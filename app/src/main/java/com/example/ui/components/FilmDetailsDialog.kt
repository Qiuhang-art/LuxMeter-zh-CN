package com.example.ui.components

import com.example.R
import com.example.filmLabel
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.FilmStock

@Composable
fun FilmDetailsDialog(stock: FilmStock, onDismiss: () -> Unit) {
  val res = androidx.compose.ui.platform.LocalContext.current.resources
  val context = LocalContext.current
  var linkUnavailable by remember(stock.id) { mutableStateOf(false) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stock.name) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${res.filmLabel(stock.brand)} · ISO ${stock.iso} · ${res.filmLabel(stock.type)}", style = MaterialTheme.typography.bodyMedium)
        Text(stock.correctionLabel(res), style = MaterialTheme.typography.titleMedium)
        Text(stock.rangeText(res), style = MaterialTheme.typography.bodyLarge)
        stock.sourceUrl?.let { source ->
          TextButton(onClick = {
            try {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source)))
            } catch (_: ActivityNotFoundException) {
              linkUnavailable = true
            } catch (_: SecurityException) {
              linkUnavailable = true
            }
          }) { Text(res.getString(R.string.open_film_maker_s_guidance)) }
        }
        if (linkUnavailable) Text(res.getString(R.string.no_app_is_available_to_open_this_link), color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(res.getString(R.string.done)) } }
  )
}
