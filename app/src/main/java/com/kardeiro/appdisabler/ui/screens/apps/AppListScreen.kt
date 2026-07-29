package com.kardeiro.appdisabler.ui.screens.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kardeiro.appdisabler.ui.components.AppGridItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    onNavigateToPicker: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AppListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (uiState.showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissSheet() },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    "${uiState.selectedPackages.size} app(s) selecionado(s)",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                TextButton(
                    onClick = { viewModel.freezeSelected() },
                    enabled = !uiState.isProcessing,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text("Congelar (desativar)", style = MaterialTheme.typography.bodyLarge)
                }
                TextButton(
                    onClick = { viewModel.unfreezeSelected() },
                    enabled = !uiState.isProcessing,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text("Descongelar (ativar)", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            if (uiState.isSelectionMode) {
                TopAppBar(
                    title = { Text("${uiState.selectedPackages.size} selecionado(s)") },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancelar seleção")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            } else {
                TopAppBar(
                    title = { Text("Aplicativos") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.toggleSearchVisibility() }) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar")
                        }
                        IconButton(onClick = onNavigateToPicker) {
                            Icon(Icons.Default.Add, contentDescription = "Adicionar apps")
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Opções")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Configurações") },
                                    onClick = {
                                        showMenu = false
                                        onNavigateToSettings()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Perfis") },
                                    onClick = {
                                        showMenu = false
                                        onNavigateToProfiles()
                                    }
                                )
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!uiState.isSelectionMode) {
                FloatingActionButton(onClick = onNavigateToPicker) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar apps")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedVisibility(visible = uiState.isSearchVisible) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Buscar por nome ou pacote...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.apps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Nenhum aplicativo adicionado",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        TextButton(onClick = onNavigateToPicker) {
                            Text("Toque para adicionar aplicativos")
                        }
                    }
                }
            } else {
                val apps = uiState.apps

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 80.dp),
                    state = gridState,
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                val downPos = down.position
                                var longPressTriggered = false
                                var isDragSelecting = false
                                var fingerLifted = false
                                val visitedRows = mutableListOf<Int>()

                                while (!longPressTriggered && !fingerLifted) {
                                    val event = kotlinx.coroutines.withTimeoutOrNull(300L) {
                                        awaitPointerEvent(pass = PointerEventPass.Initial)
                                    }
                                    if (event == null) {
                                        longPressTriggered = true
                                        val visibleItems = gridState.layoutInfo.visibleItemsInfo
                                        val touchedItem = visibleItems.find { itemInfo ->
                                            val ox = itemInfo.offset.x
                                            val oy = itemInfo.offset.y
                                            val w = itemInfo.size.width
                                            val h = itemInfo.size.height
                                            downPos.x.toInt() in ox..(ox + w) && downPos.y.toInt() in oy..(oy + h)
                                        }
                                        if (touchedItem != null && touchedItem.index < apps.size) {
                                            viewModel.startSelection(apps[touchedItem.index].packageName)
                                            visitedRows.add(touchedItem.offset.y)
                                        }
                                        break
                                    }
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) {
                                        fingerLifted = true
                                        break
                                    }
                                    val dist = (change.position - downPos).getDistance()
                                    if (dist > 20f) {
                                        break
                                    }
                                }

                                if (longPressTriggered) {
                                    do {
                                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull() ?: break
                                        if (!change.pressed) break

                                        isDragSelecting = true
                                        change.consume()
                                        val pos = change.position
                                        val visibleItems = gridState.layoutInfo.visibleItemsInfo
                                        val touchedItem = visibleItems.find { itemInfo ->
                                            val ox = itemInfo.offset.x
                                            val oy = itemInfo.offset.y
                                            val w = itemInfo.size.width
                                            val h = itemInfo.size.height
                                            pos.x.toInt() in ox..(ox + w) && pos.y.toInt() in oy..(oy + h)
                                        }
                                        if (touchedItem != null) {
                                            val rowY = touchedItem.offset.y
                                            if (rowY != visitedRows.lastOrNull()) {
                                                if (visitedRows.contains(rowY)) {
                                                    val removedRows = mutableListOf<Int>()
                                                    while (visitedRows.lastOrNull() != rowY) {
                                                        visitedRows.lastOrNull()?.let { removedRows.add(it) }
                                                        visitedRows.removeAt(visitedRows.size - 1)
                                                    }
                                                    val pkgsToDeselect = visibleItems
                                                        .filter { it.offset.y in removedRows }
                                                        .mapNotNull { if (it.index < apps.size) apps[it.index].packageName else null }
                                                    val newSel = viewModel.selectedPackagesSnapshot.toMutableSet()
                                                    newSel.removeAll(pkgsToDeselect)
                                                    viewModel.setSelection(newSel)
                                                } else {
                                                    visitedRows.add(rowY)
                                                    val rowPackages = visibleItems
                                                        .filter { it.offset.y == rowY }
                                                        .mapNotNull { if (it.index < apps.size) apps[it.index].packageName else null }
                                                    val newSel = viewModel.selectedPackagesSnapshot.toMutableSet()
                                                    newSel.addAll(rowPackages)
                                                    viewModel.setSelection(newSel)
                                                }
                                            }
                                        }
                                    } while (true)

                                    if (viewModel.selectedPackagesSnapshot.isNotEmpty()) {
                                        viewModel.showSheet()
                                    }
                                } else if (fingerLifted) {
                                    val visibleItems = gridState.layoutInfo.visibleItemsInfo
                                    val tappedItem = visibleItems.find { itemInfo ->
                                        val ox = itemInfo.offset.x
                                        val oy = itemInfo.offset.y
                                        val w = itemInfo.size.width
                                        val h = itemInfo.size.height
                                        downPos.x.toInt() in ox..(ox + w) && downPos.y.toInt() in oy..(oy + h)
                                    }
                                    if (tappedItem != null && tappedItem.index < apps.size) {
                                        val pkg = apps[tappedItem.index].packageName
                                        if (uiState.isSelectionMode) {
                                            viewModel.toggleSelection(pkg)
                                        } else {
                                            onNavigateToDetail(pkg)
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        AppGridItem(
                            app = app,
                            isSelected = uiState.selectedPackages.contains(app.packageName)
                        )
                    }
                }
            }
        }
    }
}
