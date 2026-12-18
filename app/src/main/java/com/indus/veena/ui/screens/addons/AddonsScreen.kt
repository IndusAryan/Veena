package com.indus.veena.ui.screens.addons

import com.indus.veena.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.indus.veena.extension.CatalogExtensionItem
import com.indus.veena.helpers.ImageModuleCoil.LoadImage
import com.indus.veena.models.UpdateInfo


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddonsScreen(
    onBackClick: () -> Unit,
    viewModel: AddonsViewModel = hiltViewModel()
) {
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val localInstalled by viewModel.localInstalledAddons.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val updateStatusMap by viewModel.updateStatusMap.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Listens for install/delete toast events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingInstallTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    val tabs = listOf(stringResource(R.string.installed), stringResource(R.string.official), stringResource(R.string.community))

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.addon_manager), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshCatalog() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh_catalog))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                this@Column.AnimatedVisibility(
                    visible = isRefreshing,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(1f)
                ) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                when (selectedTab) {
                    0 -> {
                        if (localInstalled.isEmpty()) {
                            EmptyStatePlaceholder(stringResource(R.string.no_addons_installed_locally))
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(localInstalled, key = { it.id }, contentType = { "installed-addon" }) { item ->
                                    val progress = downloadProgress[item.id]
                                    val updateInfo = updateStatusMap[item.id]
                                    val associatedCatalogItem = catalog.find { it.id == item.id }

                                    LocalAddonCard(
                                        item = item,
                                        iconUrl = associatedCatalogItem?.iconUrl ?: "",
                                        isOfficial = associatedCatalogItem?.isOfficial ?: false,
                                        updateVersion = updateInfo?.version,
                                        downloadProgress = progress,
                                        onUpdate = { updateInfo?.let { pendingInstallTarget = Triple(item.id, it.downloadUrl, item.name) } },
                                        onRedownload = { pendingInstallTarget = Triple(item.id, associatedCatalogItem?.downloadUrl ?: "", item.name) },
                                        onDelete = { viewModel.deleteAddon(item.id, item.name) }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        val officialList = catalog.filter { it.isOfficial }
                        if (officialList.isEmpty() && !isRefreshing) {
                            EmptyStatePlaceholder(stringResource(R.string.official_addons_are_not_available_as_of_now))
                        } else {
                            StoreAddonList(
                                officialList,
                                localInstalled,
                                downloadProgress,
                                updateStatusMap,
                                onInstall = { id, url, name -> pendingInstallTarget = Triple(id, url, name) },
                                onDelete = viewModel::deleteAddon
                            )
                        }
                    }
                    2 -> {
                        val communityList = catalog.filter { !it.isOfficial }
                        StoreAddonList(
                            communityList,
                            localInstalled,
                            downloadProgress,
                            updateStatusMap,
                            onInstall = { id, url, name -> pendingInstallTarget = Triple(id, url, name) },
                            onDelete = viewModel::deleteAddon
                        )
                    }
                }
            }
        }
    }

    pendingInstallTarget?.let { (id, downloadUrl, name) ->
        AlertDialog(
            onDismissRequest = { pendingInstallTarget = null },
            title = { Text(stringResource(R.string.addon_install_consent_title)) },
            text = { Text(stringResource(R.string.addon_install_consent_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.installAddon(id, downloadUrl, name)
                        pendingInstallTarget = null
                    }
                ) {
                    Text(stringResource(R.string.install))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingInstallTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun StoreAddonList(
    items: List<CatalogExtensionItem>,
    installedList: List<LocalAddonItem>,
    downloadProgress: Map<String, Float>,
    updateStatusMap: Map<String, UpdateInfo>,
    onInstall: (String, String, String) -> Unit,
    onDelete: (String, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }, contentType = { "store-addon" }) { item ->
            val isInstalled = installedList.any { it.id == item.id }
            val updateInfo = updateStatusMap[item.id]

            StoreAddonCard(
                item = item,
                isInstalled = isInstalled,
                updateVersion = updateInfo?.version,
                downloadProgress = downloadProgress[item.id],
                onInstall = { onInstall(item.id, updateInfo?.downloadUrl ?: item.downloadUrl, item.name) },
                onDelete = { onDelete(item.id, item.name) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalAddonCard(
    item: LocalAddonItem,
    iconUrl: String,
    isOfficial: Boolean,
    updateVersion: String?,
    downloadProgress: Float?,
    onUpdate: () -> Unit,
    onRedownload: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    LoadImage(
                        model = iconUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isOfficial) {
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(14.dp)) {}
                        }
                    }
                    Text(
                        text = stringResource(R.string.addon_version_author, item.version, item.author),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                Spacer(Modifier.width(8.dp))

                if (downloadProgress != null) {
                    if (downloadProgress > 0f) {
                        CircularProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (updateVersion != null) {
                            Button(
                                onClick = onUpdate,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(imageVector = Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.update), style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            IconButton(onClick = onRedownload) {
                                Icon(imageVector = Icons.Default.Replay, contentDescription = stringResource(R.string.redownload), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        IconButton(onClick = onDelete) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(text = item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item.capabilities.forEach { capability ->
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(text = capability, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreAddonCard(
    item: CatalogExtensionItem,
    isInstalled: Boolean,
    updateVersion: String?,
    downloadProgress: Float?,
    onInstall: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    LoadImage(
                        model = item.iconUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (item.isOfficial) {
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(14.dp)) {}
                        }
                    }
                    Text(text = stringResource(R.string.addon_version_author_size, item.version, item.author, item.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                }

                Spacer(Modifier.width(8.dp))

                if (downloadProgress != null) {
                    if (downloadProgress > 0f) {
                        CircularProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (updateVersion != null) {
                            Button(
                                onClick = onInstall,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(imageVector = Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.update), style = MaterialTheme.typography.labelMedium)
                            }
                        } else if (!isInstalled) {
                            Button(
                                onClick = onInstall,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.install), style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (isInstalled) {
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = onDelete) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.uninstall_addon), tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(text = item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item.capabilities.forEach { capability ->
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(text = capability, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}
@Composable
fun EmptyStatePlaceholder(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}