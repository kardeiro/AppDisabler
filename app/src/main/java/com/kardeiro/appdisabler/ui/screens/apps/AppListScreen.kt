package com.kardeiro.appdisabler.ui.screens.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kardeiro.appdisabler.ui.components.AppGridItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppListScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AppListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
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
        bottomBar = {
            if (uiState.isSelectionMode) {
                BottomAppBar(
                    actions = {
                        TextButton(
                            onClick = { viewModel.enableSelected() },
                            enabled = !uiState.isProcessing
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Text(" Ativar", modifier = Modifier.padding(start = 4.dp))
                        }
                        TextButton(
                            onClick = { viewModel.disableSelected() },
                            enabled = !uiState.isProcessing
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null)
                            Text(" Desativar", modifier = Modifier.padding(start = 4.dp))
                        }
                    },
                    floatingActionButton = {
                        if (uiState.isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!uiState.isSelectionMode) {
                FloatingActionButton(onClick = { onNavigateToProfiles() }) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Perfis")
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.typeFilter == AppTypeFilter.ALL && uiState.statusFilter == StatusFilter.ALL,
                    onClick = {
                        viewModel.setTypeFilter(AppTypeFilter.ALL)
                        viewModel.setStatusFilter(StatusFilter.ALL)
                    },
                    label = { Text("Todos") }
                )
                FilterChip(
                    selected = uiState.typeFilter == AppTypeFilter.SYSTEM,
                    onClick = {
                        viewModel.setTypeFilter(
                            if (uiState.typeFilter == AppTypeFilter.SYSTEM) AppTypeFilter.ALL else AppTypeFilter.SYSTEM
                        )
                    },
                    label = { Text("Sistema") }
                )
                FilterChip(
                    selected = uiState.typeFilter == AppTypeFilter.USER,
                    onClick = {
                        viewModel.setTypeFilter(
                            if (uiState.typeFilter == AppTypeFilter.USER) AppTypeFilter.ALL else AppTypeFilter.USER
                        )
                    },
                    label = { Text("Usuário") }
                )
                FilterChip(
                    selected = uiState.statusFilter == StatusFilter.DISABLED,
                    onClick = {
                        viewModel.setStatusFilter(
                            if (uiState.statusFilter == StatusFilter.DISABLED) StatusFilter.ALL else StatusFilter.DISABLED
                        )
                    },
                    label = { Text("Desativados") }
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
                    Text(
                        "Nenhum aplicativo encontrado",
                        style = MaterialTheme.typography.bodyLarge
                    )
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
                        .pointerInput(uiState.isSelectionMode) {
                            awaitEachGesture {
                                val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                var isDragSelecting = false

                                do {
                                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull() ?: break

                                    if (!change.pressed) break

                                    val dragDist = (change.position - down.position).getDistance()
                                    if (!isDragSelecting && dragDist > 40f && uiState.isSelectionMode) {
                                        isDragSelecting = true
                                    }

                                    if (isDragSelecting) {
                                        change.consume()
                                        val pos = change.position
                                        gridState.layoutInfo.visibleItemsInfo.forEach { itemInfo ->
                                            val bounds = itemInfo.offset.let { offset ->
                                                val size = itemInfo.size
                                                android.graphics.Rect(
                                                    offset.x, offset.y,
                                                    offset.x + size.width, offset.y + size.height
                                                )
                                            }
                                            if (bounds.contains(pos.x.toInt(), pos.y.toInt())) {
                                                val index = itemInfo.index
                                                if (index < apps.size) {
                                                    viewModel.addToSelection(apps[index].packageName)
                                                }
                                            }
                                        }
                                    }
                                } while (true)
                            }
                        }
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        AppGridItem(
                            app = app,
                            isSelected = uiState.selectedPackages.contains(app.packageName),
                            onClick = {
                                if (uiState.isSelectionMode) {
                                    viewModel.toggleSelection(app.packageName)
                                } else {
                                    onNavigateToDetail(app.packageName)
                                }
                            },
                            onLongClick = {
                                if (!uiState.isSelectionMode) {
                                    viewModel.startSelection(app.packageName)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
