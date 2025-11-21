package com.farouktouil.farouktouil.export_feature.presentation

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel

import com.farouktouil.farouktouil.R

import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    exportViewModel: ExportViewModel = hiltViewModel()
) {

    val fileExportState = exportViewModel.fileExportState
    val context = LocalContext.current
    val availableStructures = exportViewModel.availableStructures
    val selectedStructureName = exportViewModel.selectedStructureName

    // Load available structures when screen is first shown
    LaunchedEffect(Unit) {
        exportViewModel.loadAvailableStructures()
    }

    LaunchedEffect(key1 = fileExportState){
        if(fileExportState.isShareDataClicked){
            val uri = FileProvider.getUriForFile(
                context,
                context.applicationContext.packageName+".provider",
                File(fileExportState.shareDataUri!!)
            )
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/csv"
            intent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.export_share_subject))
            intent.putExtra(Intent.EXTRA_STREAM,uri)

            val chooser = Intent.createChooser(intent, context.getString(R.string.share_with))
            ContextCompat.startActivity(
                context,chooser,null
            )
            exportViewModel.onShareDataOpen()
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize(),
            //.background(gray),
        contentAlignment = Alignment.Center
    ){
        Column(

            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(50.dp),
        ){
            // Structure Selection Dropdown
            var expanded by remember { mutableStateOf(false) }
            val selectedStructure = selectedStructureName

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                OutlinedTextField(
                    value = selectedStructure ?: stringResource(R.string.all_structures),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.select_structure_prompt)) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)

                    },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier.menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    // "All structures" option
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.all_structures)) },
                        onClick = {
                            exportViewModel.setSelectedStructure(null)
                            expanded = false
                        }
                    )

                    // Individual structure options
                    availableStructures.forEach { structure ->
                        DropdownMenuItem(
                            text = { Text(structure) },
                            onClick = {
                                exportViewModel.setSelectedStructure(structure)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                stringResource(R.string.collected_data_amount, exportViewModel.collectedDataAmount),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
              //  color = white,
                textAlign = TextAlign.Center
            )
            IconButton(
                onClick = { exportViewModel.generateExportFile() },
                enabled = !fileExportState.isSharedDataReady
            ) {
                Icon(
                    imageVector = Icons.Default.IosShare, // Export file icon
                    contentDescription = stringResource(R.string.export_file_description),
                    tint = MaterialTheme.colorScheme.primary // Adjust color if needed
                )
            }

            AnimatedVisibility(visible = fileExportState.isSharedDataReady) {
                IconButton(
                    onClick = {
                        exportViewModel.onShareDataClick()
                    }
                ){
                    Icon(
                        imageVector = Icons.Default.ImportExport,
                        contentDescription = stringResource(R.string.share_export_description),
                       // tint = orange,
                        modifier = Modifier
                            .size(120.dp)
                    )
                }
            }
        }
    }

    if (fileExportState.isGeneratingLoading){
        Dialog(
            onDismissRequest = {}
        ){
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                CircularProgressIndicator(
                   // color = white
                )
                Text(
                    stringResource(
                        R.string.generating_file_progress,
                        fileExportState.generatingProgress
                    ),
                  //  color = white,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }


}