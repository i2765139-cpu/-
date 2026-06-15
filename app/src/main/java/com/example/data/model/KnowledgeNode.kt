package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_nodes")
data class KnowledgeNode(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Кулинария", "Электроника", "Выживание", "Общее"
    val content: String,
    val epochsTrained: Int = 10,       // 10-50 simulated epochs during training
    val synapseStrength: Float = 0.85f, // 0.0f - 1.0f simulated weight accuracy
    val nodeSizeBytes: Long = 1024L * 1024L * 12L, // Simulated size on disk, e.g. 12 MB
    val timestamp: Long = System.currentTimeMillis()
)
