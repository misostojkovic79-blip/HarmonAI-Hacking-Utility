package com.example.data.repository

import com.example.data.local.FrontPageDao
import com.example.data.local.FrontPageEntity
import com.example.data.model.FrontPageDocument
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FrontPageRepository(private val dao: FrontPageDao) {
    val savedFrontPages: Flow<List<FrontPageDocument>> =
        dao.getAllFrontPages().map { list -> list.map { it.toDocument() } }

    suspend fun save(document: FrontPageDocument): Long {
        val entity = FrontPageEntity.fromDocument(document)
        return dao.upsertFrontPage(entity)
    }

    suspend fun duplicate(document: FrontPageDocument): Long {
        val copy = document.copy(
            id = 0L,
            heroHeadline = "${document.heroHeadline} (Kopie)",
            updatedAt = System.currentTimeMillis()
        )
        return dao.upsertFrontPage(FrontPageEntity.fromDocument(copy))
    }

    suspend fun deleteById(id: Long) {
        dao.deleteFrontPageById(id)
    }
}
