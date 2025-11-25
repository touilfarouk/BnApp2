package com.farouktouil.farouktouil.product_feature.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.farouktouil.farouktouil.R
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.farouktouil.farouktouil.core.domain.model.Product
import com.farouktouil.farouktouil.core.domain.model.AccessoryType
import com.farouktouil.farouktouil.core.presentation.ScreenRoutes
import com.farouktouil.farouktouil.ui.theme.errorLight
import com.farouktouil.farouktouil.ui.theme.primaryContainerLight
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import com.farouktouil.farouktouil.product_feature.presentation.state.PersonnelListItem
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(
    navController: NavController,
    drawerState: DrawerState,
    scope: CoroutineScope,
    structureNameArg: String?,
    productViewModel: ProductViewModel = hiltViewModel()
) {
    LaunchedEffect(structureNameArg) {
        productViewModel.selectStructure(structureNameArg)
    }

    val uiState by productViewModel.uiState.collectAsStateWithLifecycle()
    val isAddingProduct = remember { mutableStateOf(false) }
    val editingProduct = remember { mutableStateOf<Product?>(null) }
    val name = remember { mutableStateOf("") }
    val price = remember { mutableStateOf("") }
    val label = remember { mutableStateOf("") }
    val quantity = remember { mutableStateOf("") }
    val minQuantity = remember { mutableStateOf("") }
    val selectedStructure = remember { mutableStateOf<String?>(null) }
    val selectedAccessories = remember { mutableStateOf(setOf<AccessoryType>()) }
    val structures: List<String> by productViewModel.structures.collectAsStateWithLifecycle()
    val selectedStructureName by productViewModel.selectedStructure.collectAsStateWithLifecycle()
    val personnel: List<PersonnelListItem> by productViewModel.personnel.collectAsStateWithLifecycle()
    val isPersonnelLoading by productViewModel.isPersonnelLoading.collectAsStateWithLifecycle()
    val personnelError by productViewModel.personnelError.collectAsStateWithLifecycle()
    val selectedPersonnel = remember { mutableStateOf<PersonnelListItem?>(null) }
    val productSearchQuery = remember { mutableStateOf("") }
    var structureFilterSelection by remember { mutableStateOf<String?>(null) }
    var personnelFilterSelection by remember { mutableStateOf<PersonnelListItem?>(null) }
    var inlineFiltersExpanded by remember { mutableStateOf(true) }
    var structureFilterMenuExpanded by remember { mutableStateOf(false) }
    var personnelFilterMenuExpanded by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val resolvePersonnel: (Product) -> PersonnelListItem? = { product ->
        personnel.firstOrNull { item ->
            product.assignedPersonnelId != null && item.id == product.assignedPersonnelId
        } ?: product.assignedPersonnelName?.takeIf { it.isNotBlank() }?.let { name ->
            PersonnelListItem(
                id = product.assignedPersonnelId,
                fullName = name,
                structureName = product.structureName
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                  modifier = Modifier.height(64.dp), // ✅ increase height (default is ~64.dp)
                title = {
                      Column {
                        Text(stringResource(id = R.string.products))
                        selectedStructureName?.takeIf { it.isNotBlank() }?.let { name ->
                            Text(
                                stringResource(id = R.string.filtered_by_structure, name),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        // Inventory Statistics
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
//                            Text(
//                                stringResource(id = R.string.total_items, uiState.totalInventoryQuantity),
//                                style = MaterialTheme.typography.bodySmall
//                            )
//                            Text(
//                                stringResource(id = R.string.inventory_value, String.format("%.2f", uiState.totalInventoryValue)),
//                                style = MaterialTheme.typography.bodySmall
//                            )
//                            if (uiState.lowStockCount > 0) {
//                                Text(
//                                    stringResource(id = R.string.low_stock, uiState.lowStockCount),
//                                    style = MaterialTheme.typography.bodySmall,
//                                    color = Color.Red
//                                )
//                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = stringResource(id = R.string.menu))
                    }
                },
                actions = {
                    // Scan product button
                    IconButton(onClick = {
                        navController.navigate(ScreenRoutes.ScanProductScreen.route)
                    }) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = stringResource(id = R.string.scan_barcode)
                            )
                    }

                    // Filter button
                    Box {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = stringResource(id = R.string.filter_structures)
                            )
                        }
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false }
                        ) {
                            // Option to show all products
                            DropdownMenuItem(
                                text = { Text(stringResource(id = R.string.all_structures)) },
                                onClick = {
                                    productViewModel.selectStructure(null)
                                    showFilterMenu = false
                                },
                                enabled = !selectedStructureName.isNullOrBlank()
                            )
                            structures.forEach { structure ->
                                DropdownMenuItem(
                                    text = { Text(structure) },
                                    onClick = {
                                        productViewModel.selectStructure(structure)
                                        showFilterMenu = false
                                    },
                                    enabled = selectedStructureName != structure
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                isAddingProduct.value = true
                editingProduct.value = null
                name.value = ""
                price.value = ""
                label.value = ""
                quantity.value = ""
                minQuantity.value = ""
                selectedStructure.value = null
                selectedAccessories.value = emptySet()
                selectedPersonnel.value = null
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Ajouter Matériels et équipements")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isAddingProduct.value) {
                ProductForm(
                    name = name,
                    price = price,
                    label = label,
                    quantity = quantity,
                    minQuantity = minQuantity,
                    selectedStructure = selectedStructure,
                    selectedPersonnel = selectedPersonnel,
                    selectedAccessories = selectedAccessories,
                    availableStructures = structures,
                    availablePersonnel = personnel,
                    isPersonnelLoading = isPersonnelLoading,
                    personnelError = personnelError,
                    onRefreshPersonnel = { productViewModel.refreshPersonnelDirectory() },
                    onSave = {
                        val priceValue = price.value.toDoubleOrNull() ?: 0.0
                        val quantityValue = quantity.value.toIntOrNull() ?: 0
                        val minQuantityValue = minQuantity.value.toIntOrNull() ?: 0
                        val selectedPersonnelItem = selectedPersonnel.value
                        val accessoriesSelection = selectedAccessories.value

                        if (editingProduct.value != null) {
                            val updatedProduct = editingProduct.value!!.copy(
                                name = name.value,
                                label = label.value,
                                pricePerAmount = priceValue.toFloat(),
                                quantity = quantityValue,
                                minQuantity = minQuantityValue,
                                structureName = selectedStructure.value,
                                assignedPersonnelId = selectedPersonnelItem?.id,
                                assignedPersonnelName = selectedPersonnelItem?.fullName
                            )
                            productViewModel.update(updatedProduct, accessoriesSelection)
                        } else {
                            scope.launch {
                                productViewModel.insert(
                                    name = name.value,
                                    label = label.value,
                                    pricePerAmount = priceValue,
                                    quantity = quantityValue,
                                    minQuantity = minQuantityValue,
                                    structureName = selectedStructure.value,
                                    assignedPersonnelId = selectedPersonnelItem?.id,
                                    assignedPersonnelName = selectedPersonnelItem?.fullName,
                                    accessories = accessoriesSelection
                                )
                            }
                        }

                        selectedAccessories.value = emptySet()
                        isAddingProduct.value = false
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(id = R.string.search_and_filter),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TextButton(onClick = { inlineFiltersExpanded = !inlineFiltersExpanded }) {
                                    Text(if (inlineFiltersExpanded) stringResource(id = R.string.hide) else stringResource(id = R.string.show))
                                }
                            }
                            if (inlineFiltersExpanded) {
                                OutlinedTextField(
                                    value = productSearchQuery.value,
                                    onValueChange = { productSearchQuery.value = it },
                                    label = { Text(stringResource(id = R.string.product_search_label)) },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                ExposedDropdownMenuBox(
                                    expanded = structureFilterMenuExpanded,
                                    onExpandedChange = { structureFilterMenuExpanded = !structureFilterMenuExpanded }
                                ) {
                                    OutlinedTextField(
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth(),
                                        value = structureFilterSelection ?: "",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text(stringResource(id = R.string.deliverer)) },
                                        placeholder = { Text(stringResource(id = R.string.all_structures)) },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = structureFilterMenuExpanded)
                                        }
                                    )
                                    ExposedDropdownMenu(
                                        expanded = structureFilterMenuExpanded,
                                        onDismissRequest = { structureFilterMenuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(id = R.string.all_structures)) },
                                            onClick = {
                                                structureFilterSelection = null
                                                personnelFilterSelection = null
                                                structureFilterMenuExpanded = false
                                            }
                                        )
                                        structures.forEach { structure ->
                                            DropdownMenuItem(
                                                text = { Text(structure) },
                                                onClick = {
                                                    structureFilterSelection = structure
                                                    personnelFilterSelection = null
                                                    structureFilterMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                val personnelFilterOptions = remember(structureFilterSelection, personnel) {
                                    val base = if (structureFilterSelection.isNullOrBlank()) {
                                        personnel
                                    } else {
                                        personnel.filter {
                                            it.structureName?.equals(structureFilterSelection, ignoreCase = true) == true
                                        }
                                    }
                                    base.distinctBy { it.id ?: it.fullName }
                                }
                                ExposedDropdownMenuBox(
                                    expanded = personnelFilterMenuExpanded,
                                    onExpandedChange = {
                                        if (personnelFilterOptions.isNotEmpty()) {
                                            personnelFilterMenuExpanded = !personnelFilterMenuExpanded
                                        }
                                    }
                                ) {
                                    OutlinedTextField(
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth(),
                                        value = personnelFilterSelection?.fullName ?: "",
                                        onValueChange = {},
                                        readOnly = true,
                                        enabled = personnelFilterOptions.isNotEmpty(),
                                        label = { Text(stringResource(id = R.string.personnel_label)) },
                                        placeholder = { Text(stringResource(id = R.string.all_personnel)) },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = personnelFilterMenuExpanded)
                                        }
                                    )
                                    ExposedDropdownMenu(
                                        expanded = personnelFilterMenuExpanded,
                                        onDismissRequest = { personnelFilterMenuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(id = R.string.all_personnel)) },
                                            onClick = {
                                                personnelFilterSelection = null
                                                personnelFilterMenuExpanded = false
                                            }
                                        )
                                        personnelFilterOptions.forEach { item ->
                                            DropdownMenuItem(
                                                text = { Text(item.fullName) },
                                                onClick = {
                                                    personnelFilterSelection = item
                                                    personnelFilterMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val filteredProducts = remember(
                        productSearchQuery.value,
                        structureFilterSelection,
                        personnelFilterSelection,
                        uiState.data
                    ) {
                        val query = productSearchQuery.value.trim().lowercase()
                        val structureFilter = structureFilterSelection
                        val personnelFilter = personnelFilterSelection

                        uiState.data.filter { product ->
                            val matchesQuery = if (query.isEmpty()) {
                                true
                            } else {
                                val nameMatch = product.name.contains(query, ignoreCase = true)
                                val labelMatch = product.label.contains(query, ignoreCase = true)
                                val structureMatch = product.structureName?.contains(query, ignoreCase = true) ?: false
                                val personnelMatch = product.assignedPersonnelName?.contains(query, ignoreCase = true) ?: false
                                nameMatch || labelMatch || structureMatch || personnelMatch
                            }

                            val matchesStructure = structureFilter?.let { filter ->
                                product.structureName?.equals(filter, ignoreCase = true) ?: false
                            } ?: true

                            val matchesPersonnel = personnelFilter?.let { filter ->
                                val matchesId = filter.id != null && product.assignedPersonnelId == filter.id
                                val matchesName = product.assignedPersonnelName?.equals(filter.fullName, ignoreCase = true) == true
                                matchesId || matchesName
                            } ?: true

                            matchesQuery && matchesStructure && matchesPersonnel
                        }
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredProducts, key = { it.productId }) { product ->
                            var isMenuExpanded by remember { mutableStateOf(false) }

                            val openEditor: () -> Unit = {
                                editingProduct.value = product
                                name.value = product.name
                                label.value = product.label
                                selectedStructure.value = product.structureName
                                selectedAccessories.value = emptySet()
                                selectedPersonnel.value = resolvePersonnel(product)
                                coroutineScope.launch {
                                    selectedAccessories.value = productViewModel.getAccessoriesForProduct(product.productId)
                                }
                                isAddingProduct.value = true
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .clickable { openEditor() }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = product.name)
                                        if (product.label.isNotEmpty()) {
                                            Text(text = product.label, style = MaterialTheme.typography.bodySmall)
                                        }
                                        product.structureName?.let { structure ->
                                            Text(text = stringResource(id = R.string.filtered_by_structure, structure))
                                        }
                                        product.assignedPersonnelName?.takeIf { it.isNotBlank() }?.let { assignee ->
                                            Text(
                                                text = stringResource(id = R.string.assigned_to, assignee),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                    Box {
                                        IconButton(onClick = { isMenuExpanded = true }) {
                                            Icon(
                                                imageVector = Icons.Default.MoreVert,
                                                contentDescription = stringResource(id = R.string.more_options)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = isMenuExpanded,
                                            onDismissRequest = { isMenuExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(id = R.string.edit)) },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = null,
                                                        tint = primaryContainerLight
                                                    )
                                                },
                                                onClick = {
                                                    isMenuExpanded = false
                                                    openEditor()
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(stringResource(id = R.string.delete), color = errorLight) },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = null,
                                                        tint = errorLight
                                                    )
                                                },
                                                onClick = {
                                                    isMenuExpanded = false
                                                    productViewModel.delete(product)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductForm(
    name: MutableState<String>,
    price: MutableState<String>,
    label: MutableState<String>,
    quantity: MutableState<String>,
    minQuantity: MutableState<String>,
    selectedStructure: MutableState<String?>,
    selectedPersonnel: MutableState<PersonnelListItem?>,
    selectedAccessories: MutableState<Set<AccessoryType>>,
    availableStructures: List<String>,
    availablePersonnel: List<PersonnelListItem>,
    isPersonnelLoading: Boolean,
    personnelError: String?,
    onRefreshPersonnel: () -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
    val accessoryGroups = remember { AccessoryType.values().toList().chunked(3) }

    // Barcode scanning launcher setup
    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            // Set the scanned result as the product name
            name.value = result.contents
            Toast.makeText(context, context.getString(R.string.scanned, result.contents), Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Scan button above product name input
        Button(
            onClick = {
                val options = ScanOptions().apply {
                    setPrompt(context.getString(R.string.barcode_scan_prompt))
                    setBeepEnabled(true)
                    setOrientationLocked(true)
                    setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
                    setCaptureActivity(PortraitCaptureActivity::class.java)
                }
                scanLauncher.launch(options)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = context.getString(R.string.scan_barcode)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(id = R.string.scan_barcode))
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = name.value,
            onValueChange = { name.value = it },
            label = { Text(stringResource(id = R.string.product_name)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = label.value,
            onValueChange = { label.value = it },
            label = { Text(stringResource(id = R.string.product_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.accessories),
                style = MaterialTheme.typography.bodyMedium
            )
            accessoryGroups.forEach { rowTypes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowTypes.forEach { accessoryType ->
                        val isSelected = accessoryType in selectedAccessories.value
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    selectedAccessories.value = if (checked) {
                                        selectedAccessories.value + accessoryType
                                    } else {
                                        selectedAccessories.value - accessoryType
                                    }
                                }
                            )
                            val (icon, tint) = when (accessoryType) {
                                AccessoryType.MOUSE -> Icons.Outlined.Mouse to MaterialTheme.colorScheme.primary
                                AccessoryType.KEYBOARD -> Icons.Outlined.Keyboard to MaterialTheme.colorScheme.secondary
                                AccessoryType.UPS -> Icons.Outlined.BatteryChargingFull to MaterialTheme.colorScheme.tertiary
                                AccessoryType.CHAIR -> Icons.Outlined.EventSeat to MaterialTheme.colorScheme.primaryContainer
                                AccessoryType.DESK -> Icons.Outlined.Work to MaterialTheme.colorScheme.secondaryContainer
                                AccessoryType.PRINTER -> Icons.Outlined.Print to MaterialTheme.colorScheme.tertiaryContainer
                            }
                            var showInfo by remember(accessoryType) { mutableStateOf(false) }
                            Box {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = stringResource(id = accessoryType.labelRes),
                                    tint = tint,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { showInfo = !showInfo }
                                )
                                if (showInfo) {
                                    Popup(
                                        alignment = Alignment.TopCenter,
                                        offset = IntOffset(x = 0, y = -36),
                                        onDismissRequest = { showInfo = false },
                                        properties = PopupProperties(focusable = true)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.Black.copy(alpha = 0.85f),
                                            tonalElevation = 0.dp,
                                            shadowElevation = 2.dp
                                        ) {
                                            Text(
                                                text = stringResource(id = accessoryType.labelRes),
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    repeat(3 - rowTypes.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // OutlinedTextField(
        //     value = price.value,
        //     onValueChange = { price.value = it },
        //     label = { Text("Price") },
        //     modifier = Modifier.fillMaxWidth(),
        //     keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        // )
        // Spacer(modifier = Modifier.height(8.dp))

        // // Quantity fields
        // OutlinedTextField(
        //     value = quantity.value,
        //     onValueChange = { quantity.value = it },
        //     label = { Text("Quantity") },
        //     modifier = Modifier.fillMaxWidth(),
        //     keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        // )
        // Spacer(modifier = Modifier.height(8.dp))

        // OutlinedTextField(
        //     value = minQuantity.value,
        //     onValueChange = { minQuantity.value = it },
        //     label = { Text("Minimum Quantity") },
        //     modifier = Modifier.fillMaxWidth(),
        //     keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        // )

        Spacer(modifier = Modifier.height(8.dp))

        val structures = remember(availableStructures) { availableStructures }
        var expanded by remember { mutableStateOf(false) }
        val selectedStructureName = selectedStructure.value ?: stringResource(id = R.string.select_structure)
        val selectedPersonnelValue = selectedPersonnel.value
        val filteredPersonnel by remember(selectedStructure.value, availablePersonnel, selectedPersonnelValue) {
            derivedStateOf {
                val baseList = if (selectedStructure.value.isNullOrBlank()) {
                    availablePersonnel
                } else {
                    availablePersonnel.filter { it.structureName == selectedStructure.value }
                }

                if (selectedPersonnelValue != null && baseList.none {
                        it.id == selectedPersonnelValue.id && it.fullName == selectedPersonnelValue.fullName
                    }
                ) {
                    baseList + selectedPersonnelValue
                } else {
                    baseList
                }
            }
        }
        var personnelExpanded by remember { mutableStateOf(false) }
        val selectedPersonnelName = selectedPersonnelValue?.fullName ?: stringResource(id = R.string.select_personnel)

        LaunchedEffect(selectedStructure.value) {
            val structure = selectedStructure.value
            val current = selectedPersonnel.value
            if (structure != null && current != null && current.structureName != null && current.structureName != structure) {
                selectedPersonnel.value = null
            }
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { shouldExpand ->
                expanded = shouldExpand && structures.isNotEmpty()
            }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                value = selectedStructureName,
                onValueChange = {},
                label = { Text(stringResource(id = R.string.structure)) },
                readOnly = true,
                enabled = structures.isNotEmpty(),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                structures.forEach { structureName ->
                    DropdownMenuItem(
                        text = { Text(structureName) },
                        onClick = {
                            selectedStructure.value = structureName
                            selectedPersonnel.value = null
                            expanded = false
                        }
                    )
                }
            }
        }

        if (structures.isEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.no_structure_available),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = personnelExpanded,
            onExpandedChange = { shouldExpand ->
                personnelExpanded = shouldExpand && filteredPersonnel.isNotEmpty()
            }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                value = selectedPersonnelName,
                onValueChange = {},
                label = { Text(stringResource(id = R.string.personnel)) },
                readOnly = true,
                enabled = filteredPersonnel.isNotEmpty(),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = personnelExpanded)
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )

            ExposedDropdownMenu(
                expanded = personnelExpanded,
                onDismissRequest = { personnelExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(id = R.string.no_personnel)) },
                    onClick = {
                        selectedPersonnel.value = null
                        personnelExpanded = false
                    }
                )
                filteredPersonnel.forEach { personnelItem ->
                    DropdownMenuItem(
                        text = {
                            val structureSuffix = personnelItem.structureName?.let { " (${it})" } ?: ""
                            Text(personnelItem.fullName + structureSuffix)
                        },
                        onClick = {
                            selectedPersonnel.value = personnelItem
                            personnelExpanded = false
                        }
                    )
                }
            }
        }

        if (isPersonnelLoading) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        personnelError?.let { errorMessage ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.personnel_error, errorMessage),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (!isPersonnelLoading && filteredPersonnel.isEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (selectedStructure.value.isNullOrEmpty()) {
                    stringResource(id = R.string.no_personnel_available)
                } else {
                    stringResource(id = R.string.no_personnel_for_structure)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        // Buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Refresh Personnel Button (Orange)
            Button(
                onClick = onRefreshPersonnel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800), // Orange color
                    contentColor = Color.White
                )
            ) {
                Text(stringResource(id = R.string.refresh_personnel))
            }

            // Save Button (Green)
            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50), // Green color
                    contentColor = Color.White
                )
            ) {
                Text(text = stringResource(id = R.string.save))
            }
        }

        // Show message if deliverer not selected
        if (selectedStructure.value.isNullOrEmpty() && structures.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.select_structure_first),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
