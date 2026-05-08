package com.example.pedir.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pedir.data.model.Extra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtraSelector(
    extras: List<Extra>,
    seleccionados: List<Extra>,
    onToggle: (Extra) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    val extrasFiltrados = extras.filter {
        it.nombre.contains(searchText, ignoreCase = true) && !seleccionados.contains(it)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Extras",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Dropdown para agregar extras
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                readOnly = false,
                label = { Text("Agregar extra...") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded && extrasFiltrados.isNotEmpty(),
                onDismissRequest = { expanded = false }
            ) {
                extrasFiltrados.forEach { extra ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(extra.nombre)
                                Text("+$${String.format("%.2f", extra.precio)}")
                            }
                        },
                        onClick = {
                            onToggle(extra)
                            searchText = ""
                            expanded = false
                        }
                    )
                }
            }
        }

        // Chips de extras seleccionados
        if (seleccionados.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                seleccionados.forEach { extra ->
                    AssistChip(
                        onClick = { onToggle(extra) },
                        label = { Text("${extra.nombre} (+$${String.format("%.2f", extra.precio)})") },
                        leadingIcon = {
                            Icon(Icons.Default.Check, contentDescription = null)
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    }
}
