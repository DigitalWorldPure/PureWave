package com.goldenankh.data.repository

import com.goldenankh.data.dao.TracksDao
import com.goldenankh.data.entity.TracksEntity
import com.goldenankh.data.entity.TracksEntity.Companion.CURRENT_TRACKS_ID
import com.goldenankh.domain.model.TracksData
import com.goldenankh.domain.repository.TracksRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TracksRepositoryImpl @Inject constructor(
    private val tracksDao: TracksDao
) : TracksRepository {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        isLenient = false
    }

    override suspend fun save(tracksData: TracksData) {
        val serializedData = json.encodeToString(
            TracksData.serializer(),
            tracksData
        )

        tracksDao.saveTracks(
            TracksEntity(
                data = serializedData,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun load(): TracksData? {
        return withContext(Dispatchers.IO) {
            val entity = tracksDao.getTracks(CURRENT_TRACKS_ID)
                ?: return@withContext null

            try {
                json.decodeFromString(
                    TracksData.serializer(),
                    entity.data
                )
            } catch (exception: SerializationException) {
                throw IllegalStateException(
                    "Failed to deserialize saved TracksData",
                    exception
                )
            }
        }
    }

    override suspend fun delete() {
        withContext(Dispatchers.IO) {
            tracksDao.deleteTracks(CURRENT_TRACKS_ID)
        }
    }
}