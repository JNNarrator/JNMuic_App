package vip.jnmusic.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiError? = null,
    val traceId: String? = null
)

@Serializable
data class ApiError(
    val code: String,
    val message: String
)

@Serializable
data class PagedData<T>(
    val items: List<T> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 20,
    val total: Int = 0,
    @SerialName("hasMore") val hasMore: Boolean = false
)

@Serializable
data class ExistsData(
    val exists: Boolean = false
)
