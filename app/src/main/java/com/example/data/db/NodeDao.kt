package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.KnowledgeNode
import kotlinx.coroutines.flow.Flow

@Dao
interface NodeDao {
    @Query("SELECT * FROM knowledge_nodes ORDER BY timestamp DESC")
    fun getAllNodes(): Flow<List<KnowledgeNode>>

    @Query("SELECT * FROM knowledge_nodes WHERE id = :id LIMIT 1")
    suspend fun getNodeById(id: Int): KnowledgeNode?

    @Query("SELECT * FROM knowledge_nodes WHERE title LIKE :query OR content LIKE :query OR category LIKE :query ORDER BY timestamp DESC")
    fun searchNodes(query: String): Flow<List<KnowledgeNode>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNode(node: KnowledgeNode)

    @Query("DELETE FROM knowledge_nodes WHERE id = :id")
    suspend fun deleteNodeById(id: Int)
    
    @Query("SELECT SUM(nodeSizeBytes) FROM knowledge_nodes")
    fun getTotalDatabaseSizeFlow(): Flow<Long?>
}
