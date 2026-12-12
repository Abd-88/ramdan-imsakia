package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.CityLocation
import com.example.ui.i18n.LocalAppStrings
import java.util.TimeZone

@Composable
fun CustomCoordinatesDialog(
    initialCity: CityLocation,
    onConfirm: (
        name: String,
        country: String,
        latitude: Double,
        longitude: Double,
        elevationMeters: Double,
        timeZoneId: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf(initialCity.name) }
    var country by remember { mutableStateOf(initialCity.country) }
    var latText by remember { mutableStateOf(initialCity.latitude.toString()) }
    var lonText by remember { mutableStateOf(initialCity.longitude.toString()) }
    var elevText by remember { mutableStateOf(initialCity.elevationMeters.toInt().toString()) }
    var tzText by remember { mutableStateOf(initialCity.timeZoneId) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.customCoordsTitle,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.cityNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_city_name_input")
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text(strings.countryOptionalLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latText,
                        onValueChange = { latText = it; validationError = null },
                        label = { Text(strings.latitudeLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_lat_input")
                    )
                    OutlinedTextField(
                        value = lonText,
                        onValueChange = { lonText = it; validationError = null },
                        label = { Text(strings.longitudeLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_lon_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = elevText,
                        onValueChange = { elevText = it },
                        label = { Text(strings.elevationLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.45f)
                    )
                    OutlinedTextField(
                        value = tzText,
                        onValueChange = { tzText = it; validationError = null },
                        label = { Text(strings.ianaTimezoneLabel) },
                        placeholder = { Text(TimeZone.getDefault().id) },
                        singleLine = true,
                        modifier = Modifier.weight(0.55f)
                    )
                }

                if (validationError != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = validationError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lat = latText.toDoubleOrNull()
                    val lon = lonText.toDoubleOrNull()
                    val elev = elevText.toDoubleOrNull() ?: 0.0
                    val tzClean = tzText.trim().ifEmpty { TimeZone.getDefault().id }
                    when {
                        lat == null || lat !in -89.9..89.9 ->
                            validationError = strings.errLatRange
                        lon == null || lon !in -180.0..180.0 ->
                            validationError = strings.errLonRange
                        !TimeZone.getAvailableIDs().contains(tzClean) ->
                            validationError = strings.errUnknownTz
                        else -> {
                            onConfirm(name, country, lat, lon, elev, tzClean)
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("custom_coords_save_button")
            ) {
                Text(strings.applyLocation)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
