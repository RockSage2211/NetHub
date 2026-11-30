package com.hub.weblauncher

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hub.weblauncher.data.EntryType
import com.hub.weblauncher.data.HubItem
import com.hub.weblauncher.data.HubStorage
import com.hub.weblauncher.ui.IconCatalog
import com.hub.weblauncher.ui.WebViewerScreen
import com.hub.weblauncher.ui.theme.BorderGreenGray
import com.hub.weblauncher.ui.theme.DarkGreenDeep
import com.hub.weblauncher.ui.theme.DarkGreenMuted
import com.hub.weblauncher.ui.theme.DarkGreenPrimary
import com.hub.weblauncher.ui.theme.PureBlack
import com.hub.weblauncher.ui.theme.SageAccent
import com.hub.weblauncher.ui.theme.SageLight
import com.hub.weblauncher.ui.theme.SurfaceCard
import com.hub.weblauncher.ui.theme.SurfaceDark
import com.hub.weblauncher.ui.theme.SurfaceDialog
import com.hub.weblauncher.ui.theme.TextMuted
import com.hub.weblauncher.ui.theme.TextPrimary
import com.hub.weblauncher.ui.theme.WebHubTheme
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WebHubTheme {
                WebHubApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebHubApp() {
    val context = LocalContext.current
    val storage = remember { HubStorage(context) }

    var items by remember { mutableStateOf(storage.loadItems()) }
    var activeItem by remember { mutableStateOf<HubItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<HubItem?>(null) }

    val openedItem = activeItem
    if (openedItem != null) {
        WebViewerScreen(
            item = openedItem,
            storage = storage,
            onClose = { activeItem = null }
        )
        return
    }

    Scaffold(
        containerColor = PureBlack,
        topBar = {
            Column(modifier = Modifier.background(PureBlack)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PureBlack,
                        titleContentColor = TextPrimary
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Web Hub",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                color = DarkGreenDeep,
                                shape = RoundedCornerShape(8.dp),
                                shadowElevation = 0.dp,
                                border = BorderStroke(1.dp, BorderGreenGray)
                            ) {
                                Text(
                                    text = "${items.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SageLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = BorderGreenGray)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = DarkGreenPrimary,
                contentColor = TextPrimary,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Add Website or HTML"
                )
            }
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, BorderGreenGray)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkGreenDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = SageLight,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No saved pages yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add any website URL or local HTML file to launch it directly from here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkGreenPrimary,
                                contentColor = TextPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add First Item")
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 88.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    HubItemCard(
                        item = item,
                        onOpen = { activeItem = item },
                        onEdit = { editingItem = item },
                        onDelete = {
                            if (item.type == EntryType.HTML) {
                                storage.deleteHtmlFileIfExists(item.target)
                            }
                            val updated = items.filterNot { it.id == item.id }
                            items = updated
                            storage.saveItems(updated)
                        }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddOrEditItemDialog(
                existingItem = null,
                storage = storage,
                onDismiss = { showAddDialog = false },
                onSave = { newItem ->
                    val updated = items + newItem
                    items = updated
                    storage.saveItems(updated)
                    showAddDialog = false
                }
            )
        }

        val itemToEdit = editingItem
        if (itemToEdit != null) {
            AddOrEditItemDialog(
                existingItem = itemToEdit,
                storage = storage,
                onDismiss = { editingItem = null },
                onSave = { edited ->
                    if (itemToEdit.type == EntryType.HTML &&
                        (edited.type != EntryType.HTML || edited.target != itemToEdit.target)
                    ) {
                        storage.deleteHtmlFileIfExists(itemToEdit.target)
                    }
                    val updated = items.map { if (it.id == edited.id) edited else it }
                    items = updated
                    storage.saveItems(updated)
                    editingItem = null
                }
            )
        }
    }
}

@Composable
private fun HubItemCard(
    item: HubItem,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen),
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, BorderGreenGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkGreenDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconCatalog.getVector(item.iconKey),
                        contentDescription = null,
                        tint = SageLight,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "Options",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(SurfaceDialog)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit", color = TextPrimary) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = SageAccent
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(6.dp),
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, BorderGreenGray)
            ) {
                Text(
                    text = if (item.type == EntryType.HTML) "HTML" else "WEB",
                    style = MaterialTheme.typography.labelSmall,
                    color = SageAccent,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun AddOrEditItemDialog(
    existingItem: HubItem?,
    storage: HubStorage,
    onDismiss: () -> Unit,
    onSave: (HubItem) -> Unit
) {
    var entryType by remember { mutableStateOf(existingItem?.type ?: EntryType.URL) }
    var name by remember { mutableStateOf(existingItem?.name ?: "") }
    var urlInput by remember {
        mutableStateOf(
            if (existingItem?.type == EntryType.URL) existingItem.target else ""
        )
    }
    var selectedHtmlUri by remember { mutableStateOf<Uri?>(null) }
    var selectedHtmlLabel by remember {
        mutableStateOf(
            if (existingItem?.type == EntryType.HTML) "Saved HTML file" else ""
        )
    }
    var selectedIconKey by remember { mutableStateOf(existingItem?.iconKey ?: "globe") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedHtmlUri = uri
            val fileDisplayName = storage.resolveDisplayName(uri)
            selectedHtmlLabel = "$fileDisplayName.html"
            if (name.isBlank()) {
                name = fileDisplayName
            }
            if (selectedIconKey == "globe") {
                selectedIconKey = "code"
            }
            errorMessage = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDialog,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (existingItem == null) "Add to Hub" else "Edit Entry",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = entryType == EntryType.URL,
                        onClick = {
                            entryType = EntryType.URL
                            errorMessage = null
                        },
                        label = { Text("Website") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Language,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceCard,
                            labelColor = TextMuted,
                            iconColor = TextMuted,
                            selectedContainerColor = DarkGreenMuted,
                            selectedLabelColor = TextPrimary,
                            selectedLeadingIconColor = SageLight
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = entryType == EntryType.URL,
                            borderColor = BorderGreenGray,
                            selectedBorderColor = SageAccent
                        )
                    )

                    FilterChip(
                        selected = entryType == EntryType.HTML,
                        onClick = {
                            entryType = EntryType.HTML
                            if (selectedIconKey == "globe") selectedIconKey = "code"
                            errorMessage = null
                        },
                        label = { Text("HTML File") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Code,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceCard,
                            labelColor = TextMuted,
                            iconColor = TextMuted,
                            selectedContainerColor = DarkGreenMuted,
                            selectedLabelColor = TextPrimary,
                            selectedLeadingIconColor = SageLight
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = entryType == EntryType.HTML,
                            borderColor = BorderGreenGray,
                            selectedBorderColor = SageAccent
                        )
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkGreenPrimary,
                        unfocusedBorderColor = BorderGreenGray,
                        focusedLabelColor = SageAccent,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = SageAccent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                if (entryType == EntryType.URL) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            errorMessage = null
                        },
                        label = { Text("Website URL") },
                        placeholder = { Text("https://example.com", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DarkGreenPrimary,
                            unfocusedBorderColor = BorderGreenGray,
                            focusedLabelColor = SageAccent,
                            unfocusedLabelColor = TextMuted,
                            cursorColor = SageAccent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                } else {
                    OutlinedButton(
                        onClick = {
                            filePickerLauncher.launch(
                                arrayOf("text/html", "application/xhtml+xml", "*/*")
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkGreenPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceCard,
                            contentColor = SageLight
                        )
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = selectedHtmlLabel.ifBlank { "Choose HTML File" },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "Icon",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IconCatalog.options, key = { it.key }) { option ->
                        val isSelected = option.key == selectedIconKey
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedIconKey = option.key },
                            color = if (isSelected) DarkGreenMuted else SurfaceCard,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = 0.dp,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) SageAccent else BorderGreenGray
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = option.vector,
                                    contentDescription = option.label,
                                    tint = if (isSelected) SageLight else TextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isBlank()) {
                        errorMessage = "Please enter a name."
                        return@Button
                    }

                    if (entryType == EntryType.URL) {
                        var formattedUrl = urlInput.trim()
                        if (formattedUrl.isBlank()) {
                            errorMessage = "Please enter a website URL."
                            return@Button
                        }
                        if (!formattedUrl.startsWith("http://") &&
                            !formattedUrl.startsWith("https://")
                        ) {
                            formattedUrl = "https://$formattedUrl"
                        }
                        onSave(
                            HubItem(
                                id = existingItem?.id ?: UUID.randomUUID().toString(),
                                name = trimmedName,
                                type = EntryType.URL,
                                target = formattedUrl,
                                iconKey = selectedIconKey
                            )
                        )
                    } else {
                        val uri = selectedHtmlUri
                        val savedTarget = if (uri != null) {
                            storage.importHtmlFile(uri)
                        } else if (existingItem?.type == EntryType.HTML) {
                            existingItem.target
                        } else {
                            null
                        }

                        if (savedTarget == null) {
                            errorMessage = "Please choose an HTML file."
                            return@Button
                        }

                        onSave(
                            HubItem(
                                id = existingItem?.id ?: UUID.randomUUID().toString(),
                                name = trimmedName,
                                type = EntryType.HTML,
                                target = savedTarget,
                                iconKey = selectedIconKey
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkGreenPrimary,
                    contentColor = TextPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
