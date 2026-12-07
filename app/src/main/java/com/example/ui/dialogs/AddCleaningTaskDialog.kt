package com.example.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.CleaningZone
import com.example.data.model.FamilyMember
import com.example.ui.CleaningTaskDraft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCleaningTaskDialog(
    members: List<FamilyMember>,
    initialTask: CleaningTask? = null,
    onDismiss: () -> Unit,
    onSave: (CleaningTaskDraft) -> Unit
) {
    var title by remember(initialTask) { mutableStateOf(initialTask?.title ?: "") }
    var selectedZone by remember(initialTask) {
        mutableStateOf(
            initialTask?.let { CleaningZone.fromString(it.zone) } ?: CleaningZone.COCINA
        )
    }
    var frequencyDays by remember(initialTask) {
        mutableIntStateOf(initialTask?.frequencyDays ?: CleaningFrequency.SEMANAL.days)
    }
    var assignedMemberName by remember(initialTask) {
        mutableStateOf(initialTask?.assignedMemberName?.ifBlank { "Todos" } ?: "Todos")
    }
    var assignedEmoji by remember(initialTask) {
        mutableStateOf(initialTask?.assignedMemberEmoji?.ifBlank { "👨‍👩‍👧‍👦" } ?: "👨‍👩‍👧‍👦")
    }
    var notes by remember(initialTask) { mutableStateOf(initialTask?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CleaningServices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (initialTask == null) "Nueva tarea de limpieza" else "Editar limpieza",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("¿Qué hay que limpiar?") },
                    placeholder = { Text("Ej: Limpiar baño, Pasar aspirador...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cleaning_title_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Zona de la casa",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CleaningZone.entries.forEach { zone ->
                            val picked = selectedZone == zone
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedZone = zone }
                                    .testTag("cleaning_zone_${zone.name.lowercase()}")
                            ) {
                                Text(
                                    text = "${zone.emoji} ${zone.displayName}",
                                    fontSize = 12.sp,
                                    fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                    color = if (picked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Frecuencia",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CleaningFrequency.entries.forEach { freq ->
                            val picked = frequencyDays == freq.days
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { frequencyDays = freq.days }
                                    .testTag("cleaning_freq_${freq.days}")
                            ) {
                                Text(
                                    text = freq.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                    color = if (picked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Responsable",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val opts = listOf(
                            "Todos" to "👨‍👩‍👧‍👦",
                            "Cualquiera" to "⭐"
                        ) + members.map { it.name to it.avatarEmoji }
                        opts.forEach { (name, emoji) ->
                            val picked = assignedMemberName == name
                            Surface(
                                shape = CircleShape,
                                color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        assignedMemberName = name
                                        assignedEmoji = emoji
                                    }
                                    .testTag("cleaning_assign_$name")
                            ) {
                                Text(
                                    text = "$emoji $name",
                                    fontSize = 12.sp,
                                    fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                    color = if (picked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas o productos (opcional)") },
                    singleLine = false,
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cleaning_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            CleaningTaskDraft(
                                title = title,
                                zone = selectedZone.displayName,
                                zoneEmoji = selectedZone.emoji,
                                frequencyDays = frequencyDays,
                                notes = notes,
                                assignedMemberName = assignedMemberName,
                                assignedMemberEmoji = assignedEmoji
                            )
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_cleaning_task_button")
            ) {
                Text(if (initialTask == null) "Guardar" else "Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
