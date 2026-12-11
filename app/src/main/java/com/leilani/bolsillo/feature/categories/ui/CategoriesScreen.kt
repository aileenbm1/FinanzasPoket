package com.leilani.bolsillo.feature.categories.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.designsystem.CategoryIcons
import com.leilani.bolsillo.core.ui.CategoryBadge
import com.leilani.bolsillo.feature.categories.domain.Category
import com.leilani.bolsillo.feature.categories.domain.CategoryGroup
import com.leilani.bolsillo.feature.movements.domain.MovementType
import sh.calvin.reorderable.ReorderableColumn
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private const val DEFAULT_COLOR = 0xFF5A6B65

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(onBack: () -> Unit, viewModel: CategoriesViewModel = hiltViewModel()) {
    val type by viewModel.type.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val edit by viewModel.edit.collectAsStateWithLifecycle()
    val delete by viewModel.delete.collectAsStateWithLifecycle()

    // Copia local para que el arrastre sea fluido; se sincroniza con la base al soltar.
    val local = remember { mutableStateListOf<CategoryGroup>() }
    LaunchedEffect(groups) {
        local.clear()
        local.addAll(groups)
    }
    var expanded by rememberSaveable { mutableStateOf(setOf<Long>()) }

    val listState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        local.add(to.index, local.removeAt(from.index))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.categories_title)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back)) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
                PrimaryTabRow(selectedTabIndex = if (type == MovementType.EXPENSE) 0 else 1, containerColor = MaterialTheme.colorScheme.background) {
                    Tab(selected = type == MovementType.EXPENSE, onClick = { viewModel.setType(MovementType.EXPENSE) }, text = { Text(stringResource(R.string.categories_tab_expense)) })
                    Tab(selected = type == MovementType.INCOME, onClick = { viewModel.setType(MovementType.INCOME) }, text = { Text(stringResource(R.string.categories_tab_income)) })
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::startCreateMain,
                icon = { Icon(Icons.Outlined.Add, null) },
                text = { Text(stringResource(R.string.categories_new_main)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(local, key = { it.main.id }) { group ->
                ReorderableItem(reorderState, key = group.main.id) { isDragging ->
                    val isExpanded = group.main.id in expanded
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = if (isDragging) 6.dp else 0.dp,
                    ) {
                        Column(Modifier.padding(vertical = 4.dp)) {
                            CategoryRowItem(
                                category = group.main,
                                color = group.main.color ?: DEFAULT_COLOR,
                                trailingCount = group.subcategories.size,
                                expanded = isExpanded,
                                onClick = { expanded = if (isExpanded) expanded - group.main.id else expanded + group.main.id },
                                onEdit = { viewModel.startEdit(group.main, null) },
                                onDelete = { viewModel.requestDelete(group.main) },
                                canDelete = group.subcategories.none { it.isSystem },
                                dragHandle = {
                                    Icon(
                                        Icons.Outlined.DragHandle,
                                        stringResource(R.string.categories_drag),
                                        modifier = Modifier.draggableHandle(onDragStopped = { viewModel.reorderMains(local.map { it.main.id }) }).padding(8.dp),
                                    )
                                },
                            )
                            if (isExpanded) {
                                SubcategoryList(group, viewModel)
                            }
                        }
                    }
                }
            }
        }
    }

    edit?.let { req -> CategoryEditDialog(req, onDismiss = viewModel::dismissEdit, onSave = viewModel::saveEdit) }
    delete?.let { req -> DeleteDialog(req, onDismiss = viewModel::dismissDelete, onConfirm = viewModel::confirmDelete) }
}

@Composable
private fun SubcategoryList(group: CategoryGroup, viewModel: CategoriesViewModel) {
    val subs = remember(group.subcategories) { mutableStateListOf<Category>().apply { addAll(group.subcategories) } }
    Column(Modifier.padding(start = 24.dp)) {
        ReorderableColumn(
            list = subs.toList(),
            onSettle = { from, to ->
                subs.add(to, subs.removeAt(from))
                viewModel.reorderSubs(subs.map { it.id })
            },
        ) { _, sub, _ ->
            androidx.compose.runtime.key(sub.id) {
                ReorderableItem {
                    CategoryRowItem(
                        category = sub,
                        color = sub.color ?: group.main.color ?: DEFAULT_COLOR,
                        onClick = { viewModel.startEdit(sub, group.main) },
                        onEdit = { viewModel.startEdit(sub, group.main) },
                        onDelete = { viewModel.requestDelete(sub) },
                        canDelete = !sub.isSystem,
                        dragHandle = {
                            Icon(Icons.Outlined.DragHandle, stringResource(R.string.categories_drag), modifier = Modifier.draggableHandle().padding(8.dp))
                        },
                    )
                }
            }
        }
        TextButton(onClick = { viewModel.startCreateSub(group.main) }) {
            Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.categories_add_sub))
        }
    }
}

