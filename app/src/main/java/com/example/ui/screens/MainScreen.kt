package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.KnowledgeNode
import com.example.ui.viewmodel.NeuralViewModel
import com.example.ui.viewmodel.TrainingUiState
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: NeuralViewModel,
    modifier: Modifier = Modifier
) {
    val savedNodes by viewModel.savedNodes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val trainingState by viewModel.trainingState.collectAsState()
    val totalSizeBytes by viewModel.totalDatabaseSizeBytes.collectAsState()
    val avgStrength by viewModel.averageSynapseStrength.collectAsState()
    val avgEpochs by viewModel.averageTrainingEpochs.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Telemetry/Info, 1: DB Nodes, 2: Train API
    var selectedNodeForDetail by remember { mutableStateOf<KnowledgeNode?>(null) }
    var trainPromptInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    // Convert total simulated database sizes
    val mbSize = totalSizeBytes.toDouble() / (1024.0 * 1024.0)
    val gbSimulatedString = String.format("%.2f", 20.0 + (mbSize / 1024.0))

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Memory,
                                contentDescription = "Neural icon",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "LocalCore AI",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.fillMaxWidth())
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 0.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("Состояние", style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp)) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Состояние"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MinimalDeepPurple,
                            selectedTextColor = MaterialTheme.colorScheme.onBackground,
                            indicatorColor = MaterialTheme.colorScheme.secondary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("База Знаний", style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp)) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = "База Знаний"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MinimalDeepPurple,
                            selectedTextColor = MaterialTheme.colorScheme.onBackground,
                            indicatorColor = MaterialTheme.colorScheme.secondary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        label = { Text("Обучение", style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp)) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = "Обучение"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MinimalDeepPurple,
                            selectedTextColor = MaterialTheme.colorScheme.onBackground,
                            indicatorColor = MaterialTheme.colorScheme.secondary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Crossfade(targetState = activeTab, label = "tabTransition") { tab ->
                when (tab) {
                    0 -> TelemetryDashboardTab(
                        savedNodesCount = savedNodes.size,
                        avgStrength = avgStrength,
                        avgEpochs = avgEpochs,
                        simulatedGb = gbSimulatedString,
                        simulatedMbAdd = mbSize,
                        onNavigateToTrain = { activeTab = 2 },
                        onNavigateToNodes = { activeTab = 1 }
                    )
                    1 -> DatabaseNodesTab(
                        savedNodes = savedNodes,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        onQueryChange = { viewModel.setSearchQuery(it) },
                        onCategorySelect = { viewModel.setSelectedCategory(it) },
                        onNodeClick = { selectedNodeForDetail = it },
                        onNodeDelete = { viewModel.deleteNode(it) }
                    )
                    2 -> CognitiveTrainingTab(
                        trainingState = trainingState,
                        trainPromptInput = trainPromptInput,
                        onPromptChange = { trainPromptInput = it },
                        onTrainTrigger = {
                            viewModel.trainNewSynapticNode(trainPromptInput)
                            focusManager.clearFocus()
                        },
                        onDismissStatus = { viewModel.clearTrainingState() },
                        onSuccessOk = {
                            viewModel.clearTrainingState()
                            trainPromptInput = ""
                            activeTab = 1 // Switch automatically to view the newly compiled node!
                        }
                    )
                }
            }

            // Detail View Dialog for active extracted knowledge
            selectedNodeForDetail?.let { node ->
                KnowledgeDetailDialog(
                    node = node,
                    onDismiss = { selectedNodeForDetail = null }
                )
            }
        }
    }
}

// ---------------------- TAB 0: TELEMETRY DASHBOARD ----------------------

