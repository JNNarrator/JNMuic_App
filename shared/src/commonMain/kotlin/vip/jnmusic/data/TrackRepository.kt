package vip.jnmusic.data

import kotlinx.serialization.Serializable

class TrackRepository {

    suspend fun search(query: String, page: Int = 1, pageSize: Int = 20): ApiResponse<PagedData<TrackSummaryDTO>> {
        return ApiClient.get("/tracks/search?q=${query}&page=$page&pageSize=$pageSize")
    }

    suspend fun searchForApp(query: String, page: Int = 1, pageSize: Int = 20): ApiResponse<PagedData<TrackWithUrlDTO>> {
        return ApiClient.get("/tracks/app/search?q=${query}&page=$page&pageSize=$pageSize")
    }

    suspend fun browseForApp(page: Int = 1, pageSize: Int = 20): ApiResponse<PagedData<TrackWithUrlDTO>> {
        return ApiClient.get("/tracks/app?page=$page&pageSize=$pageSize")
    }

    suspend fun browse(page: Int = 1, pageSize: Int = 20): ApiResponse<PagedData<TrackSummaryDTO>> {
        return ApiClient.get("/tracks?page=$page&pageSize=$pageSize")
    }

    suspend fun detail(trackId: String): ApiResponse<TrackDTO> {
        return ApiClient.get("/tracks/$trackId")
    }

    suspend fun batch(ids: List<String>): ApiResponse<PagedData<TrackDTO>> {
        return ApiClient.get("/tracks/batch?ids=${ids.joinToString(",")}")
    }

    suspend fun mediaUrl(trackId: String): ApiResponse<MediaUrlDTO> {
        return ApiClient.get("/tracks/$trackId/media-url")
    }
}

class FavoriteRepository {
    suspend fun list(page: Int = 1, pageSize: Int = 50): ApiResponse<PagedData<TrackDTO>> {
        return ApiClient.get("/favorites?page=$page&pageSize=$pageSize")
    }
    suspend fun add(trackId: String): ApiResponse<Unit> {
        return ApiClient.post("/favorites", AddTrackRequest(trackId))
    }
    suspend fun remove(trackId: String): ApiResponse<Unit> {
        return ApiClient.delete("/favorites/$trackId")
    }
    suspend fun exists(trackId: String): ApiResponse<ExistsData> {
        return ApiClient.get("/favorites/$trackId/exists")
    }
}

class HistoryRepository {
    suspend fun list(page: Int = 1, pageSize: Int = 50): ApiResponse<PagedData<HistoryTrackDTO>> {
        return ApiClient.get("/history?page=$page&pageSize=$pageSize")
    }
    suspend fun record(trackId: String): ApiResponse<Unit> {
        return ApiClient.post("/history", AddTrackRequest(trackId))
    }
    suspend fun clear(): ApiResponse<Unit> {
        return ApiClient.delete("/history")
    }
}

class SearchHistoryRepository {
    suspend fun list(limit: Int = 20): ApiResponse<List<SearchKeywordDTO>> {
        return ApiClient.get("/search-history?limit=$limit")
    }
    suspend fun record(keyword: String): ApiResponse<Unit> {
        return ApiClient.post("/search-history", AddKeywordRequest(keyword))
    }
    suspend fun clear(): ApiResponse<Unit> {
        return ApiClient.delete("/search-history")
    }
}

class QueueRepository {
    suspend fun get(): ApiResponse<List<QueueItemDTO>> {
        return ApiClient.get("/queue")
    }
    suspend fun replace(items: List<QueueItemRequest>): ApiResponse<List<QueueItemDTO>> {
        return ApiClient.put("/queue", ReplaceQueueRequest(items))
    }
    suspend fun add(trackId: String): ApiResponse<Unit> {
        return ApiClient.post("/queue/items", AddTrackRequest(trackId))
    }
    suspend fun remove(trackId: String): ApiResponse<Unit> {
        return ApiClient.delete("/queue/items/$trackId")
    }
}

@Serializable
data class AddTrackRequest(val trackId: String)

@Serializable
data class AddKeywordRequest(val keyword: String)

@Serializable
data class QueueItemRequest(val trackId: String, val position: Int = 0)

@Serializable
data class ReplaceQueueRequest(val items: List<QueueItemRequest>)