@Composable
private fun CategoryRowItem(
    category: Category,
    color: Long,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    canDelete: Boolean,
    dragHandle: @Composable () -> Unit,
    trailingCount: Int? = null,
    expanded: Boolean = false,
) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        dragHandle()
        CategoryBadge(category.icon, color, size = 36)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(category.name, style = if (category.isMain) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
            if (category.isSystem) {
                Text(stringResource(R.string.categories_system_hint), style = MaterialTheme.typography.bodySmall, color = BolsilloTheme.colors.textSecondary)
            }
        }
        if (category.isSystem) {
            Icon(Icons.Outlined.Lock, stringResource(R.string.categories_system), tint = BolsilloTheme.colors.textSecondary, modifier = Modifier.padding(12.dp).size(18.dp))
        } else {
            IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, stringResource(R.string.categories_edit)) }
            if (canDelete) {
                IconButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.categories_delete)) }
            }
        }
        if (trailingCount != null) {
            Icon(
                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                stringResource(R.string.categories_expand),
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun CategoryEditDialog(req: EditRequest, onDismiss: () -> Unit, onSave: (String, Long?, String) -> Unit) {
    val isSub = req.parent != null
    var name by rememberSaveable { mutableStateOf(req.existing?.name.orEmpty()) }
    var color by rememberSaveable { mutableStateOf(req.existing?.color ?: if (isSub) null else CategoryIcons.palette.first()) }
    var icon by rememberSaveable { mutableStateOf(req.existing?.icon ?: req.parent?.icon ?: "star") }
    val shownColor = color ?: req.parent?.color ?: DEFAULT_COLOR

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    when {
                        req.existing != null -> R.string.categories_edit
                        isSub -> R.string.categories_new_sub
                        else -> R.string.categories_new_main
                    },
                ),
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(stringResource(R.string.categories_name)) },
                    singleLine = true,
                    isError = name.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!isSub) {
                    Text(stringResource(R.string.categories_color), style = MaterialTheme.typography.labelLarge)
                    SwatchGrid(CategoryIcons.palette, columns = 6) { c ->
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(3.dp, if (c == color) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                                .selectable(selected = c == color, role = Role.RadioButton) { color = c },
                        )
                    }
                }
                Text(stringResource(R.string.categories_icon), style = MaterialTheme.typography.labelLarge)
                SwatchGrid(CategoryIcons.all.keys.toList(), columns = 6) { key ->
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(if (key == icon) Color(shownColor).copy(alpha = 0.18f) else Color.Transparent)
                            .selectable(selected = key == icon, role = Role.RadioButton) { icon = key },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(CategoryIcons.get(key), contentDescription = key, tint = if (key == icon) Color(shownColor) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onSave(name, color, icon) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun <T> SwatchGrid(items: List<T>, columns: Int, cell: @Composable (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                row.forEach { cell(it) }
                repeat(columns - row.size) { Spacer(Modifier.size(32.dp)) }
            }
        }
    }
}

@Composable
private fun DeleteDialog(req: DeleteRequest, onDismiss: () -> Unit, onConfirm: (Long?) -> Unit) {
    var target by remember { mutableStateOf<Long?>(null) }
    val needsTarget = req.movementCount > 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.categories_delete_title, req.category.name)) },
        text = {
            if (!needsTarget) {
                Text(stringResource(R.string.categories_delete_simple))
            } else {
                Column {
                    Text(stringResource(R.string.categories_delete_reassign, req.movementCount))
                    Spacer(Modifier.size(8.dp))
                    Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                        var lastGroup: Long? = null
                        req.candidates.forEach { (group, sub) ->
                            if (group.main.id != lastGroup) {
                                lastGroup = group.main.id
                                Text(group.main.name, style = MaterialTheme.typography.labelLarge, color = BolsilloTheme.colors.textSecondary, modifier = Modifier.padding(top = 8.dp))
                            }
                            Row(
                                Modifier.fillMaxWidth().selectable(selected = target == sub.id, role = Role.RadioButton) { target = sub.id },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = target == sub.id, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(sub.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !needsTarget || target != null, onClick = { onConfirm(target) }) {
                Text(stringResource(R.string.categories_delete), color = BolsilloTheme.colors.expense)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
