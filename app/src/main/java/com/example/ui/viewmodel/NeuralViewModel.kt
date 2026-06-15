package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.db.AppDatabase
import com.example.data.model.KnowledgeNode
import com.example.data.api.RetrofitClient
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Content
import com.example.data.api.Part
import com.example.data.repository.NodeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface TrainingUiState {
    object Idle : TrainingUiState
    data class TrainingInProgress(val message: String) : TrainingUiState
    data class TrainingSuccess(val node: KnowledgeNode) : TrainingUiState
    data class TrainingError(val errorMessage: String) : TrainingUiState
}

class NeuralViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = NodeRepository(database.nodeDao())

    // Search query state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Active Category Filter ("Все", "Кулинария", "Электроника", "Выживание", "Общее")
    private val _selectedCategory = MutableStateFlow("Все")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Loading/Train state
    private val _trainingState = MutableStateFlow<TrainingUiState>(TrainingUiState.Idle)
    val trainingState: StateFlow<TrainingUiState> = _trainingState.asStateFlow()

    // Nodes list: reactive flow filtering based on query and category
    val savedNodes: StateFlow<List<KnowledgeNode>> = _searchQuery
        .combine(_selectedCategory) { query, category ->
            query to category
        }
        .flatMapLatest { (query, category) ->
            repository.searchNodes(query).map { list ->
                if (category == "Все") {
                    list
                } else {
                    list.filter { it.category == category }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Dynamic database capacity tracking (simulated for local core memory)
    val totalDatabaseSizeBytes: StateFlow<Long> = repository.totalDatabaseSizeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    // Simulated local weights/parameters indicators
    val averageSynapseStrength: StateFlow<Float> = savedNodes.map { nodes ->
        if (nodes.isEmpty()) 0.0f
        else nodes.map { it.synapseStrength }.average().toFloat()
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0.85f)

    val averageTrainingEpochs: StateFlow<Int> = savedNodes.map { nodes ->
        if (nodes.isEmpty()) 0
        else nodes.map { it.epochsTrained }.average().toInt()
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    init {
        // Populate initial offline weights database
        viewModelScope.launch {
            repository.seedDefaultNodesIfEmpty()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun clearTrainingState() {
        _trainingState.value = TrainingUiState.Idle
    }

    // Delete a node
    fun deleteNode(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    // Main training logic connecting to Gemini
    fun trainNewSynapticNode(prompt: String) {
        if (prompt.isBlank()) {
            _trainingState.value = TrainingUiState.TrainingError("Введите тему для обучения локальной нейросети")
            return
        }

        viewModelScope.launch {
            _trainingState.value = TrainingUiState.TrainingInProgress("Связь с базовым облаком Google...")
            
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isBlank()) {
                _trainingState.value = TrainingUiState.TrainingError(
                    "Ключ API не обнаружен в Panel. Пожалуйста, укажите валидный GEMINI_API_KEY в панели Secrets во избежание сбоев."
                )
                return@launch
            }

            kotlinx.coroutines.delay(800)
            _trainingState.value = TrainingUiState.TrainingInProgress("Синтез структуры знаний на сервере...")

            val systemInstructions = """
                Ты — эксперт-тренер локальной нейросети. Твоя задача — сгенерировать подробный учебный узел оффлайн-знаний на русском языке на предложенную тему. Инструкция должна быть максимально практичной, четкой, структурированной, с перечислением ингредиентов, инструментов, шагов и мер безопасности — это нужно на крайний случай, когда у пользователя нет интернета (например, рецепты походной кухни, электрика, сборка устройств или выживание в лесу). Твой ответ ДОЛЖЕН иметь строго фиксированную структуру:
                ЗАГОЛОВОК: [Короткое, четкое название устройства или рецепта]
                КАТЕГОРИЯ: [Один из трех вариантов строго: Кулинария, Электроника, Выживание]
                ПРАКТИЧЕСКОЕ РУКОВОДСТВО:
                [Полный подробный текст руководства с пунктами и списком мер предосторожности]
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = "Тема для обучения: $prompt")))
                ),
                systemInstruction = Content(parts = listOf(Part(text = systemInstructions)))
            )

            try {
                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (responseText != null) {
                    _trainingState.value = TrainingUiState.TrainingInProgress("Симуляция обратного распространения ошибки...")
                    kotlinx.coroutines.delay(1000)
                    _trainingState.value = TrainingUiState.TrainingInProgress("Сохранение и уплотнение весов сети...")
                    kotlinx.coroutines.delay(700)

                    val parsed = parseResponseText(responseText, prompt)
                    
                    // Simulate healthy training metrics
                    val simulatedEpochs = Random.nextInt(15, 45)
                    val simulatedStrength = Random.nextDouble(0.88, 0.99).toFloat()
                    // Nodes expand database. We represent realistic text density mapping to simulated disk payload size in MBs
                    val textLength = parsed.content.length + parsed.title.length
                    val simulatedSize = 1024L * 1024L * (5L + (textLength % 15)) // 5 - 20 MB density

                    val node = KnowledgeNode(
                        title = parsed.title,
                        category = parsed.category,
                        content = parsed.content,
                        epochsTrained = simulatedEpochs,
                        synapseStrength = simulatedStrength,
                        nodeSizeBytes = simulatedSize
                    )

                    repository.insert(node)
                    _trainingState.value = TrainingUiState.TrainingSuccess(node)
                } else {
                    _trainingState.value = TrainingUiState.TrainingError("Пустой ответ от Gemini. Попробуйте еще раз.")
                }
            } catch (e: Exception) {
                _trainingState.value = TrainingUiState.TrainingError("Ошибка калибровки синапсов: ${e.message ?: "неизвестный сбой"}")
            }
        }
    }

    private fun parseResponseText(rawText: String, originalPrompt: String): ParsedNode {
        var title = originalPrompt.take(40).replaceFirstChar { it.uppercase() }
        var category = "Выживание"
        var content = rawText

        try {
            val lines = rawText.lines()
            var titleFound = false
            var categoryFound = false

            for (line in lines) {
                if (line.startsWith("ЗАГОЛОВОК:", ignoreCase = true)) {
                    title = line.substringAfter("ЗАГОЛОВОК:").trim().removeSurrounding("[", "]")
                    titleFound = true
                } else if (line.startsWith("КАТЕГОРИЯ:", ignoreCase = true)) {
                    val catRaw = line.substringAfter("КАТЕГОРИЯ:").trim().removeSurrounding("[", "]")
                    category = when {
                        catRaw.contains("кулинар", ignoreCase = true) || catRaw.contains("кух", ignoreCase = true) || catRaw.contains("готов", ignoreCase = true) -> "Кулинария"
                        catRaw.contains("электрон", ignoreCase = true) || catRaw.contains("схем", ignoreCase = true) || catRaw.contains("прибор", ignoreCase = true) -> "Электроника"
                        catRaw.contains("выжив", ignoreCase = true) || catRaw.contains("аптеч", ignoreCase = true) || catRaw.contains("перв", ignoreCase = true) -> "Выживание"
                        else -> "Общее"
                    }
                    categoryFound = true
                }
            }

            if (titleFound || categoryFound) {
                val index = rawText.indexOf("ПРАКТИЧЕСКОЕ РУКОВОДСТВО:", ignoreCase = true)
                if (index != -1) {
                    content = rawText.substring(index + "ПРАКТИЧЕСКОЕ РУКОВОДСТВО:".length).trim()
                }
            }
        } catch (e: Exception) {
            // Safe fallback
        }

        return ParsedNode(title, category, content)
    }

    data class ParsedNode(val title: String, val category: String, val content: String)
}