@Composable
fun TelemetryDashboardTab(
    savedNodesCount: Int,
    avgStrength: Float,
    avgEpochs: Int,
    simulatedGb: String,
    simulatedMbAdd: Double,
    onNavigateToTrain: () -> Unit,
    onNavigateToNodes: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Hero Storage Card - Elegant Clean Minimalism Design
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "LOBAL NETWORK STORAGE",
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MinimalDeepPurple.copy(alpha = 0.7f),
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$simulatedGb ГБ",
                                style = TextStyle(
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Light,
                                    color = MinimalDeepPurple
                                )
                            )
                        }

                        // Local Sync Badge
                        Box(
                            modifier = Modifier
                                .background(MinimalDeepPurple, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Local Sync",
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Minimal Custom Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(MinimalDeepPurple.copy(alpha = 0.1f), RoundedCornerShape(50))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.98f)
                                .height(8.dp)
                                .background(MinimalDeepPurple, RoundedCornerShape(50))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Модель: Google-Vesta-7B-L",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MinimalDeepPurple
                            )
                        )
                        Text(
                            text = if (simulatedMbAdd > 0.0) {
                                String.format("+%.1f МБ син. прирост", simulatedMbAdd)
                            } else {
                                "98% Инициализировано"
                            },
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MinimalDeepPurple
                            )
                        )
                    }
                }
            }
        }

        item {
            // Three primary status panels as custom cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryCard(
                    modifier = Modifier.weight(1f),
                    title = "Узлы/Связи",
                    value = "$savedNodesCount",
                    subtext = "синапсов",
                    icon = Icons.Filled.Memory,
                    iconColor = MaterialTheme.colorScheme.primary
                )

                TelemetryCard(
                    modifier = Modifier.weight(1f),
                    title = "Стабильность",
                    value = String.format("%.1f%%", avgStrength * 100),
                    subtext = "синапс. вес",
                    icon = Icons.Filled.Wifi,
                    iconColor = MaterialTheme.colorScheme.primary
                )

                TelemetryCard(
                    modifier = Modifier.weight(1f),
                    title = "Обученность",
                    value = "$avgEpochs",
                    subtext = "эпох/узел",
                    icon = Icons.Filled.Psychology,
                    iconColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            // Status console log
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "СИСТЕМНЫЙ ЖУРНАЛ КОВЧЕГА",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "⚡ Инициализация ИИ-Ковчега завершена полностью.\n" +
                                "⚡ Локальная память: Зарезервировано 21.47 ГБ под веса сети.\n" +
                                "🔒 Автономный режим активен. Подключения к веб-сервисам не требуются.\n" +
                                "ℹ️ Загружено синапсов автономной базы данных: $savedNodesCount.",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }

        item {
            // Quick Action Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onNavigateToTrain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("train_new_node_link"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ДОУЧИТЬ ЛОКАЛЬНУЮ НЕЙРОСЕТЬ",
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = onNavigateToNodes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(imageVector = Icons.Filled.SavedSearch, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ПРОСМОТР УЗЛОВ ОФФЛАЙН-ПРАКТИКУМА",
                        style = TextStyle(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun TelemetryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MinimalDeepPurple,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                style = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ---------------------- TAB 1: KNOWLEDGE STORAGE ----------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatabaseNodesTab(
    savedNodes: List<KnowledgeNode>,
    searchQuery: String,
    selectedCategory: String,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onNodeClick: (KnowledgeNode) -> Unit,
    onNodeDelete: (Int) -> Unit
) {
    val categories = listOf("Все", "Кулинария", "Электроника", "Выживание", "Общее")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Futuristic Clean Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("node_search_field"),
            placeholder = { Text("Поиск по локальной памяти...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "Поиск", tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(24.dp),
            singleLine = true,
            textStyle = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontally scrolling Category Filters
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategorySelect(category) },
                    label = { Text(category, style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic results info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ЛОКАЛЬНЫХ СВЯЗЕЙ НАЙДЕНО: ${savedNodes.size}",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Nodes List with animations
        if (savedNodes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Inbox,
                        contentDescription = "Empty memory",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Синапс не найден",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Локальная сеть не содержит ответов на эту тему. Перейдите во вкладку 'Обучение' для пополнения весов модели.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedNodes, key = { it.id }) { node ->
                    KnowledgeNodeRow(
                        node = node,
                        onClick = { onNodeClick(node) },
                        onDelete = { onNodeDelete(node.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun KnowledgeNodeRow(
    node: KnowledgeNode,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val simulatedNodeMb = node.nodeSizeBytes.toDouble() / (1024.0 * 1024.0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Style Category Chip Tag with deep purple and light secondary background (Clean Minimalism spec value pairings)
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = node.category.uppercase(),
                        style = TextStyle(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MinimalDeepPurple
                        )
                    )
                }

                // File density weight on disk
                Text(
                    text = String.format("%.1f/20 ГБ", simulatedNodeMb),
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Node Title
            Text(
                text = node.title,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Body preview snippet
            Text(
                text = node.content.take(130) + if (node.content.length > 130) "..." else "",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), thickness = 0.5.dp)

            Spacer(modifier = Modifier.height(10.dp))

            // Detail diagnostics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Эпохи: ${node.epochsTrained}",
                        style = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "Стаб: ${String.format("%.0f%%", node.synapseStrength * 100)}",
                        style = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }

                // Action buttons inside card
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ИЗВЛЕЧЬ ЗНАНИЯ",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable(onClick = onClick)
                            .padding(4.dp)
                    )

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Удалить узел",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 2: COGNITIVE TRAINING ----------------------

@Composable
fun CognitiveTrainingTab(
    trainingState: TrainingUiState,
    trainPromptInput: String,
    onPromptChange: (String) -> Unit,
    onTrainTrigger: () -> Unit,
    onDismissStatus: () -> Unit,
    onSuccessOk: () -> Unit
) {
    val suggestedTopics = listOf(
        "Как безопасно зарядить Li-ion без контроллера",
        "Инструкция: Оказание помощи при переломе ноги",
        "Тугое прессованное тесто: походные лепешки",
        "Аварийный радиоприемник своими руками"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.SettingsSuggest, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ИНСТРУКЦИЯ ПО ОБУЧЕНИЮ",
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Введите техническую тему (электроника, кулинария или оказание первой помощи). Наш синаптический мост обратится к Google API, структурирует ответ под оффлайн-сценарии и укомплектует новые веса (5—20 МБ) в локальной базе ядра 20 ГБ.",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }

        item {
            Column {
                Text(
                    text = "ЧЕМУ ОБУЧИТЬ ЛОКАЛЬНЫЙ РАЗДЕЛ?",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = trainPromptInput,
                    onValueChange = onPromptChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("train_input_field"),
                    placeholder = { Text("Например: Как настроить антенну или испечь походный пирог", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { if (trainPromptInput.isNotBlank()) onTrainTrigger() }),
                    textStyle = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground),
                    minLines = 3,
                    maxLines = 5
                )
            }
        }

        item {
            Column {
                Text(
                    text = "БЫСТРЫЕ ШАБЛОНЫ ОБУЧЕНИЯ:",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestedTopics.forEach { topic ->
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
                                .clickable { onPromptChange(topic) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = topic,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MinimalDeepPurple
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onTrainTrigger,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trigger_train_button")
                    .height(52.dp),
                enabled = trainingState !is TrainingUiState.TrainingInProgress,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ЗАПУСТИТЬ ОБУЧЕНИЕ СЕТИ",
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                    color = Color.White
                )
            }
        }
    }

    // Modal Status HUD during Training
    if (trainingState != TrainingUiState.Idle) {
        Dialog(
            onDismissRequest = { if (trainingState !is TrainingUiState.TrainingInProgress) onDismissStatus() },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        RoundedCornerShape(28.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (trainingState) {
                        is TrainingUiState.TrainingInProgress -> {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "ИДЕТ ОБУЧЕНИЕ...",
                                style = TextStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = trainingState.message,
                                style = TextStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp),
                                textAlign = TextAlign.Center
                            )
                        }

                        is TrainingUiState.TrainingSuccess -> {
                            val successNode = trainingState.node
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Trained successfully",
                                tint = MinimalDeepPurple,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "УСПЕШНО ДООБУЧЕНО!",
                                style = TextStyle(fontWeight = FontWeight.Bold, color = MinimalDeepPurple, fontSize = 14.sp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Новые локальные веса скомпилированы.\nУзел: '${successNode.title}' готов оффлайн.\nВыделенный вес: ${(successNode.nodeSizeBytes.toDouble() / (1024.0 * 1024.0)).toInt()} МБ",
                                style = TextStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onSuccessOk,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("ПОДТВЕРДИТЬ И ЗАПИСАТЬ", style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold))
                            }
                        }

                        is TrainingUiState.TrainingError -> {
                            Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = "Error icon",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "ОШИБКА КАЛИБРОВКИ СЕТИ",
                                style = TextStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = trainingState.errorMessage,
                                style = TextStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onDismissStatus,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("ЗАКРЫТЬ", style = TextStyle(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

// ---------------------- DIALOGS & UTILITIES ----------------------

@Composable
fun KnowledgeDetailDialog(
    node: KnowledgeNode,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(16.dp)
                .border(
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    RoundedCornerShape(28.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = node.category.uppercase(),
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MinimalDeepPurple
                            )
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = node.title,
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable content of the offline manual (Real text data)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            Text(
                                text = node.content,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(8.dp))

                // Diagnostic weights diagnostics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Размер веса: ${String.format("%.1f", node.nodeSizeBytes.toDouble() / (1024.0 * 1024.0))} МБ",
                            style = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "Обучено эпох: ${node.epochsTrained}",
                            style = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "Параметр точности: ${String.format("%.1f%%", node.synapseStrength * 100)}",
                            style = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = "ВЕРНУТЬСЯ",
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}
