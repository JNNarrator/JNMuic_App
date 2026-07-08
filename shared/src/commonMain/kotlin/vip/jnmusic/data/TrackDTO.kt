package vip.jnmusic.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrackDTO(
    val trackId: String = "",
    val name: String = "",
    val artist: String = "",
    val album: String = "",
    val coverUrl: String? = null,
    val duration: Int = 0,
    val format: String = "flac",
    val fileSize: Long = 0,
    val trackNumber: Int = 0,
    @SerialName("hasLyric") val hasLyric: Boolean = false,
    val lyricUrl: String? = null
)

@Serializable
data class TrackSummaryDTO(
    val trackId: String = "",
    val name: String = "",
    val artist: String = "",
    val album: String = "",
    val coverUrl: String? = null,
    val duration: Int = 0
)

@Serializable
data class MediaUrlDTO(
    val trackId: String = "",
    val mediaUrl: String = "",
    val format: String = "flac",
    val expiresAt: String = ""
)

@Serializable
data class HistoryTrackDTO(
    val track: TrackDTO? = null,
    val playedAt: String = ""
)

@Serializable
data class SearchKeywordDTO(
    val keyword: String = "",
    val searchedAt: String = ""
)

@Serializable
data class QueueItemDTO(
    val trackId: String = "",
    val position: Int = 0,
    val track: TrackDTO? = null
)

@Serializable
data class TrackWithUrlDTO(
    val trackId: String = "",
    val name: String = "",
    val artist: String = "",
    val format: String = "flac",
    val fileSize: Long = 0,
    val mediaUrl: String? = null,
    val urlExpiresAt: String? = null
)
